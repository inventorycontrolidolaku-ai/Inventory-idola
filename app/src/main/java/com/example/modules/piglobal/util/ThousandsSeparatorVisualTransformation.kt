package com.example.modules.piglobal.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * VisualTransformation that formats digit strings with thousand separator commas (e.g. 1000 -> 1,000)
 * while maintaining exact cursor position mapping so typing and deleting never cause cursor jumps.
 */
data class ThousandsSeparatorVisualTransformation(
    val separator: Char = ','
) : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val original = text.text
        if (original.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val isNegative = original.startsWith("-")
        val body = if (isNegative) original.substring(1) else original
        if (body.isEmpty() || !body.all { it.isDigit() }) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val sb = StringBuilder()
        val origLen = original.length
        val bodyLen = body.length
        val firstGroupLen = if (bodyLen % 3 == 0) 3 else bodyLen % 3

        val origToTrans = IntArray(origLen + 1)
        origToTrans[0] = 0

        var transIdx = 0
        var origCursor = 0
        if (isNegative) {
            sb.append('-')
            transIdx++
            origCursor++
            origToTrans[origCursor] = transIdx
        }

        for (i in 0 until bodyLen) {
            if (i > 0 && (i - firstGroupLen) % 3 == 0) {
                sb.append(separator)
                transIdx++
            }
            sb.append(body[i])
            transIdx++
            origCursor++
            origToTrans[origCursor] = transIdx
        }

        val transformedStr = sb.toString()
        val transLen = transformedStr.length
        val transToOrig = IntArray(transLen + 1)

        var lastOrig = 0
        for (t in 0..transLen) {
            while (lastOrig < origLen && origToTrans[lastOrig + 1] <= t) {
                lastOrig++
            }
            transToOrig[t] = lastOrig
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, origLen)
                return origToTrans[clamped]
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, transLen)
                return transToOrig[clamped]
            }
        }

        return TransformedText(AnnotatedString(transformedStr), offsetMapping)
    }
}
