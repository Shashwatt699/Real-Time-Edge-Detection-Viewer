package com.example.rtedge.gl

import android.content.Context
import android.opengl.GLSurfaceView

class GLSurface(context: Context) : GLSurfaceView(context) {
    init {
        setEGLContextClientVersion(2)
        preserveEGLContextOnPause = true
        setRenderer(GLTextureRenderer())
        renderMode = RENDERMODE_CONTINUOUSLY
    }
}


