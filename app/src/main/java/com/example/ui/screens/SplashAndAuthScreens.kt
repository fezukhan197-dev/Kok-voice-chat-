package com.example.ui.screens

import android.accounts.AccountManager
import android.app.Activity
import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.UserEntity
import com.example.ui.PhoneOtpChallenge
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.theme.KokDeepNavy
import com.example.ui.theme.KokErrorCoral
import com.example.ui.theme.KokGradients
import com.example.ui.theme.KokNeonCyan
import com.example.ui.theme.KokSuccessEmerald
import com.example.ui.theme.KokSurfaceBorder
import com.example.ui.theme.KokSurfaceCard
import com.example.ui.theme.KokSurfaceElevated
import com.example.ui.theme.KokTextMuted
import com.example.ui.theme.KokTextSecondary
import com.example.ui.theme.KokWarningAmber
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    isSessionLoaded: Boolean,
    onFinished: () -> Unit
) {
    val latestOnFinished by rememberUpdatedState(onFinished)
    val logoScale = remember { Animatable(0.75f) }
    val contentAlpha = remember { Animatable(0f) }
    var animDone by remember { mutableStateOf(false) }

    val infinite = rememberInfiniteTransition(label = "splash_ring")
    val ringScale by infinite.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "ring_scale"
    )

    LaunchedEffect(Unit) {
        logoScale.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
        contentAlpha.animateTo(1f, tween(400))
        delay(850)
        animDone = true
    }

    LaunchedEffect(animDone, isSessionLoaded) {
        if (animDone && isSessionLoaded) {
            latestOnFinished()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KokGradients.background)
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(168.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .scale(ringScale)
                        .border(2.dp, KokNeonCyan.copy(alpha = 0.35f), CircleShape)
                )
                Surface(
                    modifier = Modifier
                        .size(134.dp)
                        .scale(logoScale.value),
                    shape = CircleShape,
                    border = BorderStroke(2.5.dp, KokGradients.accentCyanPurple),
                    color = KokDeepNavy
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_kok_hero),
                        contentDescription = stringResource(R.string.cd_brand_logo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = stringResource(R.string.brand_title_caps),
                style = MaterialTheme.typography.displayLarge.copy(
                    letterSpacing = 2.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.alpha(contentAlpha.value)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.brand_tagline),
                style = MaterialTheme.typography.titleMedium,
                color = KokNeonCyan,
                modifier = Modifier.alpha(contentAlpha.value)
            )
        }
    }
}

