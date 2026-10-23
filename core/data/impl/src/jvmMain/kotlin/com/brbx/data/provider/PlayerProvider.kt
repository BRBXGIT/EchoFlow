package com.brbx.data.provider

import com.brbx.data.common.NetworkConstants
import com.sun.jna.NativeLibrary
import uk.co.caprica.vlcj.factory.MediaPlayerFactory
import uk.co.caprica.vlcj.factory.discovery.NativeDiscovery
import uk.co.caprica.vlcj.player.base.MediaPlayer
import java.io.File

internal interface PlayerProvider : AutoCloseable {
    fun getPlayer(): MediaPlayer
}

internal class PlayerProviderImpl : PlayerProvider {

    private var factoryInstance: MediaPlayerFactory? = null
    private var playerInstance: MediaPlayer? = null

    @Synchronized
    override fun getPlayer(): MediaPlayer {
        playerInstance?.let { return it }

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

        factoryInstance = factory
        playerInstance = player
        return player
    }

    @Synchronized
    override fun close() {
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
