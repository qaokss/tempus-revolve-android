package com.tempusrevolve.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DepthPlacementTest {
    @Test
    fun acceptsOneMissingDepthSampleButRejectsConflictingOrInsufficientSupport() {
        assertTrue(hasLevelDepthSupport(listOf(true, null, true, true)))
        assertFalse(hasLevelDepthSupport(listOf(true, false, true, true)))
        assertFalse(hasLevelDepthSupport(listOf(true, true, null, null)))
    }

    @Test
    fun acceptsLevelSurfaceWithDepthNoise() {
        assertTrue(isLevelDepthOffset(dx = 0.12f, dy = -0.01f, dz = 0.05f))
    }

    @Test
    fun rejectsWallAndIncline() {
        assertFalse(isLevelDepthOffset(dx = 0f, dy = 0.14f, dz = 0f))
        assertFalse(isLevelDepthOffset(dx = 0.12f, dy = 0.04f, dz = 0.05f))
    }

    @Test
    fun rejectsInsufficientSeparationAndLargeHeightJump() {
        assertFalse(isLevelDepthOffset(dx = 0.02f, dy = 0f, dz = 0.01f))
        assertFalse(isLevelDepthOffset(dx = 0.5f, dy = 0.05f, dz = 0f))
    }
}
