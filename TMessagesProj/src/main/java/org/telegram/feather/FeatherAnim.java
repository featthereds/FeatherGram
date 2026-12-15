package org.telegram.feather;

/** FeatherGram: единая точка применения выбранной скорости анимаций. */
public final class FeatherAnim {

    private FeatherAnim() {
    }

    public static void apply() {
        final float speed = FeatherConfig.animationSpeed();
        try {
            android.animation.ValueAnimator.class
                    .getMethod("setDurationScale", float.class)
                    .invoke(null, speed);
        } catch (Throwable ignored) {
        }
        try {
            org.telegram.messenger.SharedConfig.setAnimationsEnabled(speed > 0f);
        } catch (Throwable ignored) {
        }
    }
}
