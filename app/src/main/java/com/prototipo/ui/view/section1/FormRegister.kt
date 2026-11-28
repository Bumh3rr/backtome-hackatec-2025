package com.prototipo.view.section1

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prototipo.data.model.PsychologistData
import com.prototipo.data.model.User
import com.prototipo.data.model.PatientData
import com.prototipo.nav.TypeUser
import com.prototipo.ui.theme.BackgroundColorButton
import com.prototipo.ui.theme.ColorTextButton
import com.prototipo.viewModel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormRegisterScreen(
    authViewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit = {},
    onBackToLogin: () -> Unit = {}
) {
    // Estados del formulario
    var currentStep by remember { mutableIntStateOf(0) }
    var selectedUserType by remember { mutableStateOf<TypeUser?>(null) }

    // Datos básicos
    var email by remember { mutableStateOf("manu4op20@gmail.com") }
    var password by remember { mutableStateOf("Manuelromero20@") }
    var confirmPassword by remember { mutableStateOf("Manuelromero20@") }
    var firstName by remember { mutableStateOf("Emmanuel") }
    var lastName by remember { mutableStateOf("Romero") }
    var phone by remember { mutableStateOf("7471065323") }
    var birthDate by remember { mutableStateOf("20/12/2002") }

    // Datos profesionales (solo para psicólogos)
    var profession by remember { mutableStateOf("") }
    var license by remember { mutableStateOf("") }
    var experience by remember { mutableIntStateOf(0) }
    var bio by remember { mutableStateOf("") }

    // Estados de UI
    var isLoading by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }

    // Focus requesters
    val focusRequesters = remember { List(8) { FocusRequester() } }
    val keyboardController = LocalSoftwareKeyboardController.current

    // Animaciones
    val stepProgress by animateFloatAsState(
        targetValue = (currentStep + 1) / 3f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "stepProgress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // Header con progreso
        AnimatedHeader(
            currentStep = currentStep,
            progress = stepProgress,
            onBackClick = {
                if (currentStep > 0) {
                    currentStep--
                } else {
                    onBackToLogin()
                }
            }
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Contenido principal con transiciones
        AnimatedContent(
            targetState = currentStep,
            transitionSpec = {
                slideInHorizontally(
                    initialOffsetX = { if (targetState > initialState) 300 else -300 }
                ) + fadeIn() togetherWith
                        slideOutHorizontally(
                            targetOffsetX = { if (targetState > initialState) -300 else 300 }
                        ) + fadeOut()
            },
            label = "stepContent"
        ) { step ->
            when (step) {
                0 -> UserTypeSelectionStep(
                    selectedType = selectedUserType,
                    onTypeSelected = { selectedUserType = it }
                )

                1 -> BasicInfoStep(
                    email = email,
                    onEmailChange = { email = it },
                    password = password,
                    onPasswordChange = { password = it },
                    confirmPassword = confirmPassword,
                    onConfirmPasswordChange = { confirmPassword = it },
                    firstName = firstName,
                    onFirstNameChange = { firstName = it },
                    lastName = lastName,
                    onLastNameChange = { lastName = it },
                    phone = phone,
                    onPhoneChange = { phone = it },
                    birthDate = birthDate,
                    onBirthDateChange = { birthDate = it },
                    showPassword = showPassword,
                    onTogglePassword = { showPassword = !showPassword },
                    showConfirmPassword = showConfirmPassword,
                    onToggleConfirmPassword = { showConfirmPassword = !showConfirmPassword },
                    focusRequesters = focusRequesters
                )

                2 -> if (selectedUserType == TypeUser.PROFESSIONAL) {
                    ProfessionalInfoStep(
                        profession = profession,
                        onProfessionChange = { profession = it },
                        license = license,
                        onLicenseChange = { license = it },
                        experience = experience,
                        onExperienceChange = { experience = it },
                        bio = bio,
                        onBioChange = { bio = it },
                        focusRequesters = focusRequesters.drop(4)
                    )
                } else {
                    FinalStep(userType = selectedUserType ?: TypeUser.USER)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Botones de navegación
        AnimatedNavigationButtons(
            currentStep = currentStep,
            maxSteps = if (selectedUserType == TypeUser.PROFESSIONAL) 2 else 2,
            canProceed = canProceedToNextStep(
                currentStep = currentStep,
                selectedUserType = selectedUserType,
                email = email,
                password = password,
                confirmPassword = confirmPassword,
                firstName = firstName,
                lastName = lastName,
                phone = phone,
                birthDate = birthDate,
                profession = profession,
                license = license
            ),
            isLoading = isLoading,
            onNext = {
                val maxSteps = if (selectedUserType == TypeUser.PROFESSIONAL) 2 else 1
                if (currentStep < maxSteps) {
                    currentStep++
                } else {
                    // Registrar usuario
                    registerUser(
                        authViewModel = authViewModel,
                        email = email,
                        password = password,
                        firstName = firstName,
                        lastName = lastName,
                        phone = phone,
                        birthDate = birthDate,
                        selectedUserType = selectedUserType ?: TypeUser.USER,
                        profession = profession,
                        license = license,
                        experience = experience,
                        bio = bio,
                        onSuccess = onRegisterSuccess,
                        onLoading = { isLoading = it }
                    )
                }
            },
            onPrevious = {
                if (currentStep > 0) currentStep--
            }
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun AnimatedHeader(
    currentStep: Int,
    progress: Float,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Volver",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = when (currentStep) {
                    0 -> "Tipo de cuenta"
                    1 -> "Información personal"
                    2 -> "Información profesional"
                    else -> "Finalizar"
                },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Barra de progreso animada
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .width(150.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Spacer(modifier = Modifier.size(40.dp))
    }
}

@Composable
private fun UserTypeSelectionStep(
    selectedType: TypeUser?,
    onTypeSelected: (TypeUser) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "¿Cómo planeas usar BackToMe?",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Selecciona el tipo de cuenta que mejor se adapte a ti",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Tarjetas de selección animadas
        UserTypeCard(
            title = "Soy Paciente",
            description = "Busco apoyo profesional y herramientas para mi bienestar mental",
            icon = Icons.Default.Person,
            isSelected = selectedType == TypeUser.USER,
            onClick = { onTypeSelected(TypeUser.USER) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        UserTypeCard(
            title = "Soy Psicólogo/a",
            description = "Ofrezco servicios profesionales de salud mental",
            painter = painterResource(id = com.prototipo.R.drawable.ic_q_health), // tu archivo XML en drawable
            isSelected = selectedType == TypeUser.PROFESSIONAL,
            onClick = { onTypeSelected(TypeUser.PROFESSIONAL) }
        )
    }
}

@Composable
private fun UserTypeCard(
    title: String,
    description: String,
    painter: Painter? = null,
    icon: ImageVector? = null,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cardScale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp))
            .scale(scale)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 8.dp else 2.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surface
        ),
        border = if (isSelected)
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon == null) {
                Icon(
                    painter = painter ?: painterResource(id = com.prototipo.R.drawable.ic_q_health),
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = if (isSelected)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Icon(
                    imageVector = icon ?: Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = if (isSelected)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected)
                        MaterialTheme.colorScheme.onPrimaryContainer
                    else
                        MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isSelected)
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Seleccionado",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun BasicInfoStep(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    firstName: String,
    onFirstNameChange: (String) -> Unit,
    lastName: String,
    onLastNameChange: (String) -> Unit,
    phone: String,
    onPhoneChange: (String) -> Unit,
    birthDate: String,
    onBirthDateChange: (String) -> Unit,
    showPassword: Boolean,
    onTogglePassword: () -> Unit,
    showConfirmPassword: Boolean,
    onToggleConfirmPassword: () -> Unit,
    focusRequesters: List<FocusRequester>
) {
    Column {
        Text(
            text = "Cuéntanos sobre ti",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Nombre y apellido en fila
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnimatedTextField(
                value = firstName,
                onValueChange = onFirstNameChange,
                label = "Nombre",
                leadingIcon = Icons.Default.Person,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequesters[0]),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Text
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusRequesters[1].requestFocus() }
                )
            )

            AnimatedTextField(
                value = lastName,
                onValueChange = onLastNameChange,
                label = "Apellido",
                leadingIcon = Icons.Default.Person,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequesters[1]),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Text
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusRequesters[2].requestFocus() }
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = "Correo electrónico",
            leadingIcon = Icons.Default.Email,
            modifier = Modifier.focusRequester(focusRequesters[2]),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Email
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusRequesters[3].requestFocus() }
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedTextField(
            value = phone,
            onValueChange = onPhoneChange,
            label = "Teléfono",
            leadingIcon = Icons.Default.Phone,
            modifier = Modifier.focusRequester(focusRequesters[3]),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Phone
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusRequesters[4].requestFocus() }
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedTextField(
            value = birthDate,
            onValueChange = onBirthDateChange,
            label = "Fecha de nacimiento (DD/MM/AAAA)",
            leadingIcon = Icons.Default.DateRange,
            modifier = Modifier.focusRequester(focusRequesters[4]),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Number
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusRequesters[5].requestFocus() }
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = "Contraseña",
            leadingIcon = Icons.Default.Lock,
            modifier = Modifier.focusRequester(focusRequesters[5]),
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = onTogglePassword) {
                    Icon(
                        painter = painterResource(id = if (showPassword) com.prototipo.R.drawable.baseline_visibility_off else com.prototipo.R.drawable.outline_visibility),
                        contentDescription = if (showPassword) "Ocultar contraseña" else "Mostrar contraseña"
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Password
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusRequesters[6].requestFocus() }
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedTextField(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = "Confirmar contraseña",
            leadingIcon = Icons.Default.Lock,
            modifier = Modifier.focusRequester(focusRequesters[6]),
            visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = onToggleConfirmPassword) {
                    Icon(
                        painter = painterResource(id = if (showConfirmPassword) com.prototipo.R.drawable.baseline_visibility_off else com.prototipo.R.drawable.outline_visibility),
                        contentDescription = if (showConfirmPassword) "Ocultar contraseña" else "Mostrar contraseña"
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Password
            ),
            isError = confirmPassword.isNotEmpty() && password != confirmPassword,
            supportingText = if (confirmPassword.isNotEmpty() && password != confirmPassword) {
                "Las contraseñas no coinciden"
            } else null
        )
    }
}

