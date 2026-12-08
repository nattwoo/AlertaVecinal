package com.nattwoo.alertavecinal.data.mapper

import com.google.firebase.auth.FirebaseUser
import com.nattwoo.alertavecinal.domain.model.User

fun FirebaseUser.toDomain(): User {
    val mail = email.orEmpty()
    return User(
        uid = uid,
        email = mail,
        displayName = displayName?.takeIf { it.isNotBlank() } ?: mail.substringBefore("@"),
    )
}
