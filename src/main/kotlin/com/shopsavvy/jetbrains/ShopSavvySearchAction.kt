package com.shopsavvy.jetbrains

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.ui.Messages

class ShopSavvySearchAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        val query = Messages.showInputDialog(
            e.project,
            "Enter product search query:",
            "ShopSavvy: Search Products",
            null
        ) ?: return

        if (query.isBlank()) return

        val client = ShopSavvySettingsState.getInstance().getClient()
        if (client == null) {
            Messages.showErrorDialog(
                e.project,
                "API key not configured. Go to Settings > Tools > ShopSavvy to set your API key.\n\nGet your API key at shopsavvy.com/data",
                "ShopSavvy"
            )
            return
        }

        try {
            val products = client.searchProducts(query)
            if (products.isEmpty()) {
                Messages.showInfoMessage(e.project, "No products found for \"$query\".", "ShopSavvy")
                return
            }

            val display = products.take(10).mapIndexed { i, p ->
                "${i + 1}. ${p.title}" + (p.brand?.let { " ($it)" } ?: "")
            }.joinToString("\n")

            Messages.showInfoMessage(e.project, display, "ShopSavvy: Search Results")
        } catch (ex: Exception) {
            Messages.showErrorDialog(e.project, "Error: ${ex.message}", "ShopSavvy")
        }
    }
}
