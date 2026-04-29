package com.aivanovski.playground.android.presentation.core.compose

import android.view.Choreographer

class FpsMonitor(
    private val onFpsUpdate: (Int) -> Unit
) : Choreographer.FrameCallback {

    private var lastTimeNanos = 0L
    private var frames = 0

    override fun doFrame(frameTimeNanos: Long) {
        if (lastTimeNanos == 0L) {
            lastTimeNanos = frameTimeNanos
        }

        frames++

        val diff = frameTimeNanos - lastTimeNanos
        if (diff >= 1_000_000_000L) {
            val fps = frames * 1_000_000_000L / diff
            onFpsUpdate(fps.toInt())
            frames = 0
            lastTimeNanos = frameTimeNanos
        }

        Choreographer.getInstance().postFrameCallback(this)
    }

    fun start() {
        Choreographer.getInstance().postFrameCallback(this)
    }

    fun stop() {
        Choreographer.getInstance().removeFrameCallback(this)
    }
}
