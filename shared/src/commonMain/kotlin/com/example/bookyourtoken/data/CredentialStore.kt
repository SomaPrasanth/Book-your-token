package com.example.bookyourtoken.data

import com.russhwolf.settings.Settings

/**
 * Credentials never touch plain storage, logs, or crash reports — only this store and the single
 * login POST to the portal. [settings] must be an encrypted backend: EncryptedSharedPreferences
 * on Android, the Keychain on iOS.
 */
class CredentialStore(private val settings: Settings) {

    fun save(rollNo: String, password: String) {
        val previousRoll = this.rollNo()
        val previousPassword = this.password()
        if (previousRoll != null && previousPassword != null) {
            settings.putString("account_password_$previousRoll", previousPassword)
        }
        val roll = rollNo.trim().uppercase()
        val accounts = accounts().toMutableList()
        if (roll !in accounts) accounts.add(roll)
        settings.putString("accounts", accounts.joinToString("\n"))
        settings.putString("account_password_$roll", password)
        settings.putString(KEY_ROLL, roll)
        settings.putString(KEY_PASSWORD, password)
    }

    fun rollNo(): String? = settings.getStringOrNull(KEY_ROLL)

    fun password(): String? = settings.getStringOrNull(KEY_PASSWORD)

    fun hasCredentials(): Boolean = !rollNo().isNullOrBlank() && !password().isNullOrBlank()

    /** Includes the original single-account sign-in without requiring migration or re-login. */
    fun accounts(): List<String> = (settings.getStringOrNull("accounts")
        ?.split("\n").orEmpty() + listOfNotNull(rollNo())).filter { it.isNotBlank() }.distinct()

    fun switchTo(roll: String): Boolean {
        if (roll !in accounts()) return false
        val password = settings.getStringOrNull("account_password_$roll") ?: return false
        // Save the legacy active account before switching for the first time.
        val oldRoll = rollNo()
        val oldPassword = password()
        if (oldRoll != null && oldPassword != null) save(oldRoll, oldPassword)
        save(roll, password)
        return true
    }

    fun clear() {
        settings.clear()
    }

    private companion object {
        // Same keys as the original Android-only store, so existing sign-ins keep working.
        const val KEY_ROLL = "roll_no"
        const val KEY_PASSWORD = "password"
    }
}