@Composable
private fun ProfessionalInfoStep(
    profession: String,
    onProfessionChange: (String) -> Unit,
    license: String,
    onLicenseChange: (String) -> Unit,
    experience: Int,
    onExperienceChange: (Int) -> Unit,
    bio: String,
    onBioChange: (String) -> Unit,
    focusRequesters: List<FocusRequester>
) {
    Column {
        Text(
            text = "Ayúdanos a verificar tu perfil profesional",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        AnimatedTextField(
            value = profession,
            onValueChange = onProfessionChange,
            label = "Profesión/Especialidad",
            leadingIcon = Icons.Default.Check,
            modifier = Modifier.focusRequester(focusRequesters[0]),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Text
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusRequesters[1].requestFocus() }
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedTextField(
            value = license,
            onValueChange = onLicenseChange,
            label = "Número de licencia/colegiado",
            leadingIcon = Icons.Default.CheckCircle,
            modifier = Modifier.focusRequester(focusRequesters[1]),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Text
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusRequesters[2].requestFocus() }
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedTextField(
            value = experience.toString(),
            onValueChange = {
                val exp = it.toIntOrNull() ?: 0
                if (exp >= 0) onExperienceChange(exp)
            },
            label = "Años de experiencia",
            leadingIcon = Icons.Default.DateRange,
            modifier = Modifier.focusRequester(focusRequesters[2]),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Number
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusRequesters[3].requestFocus() }
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedTextField(
            value = bio,
            onValueChange = onBioChange,
            label = "Breve descripción profesional",
            leadingIcon = Icons.Default.Info,
            modifier = Modifier.focusRequester(focusRequesters[3]),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Text
            ),
            maxLines = 4,
            singleLine = false
        )
    }
}

