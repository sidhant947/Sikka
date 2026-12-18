package com.sidhant.sikka.ui

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sidhant.sikka.R
import com.sidhant.sikka.data.UpiProfile
import com.sidhant.sikka.util.UpiUriBuilder

@Composable
fun ProfileDialog(
    profile: UpiProfile?,
    nextColorIndex: Int,
    onDismiss: () -> Unit,
    onSave: (label: String, name: String, upiId: String, colorIndex: Int) -> Unit,
    onDelete: ((profileId: String) -> Unit)? = null
) {
    var label by remember { mutableStateOf(profile?.label ?: "") }
    var payeeName by remember { mutableStateOf(profile?.payeeName ?: "") }
    var upiId by remember { mutableStateOf(profile?.upiId ?: "") }
    var colorIndex by remember {
        mutableStateOf(profile?.colorIndex ?: nextColorIndex.mod(ProfileColors.list.size))
    }
    var attemptedSubmit by remember { mutableStateOf(false) }
    var showScanner by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val isEditing = profile != null

    val commonHandles = remember {
        listOf(
            "@upi",
            "@okaxis",
            "@okhdfcbank",
            "@okicici",
            "@oksbi",
            "@ybl",
            "@axl",
            "@ibl",
            "@paytm",
            "@ptsbi",
            "@ptaxis",
            "@ptyes",
            "@pthdfc",
            "@sbi",
            "@icici",
            "@pnb",
            "@hdfcbank",
            "@barodampay",
            "@abfspay",
            "@idbi",
            "@aubank",
            "@bandhan",
            "@dlb",
            "@indus",
            "@kbl",
            "@federal",
            "@uco",
            "@citi",
            "@citigold",
            "@dbs",
            "@inhdfc",
            "@freecharge",
            "@yesg",
            "@hsbc",
            "@indianbank",
            "@allbank",
            "@indie",
            "@jio",
            "@kotak",
            "@kotakbank",
            "@ikwik",
            "@naviaxis",
            "@unionbankofindia",
            "@uboi",
            "@unionbank",
            "@pz",
            "@shriramhdfcbank",
            "@sib",
            "@slc",
            "@tmb",
            "@yespay",
            "@amazonpay"
        ).distinct()
    }

    val querySuffix = if (upiId.contains("@")) upiId.substringAfter("@") else ""
    val matchingHandles = remember(querySuffix) {
        if (querySuffix.isEmpty()) {
            commonHandles
        } else {
            val filtered = commonHandles.filter {
                it.removePrefix("@").startsWith(querySuffix, ignoreCase = true)
            }
            if (filtered.isNotEmpty()) filtered else commonHandles
        }
    }

    val isUpiValid = UpiUriBuilder.isValidUpiId(upiId)
    val isLabelValid = label.trim().isNotBlank()
    val isNameValid = payeeName.trim().isNotBlank()
    val canSave = isLabelValid && isNameValid && isUpiValid

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEditing) "Edit UPI Profile" else "Add UPI Profile",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (isEditing && onDelete != null) {
                    IconButton(
                        onClick = {
                            onDelete(profile.id)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Profile",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = label,
                    onValueChange = {
                        label = it
                    },
                    label = { Text("Profile Label") },
                    placeholder = { Text("e.g. Shop, Personal, Freelance") },
                    singleLine = true,
                    isError = attemptedSubmit && !isLabelValid,
                    supportingText = if (attemptedSubmit && !isLabelValid) {
                        { Text("Label is required") }
                    } else null,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = payeeName,
                    onValueChange = {
                        payeeName = it
                    },
                    label = { Text("Payee Name") },
                    placeholder = { Text("e.g. Ramesh Kumar") },
                    singleLine = true,
                    isError = attemptedSubmit && !isNameValid,
                    supportingText = if (attemptedSubmit && !isNameValid) {
                        { Text("Name is required") }
                    } else null,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Profile Color",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileColors.list.forEachIndexed { index, color ->
                        val selected = index == colorIndex
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                                .clickable { colorIndex = index }
                        )
                    }
                }

                OutlinedTextField(
                    value = upiId,
                    onValueChange = {
                        upiId = it.trim()
                    },
                    label = { Text("UPI ID / VPA") },
                    placeholder = { Text("e.g. 9876543210@upi") },
                    singleLine = true,
                    isError = attemptedSubmit && !isUpiValid,
                    supportingText = if (attemptedSubmit && !isUpiValid) {
                        { Text("Enter a valid UPI ID (must contain '@' and no spaces)") }
                    } else null,
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (upiId.isNotEmpty()) {
                                IconButton(onClick = { upiId = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            IconButton(onClick = { showScanner = true }) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_qr_scan),
                                    contentDescription = "Scan UPI QR",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clipText = clipboard.primaryClip?.getItemAt(0)?.text?.toString()?.trim()
                                    if (!clipText.isNullOrBlank()) {
                                        upiId = clipText
                                    }
                                }
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_content_paste),
                                    contentDescription = "Paste from Clipboard",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            if (canSave) {
                                onSave(label, payeeName, upiId, colorIndex)
                            } else {
                                attemptedSubmit = true
                            }
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Quick Handles (Tap to append)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    matchingHandles.forEach { handle ->
                        val isSelected = upiId.endsWith(handle)
                        SuggestionChip(
                            onClick = {
                                val prefix = if (upiId.contains("@")) {
                                    upiId.substringBefore("@")
                                } else {
                                    upiId.trim()
                                }
                                upiId = if (prefix.isNotEmpty()) "$prefix$handle" else handle
                            },
                            label = {
                                Text(
                                    text = handle,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                )
                            },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                labelColor = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            ),
                            border = SuggestionChipDefaults.suggestionChipBorder(
                                enabled = true,
                                borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (canSave) {
                        onSave(label, payeeName, upiId, colorIndex)
                    } else {
                        attemptedSubmit = true
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = if (isEditing) "Save Changes" else "Add Profile",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )

    if (showScanner) {
        QrScannerDialog(
            onDismiss = { showScanner = false },
            onUseUpi = { scanned ->
                upiId = scanned.upiId
                if (payeeName.isBlank() && !scanned.payeeName.isNullOrBlank()) {
                    payeeName = scanned.payeeName
                }
            }
        )
    }
}
