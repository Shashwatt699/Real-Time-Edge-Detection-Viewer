package com.example.rtedge.gl

import android.content.Context
import android.graphics.Bitmap
import android.opengl.GLSurfaceView

class GLSurface(context: Context) : GLSurfaceView(context) {
    private val renderer = GLTextureRenderer()

    init {
        setEGLContextClientVersion(2)
        preserveEGLContextOnPause = true
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    fun postFrame(bitmap: Bitmap) {
        renderer.updateFrame(bitmap)
    }
}


