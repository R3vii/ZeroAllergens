package com.example.zeroallergens

import com.google.firebase.auth.FirebaseUser

/**
 * Zestaw konfiguracji i uprawnień administracyjnych.
 * Konto administratora jest ograniczone wyłącznie do adresu e-mail poniżej.
 */
object AdminConfig {
    const val ADMIN_EMAIL = "revi.pingwin23@gmail.com"
}

/**
 * Rozszerzenie określające, czy zalogowany użytkownik jest administratorem.
 * Zwraca true tylko dla konta z adresem e-mail ADMIN_EMAIL.
 */
val FirebaseUser?.isAdmin: Boolean
    get() = this?.email?.lowercase() == AdminConfig.ADMIN_EMAIL
