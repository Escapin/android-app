package com.escapin.android.data.auth

import android.content.Context
import android.net.Uri
import android.util.Base64
import androidx.browser.customtabs.CustomTabsIntent
import java.security.MessageDigest
import java.security.SecureRandom

sealed interface GitHubSignInResult {
    /**
     * À envoyer au backend, qui échange [code] + [codeVerifier] contre un token sur
     * `https://github.com/login/oauth/access_token` (avec le client secret, qui ne doit jamais être
     * dans l'app).
     */
    data class Success(val code: String, val codeVerifier: String) : GitHubSignInResult

    data class Error(val message: String) : GitHubSignInResult
}

/**
 * Connexion GitHub (OAuth « authorization code » + PKCE) côté app : ouvre la page GitHub dans un
 * Custom Tab, puis lit le code renvoyé sur [REDIRECT_URI] (intent-filter de MainActivity).
 *
 * Ne dépend pas des Google Play services : fonctionne sur Android 7 tant que le navigateur est
 * assez récent pour github.com.
 */
object GitHubAuth {
    /** Doit être identique à l'« Authorization callback URL » de l'OAuth App GitHub. */
    const val REDIRECT_URI = "escapin://auth/github"

    private const val AUTHORIZE_URL = "https://github.com/login/oauth/authorize"
    private const val SCOPES = "read:user user:email"

    // En mémoire : perdu si Android tue l'app pendant que l'utilisateur est sur GitHub, il suffit
    // alors de recommencer. Suffisant tant qu'il n'y a pas de stockage de session.
    private var pending: PendingRequest? = null

    private data class PendingRequest(val state: String, val codeVerifier: String)

    fun startSignIn(context: Context, clientId: String) {
        val request = PendingRequest(state = randomUrlSafe(16), codeVerifier = randomUrlSafe(32))
        pending = request

        val uri = Uri.parse(AUTHORIZE_URL).buildUpon()
            .appendQueryParameter("client_id", clientId)
            .appendQueryParameter("redirect_uri", REDIRECT_URI)
            .appendQueryParameter("scope", SCOPES)
            .appendQueryParameter("state", request.state)
            .appendQueryParameter("code_challenge", codeChallenge(request.codeVerifier))
            .appendQueryParameter("code_challenge_method", "S256")
            .build()
        CustomTabsIntent.Builder().build().launchUrl(context, uri)
    }

    /** `null` si [uri] n'est pas un retour GitHub (ex. lancement normal de l'app). */
    fun handleRedirect(uri: Uri?): GitHubSignInResult? {
        if (uri == null || !uri.toString().startsWith(REDIRECT_URI)) return null
        val request = pending ?: return GitHubSignInResult.Error("Aucune connexion GitHub en cours")
        pending = null

        uri.getQueryParameter("error")?.let { error ->
            return GitHubSignInResult.Error(uri.getQueryParameter("error_description") ?: error)
        }
        // Le state protège contre un lien escapin://auth/github forgé par une autre app ou un site.
        if (uri.getQueryParameter("state") != request.state) {
            return GitHubSignInResult.Error("State invalide")
        }
        val code = uri.getQueryParameter("code") ?: return GitHubSignInResult.Error("Code manquant")
        return GitHubSignInResult.Success(code = code, codeVerifier = request.codeVerifier)
    }

    private fun randomUrlSafe(byteCount: Int): String =
        ByteArray(byteCount).also { SecureRandom().nextBytes(it) }.toBase64Url()

    private fun codeChallenge(verifier: String): String =
        MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII)).toBase64Url()

    // java.util.Base64 n'existe qu'à partir de l'API 26, d'où android.util.Base64 (minSdk 24).
    private fun ByteArray.toBase64Url(): String =
        Base64.encodeToString(this, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
}
