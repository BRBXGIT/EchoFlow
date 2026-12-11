package com.brbx.data.factory

import android.content.Context
import androidx.annotation.OptIn
import androidx.core.net.toUri
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.ResolvingDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.brbx.data.datasource.ScAuthTokenSource
import com.brbx.data.loader.TrackStreamsLoader
import com.brbx.data.service.PlaybackSessionContract
import com.brbx.domain.model.common.fold
import com.brbx.domain.model.enums.RequestError
import com.brbx.network.constants.NetworkConstants
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient

internal interface PlayerFactory {
    fun createPlayer(
        context: Context,
        onStreamError: (RequestError) -> Unit,
    ): ExoPlayer
}

internal class PlayerFactoryImpl(
    private val tokensSource: ScAuthTokenSource,
    private val streamsLoader: TrackStreamsLoader,
) : PlayerFactory {

    private val okHttpClient by lazy(::createOkHttpClient)

    override fun createPlayer(
        context: Context,
        onStreamError: (RequestError) -> Unit,
    ): ExoPlayer = ExoPlayer.Builder(context)
        .setMediaSourceFactory(createMediaSourceFactory(context, onStreamError))
        .setAudioAttributes(createAudioAttributes(), true)
        .setHandleAudioBecomingNoisy(true)
        .build()

    private fun createOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val token = runBlocking {
                tokensSource.tokens.filterNotNull().first().access
            }
            val request = chain.request().newBuilder()
                .header(HttpHeaders.UserAgent, NetworkConstants.UserAgent)
                .header(HttpHeaders.Authorization, NetworkConstants.bearerAuth(token))
                .build()
            chain.proceed(request)
        }
        .build()

    private fun createAudioAttributes(): AudioAttributes = AudioAttributes.Builder()
        .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
        .setUsage(C.USAGE_MEDIA)
        .build()

    @OptIn(UnstableApi::class)
    private fun createMediaSourceFactory(
        context: Context,
        onStreamError: (RequestError) -> Unit,
    ): DefaultMediaSourceFactory {
        val httpDataSourceFactory = OkHttpDataSource.Factory(okHttpClient)
        val resolver = ResolvingDataSource.Resolver { dataSpec ->
            resolveTrackDataSpec(dataSpec = dataSpec, onStreamError = onStreamError)
        }
        return DefaultMediaSourceFactory(context)
            .setDataSourceFactory(ResolvingDataSource.Factory(httpDataSourceFactory, resolver))
    }

    @OptIn(UnstableApi::class)
    private fun resolveTrackDataSpec(
        dataSpec: DataSpec,
        onStreamError: (RequestError) -> Unit,
    ): DataSpec {
        val uri = dataSpec.uri
        if (uri.scheme != PlaybackSessionContract.TrackScheme) return dataSpec

        val urn = uri.toString().substringAfter("://")
        return runBlocking {
            streamsLoader.load(urn).fold(
                onSuccess = { url -> dataSpec.withUri(url.toUri()) },
                onError = { error ->
                    onStreamError(error)
                    dataSpec
                },
            )
        }
    }
}
