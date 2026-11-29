package com.escapin.android.ui.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.escapin.android.R
import com.escapin.android.ui.components.AppAvatar
import com.escapin.android.ui.components.AppAvatarSize
import com.escapin.android.ui.components.AppButton
import com.escapin.android.ui.components.AppButtonSize
import com.escapin.android.ui.components.AppButtonVariant
import com.escapin.android.ui.components.AppChip
import com.escapin.android.ui.components.AppChipVariant
import com.escapin.android.ui.components.AppTextField
import com.escapin.android.ui.theme.AppTheme
import com.escapin.android.ui.theme.Spacing
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val FAKE_LOADING_MS = 2_000L

/**
 * Écran de démo TEMPORAIRE pour essayer les composants de base en vrai sur un appareil
 * (focus, saisie, ripple, TalkBack…). L'état vit ici : c'est l'appelant qui le possède, comme
 * le fera un vrai écran. À retirer de MainActivity quand les premiers écrans arrivent.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ComponentsShowcase(modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var memory by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var filters by remember { mutableStateOf(setOf("Mes Pins")) }
    var visibility by remember { mutableStateOf("Amis") }
    var name by remember { mutableStateOf("Tamara Andorine") }

    val emailError = submitted && !email.contains("@")
    val passwordError = submitted && password.length < 8

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.screen),
        verticalArrangement = Arrangement.spacedBy(Spacing.m),
    ) {
        Text("Composants de base", style = AppTheme.typography.displaySmall, color = AppTheme.colors.ink)

        SectionTitle("AppTextField")
        AppTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth(),
            label = "Email",
            placeholder = "jules@escapin.be",
            isError = emailError,
            errorMessage = "Adresse email invalide",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        )
        AppTextField(
            value = password,
            onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth(),
            label = "Mot de passe",
            isPassword = true,
            isError = passwordError,
            errorMessage = "8 caractères minimum",
        )
        AppTextField(
            value = memory,
            onValueChange = { memory = it },
            modifier = Modifier.fillMaxWidth(),
            label = "Ton souvenir",
            placeholder = "Raconte ce moment…",
            singleLine = false,
            minLines = 3,
        )
        AppTextField(value = "Désactivé", onValueChange = {}, label = "Champ", enabled = false)

        SectionTitle("AppButton")
        AppButton(
            text = "Se connecter",
            onClick = {
                submitted = true
                if (!emailError && !passwordError) {
                    scope.launch {
                        loading = true
                        delay(FAKE_LOADING_MS)
                        loading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            size = AppButtonSize.L,
            loading = loading,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
            AppButton(text = "Refuser", onClick = {}, variant = AppButtonVariant.Secondary)
            AppButton(text = "Accepter", onClick = {})
            AppButton(text = "Off", onClick = {}, enabled = false)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
            AppButton(
                text = "Modifier",
                onClick = {},
                variant = AppButtonVariant.Secondary,
                size = AppButtonSize.S,
                leadingIcon = painterResource(R.drawable.ic_pencil),
            )
            AppButton(
                text = "Partager",
                onClick = {},
                variant = AppButtonVariant.Secondary,
                size = AppButtonSize.S,
                leadingIcon = painterResource(R.drawable.ic_share),
            )
            AppButton(text = "Déplacer", onClick = {}, variant = AppButtonVariant.White, size = AppButtonSize.S)
        }

        SectionTitle("AppChip")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
            listOf(
                "Mes Pins" to AppTheme.colors.pinMine,
                "Amis" to AppTheme.colors.pinFriends,
                "Custom" to AppTheme.colors.pinCustom,
            ).forEach { (label, dot) ->
                AppChip(
                    text = label,
                    variant = AppChipVariant.Filter,
                    selected = label in filters,
                    onClick = { filters = if (label in filters) filters - label else filters + label },
                    dotColor = dot,
                )
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
            listOf("Amis", "Moi seul", "Public").forEach { option ->
                AppChip(
                    text = option,
                    variant = AppChipVariant.Choice,
                    selected = option == visibility,
                    onClick = { visibility = option },
                )
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
            AppChip("12 août 2026", AppChipVariant.Info)
            AppChip("Avec Carine Lecomte", AppChipVariant.Info)
            AppChip("+5", AppChipVariant.Info)
        }

        SectionTitle("AppAvatar")
        AppTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth(),
            label = "Nom (initiales + couleur en direct)",
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppAvatarSize.entries.forEach { size -> AppAvatar(name = name, size = size) }
            AppAvatar(name = name, size = AppAvatarSize.Xl, bordered = true)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = AppTheme.typography.titleLarge, color = AppTheme.colors.ink)
}

@Preview(showBackground = true, heightDp = 1600)
@Composable
private fun ComponentsShowcasePreview() {
    AppTheme { ComponentsShowcase() }
}
