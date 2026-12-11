package com.brbx.data.provider

import com.brbx.network.constants.NetworkConstants
import com.sun.jna.NativeLibrary
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import uk.co.caprica.vlcj.factory.MediaPlayerFactory
import uk.co.caprica.vlcj.factory.discovery.NativeDiscovery
import uk.co.caprica.vlcj.player.base.MediaPlayer
import java.io.File

internal interface PlayerProvider : AutoCloseable {
    suspend fun getPlayer(): MediaPlayer
}

internal class PlayerProviderImpl(
    private val dispatcherIo: CoroutineDispatcher,
) : PlayerProvider {

    private val initMutex = Mutex()

    @Volatile
    private var isClosed = false

    @Volatile
    private var factoryInstance: MediaPlayerFactory? = null

    @Volatile
    private var playerInstance: MediaPlayer? = null

    override suspend fun getPlayer(): MediaPlayer {
        playerInstance?.let { return it }

        return initMutex.withLock {
            playerInstance?.let { return@withLock it }
            withContext(dispatcherIo) { createPlayer() }
        }
    }

    private fun createPlayer(): MediaPlayer {
        playerInstance?.let { return it }
        check(!isClosed) { "PlayerProvider has been closed" }

        val libVlcDir = checkNotNull(findLibVlcDirectory()) {
            "Cannot find LibVLC directory with binaries. Searched from ${System.getProperty("user.dir")}"
        }

        val absolutePath = libVlcDir.absolutePath
        val pluginsPath = File(libVlcDir, "plugins").absolutePath

        NativeLibrary.addSearchPath("libvlc", absolutePath)
        NativeLibrary.addSearchPath("libvlccore", absolutePath)
        System.setProperty("jna.library.path", absolutePath)

        val factory = MediaPlayerFactory(
            null as NativeDiscovery?,
            "--quiet",
            "--no-video-title-show",
            "--plugin-path=$pluginsPath",
            "--http-user-agent=${NetworkConstants.UserAgent}",
        )
        val player = factory.mediaPlayers().newMediaPlayer()

        if (isClosed) {
            player.release()
            factory.release()
            error("PlayerProvider was closed during initialization")
        }

        factoryInstance = factory
        playerInstance = player
        return player
    }

    @Synchronized
    override fun close() {
        isClosed = true
        playerInstance?.release()
        playerInstance = null
        factoryInstance?.release()
        factoryInstance = null
    }

    private fun findLibVlcDirectory(): File? {
        val relativePaths = listOf("jvm-app/libvlc", "libvlc")

        relativePaths.map(::File).firstOrNull { it.isDirectory }?.let { return it }

        return generateSequence(File(System.getProperty("user.dir", ".")).canonicalFile) { it.parentFile }
            .firstNotNullOfOrNull { dir ->
                relativePaths.map { File(dir, it) }.firstOrNull { it.isDirectory }
            }
    }
}
