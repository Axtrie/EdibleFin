package com.ediblefin.app.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.ediblefin.app.R
import com.ediblefin.app.data.local.ThemeMode
import com.ediblefin.app.data.model.ClassificationUiState
import com.ediblefin.app.ui.appStringResource
import com.ediblefin.app.ui.camera.CameraXPreview
import com.ediblefin.app.ui.camera.rememberCameraHandler
import com.ediblefin.app.ui.components.FishPlaceholderImage
import com.ediblefin.app.ui.components.InfoCard
import com.ediblefin.app.ui.components.NumberedRow
import com.ediblefin.app.ui.components.PrimaryPillButton
import com.ediblefin.app.ui.components.RefreshIndicator
import com.ediblefin.app.ui.components.ScreenTitle
import com.ediblefin.app.ui.components.SecondaryPillButton
import com.ediblefin.app.ui.identify.IdentifyViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.ediblefin.app.ui.theme.AppIcons
import com.ediblefin.app.ui.theme.EdibleFinTheme
import com.ediblefin.app.ui.theme.Gap
import com.ediblefin.app.ui.theme.OverlineStyle
import com.ediblefin.app.ui.theme.ScreenPadding
import com.ediblefin.app.ui.theme.ScrollableBottomPadding
import com.ediblefin.app.ui.theme.SectionGap
import com.ediblefin.app.ui.theme.Shapes
import com.ediblefin.app.ui.theme.SolarIcon
import com.ediblefin.app.ui.theme.SolarIconSize

