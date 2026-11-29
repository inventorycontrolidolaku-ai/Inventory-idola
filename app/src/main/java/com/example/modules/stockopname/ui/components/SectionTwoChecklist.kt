package com.example.modules.stockopname.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.modules.stockopname.data.model.StockOpnameConstants
import com.example.ui.theme.HubInkMuted
import com.example.ui.theme.HubInkPrimary
import com.example.ui.theme.HubStatusError
import com.example.ui.theme.LocalHubViewportSpec
import com.example.ui.theme.minActionHeight
import com.example.ui.theme.pdaFormFieldOrder

@Composable
fun SectionTwoChecklist(
    checklist: List<Boolean>,
    onToggleChecklist: (Int) -> Unit,
    isLainnyaChecked: Boolean,
    onToggleLainnya: (Boolean) -> Unit,
    lainnyaItems: List<String>,
    onAddLainnya: () -> Unit,
    onUpdateLainnya: (Int, String) -> Unit,
    onRemoveLainnya: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalHubViewportSpec.current
    val focusManager = LocalFocusManager.current

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "2. Identifikasi Terjadinya selisih",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
            color = HubInkPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Ceklist apabila ditemukan hal-hal sebagai berikut:",
            style = MaterialTheme.typography.bodySmall,
            color = HubInkMuted
        )
        Spacer(modifier = Modifier.height(10.dp))

        // 11 predefined items
        StockOpnameConstants.CHECKLIST_ITEMS.forEachIndexed { index, text ->
            val isChecked = checklist.getOrElse(index) { false }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onToggleChecklist(index) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "${index + 1}.",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = HubInkPrimary,
                    modifier = Modifier.width(24.dp).padding(top = 2.dp)
                )
                Checkbox(
                    checked = isChecked,
                    onCheckedChange = { onToggleChecklist(index) },
                    modifier = Modifier
                        .size(24.dp)
                        .padding(end = 6.dp)
                        .testTag("checklist_item_$index"),
                    colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp, fontSize = 12.sp),
                    color = if (isChecked) HubInkPrimary else HubInkMuted,
                    fontWeight = if (isChecked) FontWeight.Medium else FontWeight.Normal,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 12. Item Lainnya
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .clickable { onToggleLainnya(!isLainnyaChecked) }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = "${StockOpnameConstants.CHECKLIST_ITEMS.size + 1}.",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = HubInkPrimary,
                modifier = Modifier.width(24.dp).padding(top = 2.dp)
            )
            Checkbox(
                checked = isLainnyaChecked,
                onCheckedChange = onToggleLainnya,
                modifier = Modifier
                    .size(24.dp)
                    .padding(end = 6.dp)
                    .testTag("checklist_item_other"),
                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Lainnya (Sebutkan):",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
                color = HubInkPrimary,
                modifier = Modifier.weight(1f)
            )
        }

        // Dynamic items for Lainnya
        AnimatedVisibility(visible = isLainnyaChecked) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = if (spec.isNarrowWidth) 8.dp else 30.dp, top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                lainnyaItems.forEachIndexed { idx, txt ->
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
                            onValueChange = { onUpdateLainnya(idx, it) },
                            placeholder = { Text("Ketik keterangan tambahan...", fontSize = 12.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .pdaFormFieldOrder(focusManager, moveNextOnEnter = true)
                                .testTag("input_lainnya_$idx"),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
                            shape = RoundedCornerShape(8.dp)
                        )
                        IconButton(
                            onClick = { onRemoveLainnya(idx) },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("delete_lainnya_$idx")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Hapus", tint = HubStatusError, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                Button(
                    onClick = onAddLainnya,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .minActionHeight()
                        .testTag("btn_add_other")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+ Tambah Lainnya", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
