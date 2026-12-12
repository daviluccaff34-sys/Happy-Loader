package com.customRobTop

/** Native callbacks exported by Geometry Dash's cocos2dcpp library. */
@Suppress("unused", "KotlinJniMissingFunction")
object JniToCpp {
    @JvmStatic external fun setupHSSAssets(apkPath: String?, externalStoragePath: String?)
    @JvmStatic external fun filesPicked(files: Array<String>)
    @JvmStatic external fun fileShareFinished(success: Boolean)
    @JvmStatic external fun textInputCaretToEnd()
    @JvmStatic external fun textInputDone()
    @JvmStatic external fun didCacheInterstitial(value: String?)
    @JvmStatic external fun didClickInterstitial()
    @JvmStatic external fun didCloseInterstitial()
    @JvmStatic external fun didDismissInterstitial()
    @JvmStatic external fun everyplayRecordingStopped()
    @JvmStatic external fun googlePlaySignedIn()
    @JvmStatic external fun hideLoadingCircle()
    @JvmStatic external fun itemPurchased(value: String)
    @JvmStatic external fun itemRefunded(value: String)
    @JvmStatic external fun promoImageDownloaded()
    @JvmStatic external fun resumeSound()
    @JvmStatic external fun rewardedVideoAdFinished(value: Int)
    @JvmStatic external fun rewardedVideoAdHidden()
    @JvmStatic external fun showInterstitialFailed()
    @JvmStatic external fun userDidAttemptToRateApp()
    @JvmStatic external fun videoAdHidden()
    @JvmStatic external fun videoAdShowed()
}