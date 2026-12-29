package com.example.pixit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var isLoggedIn by remember { mutableStateOf(false) }
            var checking by remember { mutableStateOf(true) }

            LaunchedEffect(Unit) {
                supabase.auth.awaitInitialization()
                isLoggedIn = supabase.auth.currentSessionOrNull() != null
                checking = false
            }

            val scope = rememberCoroutineScope()
            PixitTheme(true) {
                when {
                    checking -> Box(Modifier.fillMaxSize())
                    !isLoggedIn -> AuthPage(onLoggedIn = { isLoggedIn = true })
                    else -> PixitApp(onLogout = {
                        scope.launch {
                            runCatching { supabase.auth.signOut() }
                            isLoggedIn = false
                        }
                    })
                }
            }
        }
    }
}

@Composable
fun AuthPage(onLoggedIn: () -> Unit) {
    var isSignUp by remember { mutableStateOf(false) }
    var isVerifying by remember { mutableStateOf(false) }
    var isForgotPassword by remember { mutableStateOf(false) }
    var forgotStep by remember { mutableStateOf(1) } // 1: Enter email, 2: Enter code & new password
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var newPassword by remember { mutableStateOf("") }
    var newPasswordVisible by remember { mutableStateOf(false) }
    var confirmationCode by remember { mutableStateOf("") }
    var recoveryCode by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painterResource(R.drawable.ic_pixit_logo),
                contentDescription = "Pixit",
                modifier = Modifier.height(48.dp),
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(MaterialTheme.colorScheme.onBackground),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.height(8.dp))
            T(
                when {
                    isForgotPassword && forgotStep == 1 -> "Reset Password (Step 1)"
                    isForgotPassword && forgotStep == 2 -> "Reset Password (Step 2)"
                    isVerifying -> "Enter Email Confirmation Code"
                    isSignUp -> "Create your pixel account"
                    else -> "Welcome back to Pixel world!"
                },
                14,
                Pink
            )
            Spacer(Modifier.height(32.dp))

            when {
                isForgotPassword -> {
                    if (forgotStep == 1) {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { T("Enter your email") },
                            singleLine = true,
                            shape = androidx.compose.ui.graphics.RectangleShape
                        )

                        if (error != null) {
                            Spacer(Modifier.height(8.dp))
                            T(error!!, 12, Color.Red)
                        }
                        if (successMessage != null) {
                            Spacer(Modifier.height(8.dp))
                            T(successMessage!!, 12, Color.Green)
                        }

                        Spacer(Modifier.height(24.dp))

                        PBtn(
                            text = if (loading) "SENDING CODE..." else "SEND RECOVERY CODE",
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (email.isBlank()) {
                                error = "Please enter your email"
                                return@PBtn
                            }
                            loading = true
                            error = null
                            successMessage = null
                            coroutineScope.launch {
                                try {
                                    supabase.auth.resetPasswordForEmail(email)
                                    forgotStep = 2
                                    successMessage = null
                                } catch (e: Exception) {
                                    error = e.localizedMessage ?: "Failed to send recovery code"
                                } finally {
                                    loading = false
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = recoveryCode,
                            onValueChange = { recoveryCode = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { T("6-Digit Recovery Code") },
                            singleLine = true,
                            shape = androidx.compose.ui.graphics.RectangleShape
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { T("New Password") },
                            singleLine = true,
                            visualTransformation = if (newPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                Text(
                                    text = if (newPasswordVisible) "HIDE" else "SHOW",
                                    fontFamily = Mono,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Pink,
                                    modifier = Modifier
                                        .clickable { newPasswordVisible = !newPasswordVisible }
                                        .padding(end = 12.dp)
                                )
                            },
                            shape = androidx.compose.ui.graphics.RectangleShape
                        )

                        if (error != null) {
                            Spacer(Modifier.height(8.dp))
                            T(error!!, 12, Color.Red)
                        }
                        if (successMessage != null) {
                            Spacer(Modifier.height(8.dp))
                            T(successMessage!!, 12, Color.Green)
                        }

                        Spacer(Modifier.height(24.dp))

                        PBtn(
                            text = if (loading) "RESETTING..." else "RESET PASSWORD",
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (recoveryCode.isBlank() || newPassword.isBlank()) {
                                error = "Please fill in all fields"
                                return@PBtn
                            }
                            loading = true
                            error = null
                            successMessage = null
                            coroutineScope.launch {
                                try {
                                    supabase.auth.verifyEmailOtp(
                                        type = io.github.jan.supabase.auth.OtpType.Email.RECOVERY,
                                        email = email,
                                        token = recoveryCode
                                    )
                                    supabase.auth.updateUser {
                                        password = newPassword
                                    }
                                    isForgotPassword = false
                                    forgotStep = 1
                                    successMessage = null
                                } catch (e: Exception) {
                                    error = e.localizedMessage ?: "Password reset failed"
                                } finally {
                                    loading = false
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Back to Log In",
                        fontFamily = Mono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Pink,
                        modifier = Modifier.clickable { isForgotPassword = false; error = null; successMessage = null }
                    )
                }
                isVerifying -> {
                    OutlinedTextField(
                        value = confirmationCode,
                        onValueChange = { confirmationCode = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { T("6-Digit Confirmation Code") },
                        singleLine = true,
                        shape = androidx.compose.ui.graphics.RectangleShape
                    )

                    if (error != null) {
                        Spacer(Modifier.height(8.dp))
                        T(error!!, 12, Color.Red)
                    }

                    Spacer(Modifier.height(24.dp))

                    PBtn(
                        text = if (loading) "VERIFYING..." else "CONFIRM & LOGIN",
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (confirmationCode.isBlank()) {
                            error = "Please enter the confirmation code"
                            return@PBtn
                        }
                        loading = true
                        error = null
                        coroutineScope.launch {
                            try {
                                supabase.auth.verifyEmailOtp(
                                    type = io.github.jan.supabase.auth.OtpType.Email.SIGNUP,
                                    email = email,
                                    token = confirmationCode
                                )
                                onLoggedIn()
                            } catch (e: Exception) {
                                error = e.localizedMessage ?: "Verification failed"
                            } finally {
                                loading = false
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Back to Sign Up",
                        fontFamily = Mono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Pink,
                        modifier = Modifier.clickable { isVerifying = false; error = null }
                    )
                }
                else -> {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { T("Email") },
                        singleLine = true,
                        shape = androidx.compose.ui.graphics.RectangleShape
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { T("Password") },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            Text(
                                text = if (passwordVisible) "HIDE" else "SHOW",
                                fontFamily = Mono,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Pink,
                                modifier = Modifier
                                    .clickable { passwordVisible = !passwordVisible }
                                    .padding(end = 12.dp)
                            )
                        },
                        shape = androidx.compose.ui.graphics.RectangleShape
                    )

                    if (!isSignUp) {
                        Spacer(Modifier.height(6.dp))
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            Text(
                                text = "Forgot Password?",
                                fontFamily = Mono,
                                fontSize = 11.sp,
                                color = Pink,
                                modifier = Modifier.clickable { isForgotPassword = true; error = null; successMessage = null }
                            )
                        }
                    }

                    if (error != null) {
                        Spacer(Modifier.height(8.dp))
                        T(error!!, 12, Color.Red)
                    }

                    Spacer(Modifier.height(24.dp))

                    PBtn(
                        text = if (loading) "PLEASE WAIT..." else if (isSignUp) "SIGN UP" else "LOG IN",
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (email.isBlank() || password.isBlank()) {
                            error = "Please fill in all fields"
                            return@PBtn
                        }
                        loading = true
                        error = null
                        coroutineScope.launch {
                            try {
                                if (isSignUp) {
                                    supabase.auth.signUpWith(Email) {
                                        this.email = email
                                        this.password = password
                                    }
                                    isVerifying = true
                                } else {
                                    supabase.auth.signInWith(Email) {
                                        this.email = email
                                        this.password = password
                                    }
                                    onLoggedIn()
                                }
                            } catch (e: Exception) {
                                error = e.localizedMessage ?: "Authentication failed"
                            } finally {
                                loading = false
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        T(if (isSignUp) "Already have an account? " else "Don't have an account? ", 12)
                        Text(
                            text = if (isSignUp) "Log In" else "Sign Up",
                            fontFamily = Mono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Pink,
                            modifier = Modifier.clickable { isSignUp = !isSignUp; error = null; isForgotPassword = false }
                        )
                    }
                }
            }
        }
    }
}
