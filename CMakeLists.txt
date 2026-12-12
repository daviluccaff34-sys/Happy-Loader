cmake_minimum_required(VERSION 3.16)

project(HappyLoader VERSION 0.1.0 LANGUAGES CXX)

include(FetchContent)
set(BUILD_EXAMPLES OFF CACHE BOOL "" FORCE)
set(BUILD_FUZZERS OFF CACHE BOOL "" FORCE)
set(BUILD_TESTS OFF CACHE BOOL "" FORCE)
set(INSTALL_PROJECT OFF CACHE BOOL "" FORCE)

FetchContent_Declare(miniz GIT_REPOSITORY https://github.com/richgel999/miniz.git GIT_TAG 3.1.0 GIT_SHALLOW TRUE)
FetchContent_Declare(nlohmann_json GIT_REPOSITORY https://github.com/nlohmann/json.git GIT_TAG v3.11.3 GIT_SHALLOW TRUE)
FetchContent_MakeAvailable(miniz nlohmann_json)

# happy_game_bootstrap is shared; its static dependency must also be PIC.
set_target_properties(miniz PROPERTIES POSITION_INDEPENDENT_CODE ON)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)

add_library(happy_core
    core/src/ModRegistry.cpp
    core/src/HappyEventBus.cpp
    core/src/HappyRuntime.cpp
    core/src/HappySdkBridge.cpp
    core/src/HappyModLoader.cpp
    core/src/HappyPackageExtractor.cpp
    core/src/HappyNativeModule.cpp
    core/src/HappyManifest.cpp
    core/src/HappyPackageReader.cpp
)
target_include_directories(happy_core PUBLIC
    ${CMAKE_CURRENT_SOURCE_DIR}/core/include
    ${CMAKE_CURRENT_SOURCE_DIR}/sdk/include
)
target_compile_features(happy_core PUBLIC cxx_std_17)
set_target_properties(happy_core PROPERTIES POSITION_INDEPENDENT_CODE ON)
target_link_libraries(happy_core PRIVATE miniz nlohmann_json::nlohmann_json ${CMAKE_DL_LIBS})

# Game-side entrypoint library. The Geometry Dash process must load this
# library and call its C ABI; the companion app cannot load it into another app.
add_library(happy_game_bootstrap SHARED core/src/HappyGameBootstrap.cpp)
target_include_directories(happy_game_bootstrap PUBLIC ${CMAKE_CURRENT_SOURCE_DIR}/sdk/include)
target_link_libraries(happy_game_bootstrap PRIVATE happy_core)
target_compile_features(happy_game_bootstrap PRIVATE cxx_std_17)

if(ANDROID)
    find_library(HAPPY_ANDROID_LOG_LIB log)
    add_library(happy_android_host SHARED android/app/src/main/cpp/HappyJni.cpp)
    target_link_libraries(happy_android_host PRIVATE happy_core ${HAPPY_ANDROID_LOG_LIB})
    target_compile_features(happy_android_host PRIVATE cxx_std_17)
endif()

option(HAPPY_BUILD_TESTS "Build Happy-Loader Core tests" ON)
if(HAPPY_BUILD_TESTS)
    enable_testing()
    add_executable(happy_game_bootstrap_tests tests/game_bootstrap_tests.cpp)
    target_link_libraries(happy_game_bootstrap_tests PRIVATE happy_game_bootstrap)
    add_test(NAME happy_game_bootstrap_tests COMMAND happy_game_bootstrap_tests)
    add_executable(happy_core_tests tests/registry_tests.cpp)
    target_link_libraries(happy_core_tests PRIVATE happy_core)
    add_test(NAME happy_core_registry_tests COMMAND happy_core_tests)
    add_executable(happy_manifest_tests tests/manifest_tests.cpp)
    target_link_libraries(happy_manifest_tests PRIVATE happy_core)
    add_test(NAME happy_manifest_tests COMMAND happy_manifest_tests)
    add_executable(happy_package_reader_tests tests/package_reader_tests.cpp)
    target_link_libraries(happy_package_reader_tests PRIVATE happy_core miniz)
    add_test(NAME happy_package_reader_tests COMMAND happy_package_reader_tests)
    add_executable(happy_event_bus_tests tests/event_bus_tests.cpp)
    target_link_libraries(happy_event_bus_tests PRIVATE happy_core)
    add_test(NAME happy_event_bus_tests COMMAND happy_event_bus_tests)
    add_executable(happy_runtime_tests tests/runtime_tests.cpp)
    target_link_libraries(happy_runtime_tests PRIVATE happy_core)
    add_test(NAME happy_runtime_tests COMMAND happy_runtime_tests)
    add_executable(happy_sdk_bridge_tests tests/sdk_bridge_tests.cpp)
    target_link_libraries(happy_sdk_bridge_tests PRIVATE happy_core)
    add_test(NAME happy_sdk_bridge_tests COMMAND happy_sdk_bridge_tests)
    add_executable(happy_mod_loader_tests tests/mod_loader_tests.cpp)
    target_link_libraries(happy_mod_loader_tests PRIVATE happy_core miniz)
    add_test(NAME happy_mod_loader_tests COMMAND happy_mod_loader_tests)
    add_executable(happy_package_extractor_tests tests/package_extractor_tests.cpp)
    target_link_libraries(happy_package_extractor_tests PRIVATE happy_core miniz)
    add_test(NAME happy_package_extractor_tests COMMAND happy_package_extractor_tests)
    if(UNIX OR ANDROID)
        add_library(happy_native_test_mod SHARED tests/native_test_mod.cpp)
        target_include_directories(happy_native_test_mod PRIVATE ${CMAKE_CURRENT_SOURCE_DIR}/sdk/include)
        set_target_properties(happy_native_test_mod PROPERTIES PREFIX "" OUTPUT_NAME "happy_native_test_mod")
        add_executable(happy_native_module_tests tests/native_module_tests.cpp)
        target_link_libraries(happy_native_module_tests PRIVATE happy_core)
        target_compile_definitions(happy_native_module_tests PRIVATE HAPPY_TEST_MODULE_PATH="$<TARGET_FILE:happy_native_test_mod>")
        add_dependencies(happy_native_module_tests happy_native_test_mod)
        add_test(NAME happy_native_module_tests COMMAND happy_native_module_tests)
        add_executable(happy_native_lifecycle_tests tests/native_lifecycle_tests.cpp)
        target_link_libraries(happy_native_lifecycle_tests PRIVATE happy_core miniz)
        target_compile_definitions(happy_native_lifecycle_tests PRIVATE HAPPY_TEST_MODULE_PATH="$<TARGET_FILE:happy_native_test_mod>")
        add_dependencies(happy_native_lifecycle_tests happy_native_test_mod)
        add_test(NAME happy_native_lifecycle_tests COMMAND happy_native_lifecycle_tests)
    endif()
endif()
