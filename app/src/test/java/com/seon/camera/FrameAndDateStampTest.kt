package com.seon.camera

import com.seon.camera.core.model.DateStampStyle
import com.seon.camera.core.model.FrameConfig
import com.seon.camera.core.model.PolaroidFrameStyle
import com.seon.camera.engine.FilmProcessor
import com.seon.camera.engine.FrameRenderer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FrameAndDateStampTest {

    @Test
    fun resolveRebateLabel_usesRealIsoAndFullNameWithoutTruncation() {
        assertEquals("SEON 800  •  EULJIRO NIGHT", FrameRenderer.resolveRebateLabel("Euljiro Night"))
        assertEquals("SEON 200  •  FUJI C200", FrameRenderer.resolveRebateLabel("Fuji C200"))
        assertEquals("SEON 100  •  VELVIA 100", FrameRenderer.resolveRebateLabel("Velvia 100"))
        assertEquals("SEON 400  •  YEONNAM CCD '03", FrameRenderer.resolveRebateLabel("Yeonnam CCD '03"))
        assertEquals("SEON  •  CLEAN NATURAL", FrameRenderer.resolveRebateLabel("Clean Natural"))
        assertEquals("SEON  •  MY CUSTOM FILM", FrameRenderer.resolveRebateLabel("My Custom Film"))
    }

    @Test
    fun shouldDrawInPhotoDateStamp_skipsWhenFrameAlreadyShowsDate() {
        assertFalse(
            FilmProcessor.shouldDrawInPhotoDateStamp(
                DateStampStyle.OFF,
                FrameConfig(style = PolaroidFrameStyle.NONE, showDateInFrame = false)
            )
        )
        assertTrue(
            FilmProcessor.shouldDrawInPhotoDateStamp(
                DateStampStyle.CLASSIC_ORANGE,
                FrameConfig(style = PolaroidFrameStyle.NONE, showDateInFrame = true)
            )
        )
        assertFalse(
            FilmProcessor.shouldDrawInPhotoDateStamp(
                DateStampStyle.CLASSIC_ORANGE,
                FrameConfig(style = PolaroidFrameStyle.FILM_35MM, showDateInFrame = true)
            )
        )
        assertTrue(
            FilmProcessor.shouldDrawInPhotoDateStamp(
                DateStampStyle.CCD_MINT,
                FrameConfig(style = PolaroidFrameStyle.CLASSIC_WHITE, showDateInFrame = false)
            )
        )
    }
}
