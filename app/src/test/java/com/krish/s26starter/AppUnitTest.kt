package com.krish.s26starter

import org.junit.Assert.assertTrue
import org.junit.Test

class AppUnitTest {
    @Test
    fun versionCodeIsPositive() {
        assertTrue(BuildConfig.VERSION_CODE > 0)
    }

    @Test
    fun versionNameIsNotBlank() {
        assertTrue(BuildConfig.VERSION_NAME.isNotBlank())
    }
}
