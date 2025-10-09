# Real-Time-Edge-Detection-Viewer
Real-Time Edge Detection Viewer
Real-Time Edge Detection Viewer
================================

This repository contains a minimal, time-bound implementation of a Real-Time Edge Detection pipeline across Android (Camera + JNI + OpenCV C++) and OpenGL ES rendering, with a small TypeScript-based web viewer for debugging.

Project Structure
-----------------

```
/app   - Android app (Kotlin/Java)
/jni   - Native C++ (OpenCV + JNI + CMake)
/gl    - OpenGL ES renderer classes
/web   - TypeScript web viewer (buildable via tsc)
```

Status
------
- Web viewer scaffolded with TypeScript, build script, and a sample frame.
- Android/NDK/OpenCV/OpenGL scaffolding to be added in subsequent commits.

Web Viewer
----------
Commands:

```
cd web
npm install
npm run build
npm run serve
```

Open `http://127.0.0.1:8080` and you should see a dummy processed frame (base64) with FPS and resolution readouts.

Assessment Goals Mapping
------------------------
- Camera feed integration (Android) → pending
- Frame processing via OpenCV C++ via JNI → pending
- Render output via OpenGL ES → pending
- Web viewer (TypeScript) → scaffolded

Submission Notes
---------------
- Use meaningful, incremental commits reflecting each milestone.
- Final README will include setup for NDK, OpenCV, and screenshots/GIFs.
