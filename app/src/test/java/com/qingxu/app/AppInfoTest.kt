package com.qingxu.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class AppInfoTest {
    @Test
    fun identityMatchesStageOneProductName() {
        assertEquals("泰提斯·轻序", AppInfo.NAME)
        assertEquals("轻序", AppInfo.SHORT_NAME)
        assertEquals("工时与排班助手", AppInfo.SUBTITLE)
        assertEquals("锦鲤", AppInfo.DEVELOPER)
    }

    @Test
    fun versionIsPresent() {
        assertFalse(AppInfo.VERSION.isBlank())
    }
}
