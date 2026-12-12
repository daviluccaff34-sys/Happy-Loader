package com.happyloader.host

/**
 * Geometry Dash target identifiers.
 *
 * The in-game version and Android package version are separate values.
 */
internal object GeometryDashTarget {
    const val GAME_VERSION = "2.2091"
    const val ANDROID_VERSION_NAME = "2.2.145"
    val SUPPORTED_ANDROID_VERSION_CODES = setOf(42L, 43L)
    const val PACKAGE_NAME = "com.robtopx.geometryjump"
    const val NATIVE_ABI = "arm64-v8a"
}
