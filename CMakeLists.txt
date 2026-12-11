cmake_minimum_required(VERSION 3.16)

project(HappyLoader VERSION 0.1.0 LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)

add_library(happy_core
    core/src/ModRegistry.cpp
    core/src/HappyManifest.cpp
)

target_include_directories(happy_core
    PUBLIC
        ${CMAKE_CURRENT_SOURCE_DIR}/core/include
)

target_compile_features(happy_core PUBLIC cxx_std_17)

option(HAPPY_BUILD_TESTS "Build Happy-Loader Core tests" ON)

if(HAPPY_BUILD_TESTS)
    enable_testing()

    add_executable(happy_core_tests
        tests/registry_tests.cpp
    )
    target_link_libraries(happy_core_tests PRIVATE happy_core)
    add_test(NAME happy_core_registry_tests COMMAND happy_core_tests)

    add_executable(happy_manifest_tests
        tests/manifest_tests.cpp
    )
    target_link_libraries(happy_manifest_tests PRIVATE happy_core)
    add_test(NAME happy_manifest_tests COMMAND happy_manifest_tests)
endif()
