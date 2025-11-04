package com.wowmaking.rnunity

import com.facebook.react.uimanager.SimpleViewManager
import com.facebook.react.uimanager.ThemedReactContext

class RNUnityManager : SimpleViewManager<UnityResponderView>() {

    override fun getName(): String = REACT_CLASS

    override fun createViewInstance(reactContext: ThemedReactContext): UnityResponderView {
        return UnityResponderView(reactContext)
    }

    companion object {
        const val REACT_CLASS = "UnityResponderView"
    }
}
