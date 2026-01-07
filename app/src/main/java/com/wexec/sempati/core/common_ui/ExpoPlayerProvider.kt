package com.wexec.sempati.core.common_ui


import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.ProgressiveMediaSource

/**
 * Tüm uygulama için TEK BİR ExoPlayer örneği yönetir.
 * Bu sayede her video için yeni motor kurulmaz, telefon kasmaz.
 */
@OptIn(UnstableApi::class)
object ExoPlayerProvider {
    private var exoPlayer: ExoPlayer? = null

    fun get(context: Context): ExoPlayer {
        if (exoPlayer == null) {

            val cacheDataSourceFactory = VideoCacheManager.getDataSourceFactory(context)

            val mediaSourceFactory = DefaultMediaSourceFactory(context)
                .setDataSourceFactory(cacheDataSourceFactory)

            exoPlayer = ExoPlayer.Builder(context)
                .setMediaSourceFactory(mediaSourceFactory)
                .build()
                .apply {
                    repeatMode = Player.REPEAT_MODE_ONE
                }
        }
        return exoPlayer!!
    }

    // Yeni bir video oynatılacağı zaman bu çağrılır
    fun play(context: Context, url: String) {
        val player = get(context)

        // Eğer zaten aynı video oynuyorsa işlem yapma (Titreşimi önler)
        if (player.currentMediaItem?.localConfiguration?.uri.toString() == url) {
            if (!player.isPlaying) player.play()
            return
        }

        player.apply {
            stop()
            clearMediaItems()
            val mediaItem = MediaItem.fromUri(url)
            setMediaItem(mediaItem)
            prepare()
            playWhenReady = true
        }
    }

    // Video duraklatılacağı zaman
    fun pause() {
        exoPlayer?.pause()
    }

    // Ekran tamamen kapanırsa belleği temizle
    fun release() {
        exoPlayer?.release()
        exoPlayer = null
    }
}