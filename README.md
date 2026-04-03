# ShopSavvy for JetBrains

Product price comparison and tracking inside your [JetBrains IDE](https://www.jetbrains.com). Works with IntelliJ IDEA, WebStorm, PyCharm, GoLand, Rider, and all other JetBrains IDEs. Search products, check prices, and view offers sorted by price — all without leaving your editor.

## Features

### Tool Window

A dedicated ShopSavvy tool window in the right sidebar:

- Search products by keyword
- Browse results in a table with product name, brand, and identifier
- Select a product to load its offers sorted by price
- View retailer name, price, and availability for each offer

### Actions

Access from **Tools > ShopSavvy** or search in the action palette (`Ctrl+Shift+A` / `Cmd+Shift+A`):

- **ShopSavvy: Search Products** — Search by keyword and view results in a dialog
- **ShopSavvy: Check Price** — Enter a barcode, ASIN, URL, or model number to see current offers

### Settings

API key is stored securely using the IDE credential store. Configure it in **Settings > Tools > ShopSavvy**.

Get your API key at [shopsavvy.com/data](https://shopsavvy.com/data).

## Installation

### From JetBrains Marketplace

1. Open **Settings > Plugins > Marketplace**
2. Search for **ShopSavvy**
3. Click **Install**

### Manual Installation

1. Download the `.zip` from the [latest release](https://github.com/shopsavvy/jetbrains-shopsavvy/releases)
2. Open **Settings > Plugins > Install Plugin from Disk...**
3. Select the downloaded `.zip`

## Building from Source

```bash
./gradlew buildPlugin
```

The plugin `.zip` will be in `build/distributions/`.

## Development

```bash
# Run a sandboxed IDE with the plugin loaded
./gradlew runIde

# Build the plugin
./gradlew buildPlugin
```

## License

MIT - see [LICENSE](LICENSE) for details.
