package com.wowmaking.rnunity

import android.content.Intent
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.Window
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.FrameLayout
import com.facebook.react.ReactActivity
import com.unity3d.player.IUnityPlayerLifecycleEvents
import com.unity3d.player.UnityPlayer

open class UnityReactActivity : ReactActivity(), IUnityPlayerLifecycleEvents {

    interface IUnityReceiver {
        fun receiveHandshake()
        fun receiveCommand(message: String)
    }

    var unityReceiver: IUnityReceiver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        window.setFormat(PixelFormat.RGBA_8888)

        super.onCreate(savedInstanceState)

        instance = this

        hideSystemUI()

        val rootLayout = findViewById<FrameLayout>(android.R.id.content)

        val cmdLine = updateUnityCommandLineArguments(intent.getStringExtra("unity"))
        intent.putExtra("unity", cmdLine)

        mUnityPlayer = UnityPlayer(this, this)
        // Turn off hardware acceleration for unity view
        mUnityPlayer?.view?.setLayerType(View.LAYER_TYPE_NONE, null)
        rootLayout.addView(mUnityPlayer, 0)
        mUnityPlayer?.requestFocus()
    }

    private fun hideSystemUI() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            // For Android 11 (API 30) and above
            window.setDecorFitsSystemWindows(false)
            window.insetsController?.let { controller ->
                controller.hide(WindowInsets.Type.systemBars())
                controller.systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            // For older versions
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_IMMERSIVE
                            or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            or View.SYSTEM_UI_FLAG_FULLSCREEN
                    )
        }
    }

    protected fun setReceiver(receiver: IUnityReceiver) {
        unityReceiver = receiver
    }

    protected fun sendMessage(message: String) {
        RNUnityModule.getInstance()?.sendEvent("UnityMessage", message)
    }

    fun unitySendHandshake() {
        unityReceiver?.let { receiver ->
            runOnUiThread {
                receiver.receiveHandshake()
            }
        }
    }

    fun unitySendCommand(arg: String) {
        unityReceiver?.let { receiver ->
            runOnUiThread {
                receiver.receiveCommand(arg)
            }
        }
    }

    protected fun getUnityFrameLayout(): FrameLayout? = mUnityPlayer

    /**
     * Override this in your custom UnityPlayerActivity to tweak the command line arguments
     * passed to the Unity Android Player. The command line arguments are passed as a string,
     * separated by spaces.
     *
     * Supported: -force-gles20, -force-gles30, -force-gles31, -force-gles31aep, -force-gles32,
     * -force-gles, -force-vulkan
     *
     * See https://docs.unity3d.com/Manual/CommandLineArguments.html
     *
     * @param cmdLine the current command line arguments, may be null
     * @return the modified command line string or null
     */
    protected open fun updateUnityCommandLineArguments(cmdLine: String?): String? = cmdLine

    // IUnityPlayerLifecycleEvents Implementation

    override fun onUnityPlayerUnloaded() {
        moveTaskToBack(true)
    }

    override fun onUnityPlayerQuitted() {
        // Callback when Unity player quits
    }

    // Activity Lifecycle

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // To support deep linking, update the intent for Unity
        setIntent(intent)
        mUnityPlayer?.newIntent(intent)
    }

    override fun onDestroy() {
        mUnityPlayer?.destroy()
        super.onDestroy()
    }

    override fun onPause() {
        super.onPause()
        mUnityPlayer?.pause()
    }

    override fun onResume() {
        super.onResume()
        mUnityPlayer?.resume()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mUnityPlayer?.lowMemory()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level == TRIM_MEMORY_RUNNING_CRITICAL) {
            mUnityPlayer?.lowMemory()
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        mUnityPlayer?.configurationChanged(newConfig)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        mUnityPlayer?.windowFocusChanged(hasFocus)
    }

    // Input Events

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        return if (event.action == KeyEvent.ACTION_MULTIPLE) {
            mUnityPlayer?.injectEvent(event) ?: false
        } else {
            super.dispatchKeyEvent(event)
        }
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        return mUnityPlayer?.injectEvent(event) ?: false
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        return mUnityPlayer?.injectEvent(event) ?: false
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        return mUnityPlayer?.injectEvent(event) ?: false
    }

    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        return mUnityPlayer?.injectEvent(event) ?: false
    }

    companion object {
        @Volatile
        private var instance: UnityReactActivity? = null

        // Don't change the name of this variable; referenced from native code
        @JvmStatic
        var mUnityPlayer: UnityPlayer? = null

        fun getInstance(): UnityReactActivity? = instance
    }
}
