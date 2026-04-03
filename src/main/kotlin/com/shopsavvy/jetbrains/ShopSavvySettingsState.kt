package com.shopsavvy.jetbrains

import com.intellij.credentialStore.CredentialAttributes
import com.intellij.credentialStore.Credentials
import com.intellij.credentialStore.generateServiceName
import com.intellij.ide.passwordSafe.PasswordSafe
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service

@Service(Service.Level.APP)
class ShopSavvySettingsState {

    companion object {
        private const val CREDENTIAL_KEY = "ShopSavvy API Key"

        fun getInstance(): ShopSavvySettingsState =
            ApplicationManager.getApplication().service()

        private fun credentialAttributes(): CredentialAttributes =
            CredentialAttributes(generateServiceName("ShopSavvy", CREDENTIAL_KEY))
    }

    var apiKey: String
        get() {
            val credentials = PasswordSafe.instance.get(credentialAttributes())
            return credentials?.getPasswordAsString() ?: ""
        }
        set(value) {
            val credentials = Credentials(CREDENTIAL_KEY, value)
            PasswordSafe.instance.set(credentialAttributes(), credentials)
        }

    fun getClient(): ShopSavvyClient? {
        val key = apiKey
        return if (key.isNotBlank()) ShopSavvyClient(key) else null
    }
}
