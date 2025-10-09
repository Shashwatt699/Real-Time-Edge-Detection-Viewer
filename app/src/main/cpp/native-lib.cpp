#include <jni.h>
#include <string>

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_rtedge_MainActivity_stringFromJNI(
        JNIEnv* env,
        jobject /* this */) {
    std::string hello = "JNI ready (OpenCV pipeline to be integrated)";
    return env->NewStringUTF(hello.c_str());
}


