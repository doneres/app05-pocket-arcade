package com.example.pocketarcade;

import android.media.MediaPlayer;

/**
 * Operações seguras sobre um MediaPlayer já criado em onCreate().
 * O player é sempre reutilizado: nunca é criado dentro de listeners.
 */
public final class Sons {

    private Sons() {
    }

    /** Toca do início, mesmo que o som ainda esteja tocando. */
    public static void tocar(MediaPlayer player) {
        if (player == null) {
            return;
        }
        if (player.isPlaying()) {
            player.pause();
        }
        player.seekTo(0);
        player.start();
    }

    /** Usado ao sair da tela: pausa (não usa stop()). */
    public static void pausar(MediaPlayer player) {
        if (player != null && player.isPlaying()) {
            player.pause();
        }
    }

    /** Usado em onDestroy(): libera o recurso e leva o player ao estado End. */
    public static void liberar(MediaPlayer player) {
        if (player != null) {
            player.release();
        }
    }
}
