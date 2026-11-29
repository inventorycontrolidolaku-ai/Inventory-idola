package com.example.modules.stockopname.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubRoyalBlue
import com.example.ui.theme.HubStatusError
import com.example.ui.theme.minActionHeight
import com.example.ui.theme.pdaFormFieldOrder

@Composable
fun SectionThreeProposals(
    usulanItems: List<String>,
    onAddUsulan: () -> Unit,
    onUpdateUsulan: (Int, String) -> Unit,
    onRemoveUsulan: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "3. Usulan perbaikan",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
            color = HubInkPrimary
        )
        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            usulanItems.forEachIndexed { idx, txt ->
                val isLast = idx == usulanItems.lastIndex
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${idx + 1}.",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = HubInkPrimary,
                        modifier = Modifier.width(22.dp)
                    )
                    OutlinedTextField(
                        value = txt,
                        onValueChange = { onUpdateUsulan(idx, it) },
                        placeholder = { Text("Ketik usulan perbaikan...", fontSize = 12.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .pdaFormFieldOrder(
                                focusManager = focusManager,
                                moveNextOnEnter = !isLast,
                                onTerminalAction = if (isLast) ({ focusManager.clearFocus() }) else null
                            )
                            .testTag("input_usulan_$idx"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            imeAction = if (isLast) ImeAction.Done else ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Next) },
                            onDone = { focusManager.clearFocus() }
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    if (usulanItems.size > 1) {
                        IconButton(
                            onClick = { onRemoveUsulan(idx) },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("delete_usulan_$idx")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Hapus", tint = HubStatusError, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
            Button(
                onClick = onAddUsulan,
                colors = ButtonDefaults.buttonColors(containerColor = HubRoyalBlue),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .padding(top = 4.dp)
                    .minActionHeight()
                    .testTag("btn_add_usulan")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Tambah Usulan Perbaikan", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