@Composable
private fun FinalStep(userType: TypeUser) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "finalStep")
        val scale by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000),
                repeatMode = RepeatMode.Reverse
            ),
            label = "checkScale"
        )

        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "Listo",
            modifier = Modifier
                .size(80.dp)
                .scale(scale),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "¡Todo listo!",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = if (userType == TypeUser.PROFESSIONAL) {
                "Tu cuenta profesional será revisada en las próximas 24-48 horas. Te notificaremos cuando esté lista."
            } else {
                "Tu cuenta está lista para usar. Presiona 'Finalizar' para comenzar tu experiencia en BackToMe."
            },
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AnimatedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    isError: Boolean = false,
    supportingText: String? = null,
    maxLines: Int = 1,
    singleLine: Boolean = true
) {
    val focusTransition = remember { Animatable(0f) }

    LaunchedEffect(value.isNotEmpty()) {
        focusTransition.animateTo(
            if (value.isNotEmpty()) 1f else 0f,
            animationSpec = tween(300)
        )
    }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(
                    alpha = 0.6f + (focusTransition.value * 0.4f)
                )
            )
        },
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        isError = isError,
        supportingText = supportingText?.let { { Text(it) } },
        maxLines = maxLines,
        singleLine = singleLine,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
private fun AnimatedNavigationButtons(
    currentStep: Int,
    maxSteps: Int,
    canProceed: Boolean,
    isLoading: Boolean,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (currentStep > 0) {
            OutlinedButton(
                onClick = onPrevious,
                modifier = Modifier.weight(1f),
                enabled = !isLoading
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Anterior",
                    color = MaterialTheme.colorScheme.primary,
                    style = TextStyle(fontSize = 12.sp)
                )
            }
        }

        Button(
            onClick = onNext,
            modifier = Modifier
                .weight(2f)
                .clip(RoundedCornerShape(26.dp)),
            colors = ButtonDefaults.buttonColors(
                containerColor = BackgroundColorButton,
                contentColor = ColorTextButton
            ),
            enabled = canProceed && !isLoading,
            shape = RoundedCornerShape(26.dp)

        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
            } else {
                Text(
                    text = if (currentStep == maxSteps) "Finalizar" else "Continuar",
                    fontWeight = FontWeight.Bold
                )
                if (currentStep < maxSteps) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

private fun canProceedToNextStep(
    currentStep: Int,
    selectedUserType: TypeUser?,
    email: String,
    password: String,
    confirmPassword: String,
    firstName: String,
    lastName: String,
    phone: String,
    birthDate: String,
    profession: String,
    license: String
): Boolean {
    return when (currentStep) {
        0 -> selectedUserType != null
        1 -> {
            email.isNotEmpty() &&
                    password.isNotEmpty() &&
                    confirmPassword.isNotEmpty() &&
                    password == confirmPassword &&
                    firstName.isNotEmpty() &&
                    lastName.isNotEmpty() &&
                    phone.isNotEmpty() &&
                    birthDate.isNotEmpty() &&
                    email.isValidEmail()
        }

        2 -> {
            if (selectedUserType == TypeUser.PROFESSIONAL) {
                profession.isNotEmpty() && license.isNotEmpty()
            } else {
                true
            }
        }

        else -> true
    }
}

private fun registerUser(
    authViewModel: AuthViewModel,
    email: String,
    password: String,
    firstName: String,
    lastName: String,
    phone: String,
    birthDate: String,
    selectedUserType: TypeUser,
    profession: String,
    license: String,
    experience: Int,
    bio: String,
    onSuccess: () -> Unit,
    onLoading: (Boolean) -> Unit
) {
    onLoading(true)
    val data = if (selectedUserType == TypeUser.PROFESSIONAL) {
        PsychologistData(
            profession = profession,
            license = license,
            experience = experience,
            bio = bio
        )
    } else {
        PatientData()
    }

    val user = User(
        email = email,
        firstname = firstName,
        lastname = lastName,
        phone = phone,
        dateBirthdate = birthDate,
        type = selectedUserType,
        psychologistData = if (selectedUserType == TypeUser.PROFESSIONAL) data as PsychologistData else null,
        patientData = if (selectedUserType == TypeUser.USER) data as PatientData else null
    )

    authViewModel.signUp(email, password, user,onFailure = {
        onLoading(false)
    }, onSuccess = {
        onLoading(false)
        onSuccess()
    })
}

// Función de extensión para validar email (agregar si no existe)
private fun String.isValidEmail(): Boolean {
    return android.util.Patterns.EMAIL_ADDRESS.matcher(this).matches()
}

// Función para validar fecha (agregar si no existe)
private fun String.isValidDate(): Boolean {
    return try {
        val parts = this.split("/")
        if (parts.size != 3) return false

        val day = parts[0].toIntOrNull() ?: return false
        val month = parts[1].toIntOrNull() ?: return false
        val year = parts[2].toIntOrNull() ?: return false

        day in 1..31 && month in 1..12 && year in 1900..2010
    } catch (e: Exception) {
        false
    }
}