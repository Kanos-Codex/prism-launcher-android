package com.example.ui

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.viewmodel.AiImageUiState
import com.example.viewmodel.FastAiUiState
import com.example.viewmodel.VideoAnimationUiState

private val SupportedAspectRatios = listOf(
    "1:1", "2:3", "3:2", "3:4", "4:3", "9:16", "16:9", "21:9"
)

private val SupportedImageSizes = listOf("1K", "2K", "4K")

private val ImageModelOptions = listOf(
    "gemini-nano-banana-2.1" to "Nano Banana 2.1 (Create & Edit)",
    "gemini-3-pro-image-preview" to "Gemini 3 Pro Image (Studio 1K/2K/4K)"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiCreativeStudioScreen(
    aiImageState: AiImageUiState,
    selectedImageModel: String,
    selectedImageSize: String,
    selectedAspectRatio: String,
    sourceEditBitmap: Bitmap?,
    videoAnimationState: VideoAnimationUiState,
    selectedVideoAspectRatio: String,
    fastAiState: FastAiUiState,
    hasCustomWallpaper: Boolean,
    onSelectImageModel: (String) -> Unit,
    onSelectImageSize: (String) -> Unit,
    onSelectAspectRatio: (String) -> Unit,
    onSetSourceEditBitmap: (Bitmap?) -> Unit,
    onGenerateOrEditImage: (String) -> Unit,
    onApplyWallpaper: (Bitmap) -> Unit,
    onClearCustomWallpaper: () -> Unit,
    onSelectVideoAspectRatio: (String) -> Unit,
    onAnimatePhotoToVideo: (Bitmap, String) -> Unit,
    onRunFastAiPrompt: (String) -> Unit
) {
    val context = LocalContext.current
    var activeSubTab by remember { mutableIntStateOf(0) } // 0 = Image Gen/Edit, 1 = Animate Photo to Video, 2 = Low-Latency AI
    var imagePrompt by remember {
        mutableStateOf("Futuristic glassmorphism prism waves glowing with cyan and violet neon light, dark obsidian wallpaper")
    }
    var videoMotionPrompt by remember {
        mutableStateOf("Cinematic orbital camera sweep with glowing prism particle trails")
    }
    var pickedVideoSourceBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var fastPrompt by remember {
        mutableStateOf("Suggest a streamlined 4-item sub-menu structure for gaming and developer tools")
    }

    // Zero-permission Android Photo Picker for Image Editing
    val editImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                @Suppress("DEPRECATION")
                val bmp = MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                if (bmp != null) {
                    onSetSourceEditBitmap(bmp)
                }
            } catch (_: Exception) {
            }
        }
    }

    // Zero-permission Android Photo Picker for Photo-to-Video Animation
    val videoSourcePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                @Suppress("DEPRECATION")
                val bmp = MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                if (bmp != null) {
                    pickedVideoSourceBitmap = bmp
                }
            } catch (_: Exception) {
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        item {
            Column {
                Text(
                    text = "Prism AI Creative Engine",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Create & edit wallpapers (1K/2K/4K, 8 aspect ratios), animate photos into video (16:9 / 9:16), and run Flash-Lite AI",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Studio Sub-Tab Switcher
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = activeSubTab == 0,
                    onClick = { activeSubTab = 0 },
                    label = { Text("Create & Edit Image") },
                    leadingIcon = {
                        Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier.testTag("ai_subtab_image")
                )
                FilterChip(
                    selected = activeSubTab == 1,
                    onClick = { activeSubTab = 1 },
                    label = { Text("Animate to Video") },
                    leadingIcon = {
                        Icon(Icons.Default.Movie, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier.testTag("ai_subtab_video")
                )
                FilterChip(
                    selected = activeSubTab == 2,
                    onClick = { activeSubTab = 2 },
                    label = { Text("Fast AI") },
                    leadingIcon = {
                        Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier.testTag("ai_subtab_fast")
                )
            }
        }

        when (activeSubTab) {
            0 -> {
                // --- SUB-TAB 0: CREATE & EDIT IMAGES (NANO BANANA 2.1 & GEMINI 3 PRO IMAGE, 1K/2K/4K, 8 ASPECT RATIOS) ---
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // 1. Model Selector
                            Text(
                                text = "SELECT IMAGE MODEL",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ImageModelOptions.forEach { (modelId, label) ->
                                    FilterChip(
                                        selected = selectedImageModel == modelId,
                                        onClick = { onSelectImageModel(modelId) },
                                        label = { Text(label) },
                                        modifier = Modifier.testTag("image_model_chip_$modelId")
                                    )
                                }
                            }

                            // 2. Image Resolution Size Selector (1K, 2K, 4K)
                            Text(
                                text = "IMAGE SIZE (RESOLUTION)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SupportedImageSizes.forEach { size ->
                                    FilterChip(
                                        selected = selectedImageSize == size,
                                        onClick = { onSelectImageSize(size) },
                                        label = { Text(size) },
                                        modifier = Modifier.testTag("image_size_chip_$size")
                                    )
                                }
                            }

                            // 3. Aspect Ratio Selector (1:1, 2:3, 3:2, 3:4, 4:3, 9:16, 16:9, 21:9)
                            Text(
                                text = "ASPECT RATIO",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SupportedAspectRatios.forEach { ratio ->
                                    FilterChip(
                                        selected = selectedAspectRatio == ratio,
                                        onClick = { onSelectAspectRatio(ratio) },
                                        label = { Text(ratio) },
                                        modifier = Modifier.testTag("aspect_ratio_chip_$ratio")
                                    )
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                            // 4. Optional Reference Image for Editing
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (sourceEditBitmap != null) "MODE: IMAGE EDITING" else "MODE: TEXT-TO-IMAGE CREATION",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            editImagePicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.testTag("pick_image_to_edit_button")
                                    ) {
                                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Upload Photo", style = MaterialTheme.typography.labelSmall)
                                    }

                                    if (sourceEditBitmap != null) {
                                        OutlinedButton(
                                            onClick = { onSetSourceEditBitmap(null) },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Clear Photo", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }

                            if (sourceEditBitmap != null) {
                                Image(
                                    bitmap = sourceEditBitmap.asImageBitmap(),
                                    contentDescription = "Source Image for Editing",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(14.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }

                            // 5. Prompt Input & Generate Button
                            OutlinedTextField(
                                value = imagePrompt,
                                onValueChange = { imagePrompt = it },
                                label = {
                                    Text(
                                        if (sourceEditBitmap != null) "Edit Instructions" else "Wallpaper / Icon Prompt"
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ai_image_prompt_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onGenerateOrEditImage(imagePrompt) },
                                    enabled = aiImageState !is AiImageUiState.Loading,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("generate_ai_image_button")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        if (sourceEditBitmap != null) {
                                            "Edit Image ($selectedImageSize • $selectedAspectRatio)"
                                        } else {
                                            "Generate ($selectedImageSize • $selectedAspectRatio)"
                                        }
                                    )
                                }

                                if (hasCustomWallpaper) {
                                    OutlinedButton(onClick = onClearCustomWallpaper) {
                                        Text("Reset BG")
                                    }
                                }
                            }
                        }
                    }
                }

                // Output / Status Display for AI Image Generation
                item {
                    when (aiImageState) {
                        is AiImageUiState.Idle -> Unit
                        is AiImageUiState.Loading -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator()
                                    Text(
                                        text = aiImageState.statusText,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                        is AiImageUiState.Error -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Image Generation Notice",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = aiImageState.message,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                        is AiImageUiState.Success -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${aiImageState.modelUsed} • ${aiImageState.sizeLabel} • ${aiImageState.aspectRatio}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Image(
                                        bitmap = aiImageState.bitmap.asImageBitmap(),
                                        contentDescription = aiImageState.prompt,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(260.dp)
                                            .clip(RoundedCornerShape(18.dp)),
                                        contentScale = ContentScale.Crop
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { onApplyWallpaper(aiImageState.bitmap) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("apply_ai_wallpaper_button")
                                        ) {
                                            Icon(Icons.Default.Wallpaper, contentDescription = null)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Set as Launcher Wallpaper")
                                        }

                                        FilledTonalButton(
                                            onClick = { onSetSourceEditBitmap(aiImageState.bitmap) }
                                        ) {
                                            Text("Edit This")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // --- SUB-TAB 1: ANIMATE PHOTO INTO VIDEO (16:9 LANDSCAPE OR 9:16 PORTRAIT) ---
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "UPLOAD PHOTO & ANIMATE INTO VIDEO",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )

                            // Aspect Ratio Selector: 16:9 (Landscape) or 9:16 (Portrait)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                FilterChip(
                                    selected = selectedVideoAspectRatio == "16:9",
                                    onClick = { onSelectVideoAspectRatio("16:9") },
                                    label = { Text("16:9 Landscape Video") },
                                    modifier = Modifier.testTag("video_ratio_16_9_chip")
                                )
                                FilterChip(
                                    selected = selectedVideoAspectRatio == "9:16",
                                    onClick = { onSelectVideoAspectRatio("9:16") },
                                    label = { Text("9:16 Portrait Video") },
                                    modifier = Modifier.testTag("video_ratio_9_16_chip")
                                )
                            }

                            // Upload Photo or Generate Sample Studio Photo to Animate
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        videoSourcePicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("upload_photo_for_video_button")
                                ) {
                                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Upload Photo")
                                }

                                FilledTonalButton(
                                    onClick = {
                                        pickedVideoSourceBitmap = createSamplePrismBitmap()
                                    },
                                    modifier = Modifier.testTag("use_prism_canvas_photo_button")
                                ) {
                                    Text("Use Prism Art")
                                }
                            }

                            val activeSourceBmp = pickedVideoSourceBitmap
                                ?: (aiImageState as? AiImageUiState.Success)?.bitmap

                            if (activeSourceBmp != null) {
                                Image(
                                    bitmap = activeSourceBmp.asImageBitmap(),
                                    contentDescription = "Selected Photo to Animate",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(14.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }

                            OutlinedTextField(
                                value = videoMotionPrompt,
                                onValueChange = { videoMotionPrompt = it },
                                label = { Text("Video Motion & Camera Directive") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("video_motion_prompt_input")
                            )

                            Button(
                                onClick = {
                                    val bmp = activeSourceBmp ?: createSamplePrismBitmap().also {
                                        pickedVideoSourceBitmap = it
                                    }
                                    onAnimatePhotoToVideo(bmp, videoMotionPrompt)
                                },
                                enabled = videoAnimationState !is VideoAnimationUiState.Animating,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("animate_photo_to_video_button")
                            ) {
                                Icon(Icons.Default.Movie, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Animate Photo into $selectedVideoAspectRatio Video")
                            }
                        }
                    }
                }

                // Animated Video Player Output Card
                item {
                    when (videoAnimationState) {
                        is VideoAnimationUiState.Idle -> Unit
                        is VideoAnimationUiState.Animating -> {
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator()
                                    Text(videoAnimationState.progressText, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        is VideoAnimationUiState.Error -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = videoAnimationState.message,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                        is VideoAnimationUiState.Ready -> {
                            AnimatedVideoPlayerCard(state = videoAnimationState)
                        }
                    }
                }
            }

            2 -> {
                // --- SUB-TAB 2: LOW-LATENCY AI ASSISTANT (GEMINI-3.1-FLASH-LITE / GEMINI-3.5-FLASH-LITE) ---
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "LOW-LATENCY FLASH-LITE ENGINE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Ask for instant menu layouts, batch rename regex formulas, or custom color palettes.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val quickPrompts = listOf(
                                    "Organize my launcher sub-menus for productivity",
                                    "Regex to rename IMG_2026_raw to Vacation_01",
                                    "Suggest a high-contrast cyberpunk color palette"
                                )
                                items(quickPrompts) { preset ->
                                    AssistChip(
                                        onClick = {
                                            fastPrompt = preset
                                            onRunFastAiPrompt(preset)
                                        },
                                        label = { Text(preset) }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = fastPrompt,
                                onValueChange = { fastPrompt = it },
                                label = { Text("Low-Latency Prompt") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("fast_ai_prompt_input")
                            )

                            Button(
                                onClick = { onRunFastAiPrompt(fastPrompt) },
                                enabled = fastAiState !is FastAiUiState.Loading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("run_fast_ai_button")
                            ) {
                                Icon(Icons.Default.Bolt, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Stream Low-Latency Response")
                            }

                            when (fastAiState) {
                                is FastAiUiState.Idle -> Unit
                                is FastAiUiState.Loading -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                        Text("Streaming with Flash-Lite…")
                                    }
                                }
                                is FastAiUiState.Streaming -> {
                                    Text(fastAiState.partialText, style = MaterialTheme.typography.bodyLarge)
                                }
                                is FastAiUiState.Success -> {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = "Completed in ${fastAiState.latencyMs} ms",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(fastAiState.text, style = MaterialTheme.typography.bodyLarge)
                                }
                                is FastAiUiState.Error -> {
                                    Text(
                                        text = fastAiState.message,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedVideoPlayerCard(state: VideoAnimationUiState.Ready) {
    val infiniteTransition = rememberInfiniteTransition(label = "video_motion_loop")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "keyframe_progress"
    )

    val targetRatio = if (state.aspectRatio == "9:16") 9f / 16f else 16f / 9f
    val activeKeyframeIndex = ((progress * state.keyframeDescriptions.size).toInt())
        .coerceIn(0, (state.keyframeDescriptions.size - 1).coerceAtLeast(0))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = state.motionTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "${state.aspectRatio} VIDEO LOOP",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(targetRatio)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = state.sourceBitmap.asImageBitmap(),
                    contentDescription = state.motionTitle,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val scale = 1.04f + (progress * 0.18f)
                            scaleX = scale
                            scaleY = scale
                            translationX = (progress - 0.5f) * 36f
                            translationY = (0.5f - progress) * 20f
                        },
                    contentScale = ContentScale.Crop
                )

                val primaryGlow = MaterialTheme.colorScheme.primary
                val secondaryGlow = MaterialTheme.colorScheme.secondary
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(primaryGlow.copy(alpha = 0.28f), Color.Transparent),
                            center = Offset(size.width * progress, size.height * (1f - progress)),
                            radius = size.minDimension * 0.55f
                        ),
                        center = Offset(size.width * progress, size.height * (1f - progress)),
                        radius = size.minDimension * 0.55f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(secondaryGlow.copy(alpha = 0.24f), Color.Transparent),
                            center = Offset(size.width * (1f - progress), size.height * progress),
                            radius = size.minDimension * 0.45f
                        ),
                        center = Offset(size.width * (1f - progress), size.height * progress),
                        radius = size.minDimension * 0.45f
                    )
                }

                // Bottom HUD overlay showing live keyframe description
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(10.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.68f)
                ) {
                    Text(
                        text = state.keyframeDescriptions.getOrNull(activeKeyframeIndex) ?: state.cameraDirective,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Text(
                text = "Camera Directive: ${state.cameraDirective}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun createSamplePrismBitmap(): Bitmap {
    val width = 640
    val height = 360
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)
    val bgPaint = Paint().apply {
        shader = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat(),
            intArrayOf(0xFF0F111A.toInt(), 0xFF1F1638.toInt(), 0xFF004D61.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

    val prismPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF00E5FF.toInt()
        alpha = 180
    }
    canvas.drawCircle(width * 0.35f, height * 0.45f, 110f, prismPaint)
    prismPaint.color = 0xFFFF4081.toInt()
    prismPaint.alpha = 160
    canvas.drawCircle(width * 0.65f, height * 0.55f, 95f, prismPaint)
    return bmp
}
