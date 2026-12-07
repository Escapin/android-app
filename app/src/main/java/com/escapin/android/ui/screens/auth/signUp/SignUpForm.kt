package com.escapin.android.ui.screens.auth.signUp

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.escapin.android.R
import com.escapin.android.ui.components.AppButton
import com.escapin.android.ui.components.AppButtonSize
import com.escapin.android.ui.components.AppCheckbox
import com.escapin.android.ui.components.AppTextField
import com.escapin.android.ui.screens.auth.NarrowWidthFraction
import com.escapin.android.ui.theme.AppTheme
import com.escapin.android.ui.theme.Spacing

/** Sign-up fields and actions */
@Composable
fun SignUpForm(
    onSignUp: (username: String, email: String, password: String) -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
) {
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var termsAccepted by rememberSaveable { mutableStateOf(false) }
    var newsLetter by rememberSaveable { mutableStateOf(false) }

    var usernameStep by rememberSaveable { mutableStateOf(false) }
    val submit = { onSignUp(username.trim(), email.trim(), password) }

    val goToUsername = { usernameStep = true }

    BackHandler(enabled = usernameStep) { usernameStep = false }

    val colors = AppTheme.colors
    val typography = AppTheme.typography

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.xl)
                .padding(top = Spacing.m),
        ) {
            Text(
                text = stringResource(R.string.sign_up_title),
                style = typography.displaySmall,
                color = colors.ink,
            )
            Text(
                text = stringResource(R.string.sign_up_subtitle),
                style = typography.bodyLarge,
                color = colors.textSecondary,
            )

            Spacer(Modifier.height(Spacing.m))

            if (usernameStep) {
                AppTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = stringResource(R.string.sign_up_username_label),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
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
                        keyboardActions = KeyboardActions(onDone = { if (termsAccepted) goToUsername() }),
                    )
                }

                Spacer(Modifier.height(Spacing.xs))

                AppCheckbox(
                    checked = termsAccepted,
                    onCheckedChange = { termsAccepted = it },
                    label = stringResource(R.string.sign_up_terms),
                    labelSize = typography.labelSmall,
                    modifier = Modifier.padding(top = Spacing.s),
                )

                AppCheckbox(
                    checked = newsLetter,
                    onCheckedChange = { newsLetter = it },
                    label = stringResource(R.string.sign_up_newsletter),
                    labelSize = typography.labelSmall,
                    modifier = Modifier.padding(top = Spacing.s),
                )
            }
        }

        Spacer(Modifier.height(Spacing.m))

        AppButton(
            text = stringResource(if (usernameStep) R.string.sign_up_submit else R.string.sign_up_next),
            onClick = if (usernameStep) submit else goToUsername,
            modifier = Modifier.fillMaxWidth(NarrowWidthFraction),
            size = AppButtonSize.L,
            enabled = termsAccepted,
            loading = loading,
        )

        Spacer(Modifier.height(Spacing.m))
    }
}

@Preview(showBackground = true, name = "Sign-up form")
@Composable
private fun SignUpFormPreview() {
    AppTheme {
        SignUpForm(
            onSignUp = { _, _, _ -> },
        )
    }
}