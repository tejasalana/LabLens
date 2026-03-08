package com.codesudoku.lablens.ui.upload

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codesudoku.lablens.domain.model.HealthParameter
import com.codesudoku.lablens.ui.util.toDisplayDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadScreen(
    onSuccess: () -> Unit,
    onBack: () -> Unit,
    viewModel: UploadViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var fileUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var fileName by remember { mutableStateOf("") }

    // File picker launcher
    val fileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            fileUri = it
            fileName = it.lastPathSegment ?: "report"
        }
    }

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) fileLauncher.launch("*/*")
    }

    LaunchedEffect(uiState) {
        if (uiState is UploadUiState.Success) {
            onSuccess()
            viewModel.reset()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Upload Report", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { onBack(); viewModel.reset() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                // Date picker section
                Card(shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Checkup Date", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.DateRange, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(selectedDate.toDisplayDate())
                        }
                    }
                }
            }

            item {
                // File picker section
                Card(shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Lab Report File", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        if (fileName.isNotBlank()) {
                            Text(
                                text = fileName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                                    Manifest.permission.READ_MEDIA_IMAGES
                                else
                                    Manifest.permission.READ_EXTERNAL_STORAGE
                                permissionLauncher.launch(permission)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (fileName.isBlank()) "Choose PDF or Image" else "Change File")
                        }
                    }
                }
            }

            item {
                // Process button
                Button(
                    onClick = {
                        fileUri?.let { uri ->
                            viewModel.processFile(uri, selectedDate)
                        }
                    },
                    enabled = fileUri != null && uiState !is UploadUiState.Processing,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (uiState is UploadUiState.Processing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Extracting...")
                    } else {
                        Text("Extract & Save")
                    }
                }
            }

            // Error state
            if (uiState is UploadUiState.Error) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Error: ${(uiState as UploadUiState.Error).message}",
                            modifier = Modifier.padding(12.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            // Preview extracted parameters
            if (uiState is UploadUiState.Preview) {
                val preview = uiState as UploadUiState.Preview
                item {
                    Text(
                        "Extracted Parameters (${preview.parameters.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (preview.parameters.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    "No parameters could be extracted. The report may have an unsupported format.",
                                    color = Color(0xFFF57F17),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (preview.rawText.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "Raw OCR text (first 500 chars):",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFF57F17)
                                    )
                                    Text(
                                        preview.rawText.take(500),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFF57F17)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    items(preview.parameters, key = { "${it.parameterName}_${it.value}" }) { param ->
                        ExtractedParamRow(param)
                    }
                    item {
                        Button(
                            onClick = { viewModel.confirmUpload() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Confirm & Save to Dashboard")
                        }
                    }
                }
            }
        }
    }

    // Date Picker Dialog
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDate)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { selectedDate = it }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun ExtractedParamRow(param: HealthParameter) {
    val inRange = param.isInRange
    val rangeColor = if (inRange) Color(0xFF2E7D32) else Color(0xFFC62828)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (inRange) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = param.parameterName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                val refText = when {
                    param.optimalMin != null && param.optimalMax != null ->
                        "Ref: ${param.optimalMin} – ${param.optimalMax} ${param.unit}"
                    param.optimalMin != null -> "Ref: > ${param.optimalMin} ${param.unit}"
                    param.optimalMax != null -> "Ref: < ${param.optimalMax} ${param.unit}"
                    else -> "No reference range"
                }
                Text(
                    text = refText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "${param.value} ${param.unit}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = rangeColor
            )
        }
    }
}

