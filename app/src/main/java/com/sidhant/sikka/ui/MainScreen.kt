package com.sidhant.sikka.ui

import android.content.Intent
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.sidhant.sikka.R
import com.sidhant.sikka.data.UpiProfile
import com.sidhant.sikka.ui.theme.PaidGreen
import com.sidhant.sikka.ui.theme.PinkPong
import com.sidhant.sikka.ui.theme.PopBlack
import com.sidhant.sikka.ui.theme.PureWhite
import com.sidhant.sikka.util.UpiUriBuilder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: SikkaViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()
    var showFullscreenQr by remember { mutableStateOf(false) }
    var showScanner by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.userMessage) {
        val msg = uiState.userMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUserMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Sikka",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = { showScanner = true }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_qr_scan),
                            contentDescription = "Scan UPI QR",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Check out Sikka - Simple & Fast UPI QR Generator! https://sidhant.is-a.dev/apps/sikka"
                                )
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "Share Sikka")
                            context.startActivity(shareIntent)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share App",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { viewModel.openSettings() }) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Notice",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (uiState.profiles.isEmpty()) {
                EmptyProfileCard(onAddProfile = { viewModel.openAddProfileDialog() })
            } else {
                ProfilesSection(
                    profiles = uiState.profiles,
                    selectedProfileId = uiState.selectedProfileId,
                    onSelect = { viewModel.selectProfile(it) },
                    onAdd = { viewModel.openAddProfileDialog() },
                    onEdit = { viewModel.openEditProfileDialog(it) },
                    onMove = { id, delta -> viewModel.moveProfile(id, delta) },
                    activeProfile = uiState.activeProfile
                )
            }

            if (uiState.activeProfile != null) {
                QrDisplayCard(
                    uiState = uiState,
                    onCardClick = {
                        if (uiState.qrBitmap != null) showFullscreenQr = true
                    }
                )

                AmountAndNoteInputs(
                    amount = uiState.amount,
                    note = uiState.note,
                    onAmountChange = { viewModel.onAmountChange(it) },
                    onNoteChange = { viewModel.onNoteChange(it) },
                    onQuickAmountAdd = { delta ->
                        val currentVal = uiState.amount.toDoubleOrNull() ?: 0.0
                        val nextVal = currentVal + delta
                        viewModel.onAmountChange(String.format(java.util.Locale.US, "%.0f", nextVal))
                    },
                    onClearAmount = { viewModel.onAmountChange("") }
                )

                ActionButtons(
                    canShare = uiState.qrBitmap != null,
                    onShareCard = {
                        focusManager.clearFocus()
                        viewModel.sharePaymentCard(context)
                    },
                    onCopyUpi = {
                        focusManager.clearFocus()
                        viewModel.copyUpiId(context)
                    },
                    onSaveImage = {
                        focusManager.clearFocus()
                        viewModel.savePaymentCard(context)
                    },
                    onSavePdf = {
                        focusManager.clearFocus()
                        viewModel.savePaymentCardAsPdf(context)
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (uiState.isAddEditDialogOpen) {
        ProfileDialog(
            profile = uiState.editingProfile,
            nextColorIndex = uiState.profiles.size,
            onDismiss = { viewModel.dismissProfileDialog() },
            onSave = { label, name, upi, colorIndex ->
                viewModel.saveProfile(label, name, upi, colorIndex)
            },
            onDelete = { profileId ->
                viewModel.deleteProfile(profileId)
            }
        )
    }

    if (uiState.isSettingsOpen) {
        DisclaimerDialog(
            onDismiss = { viewModel.dismissSettings() }
        )
    }

    if (showFullscreenQr) {
        FullscreenQrDialog(
            uiState = uiState,
            onDismiss = { showFullscreenQr = false }
        )
    }

    if (showScanner) {
        QrScannerDialog(
            onDismiss = { showScanner = false }
        )
    }
}

@Composable
private fun FullscreenQrDialog(
    uiState: SikkaUiState,
    onDismiss: () -> Unit
) {
    val qrBitmap = uiState.qrBitmap ?: return
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        DisposableEffect(dialogWindow) {
            val previous = dialogWindow?.attributes?.screenBrightness
            dialogWindow?.let { window ->
                val attrs = window.attributes
                attrs.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL
                window.attributes = attrs
            }
            onDispose {
                dialogWindow?.let { window ->
                    val attrs = window.attributes
                    attrs.screenBrightness = previous ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                    window.attributes = attrs
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PureWhite)
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                uiState.activeProfile?.let { profile ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = ProfileColors.color(profile.colorIndex),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = profile.label,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PopBlack,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }
                Image(
                    bitmap = qrBitmap.asImageBitmap(),
                    contentDescription = "UPI QR Code",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                )
                uiState.activeProfile?.let { profile ->
                    Text(
                        text = profile.payeeName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = PopBlack,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = profile.upiId,
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = PopBlack,
                        textAlign = TextAlign.Center
                    )
                }
                UpiUriBuilder.formatAmount(uiState.amount)?.let { amount ->
                    Text(
                        text = "₹$amount",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = PaidGreen,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyProfileCard(onAddProfile: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_person_add),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = "Add Your UPI Profile",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Enter your shop or personal UPI ID once to instantly generate dynamic, scannable payment QR codes.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onAddProfile,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create UPI Profile", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ProfilesSection(
    profiles: List<UpiProfile>,
    selectedProfileId: String?,
    onSelect: (String) -> Unit,
    onAdd: () -> Unit,
    onEdit: (UpiProfile) -> Unit,
    onMove: (String, Int) -> Unit,
    activeProfile: UpiProfile?
) {
    var expanded by remember { mutableStateOf(false) }
    val activeColor = ProfileColors.color(activeProfile?.colorIndex ?: 0)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                OutlinedButton(
                    onClick = { expanded = true },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(activeColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (activeProfile != null) {
                            activeProfile.label
                        } else {
                            "Select Profile"
                        },
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Select Profile"
                    )
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    profiles.forEachIndexed { index, profile ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = profile.label,
                                    fontWeight = if (profile.id == selectedProfileId) {
                                        FontWeight.Bold
                                    } else {
                                        FontWeight.Normal
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(ProfileColors.color(profile.colorIndex))
                                )
                            },
                            trailingIcon = {
                                Row {
                                    IconButton(
                                        onClick = { onMove(profile.id, -1) },
                                        enabled = index > 0,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowUp,
                                            contentDescription = "Move Up",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onMove(profile.id, 1) },
                                        enabled = index < profiles.lastIndex,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = "Move Down",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            },
                            onClick = {
                                onSelect(profile.id)
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            AssistChip(
                onClick = onAdd,
                label = { Text("New") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
        }

        if (activeProfile != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 4.dp, height = 44.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(activeColor)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = activeProfile.payeeName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = activeProfile.upiId,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    FilledTonalIconButton(
                        onClick = { onEdit(activeProfile) },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Profile",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QrDisplayCard(
    uiState: SikkaUiState,
    onCardClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onCardClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val profile = uiState.activeProfile
            if (profile != null) {
                Text(
                    text = profile.payeeName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PopBlack,
                    textAlign = TextAlign.Center
                )
            }

            val formattedAmount = UpiUriBuilder.formatAmount(uiState.amount)
            if (formattedAmount != null) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFE6F9F0)
                ) {
                    Text(
                        text = "₹$formattedAmount",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = PaidGreen,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            if (uiState.note.isNotBlank()) {
                Text(
                    text = "\"${uiState.note}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF52525B),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .size(240.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PureWhite),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.qrBitmap != null) {
                    Image(
                        bitmap = uiState.qrBitmap.asImageBitmap(),
                        contentDescription = "UPI QR Code",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            if (profile != null) {
                Text(
                    text = profile.upiId,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = PopBlack,
                    textAlign = TextAlign.Center
                )
            }

            Text(
                text = "Tap to enlarge QR • Scan with any UPI app",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF71717A),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AmountAndNoteInputs(
    amount: String,
    note: String,
    onAmountChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onQuickAmountAdd: (Double) -> Unit,
    onClearAmount: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = amount,
            onValueChange = onAmountChange,
            label = { Text("Amount (Optional)") },
            placeholder = { Text("0.00") },
            prefix = {
                Text(
                    text = "₹ ",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon = {
                if (amount.isNotEmpty()) {
                    IconButton(onClick = onClearAmount) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear Amount")
                    }
                }
            },
            supportingText = {
                Text("Leave blank so the payer can enter any amount")
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.clearFocus() }
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SuggestionChip(
                onClick = { onQuickAmountAdd(10.0) },
                label = { Text("+₹10") },
                colors = SuggestionChipDefaults.suggestionChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            SuggestionChip(
                onClick = { onQuickAmountAdd(50.0) },
                label = { Text("+₹50") },
                colors = SuggestionChipDefaults.suggestionChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            SuggestionChip(
                onClick = { onQuickAmountAdd(100.0) },
                label = { Text("+₹100") },
                colors = SuggestionChipDefaults.suggestionChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            SuggestionChip(
                onClick = { onQuickAmountAdd(500.0) },
                label = { Text("+₹500") },
                colors = SuggestionChipDefaults.suggestionChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            if (amount.isNotEmpty()) {
                SuggestionChip(
                    onClick = onClearAmount,
                    label = { Text("Clear", color = PinkPong) },
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                        labelColor = MaterialTheme.colorScheme.error
                    )
                )
            }
        }

        OutlinedTextField(
            value = note,
            onValueChange = onNoteChange,
            label = { Text("Payment Note / Purpose (Optional)") },
            placeholder = { Text("e.g. Chai & Snacks, Invoice #12") },
            supportingText = {
                Text("${note.length}/50 characters")
            },
            trailingIcon = {
                if (note.isNotEmpty()) {
                    IconButton(onClick = { onNoteChange("") }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear Note")
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() }
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ActionButtons(
    canShare: Boolean,
    onShareCard: () -> Unit,
    onCopyUpi: () -> Unit,
    onSaveImage: () -> Unit,
    onSavePdf: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onShareCard,
                enabled = canShare,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Share Card",
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onCopyUpi,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_content_copy),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Copy UPI ID",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        OutlinedButton(
            onClick = onSaveImage,
            enabled = canShare,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_download),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Save Image to Device",
                fontWeight = FontWeight.SemiBold
            )
        }

        OutlinedButton(
            onClick = onSavePdf,
            enabled = canShare,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_download),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Save as PDF",
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
