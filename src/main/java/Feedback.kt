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
    setOnClickListener {
        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        action()
    }
}