@Composable
fun AuthScreen(
    phoneOtpChallenge: PhoneOtpChallenge?,
    onGoogleEmailSignIn: (
        email: String,
        onSuccess: (UserEntity) -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onFacebookSignIn: (
        displayName: String,
        handleOrEmail: String,
        onSuccess: (UserEntity) -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onRequestPhoneOtp: (
        countryCode: String,
        rawNumber: String,
        onError: (String) -> Unit
    ) -> Unit,
    onVerifyPhoneOtp: (
        enteredOtp: String,
        displayName: String,
        onSuccess: (UserEntity) -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onClearPhoneOtp: () -> Unit,
    onAuthenticated: () -> Unit
) {
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var showEmailFallbackDialog by remember { mutableStateOf(false) }
    var manualGoogleEmail by remember { mutableStateOf("") }
    var fallbackError by remember { mutableStateOf<String?>(null) }

    var showFacebookDialog by remember { mutableStateOf(false) }
    var fbName by remember { mutableStateOf("") }
    var fbHandleOrEmail by remember { mutableStateOf("") }
    var fbError by remember { mutableStateOf<String?>(null) }

    var showPhoneDialog by remember { mutableStateOf(false) }
    var countryCode by remember { mutableStateOf("+91") }
    var phoneDigits by remember { mutableStateOf("") }
    var phoneDisplayName by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var phoneError by remember { mutableStateOf<String?>(null) }

    fun handleChosenGoogleEmail(email: String) {
        isLoading = true
        errorMessage = null
        onGoogleEmailSignIn(
            email,
            {
                isLoading = false
                onAuthenticated()
            },
            { err ->
                isLoading = false
                errorMessage = err
            }
        )
    }

    val googleAccountPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val pickedEmail = if (result.resultCode == Activity.RESULT_OK) {
            result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)
        } else {
            null
        }
        if (!pickedEmail.isNullOrBlank()) {
            handleChosenGoogleEmail(pickedEmail)
        } else {
            fallbackError = null
            showEmailFallbackDialog = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KokGradients.background)
            .safeDrawingPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Surface(
                modifier = Modifier.size(104.dp),
                shape = CircleShape,
                border = BorderStroke(2.5.dp, KokGradients.accentCyanPurple),
                color = KokDeepNavy
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_kok_hero),
                    contentDescription = stringResource(R.string.cd_brand_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.brand_title_caps),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.brand_tagline),
                    style = MaterialTheme.typography.bodyMedium,
                    color = KokNeonCyan
                )
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = KokSurfaceCard.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, KokSurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = KokWarningAmber.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, KokWarningAmber.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Diamond, contentDescription = null, tint = KokWarningAmber, modifier = Modifier.size(16.dp))
                            Text(
                                text = "New ID Bonus: 5 Million Free Coins",
                                style = MaterialTheme.typography.labelMedium,
                                color = KokWarningAmber
                            )
                        }
                    }

                    Text(
                        text = "Choose Google, Facebook, or Phone Number to create or open your KOK ID.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KokTextSecondary,
                        textAlign = TextAlign.Center
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = KokErrorCoral.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, KokErrorCoral.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                color = KokErrorCoral,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // 1. Continue with Google
                    Surface(
                        onClick = {
                            if (!isLoading) {
                                errorMessage = null
                                try {
                                    val pickerIntent = AccountManager.newChooseAccountIntent(
                                        null,
                                        null,
                                        arrayOf("com.google"),
                                        null,
                                        null,
                                        null,
                                        null
                                    )
                                    googleAccountPickerLauncher.launch(pickerIntent)
                                } catch (_: ActivityNotFoundException) {
                                    fallbackError = null
                                    showEmailFallbackDialog = true
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = KokDeepNavy,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Opening KOK ID...",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = KokDeepNavy
                                )
                            } else {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF4285F4),
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "G",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color.White
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = stringResource(R.string.auth_continue_google),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = KokDeepNavy
                                )
                            }
                        }
                    }

                    // 2. Continue with Facebook
                    Surface(
                        onClick = {
                            if (!isLoading) {
                                errorMessage = null
                                fbError = null
                                showFacebookDialog = true
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF1877F2),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("facebook_sign_in_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "f",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color(0xFF1877F2)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.auth_continue_facebook),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = KokSurfaceBorder)
                        Text("OR", style = MaterialTheme.typography.labelSmall, color = KokTextMuted)
                        HorizontalDivider(modifier = Modifier.weight(1f), color = KokSurfaceBorder)
                    }

                    // 3. Continue with Phone Number
                    Surface(
                        onClick = {
                            if (!isLoading) {
                                errorMessage = null
                                phoneError = null
                                showPhoneDialog = true
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = KokSurfaceElevated,
                        border = BorderStroke(1.2.dp, KokNeonCyan.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("phone_sign_in_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = KokNeonCyan.copy(alpha = 0.18f),
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.PhoneAndroid,
                                        contentDescription = null,
                                        tint = KokNeonCyan,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.auth_continue_phone),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }

    // Google Fallback Email Dialog
    if (showEmailFallbackDialog) {
        fun submitFallbackEmail() {
            val cleaned = manualGoogleEmail.trim()
            if (cleaned.contains("@") && cleaned.contains(".")) {
                fallbackError = null
                showEmailFallbackDialog = false
                handleChosenGoogleEmail(cleaned)
            } else {
                fallbackError = "Please enter a valid Google email (e.g. name@gmail.com)."
            }
        }

        AlertDialog(
            onDismissRequest = {
                fallbackError = null
                showEmailFallbackDialog = false
            },
            containerColor = KokSurfaceCard,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = KokNeonCyan)
                    Text("Google Sign-In")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter your Google email address to sign in to your KOK ID (the authorized Owner Google ID unlocks the Master Admin Panel).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KokTextSecondary
                    )
                    OutlinedTextField(
                        value = manualGoogleEmail,
                        onValueChange = {
                            manualGoogleEmail = it
                            fallbackError = null
                        },
                        label = { Text("Google Email (e.g. name@gmail.com)") },
                        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                        singleLine = true,
                        isError = fallbackError != null,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { submitFallbackEmail() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("google_email_fallback_input")
                    )
                    if (!fallbackError.isNullOrBlank()) {
                        Text(
                            text = fallbackError.orEmpty(),
                            color = KokErrorCoral,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                GradientPrimaryButton(
                    onClick = { submitFallbackEmail() },
                    modifier = Modifier.testTag("google_email_confirm_button")
                ) {
                    Text("Continue", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        fallbackError = null
                        showEmailFallbackDialog = false
                    }
                ) {
                    Text("Cancel", color = KokTextSecondary)
                }
            }
        )
    }

    // Facebook ID Dialog
    if (showFacebookDialog) {
        fun submitFacebook() {
            isLoading = true
            fbError = null
            onFacebookSignIn(
                fbName,
                fbHandleOrEmail,
                {
                    isLoading = false
                    showFacebookDialog = false
                    onAuthenticated()
                },
                { err ->
                    isLoading = false
                    fbError = err
                }
            )
        }

        AlertDialog(
            onDismissRequest = {
                fbError = null
                showFacebookDialog = false
            },
            containerColor = KokSurfaceCard,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF1877F2),
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("f", color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    Text("Facebook ID")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter your Facebook profile name and handle/email to create or restore your KOK ID.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KokTextSecondary
                    )
                    OutlinedTextField(
                        value = fbName,
                        onValueChange = { fbName = it; fbError = null },
                        label = { Text("Facebook Name") },
                        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("facebook_name_input")
                    )
                    OutlinedTextField(
                        value = fbHandleOrEmail,
                        onValueChange = { fbHandleOrEmail = it; fbError = null },
                        label = { Text("Facebook Email or Username (optional)") },
                        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { submitFacebook() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("facebook_handle_input")
                    )
                    if (!fbError.isNullOrBlank()) {
                        Text(
                            text = fbError.orEmpty(),
                            color = KokErrorCoral,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                GradientPrimaryButton(
                    onClick = { submitFacebook() },
                    modifier = Modifier.testTag("facebook_confirm_button")
                ) {
                    Text("Continue", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        fbError = null
                        showFacebookDialog = false
                    }
                ) {
                    Text("Cancel", color = KokTextSecondary)
                }
            }
        )
    }

    // Phone Number + OTP Verification Dialog
    if (showPhoneDialog) {
        AlertDialog(
            onDismissRequest = {
                phoneError = null
                otpInput = ""
                onClearPhoneOtp()
                showPhoneDialog = false
            },
            containerColor = KokSurfaceCard,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = KokNeonCyan)
                    Text("Phone Number ID")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (phoneOtpChallenge == null) {
                        Text(
                            text = "Select country code and enter your mobile number to receive a 6-digit verification code.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = KokTextSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("+91", "+1", "+971", "+44").forEach { code ->
                                val selected = countryCode == code
                                Surface(
                                    onClick = { countryCode = code; phoneError = null },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) KokNeonCyan.copy(alpha = 0.22f) else KokSurfaceElevated,
                                    border = BorderStroke(1.dp, if (selected) KokNeonCyan else KokSurfaceBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = code,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) KokNeonCyan else KokTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                        OutlinedTextField(
                            value = phoneDigits,
                            onValueChange = { input ->
                                phoneDigits = input.filter { it.isDigit() }.take(12)
                                phoneError = null
                            },
                            label = { Text("Mobile Number ($countryCode)") },
                            leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("phone_number_input")
                        )
                        OutlinedTextField(
                            value = phoneDisplayName,
                            onValueChange = { phoneDisplayName = it },
                            label = { Text("Display Name (optional for new ID)") },
                            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    phoneError = null
                                    onRequestPhoneOtp(countryCode, phoneDigits) { phoneError = it }
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("phone_display_name_input")
                        )
                    } else {
                        Text(
                            text = "Verify ${phoneOtpChallenge.normalizedPhone}",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = KokSuccessEmerald.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, KokSuccessEmerald.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "Verification Code (Local Preview): ${phoneOtpChallenge.previewCode}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = KokSuccessEmerald,
                                    modifier = Modifier.testTag("phone_preview_otp_text")
                                )
                                Text(
                                    text = "Enter this 6-digit code below to verify your number.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KokTextSecondary
                                )
                            }
                        }
                        OutlinedTextField(
                            value = otpInput,
                            onValueChange = { input ->
                                otpInput = input.filter { it.isDigit() }.take(6)
                                phoneError = null
                            },
                            label = { Text("6-Digit OTP") },
                            leadingIcon = { Icon(Icons.Filled.Sms, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.NumberPassword,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("phone_otp_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(
                                onClick = {
                                    otpInput = ""
                                    phoneError = null
                                    onClearPhoneOtp()
                                }
                            ) {
                                Text("Change Number", color = KokTextSecondary)
                            }
                            TextButton(
                                onClick = {
                                    otpInput = ""
                                    phoneError = null
                                    onRequestPhoneOtp(countryCode, phoneDigits) { phoneError = it }
                                }
                            ) {
                                Text("Resend OTP", color = KokNeonCyan)
                            }
                        }
                    }

                    if (!phoneError.isNullOrBlank()) {
                        Text(
                            text = phoneError.orEmpty(),
                            color = KokErrorCoral,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                if (phoneOtpChallenge == null) {
                    GradientPrimaryButton(
                        onClick = {
                            phoneError = null
                            onRequestPhoneOtp(countryCode, phoneDigits) { phoneError = it }
                        },
                        modifier = Modifier.testTag("phone_send_otp_button")
                    ) {
                        Text("Send OTP", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    GradientPrimaryButton(
                        onClick = {
                            isLoading = true
                            phoneError = null
                            onVerifyPhoneOtp(
                                otpInput,
                                phoneDisplayName,
                                {
                                    isLoading = false
                                    otpInput = ""
                                    showPhoneDialog = false
                                    onAuthenticated()
                                },
                                { err ->
                                    isLoading = false
                                    phoneError = err
                                }
                            )
                        },
                        modifier = Modifier.testTag("phone_verify_button")
                    ) {
                        Text("Verify & Create ID", style = MaterialTheme.typography.labelLarge)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        phoneError = null
                        otpInput = ""
                        onClearPhoneOtp()
                        showPhoneDialog = false
                    }
                ) {
                    Text("Cancel", color = KokTextSecondary)
                }
            }
        )
    }
}
