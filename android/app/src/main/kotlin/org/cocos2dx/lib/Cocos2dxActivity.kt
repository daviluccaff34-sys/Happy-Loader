package org.cocos2dx.lib

import com.customRobTop.BaseRobTopActivity

/** Static Java-facing Android callbacks expected by the Cocos game binary. */
object Cocos2dxActivity {
    @JvmStatic fun openURL(url: String) { BaseRobTopActivity.openURL(url) }
}