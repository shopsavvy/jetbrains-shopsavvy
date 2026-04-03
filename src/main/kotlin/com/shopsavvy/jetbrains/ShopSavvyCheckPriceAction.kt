package com.shopsavvy.jetbrains

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.ui.Messages

class ShopSavvyCheckPriceAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        val identifier = Messages.showInputDialog(
            e.project,
            "Enter product identifier (barcode, ASIN, URL, or model number):",
            "ShopSavvy: Check Price",
            null
        ) ?: return

        if (identifier.isBlank()) return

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
            val products = client.getOffers(identifier)
            if (products.isEmpty()) {
                Messages.showInfoMessage(e.project, "No product found for \"$identifier\".", "ShopSavvy")
                return
            }

            val product = products[0]
            val offers = product.offers.sortedBy { it.price ?: Double.MAX_VALUE }

            if (offers.isEmpty()) {
                Messages.showInfoMessage(
                    e.project,
                    "${product.title}\n\nNo offers currently available.",
                    "ShopSavvy: Price Check"
                )
                return
            }

            val display = buildString {
                appendLine(product.title)
                appendLine()
                for (offer in offers) {
                    val priceStr = offer.price?.let {
                        val sym = if (offer.currency == "USD") "$" else (offer.currency ?: "")
                        "$sym${"%.2f".format(it)}"
                    } ?: "N/A"
                    appendLine("  ${offer.retailer ?: "Unknown"}: $priceStr (${offer.availability ?: "Unknown"})")
                }
            }

            Messages.showInfoMessage(e.project, display, "ShopSavvy: Price Check")
        } catch (ex: Exception) {
            Messages.showErrorDialog(e.project, "Error: ${ex.message}", "ShopSavvy")
        }
    }
}
