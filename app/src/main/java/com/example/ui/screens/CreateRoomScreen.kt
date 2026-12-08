package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.RoomEntity
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.RoomCoverView
import com.example.ui.theme.KokDeepNavy
import com.example.ui.theme.KokErrorCoral
import com.example.ui.theme.KokGradients
import com.example.ui.theme.KokNeonCyan
import com.example.ui.theme.KokRoyalBlue
import com.example.ui.theme.KokSurfaceBorder
import com.example.ui.theme.KokSurfaceCard
import com.example.ui.theme.KokSurfaceElevated
import com.example.ui.theme.KokTextSecondary
import com.example.ui.theme.KokWarningAmber
import com.example.util.MediaStorageHelper

@Composable
fun CreateRoomScreen(
    onBack: () -> Unit,
    onCreateRoom: (
        name: String,
        description: String,
        category: String,
        topic: String,
        coverUri: String?,
        isPrivate: Boolean,
        password: String,
        onSuccess: (RoomEntity) -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onCreated: (RoomEntity) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(RoomEntity.CATEGORY_POPULAR) }
    var selectedTopic by remember { mutableStateOf("Social") }
    var coverUri by remember { mutableStateOf<String?>(RoomEntity.COVER_STUDIO) }
    var isPrivate by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val coverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            coverUri = MediaStorageHelper.persistPickedImage(context, uri, prefix = "cover")
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = KokRoyalBlue,
        unfocusedBorderColor = KokSurfaceBorder,
        focusedContainerColor = KokSurfaceElevated.copy(alpha = 0.6f),
        unfocusedContainerColor = KokSurfaceCard.copy(alpha = 0.8f)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KokGradients.background)
            .safeDrawingPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("create_room_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Color.White
                    )
                }
                Text(
                    text = "Create Voice Room",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Cover preview + upload
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = KokSurfaceCard,
                    border = BorderStroke(1.dp, KokSurfaceBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(16.dp))
                        ) {
                            RoomCoverView(
                                coverUri = coverUri,
                                contentDescription = stringResource(R.string.cd_room_cover),
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                onClick = {
                                    coverPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = KokDeepNavy.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, KokNeonCyan.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(10.dp)
                                    .testTag("upload_cover_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AddPhotoAlternate,
                                        contentDescription = null,
                                        tint = KokNeonCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Upload Cover",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(
                                RoomEntity.COVER_STUDIO to "Studio",
                                RoomEntity.COVER_LOFI to "Midnight",
                                RoomEntity.COVER_STAGE to "Stage"
                            ).forEach { (preset, label) ->
                                val selected = coverUri == preset
                                Surface(
                                    onClick = { coverUri = preset },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) KokRoyalBlue else KokSurfaceElevated,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) KokNeonCyan else KokSurfaceBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMessage = null },
                    label = { Text("Room name") },
                    placeholder = { Text("e.g. Late Night Music & Chill") },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("room_name_input")
                )

                Text(
                    text = "Home Section",
                    style = MaterialTheme.typography.labelLarge,
                    color = KokTextSecondary
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(
                        RoomEntity.CATEGORY_POPULAR,
                        RoomEntity.CATEGORY_NEW,
                        RoomEntity.CATEGORY_RECOMMENDED
                    ).forEach { cat ->
                        val selected = selectedCategory == cat
                        Surface(
                            onClick = { selectedCategory = cat },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) KokRoyalBlue else KokSurfaceCard,
                            border = BorderStroke(1.dp, if (selected) KokNeonCyan else KokSurfaceBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Room Topic",
                    style = MaterialTheme.typography.labelLarge,
                    color = KokTextSecondary
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("Social", "Music", "Gaming", "Tech").forEach { topic ->
                        val selected = selectedTopic == topic
                        Surface(
                            onClick = { selectedTopic = topic },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) KokRoyalBlue.copy(alpha = 0.35f) else KokSurfaceCard,
                            border = BorderStroke(1.dp, if (selected) KokRoyalBlue else KokSurfaceBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = topic,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) KokNeonCyan else KokTextSecondary
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Room description") },
                    placeholder = { Text("What are we talking about today?") },
                    minLines = 2,
                    maxLines = 4,
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("room_description_input")
                )

                Text(
                    text = "Room Privacy",
                    style = MaterialTheme.typography.labelLarge,
                    color = KokTextSecondary
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(false to "Public Room", true to "Private Room").forEach { (priv, label) ->
                        val selected = isPrivate == priv
                        Surface(
                            onClick = { isPrivate = priv; errorMessage = null },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) KokSurfaceElevated else KokSurfaceCard,
                            border = BorderStroke(
                                1.5.dp,
                                if (selected) (if (priv) KokWarningAmber else KokNeonCyan) else KokSurfaceBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag(if (priv) "privacy_private_button" else "privacy_public_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (priv) Icons.Filled.Lock else Icons.Filled.Public,
                                    contentDescription = null,
                                    tint = if (selected) (if (priv) KokWarningAmber else KokNeonCyan) else KokTextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else KokTextSecondary
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = isPrivate) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorMessage = null },
                        label = { Text("Private room password") },
                        placeholder = { Text("At least 4 characters") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("room_password_input")
                    )
                }

                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = KokErrorCoral
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                GradientPrimaryButton(
                    onClick = {
                        onCreateRoom(
                            name,
                            description,
                            selectedCategory,
                            selectedTopic,
                            coverUri,
                            isPrivate,
                            password,
                            onCreated,
                            { err -> errorMessage = err }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("submit_create_room_button")
                ) {
                    Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Create Room", style = MaterialTheme.typography.labelLarge)
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
