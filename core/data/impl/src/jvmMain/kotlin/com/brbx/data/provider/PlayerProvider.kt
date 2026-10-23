package com.brbx.data.provider

import com.brbx.data.common.NetworkConstants
import com.sun.jna.NativeLibrary
import uk.co.caprica.vlcj.factory.MediaPlayerFactory
import uk.co.caprica.vlcj.factory.discovery.NativeDiscovery
import uk.co.caprica.vlcj.player.base.MediaPlayer
import java.io.File

internal interface PlayerProvider {
    fun getPlayer(): MediaPlayer
}

internal class PlayerProviderImpl : PlayerProvider {

    private val factory: MediaPlayerFactory by lazy {
        val libVlcDir = findLibVlcDirectory()
        checkNotNull(libVlcDir) {
            "Can not find LibVLC directory with binaries. Searched candidates from ${System.getProperty("user.dir")}"
        }

        val absolutePath = libVlcDir.absolutePath
        NativeLibrary.addSearchPath("libvlc", absolutePath)
        NativeLibrary.addSearchPath("libvlccore", absolutePath)
        System.setProperty("jna.library.path", absolutePath)
        System.setProperty("VLC_PLUGIN_PATH", "$absolutePath/plugins")

        MediaPlayerFactory(
            null as NativeDiscovery?,
            "--quiet",
            "--no-video-title-show",
            "--http-user-agent=${NetworkConstants.UserAgent}",
        )
    }

    private val mediaPlayer: MediaPlayer by lazy {
        factory.mediaPlayers().newMediaPlayer()
    }

    override fun getPlayer(): MediaPlayer = mediaPlayer

    private fun findLibVlcDirectory(): File? {
        val directCandidates = listOf(
            File("jvm-app/libvlc"),
            File("libvlc"),
        )
        directCandidates.firstOrNull { it.isDirectory && it.exists() }?.let { return it }

        var currentDir: File? = File(System.getProperty("user.dir", ".")).canonicalFile
        while (currentDir != null && currentDir.exists()) {
            val inSub = File(currentDir, "jvm-app/libvlc")
            if (inSub.isDirectory && inSub.exists()) return inSub
            val direct = File(currentDir, "libvlc")
            if (direct.isDirectory && direct.exists()) return direct
            currentDir = currentDir.parentFile
        }
        return null
    }
}
