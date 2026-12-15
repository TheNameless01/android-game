package com.omar.boyandnimo.l10n

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.Disposable
import com.omar.boyandnimo.model.Language
import com.omar.boyandnimo.model.TextSizeOption

/**
 * Generates offline English (DejaVuSerif) and Arabic+Symbol (DejaVuSans with Arabic Presentation Forms)
 * BitmapFonts and renders both LTR and RTL wrapped paragraphs cleanly.
 */
class FontManager(private val platformTextBridge: PlatformTextBridge? = null) : Disposable {
    private val glyphLayout = GlyphLayout()

    lateinit var uiSmall: BitmapFont
        private set
    lateinit var uiMedium: BitmapFont
        private set
    lateinit var titleFont: BitmapFont
        private set
    lateinit var storyMedium: BitmapFont
        private set
    lateinit var arabicUiMedium: BitmapFont
        private set
    lateinit var arabicTitleFont: BitmapFont
        private set
    lateinit var arabicStoryMedium: BitmapFont
        private set

    fun init() {
        val arabicChars = buildArabicCharacterSet()

        val sansGen = FreeTypeFontGenerator(Gdx.files.internal("fonts/DejaVuSans.ttf"))
        val sansBoldGen = FreeTypeFontGenerator(Gdx.files.internal("fonts/DejaVuSans-Bold.ttf"))
        val serifGen = FreeTypeFontGenerator(Gdx.files.internal("fonts/DejaVuSerif.ttf"))
        val serifBoldGen = FreeTypeFontGenerator(Gdx.files.internal("fonts/DejaVuSerif-Bold.ttf"))

        uiSmall = sansGen.generateFont(FreeTypeFontGenerator.FreeTypeFontParameter().apply {
            size = 20
            color = Color.WHITE
            characters = FreeTypeFontGenerator.DEFAULT_CHARS + arabicChars
        })
        uiMedium = sansBoldGen.generateFont(FreeTypeFontGenerator.FreeTypeFontParameter().apply {
            size = 25
            color = Color.WHITE
            characters = FreeTypeFontGenerator.DEFAULT_CHARS + arabicChars
        })
        titleFont = serifBoldGen.generateFont(FreeTypeFontGenerator.FreeTypeFontParameter().apply {
            size = 44
            color = Color.WHITE
            shadowOffsetX = 2
            shadowOffsetY = 2
            shadowColor = Color(0f, 0f, 0f, 0.55f)
        })
        storyMedium = serifGen.generateFont(FreeTypeFontGenerator.FreeTypeFontParameter().apply {
            size = 26
            color = Color.WHITE
        })

        arabicUiMedium = sansBoldGen.generateFont(FreeTypeFontGenerator.FreeTypeFontParameter().apply {
            size = 25
            color = Color.WHITE
            characters = FreeTypeFontGenerator.DEFAULT_CHARS + arabicChars
        })
        arabicTitleFont = sansBoldGen.generateFont(FreeTypeFontGenerator.FreeTypeFontParameter().apply {
            size = 40
            color = Color.WHITE
            characters = FreeTypeFontGenerator.DEFAULT_CHARS + arabicChars
            shadowOffsetX = 2
            shadowOffsetY = 2
            shadowColor = Color(0f, 0f, 0f, 0.55f)
        })
        arabicStoryMedium = sansGen.generateFont(FreeTypeFontGenerator.FreeTypeFontParameter().apply {
            size = 27
            color = Color.WHITE
            characters = FreeTypeFontGenerator.DEFAULT_CHARS + arabicChars
        })

        sansGen.dispose()
        sansBoldGen.dispose()
        serifGen.dispose()
        serifBoldGen.dispose()
    }

    fun fontFor(language: Language, style: TextStyle): BitmapFont = when (style) {
        TextStyle.TITLE -> if (language.isRtl) arabicTitleFont else titleFont
        TextStyle.UI_BOLD -> if (language.isRtl) arabicUiMedium else uiMedium
        TextStyle.UI_SMALL -> uiSmall
        TextStyle.STORY -> if (language.isRtl) arabicStoryMedium else storyMedium
    }

