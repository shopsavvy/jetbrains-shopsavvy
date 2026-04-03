package com.shopsavvy.jetbrains

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.components.JBTextField
import com.intellij.ui.content.ContentFactory
import com.intellij.ui.table.JBTable
import java.awt.BorderLayout
import java.awt.FlowLayout
import javax.swing.*
import javax.swing.table.DefaultTableModel

class ShopSavvyToolWindowFactory : ToolWindowFactory {

    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val panel = JPanel(BorderLayout())

        // Search bar
        val searchPanel = JPanel(FlowLayout(FlowLayout.LEFT))
        val searchField = JBTextField(20)
        val searchButton = JButton("Search")
        searchPanel.add(JBLabel("Search: "))
        searchPanel.add(searchField)
        searchPanel.add(searchButton)
        panel.add(searchPanel, BorderLayout.NORTH)

        // Results table
        val tableModel = DefaultTableModel(arrayOf("Product", "Brand", "Identifier"), 0)
        val table = JBTable(tableModel)
        panel.add(JBScrollPane(table), BorderLayout.CENTER)

        // Offers panel
        val offersModel = DefaultTableModel(arrayOf("Retailer", "Price", "Availability"), 0)
        val offersTable = JBTable(offersModel)
        val offersPanel = JPanel(BorderLayout())
        offersPanel.add(JBLabel("  Offers:"), BorderLayout.NORTH)
        offersPanel.add(JBScrollPane(offersTable), BorderLayout.CENTER)

        val splitPane = JSplitPane(JSplitPane.VERTICAL_SPLIT, JBScrollPane(table), offersPanel)
        splitPane.resizeWeight = 0.5
        panel.add(splitPane, BorderLayout.CENTER)

        // Status bar
        val statusLabel = JBLabel(" ")
        panel.add(statusLabel, BorderLayout.SOUTH)

        // Search action
        val searchAction = {
            val query = searchField.text.trim()
            if (query.isNotEmpty()) {
                statusLabel.text = "Searching..."
                tableModel.rowCount = 0
                offersModel.rowCount = 0

                SwingUtilities.invokeLater {
                    Thread {
                        try {
                            val client = ShopSavvySettingsState.getInstance().getClient()
                            if (client == null) {
                                SwingUtilities.invokeLater {
                                    statusLabel.text = "API key not configured. Go to Settings > Tools > ShopSavvy."
                                }
                                return@Thread
                            }

                            val products = client.searchProducts(query)
                            SwingUtilities.invokeLater {
                                for (product in products) {
                                    tableModel.addRow(arrayOf(
                                        product.title,
                                        product.brand ?: "",
                                        product.shopsavvy
                                    ))
                                }
                                statusLabel.text = "${products.size} products found"
                            }
                        } catch (e: Exception) {
                            SwingUtilities.invokeLater {
                                statusLabel.text = "Error: ${e.message}"
                            }
                        }
                    }.start()
                }
            }
        }

        searchButton.addActionListener { searchAction() }
        searchField.addActionListener { searchAction() }

        // Row selection to load offers
        table.selectionModel.addListSelectionListener { e ->
            if (!e.valueIsAdjusting && table.selectedRow >= 0) {
                val identifier = tableModel.getValueAt(table.selectedRow, 2) as String
                offersModel.rowCount = 0

                Thread {
                    try {
                        val client = ShopSavvySettingsState.getInstance().getClient()
                            ?: return@Thread
                        val products = client.getOffers(identifier)
                        val offers = products.firstOrNull()?.offers ?: emptyList()
                        val sorted = offers.sortedBy { it.price ?: Double.MAX_VALUE }

                        SwingUtilities.invokeLater {
                            for (offer in sorted) {
                                val priceStr = offer.price?.let {
                                    val sym = if (offer.currency == "USD") "$" else (offer.currency ?: "")
                                    "$sym${"%.2f".format(it)}"
                                } ?: "N/A"
                                offersModel.addRow(arrayOf(
                                    offer.retailer ?: "Unknown",
                                    priceStr,
                                    offer.availability ?: "Unknown"
                                ))
                            }
                            statusLabel.text = "${sorted.size} offers loaded"
                        }
                    } catch (ex: Exception) {
                        SwingUtilities.invokeLater {
                            statusLabel.text = "Error loading offers: ${ex.message}"
                        }
                    }
                }.start()
            }
        }

        val content = ContentFactory.getInstance().createContent(panel, "Search", false)
        toolWindow.contentManager.addContent(content)
    }
}
