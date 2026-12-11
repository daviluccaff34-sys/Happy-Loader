cmake_minimum_required(VERSION 3.16)
project(HappyHelloMod LANGUAGES C CXX)

if(NOT ANDROID)
    message(FATAL_ERROR "Use the Android NDK CMake toolchain to build Happy mods.")
endif()
if(NOT ANDROID_ABI STREQUAL "arm64-v8a")
    message(FATAL_ERROR "Happy SDK v1 currently targets arm64-v8a only.")
endif()

add_library(hello_mod SHARED src/mod.cpp)
target_compile_features(hello_mod PRIVATE cxx_std_17)
target_include_directories(hello_mod PRIVATE ${CMAKE_CURRENT_LIST_DIR}/../../include)
set_target_properties(hello_mod PROPERTIES
    OUTPUT_NAME "hello_mod"
    CXX_VISIBILITY_PRESET hidden
    VISIBILITY_INLINES_HIDDEN YES
    LIBRARY_OUTPUT_DIRECTORY "${CMAKE_CURRENT_LIST_DIR}/binaries/android/arm64-v8a"
)
