package dev.limnop.quicktrans

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.StateListAnimator
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator

private fun View.scaleTo(value:Float, time:Long) = ObjectAnimator.ofPropertyValuesHolder(
    this, PropertyValuesHolder.ofFloat(View.SCALE_X,value),
    PropertyValuesHolder.ofFloat(View.SCALE_Y,value)
).apply {
    duration=time
    interpolator=if(value<1f) DecelerateInterpolator() else OvershootInterpolator(1.35f)
}

fun View.onTap(action:()->Unit) {
    stateListAnimator=StateListAnimator().apply {
        addState(intArrayOf(android.R.attr.state_pressed),scaleTo(.91f,70))
        addState(intArrayOf(),scaleTo(1f,210))
    }
    isSoundEffectsEnabled=false
    setOnClickListener {
        var owner=context
        while(owner is android.content.ContextWrapper && owner !is MainActivity) owner=owner.baseContext
        (owner as? MainActivity)?.playTap()
        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        action()
    }
}

class TapSound(context:android.content.Context) {
    private val audio=context.getSystemService(android.media.AudioManager::class.java)
    private val pool=android.media.SoundPool.Builder().setMaxStreams(3)
        .setAudioAttributes(android.media.AudioAttributes.Builder()
            .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
            .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build()
    private val sample=pool.load(context,R.raw.tap,1)
    fun play() {
        if(audio.ringerMode==android.media.AudioManager.RINGER_MODE_NORMAL)
            pool.play(sample,.55f,.55f,1,0,1f)
    }
    fun release()=pool.release()
}
