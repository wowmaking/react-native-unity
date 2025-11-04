package com.wowmaking.rnunity

import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.modules.core.DeviceEventManagerModule

class RNUnityModule(private val reactContext: ReactApplicationContext) :
    ReactContextBaseJavaModule(reactContext) {

    init {
        instance = this
    }

    override fun getName(): String = "RNUnity"

    @ReactMethod
    fun initialize() {
        // Initialization logic if needed
    }

    @ReactMethod
    fun invokeHandshake() {
        UnityReactActivity.getInstance()?.unitySendHandshake()
    }

    @ReactMethod
    fun invokeCommand(message: String) {
        UnityReactActivity.getInstance()?.unitySendCommand(message)
    }

    fun sendEvent(eventName: String, params: String?) {
        reactContext
            .getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
            .emit(eventName, params)
    }

    companion object {
        @Volatile
        private var instance: RNUnityModule? = null

        fun getInstance(): RNUnityModule? = instance
    }
}
