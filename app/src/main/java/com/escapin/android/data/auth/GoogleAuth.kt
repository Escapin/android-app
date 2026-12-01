package com.escapin.android.data.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException

sealed interface GoogleSignInResult {
    /** [idToken] est à envoyer au backend, qui le vérifie avant de créer la session. */
    data class Success(val idToken: String, val email: String, val displayName: String?) : GoogleSignInResult

    /** L'utilisateur a fermé le sélecteur de compte. */
    data object Cancelled : GoogleSignInResult

    data class Error(val message: String) : GoogleSignInResult
}

/**
 * Ouvre le sélecteur de compte Google (Credential Manager) et renvoie le compte choisi.
 *
 * @param context doit être une Activity : Credential Manager y affiche sa bottom sheet.
 * @param webClientId ID client OAuth de type « Application Web » (Google Cloud Console), pas
 *   celui de type Android.
 */
suspend fun signInWithGoogle(context: Context, webClientId: String): GoogleSignInResult {
    // GetSignInWithGoogleOption = flux du bouton « Se connecter avec Google » : propose tous les
    // comptes de l'appareil, pas seulement ceux déjà autorisés.
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(GetSignInWithGoogleOption.Builder(serverClientId = webClientId).build())
        .build()

    return try {
        val credential = CredentialManager.create(context).getCredential(context, request).credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val google = GoogleIdTokenCredential.createFrom(credential.data)
            GoogleSignInResult.Success(idToken = google.idToken, email = google.id, displayName = google.displayName)
        } else {
            GoogleSignInResult.Error("Type de credential inattendu : ${credential.type}")
        }
    } catch (_: GetCredentialCancellationException) {
        GoogleSignInResult.Cancelled
    } catch (e: GetCredentialException) {
        GoogleSignInResult.Error(e.message ?: e.type)
    } catch (e: GoogleIdTokenParsingException) {
        GoogleSignInResult.Error(e.message ?: "Token Google illisible")
    }
}
