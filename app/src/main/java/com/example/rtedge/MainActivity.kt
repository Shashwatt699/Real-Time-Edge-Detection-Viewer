package com.example.rtedge

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.SurfaceTexture
import android.hardware.camera2.*
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import android.util.Size
import android.view.Surface
import android.view.TextureView
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.rtedge.gl.GLSurface
import android.graphics.Bitmap
import kotlin.system.measureTimeMillis

class MainActivity : AppCompatActivity() {
    companion object {
        init { System.loadLibrary("native-lib") }
    }
    private lateinit var textureView: TextureView
    private lateinit var fpsText: TextView
    private lateinit var toggleProcessed: Switch
    private var cameraDevice: CameraDevice? = null
    private var captureSession: CameraCaptureSession? = null
    private var backgroundThread: HandlerThread? = null
    private var backgroundHandler: Handler? = null
    
    private var frameCount = 0
    private var lastFpsTime = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        textureView = findViewById(R.id.textureView)
        fpsText = findViewById(R.id.fpsText)
        toggleProcessed = findViewById(R.id.toggleProcessed)
        textureView.surfaceTextureListener = surfaceTextureListener
        // GLSurface is declared in the layout; no additional setup needed for now
        ensurePermissions()
    }

    private external fun stringFromJNI(): String

    private fun ensurePermissions() {
        val needed = arrayOf(Manifest.permission.CAMERA)
        val toAsk = needed.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (toAsk.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, toAsk.toTypedArray(), 100)
        }
    }

    private val surfaceTextureListener = object : TextureView.SurfaceTextureListener {
        override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
            startBackgroundThread()
            openCamera()
        }
        override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {}
        override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
            closeCamera()
            stopBackgroundThread()
            return true
        }
        override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {
            // Grab a small bitmap for processing to keep things light
            try {
                val bmp = textureView.bitmap ?: return
                val w = bmp.width
                val h = bmp.height
                val pixels = IntArray(w * h)
                bmp.getPixels(pixels, 0, w, 0, 0, w, h)
                
                val gl = findViewById<GLSurface>(R.id.glSurface)
                
                if (toggleProcessed.isChecked) {
                    // JNI round-trip (currently echo)
                    val out = processFrameARGB(pixels, w, h)
                    Log.d("RTEDGE", "Processed frame via JNI: ${out.size} px (${w}x${h})")
                    // Push to GL for display
                    val outBmp = Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888)
                    gl.postFrame(outBmp)
                } else {
                    // Show raw camera feed
                    gl.postFrame(bmp)
                }
                
                // Update FPS counter
                updateFps()
            } catch (_: Throwable) {}
        }
    }

    private fun openCamera() {
        val manager = getSystemService(CAMERA_SERVICE) as CameraManager
        try {
            val cameraId = manager.cameraIdList.firstOrNull { id ->
                val chars = manager.getCameraCharacteristics(id)
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                facing == CameraCharacteristics.LENS_FACING_BACK
            } ?: manager.cameraIdList.first()
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                return
            }
            manager.openCamera(cameraId, stateCallback, backgroundHandler)
        } catch (_: Exception) {}
    }

    private val stateCallback = object : CameraDevice.StateCallback() {
        override fun onOpened(camera: CameraDevice) {
            cameraDevice = camera
            startPreview()
        }
        override fun onDisconnected(camera: CameraDevice) { camera.close(); cameraDevice = null }
        override fun onError(camera: CameraDevice, error: Int) { camera.close(); cameraDevice = null }
    }

    private fun startPreview() {
        val texture = textureView.surfaceTexture ?: return
        texture.setDefaultBufferSize(1280, 720)
        val surface = Surface(texture)
        try {
            val requestBuilder = cameraDevice?.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW)
            requestBuilder?.addTarget(surface)
            cameraDevice?.createCaptureSession(listOf(surface), object : CameraCaptureSession.StateCallback() {
                override fun onConfigured(session: CameraCaptureSession) {
                    captureSession = session
                    requestBuilder?.set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE)
                    val request = requestBuilder?.build()
                    if (request != null) {
                        session.setRepeatingRequest(request, null, backgroundHandler)
                    }
                }
                override fun onConfigureFailed(session: CameraCaptureSession) {}
            }, backgroundHandler)
        } catch (_: Exception) {}
    }

    private fun startBackgroundThread() {
        backgroundThread = HandlerThread("CameraBackground").also { it.start() }
        backgroundHandler = Handler(backgroundThread!!.looper)
    }

    private fun stopBackgroundThread() {
        backgroundThread?.quitSafely()
        try {
            backgroundThread?.join()
        } catch (_: InterruptedException) {}
        backgroundThread = null
        backgroundHandler = null
    }

    private fun closeCamera() {
        captureSession?.close(); captureSession = null
        cameraDevice?.close(); cameraDevice = null
    }

    private fun updateFps() {
        frameCount++
        val now = System.currentTimeMillis()
        if (now - lastFpsTime >= 1000) {
            val fps = frameCount * 1000.0 / (now - lastFpsTime)
            runOnUiThread { fpsText.text = "FPS: ${String.format("%.1f", fps)}" }
            frameCount = 0
            lastFpsTime = now
        }
    }

    private external fun processFrameARGB(pixels: IntArray, width: Int, height: Int): IntArray
}