@Composable
fun IdentifyScreen(
    viewModel: IdentifyViewModel,
    onResultReady: () -> Unit,
    refreshToken: Int = 0
) {
    val context = LocalContext.current
    val selectedBitmap by viewModel.selectedBitmap.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    var isCameraActive by remember { mutableStateOf(false) }
    var cameraDenied by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    val cameraHandler = rememberCameraHandler()

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isCameraActive = false
            cameraDenied = false
            cameraError = null
            viewModel.loadFromUri(uri)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraDenied = false
            cameraError = null
            isCameraActive = true
        } else {
            cameraDenied = true
            isCameraActive = false
        }
    }

    IdentifyScreenContent(
        selectedBitmap = selectedBitmap,
        uiState = uiState,
        isCameraActive = isCameraActive,
        cameraDenied = cameraDenied,
        cameraError = cameraError,
        refreshToken = refreshToken,
        onOpenCamera = {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                cameraDenied = false
                isCameraActive = true
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        },
        onOpenGallery = {
            galleryPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        },
        onCapturePhoto = {
            cameraHandler.capturePhoto(
                onBitmapCaptured = { bitmap ->
                    viewModel.setBitmap(bitmap)
                    isCameraActive = false
                },
                onError = { msg ->
                    cameraError = msg
                    isCameraActive = false
                }
            )
        },
        onCancelCamera = {
            cameraHandler.unbind()
            isCameraActive = false
        },
        onIdentify = { viewModel.identifySelected(onComplete = onResultReady) },
        onClearSelection = { viewModel.clearSelection() },
        onOpenSettings = {
            val intent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null)
            )
            context.startActivity(intent)
        },
        cameraViewContent = {
            CameraXPreview(
                cameraHandler = cameraHandler,
                onCameraError = { msg ->
                    cameraError = msg
                    isCameraActive = false
                }
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdentifyScreenContent(
    selectedBitmap: Bitmap?,
    uiState: ClassificationUiState,
    isCameraActive: Boolean,
    cameraDenied: Boolean,
    cameraError: String?,
    onOpenCamera: () -> Unit,
    onOpenGallery: () -> Unit,
    onCapturePhoto: () -> Unit,
    onCancelCamera: () -> Unit,
    onIdentify: () -> Unit,
    onClearSelection: () -> Unit,
    onOpenSettings: () -> Unit,
    cameraViewContent: (@Composable () -> Unit)? = null,
    refreshToken: Int = 0
) {
    val colors = EdibleFinTheme.colors
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }
    val pullToRefreshState = rememberPullToRefreshState()

    // Reset when tab is tapped (Step 2)
    LaunchedEffect(refreshToken) {
        if (refreshToken > 0 && !uiState.isLoading) {
            try {
                onClearSelection()
                if (scrollState.value > 0) {
                    scrollState.scrollTo(0)
                }
            } catch (_: Exception) {
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas)
    ) {
        // Pinned fixed header: centered title with statusBarsPadding
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.canvas)
                .statusBarsPadding()
                .padding(horizontal = ScreenPadding, vertical = 8.dp)
        ) {
            ScreenTitle(text = appStringResource(R.string.screen_title_identify))
        }

        // Pull-to-refresh box wraps scrolling content below the pinned header
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                if (!uiState.isLoading) {
                    coroutineScope.launch {
                        isRefreshing = true
                        try {
                            onClearSelection()
                            if (scrollState.value > 0) {
                                scrollState.scrollTo(0)
                            }
                        } catch (_: Exception) {
                        } finally {
                            delay(600)
                            isRefreshing = false
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            state = pullToRefreshState,
            indicator = {
                RefreshIndicator(
                    progress = pullToRefreshState.distanceFraction,
                    isRefreshing = isRefreshing,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        ) {
            // Scrolling content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = ScreenPadding)
                    .padding(bottom = ScrollableBottomPadding),
                verticalArrangement = Arrangement.spacedBy(SectionGap)
            ) {
                // Large card with image preview or placeholder
                InfoCard {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(Shapes.large)
                            .background(colors.surfaceMuted),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            isCameraActive && cameraViewContent != null -> {
                                cameraViewContent()
                            }
                            selectedBitmap != null -> {
                                Image(
                                    bitmap = selectedBitmap.asImageBitmap(),
                                    contentDescription = appStringResource(R.string.identify_status_ready),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            else -> {
                                FishPlaceholderImage(fillFraction = 0.5f)
                            }
                        }
                    }

                // Image source buttons (Capture & Upload) or Live camera shutter controls
                if (isCameraActive) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Gap)
                    ) {
                        PrimaryPillButton(
                            text = appStringResource(R.string.identify_shutter),
                            onClick = onCapturePhoto,
                            modifier = Modifier.weight(1f),
                            leadingIcon = AppIcons.Camera
                        )
                        SecondaryPillButton(
                            text = appStringResource(R.string.identify_cancel_camera),
                            onClick = onCancelCamera
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Gap)
                    ) {
                        SecondaryPillButton(
                            text = appStringResource(R.string.identify_upload_btn),
                            onClick = onOpenGallery,
                            leadingIcon = AppIcons.FileImage,
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryPillButton(
                            text = appStringResource(R.string.identify_capture_btn),
                            onClick = onOpenCamera,
                            leadingIcon = AppIcons.Camera,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Warnings / Errors
            if (cameraDenied) {
                InfoCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SolarIcon(id = AppIcons.Warning, size = SolarIconSize.Small, tint = colors.hazardFg)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = appStringResource(R.string.identify_camera_denied),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.hazardFg
                            )
                            TextButton(onClick = onOpenSettings) {
                                Text(
                                    text = appStringResource(R.string.identify_open_settings),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.ink
                                )
                            }
                        }
                    }
                }
            }

            cameraError?.let { err ->
                InfoCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SolarIcon(id = AppIcons.Warning, size = SolarIconSize.Small, tint = colors.hazardFg)
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.hazardFg,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Quality warning: balanced inline row with Small icon and naturally wrapping text
            uiState.qualityWarning?.let { warning ->
                InfoCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SolarIcon(id = AppIcons.Warning, size = SolarIconSize.Small, tint = colors.cautionFg)
                        Text(
                            text = warning,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.cautionFg,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            uiState.errorMessage?.let { errorMsg ->
                InfoCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SolarIcon(id = AppIcons.Warning, size = SolarIconSize.Small, tint = colors.hazardFg)
                        Text(
                            text = errorMsg,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.hazardFg,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Action row: Text-only Primary "Identify fish" pill and Secondary "Remove" pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Gap),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (uiState.isLoading) {
                    PrimaryPillButton(
                        text = appStringResource(R.string.identify_analyzing),
                        onClick = {},
                        enabled = false,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    PrimaryPillButton(
                        text = appStringResource(R.string.identify_run_btn),
                        onClick = onIdentify,
                        enabled = selectedBitmap != null && !isCameraActive,
                        leadingIcon = null, // Text-only primary pill per Step 5
                        modifier = Modifier.weight(1f)
                    )
                }

                SecondaryPillButton(
                    text = appStringResource(R.string.identify_remove_btn),
                    onClick = onClearSelection,
                    enabled = selectedBitmap != null && !uiState.isLoading,
                    leadingIcon = AppIcons.Close
                )
            }

            // Image tips section
            Column(verticalArrangement = Arrangement.spacedBy(Gap)) {
                Text(
                    text = appStringResource(R.string.identify_tips_overline).uppercase(),
                    style = OverlineStyle,
                    color = colors.inkSoft
                )

                NumberedRow(
                    index = "1",
                    title = appStringResource(R.string.identify_tip_1_title),
                    subtitle = appStringResource(R.string.identify_tip_1_desc)
                )
                NumberedRow(
                    index = "2",
                    title = appStringResource(R.string.identify_tip_2_title),
                    subtitle = appStringResource(R.string.identify_tip_2_desc)
                )
                NumberedRow(
                    index = "3",
                    title = appStringResource(R.string.identify_tip_3_title),
                    subtitle = appStringResource(R.string.identify_tip_3_desc)
                )
            }
        }
    }
}
}

@Preview(name = "Identify Screen - Empty Light", showBackground = true)
@Composable
fun IdentifyScreenEmptyPreviewLight() {
    EdibleFinTheme(themeMode = ThemeMode.Light) {
        IdentifyScreenContent(
            selectedBitmap = null,
            uiState = ClassificationUiState(),
            isCameraActive = false,
            cameraDenied = false,
            cameraError = null,
            onOpenCamera = {},
            onOpenGallery = {},
            onCapturePhoto = {},
            onCancelCamera = {},
            onIdentify = {},
            onClearSelection = {},
            onOpenSettings = {}
        )
    }
}

@Preview(name = "Identify Screen - Empty Dark", showBackground = true)
@Composable
fun IdentifyScreenEmptyPreviewDark() {
    EdibleFinTheme(themeMode = ThemeMode.Dark) {
        IdentifyScreenContent(
            selectedBitmap = null,
            uiState = ClassificationUiState(),
            isCameraActive = false,
            cameraDenied = false,
            cameraError = null,
            onOpenCamera = {},
            onOpenGallery = {},
            onCapturePhoto = {},
            onCancelCamera = {},
            onIdentify = {},
            onClearSelection = {},
            onOpenSettings = {}
        )
    }
}
