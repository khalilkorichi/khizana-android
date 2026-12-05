package com.khizana.app.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DesignTokensTest {

    @Test
    fun brandPaletteMatchesDesignTokensSpec() {
        assertEquals(Color(0xFF3A4EFB), KhizanaPalette.ElectricBlueStart)
        assertEquals(Color(0xFF33A4FA), KhizanaPalette.ElectricBlueEnd)
        assertEquals(Color(0xFFE3FF3B), KhizanaPalette.AcidLime)
        assertEquals(Color(0xFF252943), KhizanaPalette.MidnightSlate)
        assertEquals(Color(0xFFDEE0ED), KhizanaPalette.CoolMist)
        assertEquals(Color(0xFF0F111A), KhizanaPalette.CoolBlack)
        assertEquals(Color(0xFFF7F9FC), KhizanaPalette.CoolWhite)
    }

    @Test
    fun neoBrutalistGeometryEnforcesNonZeroRoundedCorners() {
        assertTrue(KhizanaShapeTokens.CardCornerRadius >= 12.dp)
        assertTrue(KhizanaShapeTokens.ContainerCornerRadius >= 16.dp)
        assertTrue(KhizanaShapeTokens.BottomSheetTopRadius >= 20.dp)
        assertEquals(2.dp, KhizanaShapeTokens.BorderWidth)
        assertEquals(4.dp, KhizanaShapeTokens.ShadowOffset)
    }
}
