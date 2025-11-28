package com.example.individual;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

public class ClickSound {

    private static SoundPool soundPool;
    private static int correctSound;
    private static int wrongSound;

    public static void init(Context context) {

        if (soundPool != null) return;

        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(3)
                .setAudioAttributes(attrs)
                .build();

        correctSound = soundPool.load(context, R.raw.ting, 1);
        wrongSound   = soundPool.load(context, R.raw.error, 1);
    }

    public static void playCorrect() {
        if (soundPool != null)
            soundPool.play(correctSound, 1, 1, 1, 0, 1f);
    }

    public static void playWrong() {
        if (soundPool != null)
            soundPool.play(wrongSound, 1, 1, 1, 0, 1f);
    }

    public static void release() {
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
    }
}
