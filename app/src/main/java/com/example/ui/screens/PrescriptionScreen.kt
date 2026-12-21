package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PrescriptionEntity
import com.example.ui.components.NoticeBanner
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldSavings
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.NavyMuted
import com.example.ui.theme.OutlineLight
import com.example.ui.theme.SurfaceWhite
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrescriptionScreen(
    prescriptions: List<PrescriptionEntity>,
    onBack: () -> Unit,
    onUploadPrescription: (title: String, patientName: String, uri: String, fileType: String) -> Unit,
    onOpenPharmacistDesk: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var showPickerSheet by remember { mutableStateOf(false) }
    var patientName by remember { mutableStateOf("Rohan Mehta") }
    var rxTitle by remember { mutableStateOf("") }
    var isUploading by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableFloatStateOf(0f) }

    var pendingUri by remember { mutableStateOf<Pair<String, String>?>(null) }

    LaunchedEffect(pendingUri) {
        val target = pendingUri ?: return@LaunchedEffect
        isUploading = true
        uploadProgress = 0.2f
        delay(250)
        uploadProgress = 0.65f
        delay(250)
        uploadProgress = 1f
        onUploadPrescription(
            rxTitle.ifBlank { "Rx Upload (${target.second})" },
            patientName,
            target.first,
            target.second
        )
        delay(200)
        isUploading = false
        rxTitle = ""
        pendingUri = null
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            pendingUri = uris.first().toString() to "Image (${uris.size})"
        }
    }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            pendingUri = uris.first().toString() to "PDF"
        }
    }

    val cameraPreviewLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            pendingUri = "camera://captured_${System.currentTimeMillis()}" to "Camera Photo"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceWhite)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text("Prescription Upload", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("rx_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column {
                        Text(
                            text = stringResource(R.string.rx_heading),
                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = DeepNavy
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.rx_subtitle),
                            style = MaterialTheme.typography.bodyLarge,
                            color = NavyMuted
                        )
                    }
                }

                // 3D Rx & Doctor Illustration
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    listOf(Color(0xFFEFF6FF), Color(0xFFFFF1F2))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.sticker_rx_checklist),
                                contentDescription = "Verified prescription checklist",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(136.dp)
                            )
                            Image(
                                painter = painterResource(id = R.drawable.sticker_doctor),
                                contentDescription = "Licensed pharmacist reviewing prescription",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(144.dp)
                            )
                        }
                    }
                }

                // Upload progress indicator
                item {
                    AnimatedVisibility(visible = isUploading) {
                        Surface(
                            color = EmeraldSoft,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, EmeraldBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    "Saving prescription securely…",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EmeraldSavings
                                )
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { uploadProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape),
                                    color = EmeraldSavings,
                                    trackColor = Color.White
                                )
                            }
                        }
                    }
                }

                // How It Works 3-Step Cards
                item {
                    Text(
                        "How It Works",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = DeepNavy
                    )
                }

                item {
                    RxStepCard("01", stringResource(R.string.rx_step_1_title), stringResource(R.string.rx_step_1_desc))
                }
                item {
                    RxStepCard("02", stringResource(R.string.rx_step_2_title), stringResource(R.string.rx_step_2_desc))
                }
                item {
                    RxStepCard("03", stringResource(R.string.rx_step_3_title), stringResource(R.string.rx_step_3_desc))
                }

                // Light green info container
                item {
                    Surface(
                        color = EmeraldSoft,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, EmeraldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "Valid Prescription Checklist",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldSavings
                            )
                            listOf(
                                "Doctor's name, registration number & signature visible",
                                "Patient name and date of consultation clearly readable",
                                "Medicine names, strength, and dosage clearly listed"
                            ).forEach { tip ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldSavings,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(tip, style = MaterialTheme.typography.bodySmall, color = DeepNavy)
                                }
                            }
                        }
                    }
                }

                item {
                    NoticeBanner(
                        text = stringResource(R.string.rx_disclaimer),
                        bgColor = AmberSoft,
                        tintColor = AmberWarn
                    )
                }

                // Recent Prescriptions Preview
                if (prescriptions.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Your Uploaded Prescriptions",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = DeepNavy
                            )
                            OutlinedButton(onClick = onOpenPharmacistDesk) {
                                Text("Review Desk", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    items(prescriptions, key = { it.id }) { rx ->
                        val dateText = remember(rx.uploadedAtMillis) {
                            SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(rx.uploadedAtMillis))
                        }
                        val (chipBg, chipFg) = when (rx.status) {
                            "Verified" -> EmeraldSoft to EmeraldSavings
                            "Rejected" -> CoralSoft to CoralPrimary
                            else -> AmberSoft to AmberWarn
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, OutlineLight)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(CoralSoft),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Description, contentDescription = null, tint = CoralPrimary)
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(rx.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepNavy)
                                            Text("${rx.patientName} • ${rx.fileType} • $dateText", style = MaterialTheme.typography.bodySmall, color = NavyMuted)
                                        }
                                    }
                                    Surface(color = chipBg, shape = RoundedCornerShape(999.dp)) {
                                        Text(
                                            rx.status,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = chipFg
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Remarks: ${rx.pharmacistRemarks}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NavyMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sticky Bottom Upload CTA
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = SurfaceWhite,
            shadowElevation = 10.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = { showPickerSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("upload_prescription_cta"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                ) {
                    Icon(Icons.Rounded.UploadFile, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Upload Prescription",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }

    if (showPickerSheet) {
        ModalBottomSheet(onDismissRequest = { showPickerSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Add Prescription", style = MaterialTheme.typography.titleLarge, color = DeepNavy)
                OutlinedTextField(
                    value = rxTitle,
                    onValueChange = { rxTitle = it },
                    label = { Text("Prescription label (optional)") },
                    placeholder = { Text("e.g., Monthly Diabetes Refill") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = patientName,
                    onValueChange = { patientName = it },
                    label = { Text("Patient name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UploadOptionTile(
                        title = "Camera",
                        icon = Icons.Rounded.CameraAlt,
                        bgColor = CoralSoft,
                        tint = CoralPrimary,
                        onClick = {
                            showPickerSheet = false
                            runCatching { cameraPreviewLauncher.launch(null) }
                                .onFailure {
                                    pendingUri = "demo://camera_rx" to "Camera Sample"
                                }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    UploadOptionTile(
                        title = "Gallery",
                        icon = Icons.Rounded.PhotoLibrary,
                        bgColor = EmeraldSoft,
                        tint = EmeraldSavings,
                        onClick = {
                            showPickerSheet = false
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                    UploadOptionTile(
                        title = "PDF File",
                        icon = Icons.Rounded.PictureAsPdf,
                        bgColor = Color(0xFFF3EFFE),
                        tint = Color(0xFF6D28D9),
                        onClick = {
                            showPickerSheet = false
                            pdfPickerLauncher.launch(arrayOf("application/pdf", "image/*"))
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedButton(
                    onClick = {
                        showPickerSheet = false
                        pendingUri = "demo://sample_rx_${System.currentTimeMillis()}" to "Demo Sample"
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("use_sample_rx_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Try with Demo Prescription Sample")
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun RxStepCard(stepNumber: String, title: String, desc: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, OutlineLight),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CoralSoft),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stepNumber,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = CoralPrimary
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepNavy)
                Spacer(Modifier.height(3.dp))
                Text(desc, style = MaterialTheme.typography.bodySmall, color = NavyMuted)
            }
        }
    }
}

@Composable
private fun UploadOptionTile(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bgColor: Color,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.height(86.dp),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.22f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(26.dp))
            Spacer(Modifier.height(6.dp))
            Text(title, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = DeepNavy)
        }
    }
}
