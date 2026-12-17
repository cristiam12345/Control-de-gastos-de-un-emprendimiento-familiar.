package com.cajitafamiliar.app.util;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.animation.OvershootInterpolator;

public final class Animation3DUtils {

    private Animation3DUtils() {
    }

    public static void apply3DCamera(View view) {
        if (view == null) return;
        float scale = view.getResources().getDisplayMetrics().density;
        view.setCameraDistance(8000f * scale);
    }

    public static void animateEntrance3D(View view, long delayMs) {
        if (view == null) return;
        apply3DCamera(view);
        view.setAlpha(0f);
        view.setRotationX(16f);
        view.setScaleX(0.92f);
        view.setScaleY(0.92f);
        view.setTranslationY(28f);

        view.animate()
                .alpha(1f)
                .rotationX(0f)
                .scaleX(1f)
                .scaleY(1f)
                .translationY(0f)
                .setStartDelay(delayMs)
                .setDuration(460)
                .setInterpolator(new OvershootInterpolator(1.1f))
                .start();
    }

    public static void animateFloatingLogo3D(View view) {
        if (view == null) return;
        apply3DCamera(view);

        ObjectAnimator floatY = ObjectAnimator.ofFloat(view, View.TRANSLATION_Y, -6f, 6f);
        floatY.setDuration(1800);
        floatY.setRepeatCount(ValueAnimator.INFINITE);
        floatY.setRepeatMode(ValueAnimator.REVERSE);

        ObjectAnimator tiltY = ObjectAnimator.ofFloat(view, View.ROTATION_Y, -8f, 8f);
        tiltY.setDuration(2400);
        tiltY.setRepeatCount(ValueAnimator.INFINITE);
        tiltY.setRepeatMode(ValueAnimator.REVERSE);

        AnimatorSet set = new AnimatorSet();
        set.playTogether(floatY, tiltY);
        set.start();
    }
}
