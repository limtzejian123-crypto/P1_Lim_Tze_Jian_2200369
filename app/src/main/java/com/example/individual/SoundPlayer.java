package com.example.individual;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

public class SoundPlayer {

    private static SoundPool soundPool;
    private static int tingSound;

    public static void init(Context context) {
        if (soundPool != null) return;

        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(5)
                .setAudioAttributes(audioAttributes)
                .build();

        tingSound = soundPool.load(context, R.raw.ting, 1);  // <-- make sure file is ting.mp3
    }

    public static void playTing() {
        if (soundPool != null) {
            soundPool.play(tingSound, 1, 1, 1, 0, 1f);
        }
    }

    public static void release() {
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
    }
}
