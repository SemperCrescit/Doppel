/*
 * Copyright 2026 akano12
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package eu.faircode.xlua

import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

// The screens import this as Text: existing line limits, styles, semantics, selection and layout callbacks stay intact.
// Ellipsis (including MiddleEllipsis) and Clip all use a trailing fade; Visible remains explicitly unbounded.
@Composable
internal fun FadeText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = LocalTextStyle.current
) = FadeText(
    text = AnnotatedString(text), modifier = modifier, color = color, fontSize = fontSize,
    fontStyle = fontStyle, fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing,
    textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight, overflow = overflow,
    softWrap = softWrap, maxLines = maxLines, minLines = minLines, onTextLayout = onTextLayout, style = style
)

@Composable
internal fun FadeText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    inlineContent: Map<String, InlineTextContent> = emptyMap(),
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = LocalTextStyle.current
) {
    val layout = remember { mutableStateOf<TextLayoutResult?>(null) }
    val visible = overflow == TextOverflow.Visible
    MaterialText(
        text = text,
        // Append after the caller's padding/background so only the glyphs, not their pill or card, are masked.
        modifier = modifier
            .graphicsLayer {
                compositingStrategy = if (!visible && layout.value?.hasVisualOverflow == true)
                    CompositingStrategy.Offscreen else CompositingStrategy.Auto
            }
            .drawWithContent {
                val result = layout.value
                if (visible || result == null || !result.hasVisualOverflow) {
                    drawContent()
                } else {
                    drawContent()
                    // A multiline preview fades only its last visible line, not all the lines above it.
                    val last = (result.lineCount - 1 downTo 0).firstOrNull {
                        result.getLineTop(it) < size.height
                    }
                    if (last != null && size.width > 0f && size.height > 0f) {
                        val top = result.getLineTop(last).coerceAtLeast(0f)
                        val bottom = result.getLineBottom(last).coerceAtMost(size.height)
                        val lineLeft = result.getLineLeft(last).coerceIn(0f, size.width)
                        val lineRight = result.getLineRight(last).coerceIn(lineLeft, size.width)
                        val width = 24.dp.toPx().coerceAtMost((lineRight - lineLeft) / 2f)
                        val rtl = result.getParagraphDirection(result.getLineStart(last)) ==
                                ResolvedTextDirection.Rtl
                        // A short last line can still hide more lines; fade its actual text, not empty space.
                        val left = if (rtl) lineLeft else lineRight - width
                        if (bottom > top && width > 0f)
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = if (rtl) listOf(Color.Transparent, Color.Black)
                                    else listOf(Color.Black, Color.Transparent),
                                    startX = left,
                                    endX = left + width
                                ),
                                topLeft = Offset(left, top),
                                size = Size(width, bottom - top),
                                blendMode = BlendMode.DstIn
                            )
                    }
                }
            },
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = if (visible) TextOverflow.Visible else TextOverflow.Clip,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        inlineContent = inlineContent,
        onTextLayout = {
            layout.value = it
            onTextLayout?.invoke(it)
        },
        style = style
    )
}
