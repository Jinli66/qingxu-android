package com.qingxu.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun waitForLaunchScreenToFinish() {
        composeRule.waitUntil(timeoutMillis = 6_000) {
            composeRule.onAllNodesWithTag("launch_screen").fetchSemanticsNodes().isEmpty()
        }
    }

    @Test
    fun homeShowsBrandAndBothPrimaryTabs() {
        waitForLaunchScreenToFinish()
        composeRule.onNodeWithText(AppInfo.NAME).assertIsDisplayed()
        composeRule.onNodeWithText("工时打卡").assertIsDisplayed()
        composeRule.onNodeWithText("值班排班").assertIsDisplayed()
        composeRule.onNodeWithText("排班").assertIsDisplayed()
    }

    @Test
    fun canOpenSettingsAndReturnHome() {
        waitForLaunchScreenToFinish()
        composeRule.onNodeWithContentDescription("设置").performClick()
        composeRule.onNodeWithText("设置").assertIsDisplayed()
        composeRule.onNodeWithText("外观").assertIsDisplayed()
        composeRule.onNodeWithText("日历").assertIsDisplayed()
        composeRule.onNodeWithText("背景").assertIsDisplayed()
        composeRule.onNodeWithText("数据与备份").assertIsDisplayed()
        composeRule.onNodeWithText("关于").assertIsDisplayed()
        composeRule.onNodeWithText("仅本机").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("返回").performClick()
        composeRule.onNodeWithText(AppInfo.NAME).assertIsDisplayed()
    }

    @Test
    fun settingsModulesOpenTheirOwnPages() {
        waitForLaunchScreenToFinish()
        composeRule.onNodeWithContentDescription("设置").performClick()
        composeRule.onNodeWithText("外观").performClick()
        composeRule.onNodeWithText("深色模式").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("返回").performClick()
        composeRule.onNodeWithText("日历").performClick()
        composeRule.onNodeWithText("排班标记显示方式").assertIsDisplayed()
        composeRule.onNodeWithText("连接条").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("返回").performClick()
        composeRule.onNodeWithText("背景").performClick()
        composeRule.onNodeWithText("APP 背景").assertIsDisplayed()
        composeRule.onNodeWithText("桌面小部件背景").assertIsDisplayed()
        composeRule.onNodeWithText("启动页背景").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("返回").performClick()
        composeRule.onNodeWithText("数据与备份").performClick()
        composeRule.onNodeWithText("JSON 备份").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("返回").performClick()
        composeRule.onNodeWithText("关于").performClick()
        composeRule.onNodeWithText(AppInfo.DEVELOPER).assertIsDisplayed()
    }

    @Test
    fun canSwitchToAttendanceTab() {
        waitForLaunchScreenToFinish()
        composeRule.onNodeWithText("工时打卡").performClick()
        composeRule.onNodeWithText("历史打卡记录").assertIsDisplayed()
    }

    @Test
    fun aboutPageShowsDeveloperAndVersion() {
        waitForLaunchScreenToFinish()
        composeRule.onNodeWithContentDescription("设置").performClick()
        composeRule.onNodeWithText("关于").performClick()
        composeRule.onNodeWithText("关于").assertIsDisplayed()
        composeRule.onNodeWithText(AppInfo.DEVELOPER).assertIsDisplayed()
        composeRule.onNodeWithText("版本号").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("返回").performClick()
        composeRule.onNodeWithText("设置").assertIsDisplayed()
    }

    @Test
    fun settingsCanOpenLaunchBackgroundEditor() {
        waitForLaunchScreenToFinish()
        composeRule.onNodeWithContentDescription("设置").performClick()
        composeRule.onNodeWithText("背景").performClick()
        composeRule.onNodeWithText("启动页背景").performClick()
        composeRule.onNodeWithText("启动页背景").assertIsDisplayed()
        composeRule.onNodeWithText("本地图片").assertIsDisplayed()
        composeRule.onNodeWithText("图片透明度").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("返回").performClick()
        composeRule.onNodeWithText("背景").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("返回").performClick()
        composeRule.onNodeWithText("设置").assertIsDisplayed()
    }
}
