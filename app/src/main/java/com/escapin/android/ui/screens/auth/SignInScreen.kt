package com.escapin.android.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.escapin.android.R
import com.escapin.android.ui.components.AppButton
import com.escapin.android.ui.components.AppButtonSize
import com.escapin.android.ui.components.AppSegmentedControl
import com.escapin.android.ui.components.AppTextField
import com.escapin.android.ui.theme.AppTheme
import com.escapin.android.ui.theme.Spacing

// Largeur du toggle et du bouton « Se connecter » dans la maquette (~60 % de l'écran).
private const val NarrowWidthFraction = 0.6f

/**
 * Écran de connexion (maquette « Connexion »).
 *
 * Garde seulement la saisie email / mot de passe ; tout le reste (appel réseau, navigation) est
 * remonté via les callbacks.
 *
 * @param onSignUp appelé par l'onglet « Inscription » et par le lien « S'inscrire ».
 * @param loading affiche le spinner dans « Se connecter » pendant la requête.
 */
@Composable
fun SignInScreen(
    onSignIn: (email: String, password: String) -> Unit,
    onForgotPassword: () -> Unit,
    onSignUp: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onGitHubSignIn: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val submit = { onSignIn(email.trim(), password) }

    val colors = AppTheme.colors
    val typography = AppTheme.typography

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.backgroundWarm)
            .imePadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AuthHeader()

        AppSegmentedControl(
            options = listOf(stringResource(R.string.auth_tab_sign_in), stringResource(R.string.auth_tab_sign_up)),
            selectedIndex = 0,
            onSelect = { if (it == 1) onSignUp() },
            modifier = Modifier.fillMaxWidth(NarrowWidthFraction),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.xl)
                .padding(top = Spacing.xl),
        ) {
            Text(
                text = stringResource(R.string.sign_in_title),
                style = typography.displaySmall,
                color = colors.ink,
            )
            Text(
                text = stringResource(R.string.sign_in_subtitle),
                style = typography.bodyLarge,
                color = colors.textSecondary,
            )

            Spacer(Modifier.height(Spacing.l))

            Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
                AppTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = stringResource(R.string.auth_email_label),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                )
                AppTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = stringResource(R.string.auth_password_label),
                    isPassword = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                )
            }

            Text(
                text = stringResource(R.string.sign_in_forgot_password),
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable(role = Role.Button, onClick = onForgotPassword)
                    .padding(vertical = Spacing.s),
                style = typography.titleMedium,
                color = colors.primary,
            )
        }

        Spacer(Modifier.height(Spacing.l))

        AppButton(
            text = stringResource(R.string.sign_in_submit),
            onClick = submit,
            modifier = Modifier.fillMaxWidth(NarrowWidthFraction),
            size = AppButtonSize.L,
            loading = loading,
        )

        OrDivider(
            modifier = Modifier
                .padding(horizontal = Spacing.xl)
                .padding(top = Spacing.m, bottom = Spacing.m),
        )

        SocialSignInButtons(
            onGoogleClick = onGoogleSignIn,
            onGitHubClick = onGitHubSignIn,
            modifier = Modifier.padding(horizontal = Spacing.xl),
        )

        Row(
            modifier = Modifier.padding(vertical = Spacing.xl),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            Text(
                text = stringResource(R.string.sign_in_no_account),
                style = typography.labelLarge,
                color = colors.ink,
            )
            Text(
                text = stringResource(R.string.sign_in_sign_up),
                modifier = Modifier.clickable(role = Role.Button, onClick = onSignUp),
                style = typography.labelLarge,
                color = colors.primary,
            )
        }
    }
}

// ─── Previews ───────────────────────────────────────────────

@Preview(showBackground = true, showSystemUi = true, name = "Connexion")
@Composable
private fun SignInScreenPreview() {
    AppTheme {
        SignInScreen(
            onSignIn = { _, _ -> },
            onForgotPassword = {},
            onSignUp = {},
            onGoogleSignIn = {},
            onGitHubSignIn = {},
        )
    }
}
