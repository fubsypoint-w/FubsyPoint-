package com.example.data.firebase

import android.content.Context
import com.example.R
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.firestoreSettings

/**
 * Configures Firestore offline disk persistence (100 MB LRU cache) and always targets the
 * named database from R.string.firestore_database_id.
 */
object FirestoreProvider {
    @Volatile
    private var persistenceConfigured = false

    fun getDatabase(context: Context): FirebaseFirestore {
        val databaseId = context.getString(R.string.firestore_database_id)
        val db = FirebaseFirestore.getInstance(databaseId)
        if (!persistenceConfigured) {
            synchronized(this) {
                if (!persistenceConfigured) {
                    try {
                        db.firestoreSettings = firestoreSettings {
                            setLocalCacheSettings(
                                PersistentCacheSettings.newBuilder()
                                    .setSizeBytes(100L * 1024L * 1024L)
                                    .build()
                            )
                        }
                    } catch (_: IllegalStateException) {
                        // Firestore instance was already started; existing settings remain active.
                    }
                    persistenceConfigured = true
                }
            }
        }
        return db
    }
}
