package com.sergit22.registrovideojuegos

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal

/**
 * Bloqueo opcional de la app con huella, con el PIN, patrón o
 * contraseña del móvil como alternativa (BiometricPrompt del
 * sistema, sin dependencias). La preferencia vive en el móvil y por
 * defecto está desactivada: al instalar encima no se pide nada hasta
 * que Sergio lo active desde el menú ⋮.
 */
object AppLock {
    private const val PREFS = "app_lock"
    private const val KEY_ENABLED = "enabled"

    /**
     * Segundos en segundo plano tras los que se vuelve a pedir la
     * huella. Así, volver de un selector del sistema (foto, copia de
     * seguridad) no la pide a cada momento, pero salir con Home y
     * volver pasado un rato sí bloquea.
     */
    const val RELOCK_AFTER_MS = 30_000L

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLED, false)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, enabled)
            .apply()
    }

    /**
     * ¿El móvil puede proteger la app? Hace falta al menos PIN,
     * patrón o contraseña (la huella es el atajo cómodo). Sin eso no
     * se deja activar el bloqueo, para no quedarse fuera.
     */
    fun canProtect(context: Context): Boolean {
        val keyguard = context.getSystemService(KeyguardManager::class.java)
        if (keyguard?.isDeviceSecure != true) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val manager = context.getSystemService(BiometricManager::class.java)
            val result = manager?.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL,
            )
            return result == BiometricManager.BIOMETRIC_SUCCESS
        }
        return true
    }

    /**
     * Pide huella o PIN/patrón del móvil. [onSuccess] solo si la
     * persona se identifica; [onError] con un texto en llano si
     * cancela o algo falla. Nunca deja pasar sin identificarse.
     */
    fun authenticate(
        activity: Activity,
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val prompt = BiometricPrompt.Builder(activity)
                .setTitle(title)
                .setSubtitle(subtitle)
                .apply {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        setAllowedAuthenticators(
                            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                                BiometricManager.Authenticators.DEVICE_CREDENTIAL,
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        setDeviceCredentialAllowed(true)
                    }
                }
                .build()
            prompt.authenticate(
                CancellationSignal(),
                activity.mainExecutor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(
                        result: BiometricPrompt.AuthenticationResult?,
                    ) {
                        onSuccess()
                    }

                    override fun onAuthenticationError(
                        errorCode: Int,
                        errString: CharSequence?,
                    ) {
                        onError(
                            errString?.toString()?.takeIf { it.isNotBlank() }
                                ?: "No se pudo comprobar tu identidad.",
                        )
                    }
                    // onAuthenticationFailed: huella no reconocida; el
                    // propio diálogo del sistema deja reintentar.
                },
            )
        } else {
            // Android 8: confirmación de credencial del sistema. El
            // resultado vuelve por onActivityResult de MainActivity,
            // que guarda los callbacks pendientes.
            val keyguard = activity.getSystemService(KeyguardManager::class.java)
            val intent: Intent? = keyguard?.createConfirmDeviceCredentialIntent(
                title,
                subtitle,
            )
            if (intent == null) {
                onError("Este móvil no tiene PIN, patrón ni huella configurados.")
            } else {
                pendingSuccess = onSuccess
                pendingError = onError
                @Suppress("DEPRECATION")
                activity.startActivityForResult(intent, REQUEST_CONFIRM_CREDENTIAL)
            }
        }
    }

    const val REQUEST_CONFIRM_CREDENTIAL = 4711

    private var pendingSuccess: (() -> Unit)? = null
    private var pendingError: ((String) -> Unit)? = null

    /** Resultado de la confirmación en Android 8 (ver MainActivity). */
    fun onConfirmCredentialResult(resultCode: Int) {
        val success = pendingSuccess
        val error = pendingError
        pendingSuccess = null
        pendingError = null
        if (resultCode == Activity.RESULT_OK) {
            success?.invoke()
        } else {
            error?.invoke("No se pudo comprobar tu identidad.")
        }
    }
}
