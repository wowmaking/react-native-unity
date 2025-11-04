package com.wowmaking.rnunity

import android.content.Context
import android.view.MotionEvent
import android.view.View

class UnityResponderView(context: Context) : View(context) {

    override fun onTouchEvent(event: MotionEvent): Boolean {
        return UnityReactActivity.getInstance()?.onTouchEvent(event) ?: false
    }
}