    fun drawTextLine(
        batch: SpriteBatch,
        logicalText: String,
        x: Float,
        y: Float,
        width: Float,
        language: Language,
        style: TextStyle,
        color: Color,
        center: Boolean = false,
        scale: Float = 1.0f
    ) {
        val font = fontFor(language, style)
        val visual = if (language.isRtl && ArabicShaper.containsArabic(logicalText)) {
            ArabicShaper.shapeAndReorderLine(logicalText)
        } else {
            logicalText
        }
        val prevScaleX = font.data.scaleX
        val prevScaleY = font.data.scaleY
        font.data.setScale(scale)
        font.color = color
        val align = when {
            center -> Align.center
            language.isRtl -> Align.right
            else -> Align.left
        }
        font.draw(batch, visual, x, y, width, align, false)
        font.data.setScale(prevScaleX, prevScaleY)
    }

    fun drawWrappedParagraph(
        batch: SpriteBatch,
        logicalText: String,
        x: Float,
        topY: Float,
        maxWidth: Float,
        language: Language,
        style: TextStyle,
        color: Color,
        textSize: TextSizeOption = TextSizeOption.MEDIUM,
        center: Boolean = false,
        maxCharsVisible: Int = Int.MAX_VALUE
    ): Float {
        // Prefer Android's native HarfBuzz + StaticLayout texture bridge for Arabic paragraphs when available
        val visibleText = if (maxCharsVisible < logicalText.length) {
            logicalText.substring(0, maxCharsVisible)
        } else {
            logicalText
        }
        if (visibleText.isEmpty()) return 0f

        if (language.isRtl && ArabicShaper.containsArabic(visibleText) && platformTextBridge != null) {
            val fontSizePx = when (style) {
                TextStyle.TITLE -> 40f * textSize.scale
                TextStyle.STORY -> 27f * textSize.scale
                TextStyle.UI_BOLD -> 25f * textSize.scale
                TextStyle.UI_SMALL -> 20f * textSize.scale
            }
            val tex = platformTextBridge.renderParagraphTexture(
                logicalText = visibleText,
                maxWidthPx = maxWidth.toInt().coerceAtLeast(64),
                fontSizePx = fontSizePx,
                color = color,
                isRtl = true,
                bold = style == TextStyle.TITLE || style == TextStyle.UI_BOLD,
                center = center
            )
            if (tex != null) {
                val drawX = if (center) x + (maxWidth - tex.width) / 2f else x + (maxWidth - tex.width)
                batch.setColor(1f, 1f, 1f, color.a)
                batch.draw(tex, drawX, topY - tex.height)
                batch.setColor(1f, 1f, 1f, 1f)
                return tex.height.toFloat()
            }
        }

        // Pure LibGDX FreeType + ArabicShaper path (works offline in all environments)
        val font = fontFor(language, style)
        val prevScaleX = font.data.scaleX
        val prevScaleY = font.data.scaleY
        font.data.setScale(textSize.scale)
        font.color = color

        val lines = ArabicShaper.wrapAndShapeLines(
            logicalText = visibleText,
            maxWidthPx = maxWidth,
            isRtl = language.isRtl && ArabicShaper.containsArabic(visibleText)
        ) { visualCandidate ->
            glyphLayout.setText(font, visualCandidate)
            glyphLayout.width
        }

        val lineStep = font.lineHeight * 1.18f
        var cursorY = topY
        val align = when {
            center -> Align.center
            language.isRtl -> Align.right
            else -> Align.left
        }

        for (line in lines) {
            if (line.isNotEmpty()) {
                font.draw(batch, line, x, cursorY, maxWidth, align, false)
            }
            cursorY -= lineStep
        }

        font.data.setScale(prevScaleX, prevScaleY)
        return (lines.size * lineStep)
    }

    private fun buildArabicCharacterSet(): String {
        val sb = StringBuilder()
        // Core Arabic block + Presentation Forms A/B + punctuation
        for (c in '\u060C'..'\u06FF') sb.append(c)
        for (c in '\uFE70'..'\uFEFC') sb.append(c)
        sb.append("«»❤️…—–•")
        return sb.toString()
    }

    override fun dispose() {
        if (::uiSmall.isInitialized) uiSmall.dispose()
        if (::uiMedium.isInitialized) uiMedium.dispose()
        if (::titleFont.isInitialized) titleFont.dispose()
        if (::storyMedium.isInitialized) storyMedium.dispose()
        if (::arabicUiMedium.isInitialized) arabicUiMedium.dispose()
        if (::arabicTitleFont.isInitialized) arabicTitleFont.dispose()
        if (::arabicStoryMedium.isInitialized) arabicStoryMedium.dispose()
        platformTextBridge?.dispose()
    }

    enum class TextStyle {
        TITLE,
        UI_BOLD,
        UI_SMALL,
        STORY
    }
}
