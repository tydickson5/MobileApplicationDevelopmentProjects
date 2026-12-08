package edu.virginia.cs4720.caravyn.Auth.Views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.virginia.cs4720.caravyn.Auth.viewModels.AuthUiState
import edu.virginia.cs4720.caravyn.Auth.viewModels.AuthViewModel
import edu.virginia.cs4720.caravyn.connections.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus

private val FieldShape = RoundedCornerShape(16.dp)

@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    onNavigateToSignup: () -> Unit,
    vm: AuthViewModel = viewModel()
) {
    val emailState = rememberTextFieldState()
    val passwordState = rememberTextFieldState()

    val state by vm.state.collectAsStateWithLifecycle()
    val status by supabase.auth.sessionStatus.collectAsStateWithLifecycle()

    val error = (state as? AuthUiState.Error)?.message
    val loading = state is AuthUiState.Loading

    //runs coroutine to check for authentication status
    LaunchedEffect(status) {
        if (status is SessionStatus.Authenticated) {
            vm.onAuthenticated()
            onLoggedIn()
        }
    }

    val submit = {
        vm.login(
            emailState.text.toString().trim().lowercase(),
            passwordState.text.toString()
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Login",
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center
            )

            OutlinedTextField(
                state = emailState,
                modifier = Modifier.fillMaxWidth(),
                shape = FieldShape,
                lineLimits = TextFieldLineLimits.SingleLine,
                isError = error != null,
                label = { Text("Email") },
                placeholder = { Text("Enter your email") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )
            )

            OutlinedSecureTextField(
                state = passwordState,
                modifier = Modifier.fillMaxWidth(),
                shape = FieldShape,
                isError = error != null,
                label = { Text("Password") },
                placeholder = { Text("Enter your password") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                onKeyboardAction = KeyboardActionHandler { submit() }
            )

            Button(
                onClick = { submit() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !loading,
                shape = FieldShape
            ) {
                Text("Login")
            }

            OutlinedButton(
                onClick = { vm.signInWithGoogle() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = FieldShape
            ) {
                Text("Sign in with Google")
            }

            when (val s = state) {
                AuthUiState.Loading -> CircularProgressIndicator()
                is AuthUiState.Error -> Text(
                    text = s.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
                else -> {}
            }

            TextButton(onClick = onNavigateToSignup) {
                Text("Don't have an account? Sign up")
            }
        }
    }
}