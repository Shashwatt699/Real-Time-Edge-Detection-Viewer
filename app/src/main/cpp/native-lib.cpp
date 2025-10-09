#include <jni.h>
#include <string>

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_rtedge_MainActivity_stringFromJNI(
        JNIEnv* env,
        jobject /* this */) {
    std::string hello = "JNI ready (OpenCV pipeline to be integrated)";
    return env->NewStringUTF(hello.c_str());
}

// Process ARGB frame (stub): echo input back. Will replace with OpenCV pipeline.
extern "C" JNIEXPORT jintArray JNICALL
Java_com_example_rtedge_MainActivity_processFrameARGB(
        JNIEnv* env,
        jobject /* this */,
        jintArray pixels,
        jint width,
        jint height) {
    const jsize len = env->GetArrayLength(pixels);
    jintArray out = env->NewIntArray(len);
    if (!out) return nullptr;
    // Direct copy for now
    env->SetIntArrayRegion(out, 0, len, env->GetIntArrayElements(pixels, nullptr));
    return out;
}


