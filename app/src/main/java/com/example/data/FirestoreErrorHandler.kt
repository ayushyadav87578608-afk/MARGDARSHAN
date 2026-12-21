package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

enum class OperationType {
    CREATE, UPDATE, DELETE, LIST, GET, WRITE
}

fun handleFirestoreError(
    error: Exception,
    operationType: OperationType,
    path: String
) {
    val auth = Firebase.auth
    val user = auth.currentUser
    val payload = mapOf(
        "error" to (error.message ?: "Unknown Firestore error"),
        "operationType" to operationType.name,
        "path" to path,
        "uid" to (user?.uid ?: "unauthenticated"),
        "email" to (user?.email ?: "none")
    )
    Log.e("FirestoreError", "Firestore Failure: $payload", error)
}
