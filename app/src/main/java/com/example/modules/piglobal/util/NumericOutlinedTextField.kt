package com.example.modules.piglobal.util

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import com.example.ui.theme.pdaFormFieldOrder

/**
 * OutlinedTextField khusus input angka yang bebas bug kursor lompat ke depan
 * pada Samsung Keyboard / Gboard maupun saat menggunakan StateFlow di ViewModel.
 *
 * Cara kerja:
 * 1. Menjaga state TextFieldValue secara sinkron lokal agar tidak tertimpa 1-frame delay dari StateFlow.
 * 2. Melacak nilai in-flight yang dikirim ke ViewModel agar tidak menimpa posisi kursor saat mengetik cepat,
 *    tetapi tetap langsung tersinkronisasi untuk perubahan eksternal (Reset, Load Edit, Auto-fill).
 * 3. Menggunakan ThousandsSeparatorVisualTransformation yang di-remember secara stabil.
 * 4. Mematikan autoCorrectEnabled agar predictive text keyboard tidak merusak posisi kursor angka.
 */
@Composable
fun NumericOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    separator: Char? = '.',
    maxDigits: Int = 15,
    readOnly: Boolean = false,
    enabled: Boolean = true,
    label: (@Composable () -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    prefix: (@Composable () -> Unit)? = null,
    suffix: (@Composable () -> Unit)? = null,
    supportingText: (@Composable () -> Unit)? = null,
    imeAction: ImeAction = ImeAction.Next,
    keyboardActions: KeyboardActions? = null,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    colors: TextFieldColors = OutlinedTextFieldDefaults.colors()
) {
    val focusManager = LocalFocusManager.current
    val cleanExternal = remember(value, readOnly, maxDigits) {
        if (readOnly) value else value.filter { it.isDigit() }.take(maxDigits)
    }

    var textFieldValue by remember {
        mutableStateOf(
            TextFieldValue(
                text = cleanExternal,
                selection = TextRange(cleanExternal.length)
            )
        )
    }
    var lastObservedExternal by remember { mutableStateOf(cleanExternal) }
    val inFlightValues = remember { ArrayDeque<String>() }

    // Sinkronisasi hanya jika ada perubahan dari luar (bukan pantulan ketikan user sendiri)
    if (cleanExternal != lastObservedExternal) {
        val matchIdx = inFlightValues.indexOf(cleanExternal)
        if (matchIdx >= 0) {
            repeat(matchIdx + 1) { inFlightValues.removeFirst() }
            lastObservedExternal = cleanExternal
        } else {
            inFlightValues.clear()
            lastObservedExternal = cleanExternal
            if (textFieldValue.text != cleanExternal) {
                textFieldValue = TextFieldValue(
                    text = cleanExternal,
                    selection = TextRange(cleanExternal.length)
                )
            }
        }
    }

    val visualTransformation = remember(separator, readOnly) {
        if (readOnly || separator == null) {
            VisualTransformation.None
        } else {
            ThousandsSeparatorVisualTransformation(separator)
        }
    }

    val keyboardOptions = remember(imeAction) {
        KeyboardOptions(
            keyboardType = KeyboardType.Number,
            autoCorrectEnabled = false,
            imeAction = imeAction
        )
    }

    val resolvedKeyboardActions = keyboardActions ?: remember(focusManager) {
        KeyboardActions(
            onNext = { focusManager.moveFocus(FocusDirection.Next) },
            onDone = { focusManager.clearFocus() }
        )
    }

    OutlinedTextField(
        value = textFieldValue,
        onValueChange = { incoming ->
            if (readOnly) return@OutlinedTextField

            val raw = incoming.text
            val isPureDigits = raw.length <= maxDigits && raw.all { it.isDigit() }
            val nextValue = if (isPureDigits) {
                incoming
            } else {
                // Filter karakter non-angka sambil mempertahankan posisi kursor secara akurat
                val selEnd = incoming.selection.end.coerceIn(0, raw.length)
                val digitsBeforeCursor = raw.substring(0, selEnd).count { it.isDigit() }
                val filtered = raw.filter { it.isDigit() }.take(maxDigits)
                val newCursor = digitsBeforeCursor.coerceIn(0, filtered.length)
                TextFieldValue(
                    text = filtered,
                    selection = TextRange(newCursor),
                    composition = null
                )
            }

            val prevText = textFieldValue.text
            textFieldValue = nextValue

            if (nextValue.text != prevText) {
                if (inFlightValues.size > 32) inFlightValues.removeFirst()
                inFlightValues.addLast(nextValue.text)
                onValueChange(nextValue.text)
            }
        },
        modifier = if (keyboardActions == null && !readOnly) {
            modifier.pdaFormFieldOrder(
                focusManager = focusManager,
                moveNextOnEnter = imeAction != ImeAction.Done
            )
        } else {
            modifier
        },
        enabled = enabled,
        readOnly = readOnly,
        label = label,
        placeholder = placeholder,
        prefix = prefix,
        suffix = suffix,
        supportingText = supportingText,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = resolvedKeyboardActions,
        singleLine = true,
        shape = shape,
        colors = colors
    )
}
