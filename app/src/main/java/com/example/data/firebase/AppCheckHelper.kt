package com.example.data.firebase

import android.content.Context
import android.content.Intent
import com.example.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.app
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

/**
 * Configures Firebase App Check before any ViewModel or Firebase network operation executes.
 * Debug builds support deterministic test-suite debug token injection via Intent extra
 * ("FIREBASE_APPCHECK_DEBUG_TOKEN") written synchronously via commit().
 */
fun configureAppCheck(context: Context, intent: Intent?) {
    FirebaseApp.initializeApp(context)
    if (BuildConfig.DEBUG) {
        intent?.getStringExtra("FIREBASE_APPCHECK_DEBUG_TOKEN")
            ?.takeIf { it.isNotBlank() }
            ?.let { token ->
                val persistenceKey = Firebase.app.persistenceKey
                context.getSharedPreferences(
                    "com.google.firebase.appcheck.debug.store.$persistenceKey",
                    Context.MODE_PRIVATE,
                ).edit()
                    .putString("com.google.firebase.appcheck.debug.DEBUG_SECRET", token)
                    .commit()
            }
        Firebase.appCheck.installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance(),
        )
    } else {
        val siteKeyRes = context.resources.getIdentifier(
            "recaptcha_site_key",
            "string",
            context.packageName,
        )
        val siteKey = if (siteKeyRes != 0) context.getString(siteKeyRes) else ""
        if (siteKey.isNotBlank()) {
            Firebase.appCheck.installAppCheckProviderFactory(
                RecaptchaAppCheckProviderFactory.getInstance(siteKey),
            )
        }
    }
}
