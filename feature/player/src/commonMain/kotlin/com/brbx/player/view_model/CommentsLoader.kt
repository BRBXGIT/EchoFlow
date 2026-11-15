package com.brbx.player.view_model

internal interface CommentsLoader : PlayerMviDelegate

internal class CommentsLoaderImpl(
    override val mviScope: PlayerMviScope,
) : CommentsLoader {

}