package com.shopsavvy.jetbrains

import com.intellij.openapi.options.Configurable
import com.intellij.openapi.ui.Messages
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBPasswordField
import com.intellij.util.ui.FormBuilder
import javax.swing.JComponent
import javax.swing.JPanel

class ShopSavvySettingsConfigurable : Configurable {

    private var panel: JPanel? = null
    private var apiKeyField: JBPasswordField? = null

    override fun getDisplayName(): String = "ShopSavvy"

    override fun createComponent(): JComponent {
        apiKeyField = JBPasswordField()

        panel = FormBuilder.createFormBuilder()
            .addLabeledComponent(JBLabel("API Key:"), apiKeyField!!, 1, false)
            .addComponentFillVertically(JBLabel("Get your API key at shopsavvy.com/data"), 0)
            .panel

        return panel!!
    }

    override fun isModified(): Boolean {
        val stored = ShopSavvySettingsState.getInstance().apiKey
        val current = String(apiKeyField?.password ?: charArrayOf())
        return stored != current
    }

    override fun apply() {
        val key = String(apiKeyField?.password ?: charArrayOf())
        ShopSavvySettingsState.getInstance().apiKey = key

        if (key.isNotBlank()) {
            Messages.showInfoMessage("API key saved. ShopSavvy is ready to use.", "ShopSavvy")
        }
    }

    override fun reset() {
        apiKeyField?.text = ShopSavvySettingsState.getInstance().apiKey
    }

    override fun disposeUIResources() {
        panel = null
        apiKeyField = null
    }
}
