package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NaturalSageContainer
import com.example.ui.theme.NaturalSearchBg
import com.example.ui.theme.NaturalWarmSand
import com.example.ui.theme.NaturalLabelText
import com.example.viewmodel.FoodDeliveryViewModel

enum class AuthMode {
    LOGIN, REGISTER, FORGOT_PASSWORD
}

@Composable
fun LoginScreen(
    viewModel: FoodDeliveryViewModel,
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    var authMode by remember { mutableStateOf(AuthMode.LOGIN) }

    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var globalMessage by remember { mutableStateOf<String?>(null) }

    val themeColors = MaterialTheme.colorScheme

    // Clear messages when mode changes
    LaunchedEffect(authMode) {
        emailError = null
        passwordError = null
        confirmPasswordError = null
        nameError = null
        globalMessage = null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        themeColors.background,
                        NaturalSearchBg,
                        NaturalSageContainer.copy(alpha = 0.25f)
                    )
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 450.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // App organic green badge with soft custom borders
            Card(
                colors = CardDefaults.cardColors(containerColor = NaturalSageContainer),
                shape = RoundedCornerShape(26.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .size(96.dp)
                    .border(width = 1.dp, color = Color(0xFF74796D), shape = RoundedCornerShape(26.dp))
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "🌱",
                        fontSize = 44.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Headings updated according to task metadata
            Text(
                text = "fooding",
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                color = themeColors.primary,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = "by ravi kumar",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NaturalLabelText,
                letterSpacing = 1.5.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Dynamic Form state switching
            AnimatedContent(
                targetState = authMode,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "auth_form"
            ) { mode ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    when (mode) {
                        AuthMode.LOGIN -> {
                            Text(
                                text = "Sign In to Your Account",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeColors.onBackground,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )

                            // Email Address Field
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it; emailError = null },
                                label = { Text("Email Address", color = NaturalLabelText) },
                                placeholder = { Text("e.g. guest@delicious.com") },
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = themeColors.primary) },
                                singleLine = true,
                                shape = RoundedCornerShape(28.dp),
                                isError = emailError != null,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = themeColors.primary,
                                    unfocusedBorderColor = NaturalSageContainer,
                                    focusedLabelColor = themeColors.primary,
                                    unfocusedContainerColor = NaturalSearchBg.copy(alpha = 0.5f),
                                    focusedContainerColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("email_input")
                            )
                            if (emailError != null) {
                                Text(emailError!!, color = themeColors.error, fontSize = 12.sp, modifier = Modifier.padding(start = 14.dp))
                            }

                            // Password Field
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it; passwordError = null },
                                label = { Text("Password", color = NaturalLabelText) },
                                placeholder = { Text("Enter password") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = themeColors.primary) },
                                trailingIcon = {
                                    val icon = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(icon, contentDescription = "Toggle visibility")
                                    }
                                },
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                shape = RoundedCornerShape(28.dp),
                                isError = passwordError != null,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = themeColors.primary,
                                    unfocusedBorderColor = NaturalSageContainer,
                                    focusedLabelColor = themeColors.primary,
                                    unfocusedContainerColor = NaturalSearchBg.copy(alpha = 0.5f),
                                    focusedContainerColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("password_input")
                            )
                            if (passwordError != null) {
                                Text(passwordError!!, color = themeColors.error, fontSize = 12.sp, modifier = Modifier.padding(start = 14.dp))
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Submit Login Button
                            Button(
                                onClick = {
                                    var hasErr = false
                                    if (email.isBlank() || !email.contains("@")) {
                                        emailError = "Please enter a valid email."
                                        hasErr = true
                                    }
                                    if (password.length < 4) {
                                        passwordError = "Password must be at least 4 characters."
                                        hasErr = true
                                    }

                                    if (!hasErr) {
                                        if (viewModel.verifyLogin(email, password)) {
                                            viewModel.loginUser(email, "")
                                            onLoginSuccess()
                                        } else {
                                            passwordError = "Incorrect email or password credentials."
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(28.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = themeColors.primary),
                                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("login_button")
                            ) {
                                Text("Sign In & Explore", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                        AuthMode.REGISTER -> {
                            Text(
                                text = "Create Brand New Account",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeColors.onBackground,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )

                            // Name Field
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it; nameError = null },
                                label = { Text("Your Full Name", color = NaturalLabelText) },
                                placeholder = { Text("e.g. Ravikumar") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name", tint = themeColors.primary) },
                                singleLine = true,
                                shape = RoundedCornerShape(28.dp),
                                isError = nameError != null,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = themeColors.primary,
                                    unfocusedBorderColor = NaturalSageContainer,
                                    focusedLabelColor = themeColors.primary,
                                    unfocusedContainerColor = NaturalSearchBg.copy(alpha = 0.5f),
                                    focusedContainerColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("name_input")
                            )
                            if (nameError != null) {
                                Text(nameError!!, color = themeColors.error, fontSize = 12.sp, modifier = Modifier.padding(start = 14.dp))
                            }

                            // Email Field
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it; emailError = null },
                                label = { Text("Email Address", color = NaturalLabelText) },
                                placeholder = { Text("e.g. ravi@fooding.com") },
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = themeColors.primary) },
                                singleLine = true,
                                shape = RoundedCornerShape(28.dp),
                                isError = emailError != null,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = themeColors.primary,
                                    unfocusedBorderColor = NaturalSageContainer,
                                    focusedLabelColor = themeColors.primary,
                                    unfocusedContainerColor = NaturalSearchBg.copy(alpha = 0.5f),
                                    focusedContainerColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("email_input")
                            )
                            if (emailError != null) {
                                Text(emailError!!, color = themeColors.error, fontSize = 12.sp, modifier = Modifier.padding(start = 14.dp))
                            }

                            // Password Field
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it; passwordError = null },
                                label = { Text("Password", color = NaturalLabelText) },
                                placeholder = { Text("Create strong password") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = themeColors.primary) },
                                trailingIcon = {
                                    val icon = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(icon, contentDescription = "Reveal password")
                                    }
                                },
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                shape = RoundedCornerShape(28.dp),
                                isError = passwordError != null,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = themeColors.primary,
                                    unfocusedBorderColor = NaturalSageContainer,
                                    focusedLabelColor = themeColors.primary,
                                    unfocusedContainerColor = NaturalSearchBg.copy(alpha = 0.5f),
                                    focusedContainerColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("password_input")
                            )
                            if (passwordError != null) {
                                Text(passwordError!!, color = themeColors.error, fontSize = 12.sp, modifier = Modifier.padding(start = 14.dp))
                            }

                            // Confirm Password Field
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it; confirmPasswordError = null },
                                label = { Text("Confirm Password", color = NaturalLabelText) },
                                placeholder = { Text("Repeat password") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Confirm", tint = themeColors.primary) },
                                trailingIcon = {
                                    val icon = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                                    IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                        Icon(icon, contentDescription = "Reveal confirm password")
                                    }
                                },
                                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                shape = RoundedCornerShape(28.dp),
                                isError = confirmPasswordError != null,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = themeColors.primary,
                                    unfocusedBorderColor = NaturalSageContainer,
                                    focusedLabelColor = themeColors.primary,
                                    unfocusedContainerColor = NaturalSearchBg.copy(alpha = 0.5f),
                                    focusedContainerColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("confirm_password_input")
                            )
                            if (confirmPasswordError != null) {
                                Text(confirmPasswordError!!, color = themeColors.error, fontSize = 12.sp, modifier = Modifier.padding(start = 14.dp))
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Register Action
                            Button(
                                onClick = {
                                    var hasErr = false
                                    if (name.isBlank()) {
                                        nameError = "Full Name is required for registration."
                                        hasErr = true
                                    }
                                    if (email.isBlank() || !email.contains("@")) {
                                        emailError = "Please enter robust email format."
                                        hasErr = true
                                    }
                                    if (password.length < 4) {
                                        passwordError = "Password must be at least 4 characters."
                                        hasErr = true
                                    }
                                    if (password != confirmPassword) {
                                        confirmPasswordError = "Passwords do not match."
                                        hasErr = true
                                    }

                                    if (!hasErr) {
                                        val registered = viewModel.registerNewUser(email, name, password)
                                        if (registered) {
                                            viewModel.loginUser(email, name)
                                            onLoginSuccess()
                                        } else {
                                            emailError = "Account already exists with this email."
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(28.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = themeColors.primary),
                                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("register_btn")
                            ) {
                                Text("Create Account & Go", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                        AuthMode.FORGOT_PASSWORD -> {
                            Text(
                                text = "Recover Password / Overwrite",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeColors.onBackground,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )

                            // Registered Email Field
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it; emailError = null },
                                label = { Text("Account Email", color = NaturalLabelText) },
                                placeholder = { Text("your email address") },
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = themeColors.primary) },
                                singleLine = true,
                                shape = RoundedCornerShape(28.dp),
                                isError = emailError != null,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = themeColors.primary,
                                    unfocusedBorderColor = NaturalSageContainer,
                                    focusedLabelColor = themeColors.primary,
                                    unfocusedContainerColor = NaturalSearchBg.copy(alpha = 0.5f),
                                    focusedContainerColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("reset_email_input")
                            )
                            if (emailError != null) {
                                Text(emailError!!, color = themeColors.error, fontSize = 12.sp, modifier = Modifier.padding(start = 14.dp))
                            }

                            // Enter New Password Directly to Overwrite
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it; passwordError = null },
                                label = { Text("New Password to Set", color = NaturalLabelText) },
                                placeholder = { Text("Define new password") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Lock", tint = themeColors.primary) },
                                singleLine = true,
                                shape = RoundedCornerShape(28.dp),
                                isError = passwordError != null,
                                visualTransformation = PasswordVisualTransformation(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = themeColors.primary,
                                    unfocusedBorderColor = NaturalSageContainer,
                                    focusedLabelColor = themeColors.primary,
                                    unfocusedContainerColor = NaturalSearchBg.copy(alpha = 0.5f),
                                    focusedContainerColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("reset_password_field")
                            )
                            if (passwordError != null) {
                                Text(passwordError!!, color = themeColors.error, fontSize = 12.sp, modifier = Modifier.padding(start = 14.dp))
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Reset Action
                            Button(
                                onClick = {
                                    if (email.isBlank() || !email.contains("@")) {
                                        emailError = "Please enter valid registered email."
                                    } else if (password.length < 4) {
                                        passwordError = "New password must be at least 4 characters."
                                    } else {
                                        viewModel.resetUserPassword(email, password)
                                        globalMessage = "Successfully updated password! You can now sign in using your new credentials."
                                        authMode = AuthMode.LOGIN
                                    }
                                },
                                shape = RoundedCornerShape(28.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = themeColors.primary),
                                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("reset_btn")
                            ) {
                                Text("Overwrite & Save Password", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }

            // Global Message Banner if populated
            if (globalMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(NaturalSageContainer)
                        .padding(14.dp)
                ) {
                    Text(
                        text = globalMessage!!,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Toggle Text Links
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (authMode != AuthMode.LOGIN) {
                    Text(
                        text = "← Back to Login",
                        color = themeColors.primary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { authMode = AuthMode.LOGIN }
                            .padding(8.dp)
                            .testTag("back_to_login_link")
                    )
                } else {
                    Text(
                        text = "Forgot Password?",
                        color = NaturalLabelText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { authMode = AuthMode.FORGOT_PASSWORD }
                            .padding(8.dp)
                            .testTag("forgot_password_link")
                    )
                }

                if (authMode != AuthMode.REGISTER) {
                    Text(
                        text = "Create Account 🌱",
                        color = themeColors.primary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { authMode = AuthMode.REGISTER }
                            .padding(8.dp)
                            .testTag("goto_register_link")
                    )
                }
            }

            // Quick Demo Accounts Container (Warm Sand)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(NaturalWarmSand.copy(alpha = 0.7f))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Quick Demo Accounts:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = NaturalLabelText,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Demo Guest
                    Button(
                        onClick = {
                            email = "guest@delicious.com"
                            password = "demo1234"
                            viewModel.loginUser(email, "Gourmet Lover")
                            onLoginSuccess()
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = themeColors.primary, contentColor = Color.White),
                        modifier = Modifier.weight(1f).height(42.dp).testTag("demo_guest_btn")
                    ) {
                        Text("GUEST", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    // Owner (Ravi Kumar)
                    Button(
                        onClick = {
                            email = "ravi@fooding.com"
                            password = "owner123"
                            viewModel.loginUser(email, "Ravi Kumar")
                            onLoginSuccess()
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B3C0D), contentColor = Color.White),
                        modifier = Modifier.weight(1f).height(42.dp).testTag("demo_owner_btn")
                    ) {
                        Text("RAVI (OWNER)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
