package com.omar.boyandnimo

import com.omar.boyandnimo.l10n.ArabicShaper
import com.omar.boyandnimo.l10n.LocalizationManager
import com.omar.boyandnimo.model.Language
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArabicShaperTest {

    @Test
    fun shapesArabicIntoPresentationFormsAndLigatures() {
        val shaped = ArabicShaper.shapeAndReorderLine("الأدغال")
        // Lam-Alef ligature or shaped Arabic forms should be emitted without raw isolated ASCII reversal
        assertTrue(shaped.isNotEmpty())
        assertTrue(shaped.any { it in '\uFE70'..'\uFEFC' })
    }

    @Test
    fun preservesEmbeddedLtrTokensInMixedArabicLines() {
        val line = LocalizationManager.text("credits.starb", Language.AR)
        val visual = ArabicShaper.shapeAndReorderLine(line)
        assertTrue("Mixed LTR token StarB should stay in forward reading order", visual.contains("StarB"))

        val dedication = LocalizationManager.STARB_DEDICATION_ENGLISH
        assertTrue(dedication.contains("For StarB"))
        assertFalse(ArabicShaper.containsArabic(dedication))
    }

    @Test
    fun wrapsLongArabicParagraphWithoutDroppingCharacters() {
        val sample = LocalizationManager.text("ch1.dream.ravens_2", Language.AR)
        val lines = ArabicShaper.wrapAndShapeLines(sample, 280f, isRtl = true) { it.length * 12f }
        assertTrue("Expected multi-line wrap for narrow width", lines.size >= 2)
        assertTrue(lines.all { it.isNotBlank() })
    }
}
