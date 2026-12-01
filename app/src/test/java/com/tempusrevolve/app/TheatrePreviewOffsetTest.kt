package com.tempusrevolve.app

import com.google.ar.core.Pose
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.cos
import kotlin.math.sin

class TheatrePreviewOffsetTest {
    @Test
    fun fixedSizesCorrespondToModelMetres() {
        assertEquals(listOf(100, 10, 1), TheatreSize.entries.map { it.percent })
        assertEquals(45f, 45f * TheatreSize.Full.scale, 0.00001f)
        assertEquals(4.5f, 45f * TheatreSize.Medium.scale, 0.00001f)
        assertEquals(0.45f, 45f * TheatreSize.Small.scale, 0.00001f)
    }

    @Test
    fun framingRecognizesAnEntranceOutsideTheImageOrBehindTheCamera() {
        val projection = FloatArray(16).apply { this[0] = 2f; this[5] = 1f }

        assertTrue(isEntranceInView(0.5f, 0.5f, -2f, projection))
        assertFalse(isEntranceInView(1.1f, 0f, -2f, projection))
        assertFalse(isEntranceInView(0f, -2.1f, -2f, projection))
        assertFalse(isEntranceInView(0f, 0f, 1f, projection))
    }

    @Test
    fun everyFixedSizePutsTheEntranceOnItsOwnAnchor() {
        val tiltedAnchor = Pose.makeTranslation(1f, 0.72f, 4f)
            .compose(Pose.makeRotation(0f, 0.7071068f, 0f, 0.7071068f))
            .compose(Pose.makeRotation(0.258819f, 0f, 0f, 0.9659258f))
        val levelled = tiltedAnchor.levelled()
        assertEquals(1f, levelled.zAxis[0], 0.000001f)
        assertEquals(0f, levelled.zAxis[1], 0.000001f)
        for (yaw in listOf(0f, 67f, -90f, 180f)) {
            val halfYaw = Math.toRadians(yaw.toDouble() / 2).toFloat()
            for (size in TheatreSize.entries) {
                val scale = size.scale
                val offset = theatreModelOffset(scale, yaw)
                val modelPose = levelled.compose(Pose(
                    floatArrayOf(offset.x, offset.y, offset.z),
                    floatArrayOf(0f, sin(halfYaw), 0f, cos(halfYaw))
                ))
                val entrance = modelPose.transformPoint(floatArrayOf(0.72f * scale, 0f, 22.09f * scale))
                assertEquals(1f, entrance[0], 0.00001f)
                assertEquals(0.72f, entrance[1], 0.00001f)
                assertEquals(4f, entrance[2], 0.00001f)
            }
        }
    }

    @Test
    fun stepContactsTheMeasuredFloorWithoutMovingHorizontally() {
        val anchor = Pose.makeTranslation(1f, 0.72f, 4f)
        val step = anchor.translation
        val floor = Pose.makeTranslation(0f, 0.68f, 0f)
        val grounded = anchor.onGroundAt(step, floor)
        assertEquals(0.68f, grounded.ty(), 0.00001f)
        assertEquals(anchor.tx(), grounded.tx(), 0f)
        assertEquals(anchor.tz(), grounded.tz(), 0f)
        assertEquals(anchor.ty(), anchor.onGroundAt(step, Pose.IDENTITY).ty(), 0f)
    }
}
