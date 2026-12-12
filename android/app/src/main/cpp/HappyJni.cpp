#include <jni.h>

#include "happy/core/HappyModLoader.hpp"
#include "happy/core/HappyRuntime.hpp"
#include "happy/core/HappySdkBridge.hpp"

#include <cstdint>
#include <memory>
#include <string>
#include <utility>

namespace {
struct HostInstance {
    happy::HappyRuntime runtime;
    happy::HappySdkBridge bridge;
    happy::HappyModLoader loader;

    explicit HostInstance(std::string private_directory)
        : runtime(),
          bridge(runtime),
          loader(runtime, bridge, std::move(private_directory)) {}
};

std::string from_java(JNIEnv* env, jstring value) {
    if (value == nullptr) return {};
    const char* chars = env->GetStringUTFChars(value, nullptr);
    if (chars == nullptr) return {};
    std::string result(chars);
    env->ReleaseStringUTFChars(value, chars);
    return result;
}

jstring to_java(JNIEnv* env, const std::string& value) {
    return env->NewStringUTF(value.c_str());
}

HostInstance* get_host(jlong handle) {
    return reinterpret_cast<HostInstance*>(static_cast<intptr_t>(handle));
}

jstring error_or_null(JNIEnv* env, bool success, const std::string& error) {
    return success ? nullptr : to_java(env, error.empty() ? "Happy Core operation failed." : error);
}
} // namespace

extern "C" JNIEXPORT jlong JNICALL
Java_com_happyloader_host_HappyNative_nativeCreate(JNIEnv* env, jobject, jstring private_directory) {
    try {
        const std::string directory = from_java(env, private_directory);
        if (directory.empty()) return 0;
        auto instance = std::make_unique<HostInstance>(directory);
        return static_cast<jlong>(reinterpret_cast<intptr_t>(instance.release()));
    } catch (...) {
        return 0;
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_happyloader_host_HappyNative_nativeDestroy(JNIEnv*, jobject, jlong handle) {
    delete get_host(handle);
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_happyloader_host_HappyNative_nativeLoadPackage(
    JNIEnv* env, jobject, jlong handle, jstring package_path, jstring game_version) {
    HostInstance* host = get_host(handle);
    if (host == nullptr) return to_java(env, "Happy Core is not initialized.");
    std::string error;
    const bool ok = host->loader.load_package(
        from_java(env, package_path), from_java(env, game_version), &error);
    return error_or_null(env, ok, error);
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_happyloader_host_HappyNative_nativeEnableMod(
    JNIEnv* env, jobject, jlong handle, jstring mod_id) {
    HostInstance* host = get_host(handle);
    if (host == nullptr) return to_java(env, "Happy Core is not initialized.");
    std::string error;
    const bool ok = host->loader.enable_mod(from_java(env, mod_id), &error);
    return error_or_null(env, ok, error);
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_happyloader_host_HappyNative_nativeDisableMod(
    JNIEnv* env, jobject, jlong handle, jstring mod_id) {
    HostInstance* host = get_host(handle);
    if (host == nullptr) return to_java(env, "Happy Core is not initialized.");
    std::string error;
    const bool ok = host->loader.disable_mod(from_java(env, mod_id), &error);
    return error_or_null(env, ok, error);
}
