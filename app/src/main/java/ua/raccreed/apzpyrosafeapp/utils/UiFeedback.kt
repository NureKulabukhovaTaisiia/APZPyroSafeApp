package ua.raccreed.apzpyrosafeapp.utils

import android.view.HapticFeedbackConstants
import android.view.SoundEffectConstants
import android.view.View
import androidx.appcompat.widget.Toolbar

/**
 * Тактильний відгук; системний звук кліку вже дає [View.performClick] для кнопок Material.
 * Для кастомних зон без performClick використовуй [playClickSound].
 */
object UiFeedback {

    fun playInteraction(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
    }

    fun playClickSound(view: View) {
        view.playSoundEffect(SoundEffectConstants.CLICK)
        view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
    }

    fun playSuccessLight(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
    }

    fun playInteractionWithPulse(view: View) {
        playInteraction(view)
        view.animate().cancel()
        view.animate()
            .scaleX(0.93f)
            .scaleY(0.93f)
            .setDuration(45)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(140)
                    .setInterpolator(android.view.animation.OvershootInterpolator(1.2f))
                    .start()
            }
            .start()
    }
}

fun View.setOnClickWithFeedback(listener: (View) -> Unit) {
    setOnClickListener { v ->
        UiFeedback.playInteraction(v)
        listener(v)
    }
}

fun Toolbar.setNavigationOnClickWithFeedback(listener: () -> Unit) {
    setNavigationOnClickListener {
        performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
        playSoundEffect(SoundEffectConstants.CLICK)
        listener()
    }
}
