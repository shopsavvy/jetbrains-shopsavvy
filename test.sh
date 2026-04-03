#!/bin/bash
set -e

echo "=== jetbrains-shopsavvy structural tests ==="

PASS=0
FAIL=0

assert_file() {
  if [ -f "$1" ]; then
    echo "  PASS: $1 exists"
    PASS=$((PASS + 1))
  else
    echo "  FAIL: $1 missing"
    FAIL=$((FAIL + 1))
  fi
}

assert_contains() {
  if grep -q "$2" "$1" 2>/dev/null; then
    echo "  PASS: $1 contains '$2'"
    PASS=$((PASS + 1))
  else
    echo "  FAIL: $1 does not contain '$2'"
    FAIL=$((FAIL + 1))
  fi
}

assert_not_contains() {
  if grep -qi "$2" "$1" 2>/dev/null; then
    echo "  FAIL: $1 should not contain '$2'"
    FAIL=$((FAIL + 1))
  else
    echo "  PASS: $1 does not contain '$2'"
    PASS=$((PASS + 1))
  fi
}

echo ""
echo "--- Required files ---"
assert_file "build.gradle.kts"
assert_file "src/main/resources/META-INF/plugin.xml"
assert_file "src/main/kotlin/com/shopsavvy/jetbrains/ShopSavvyToolWindowFactory.kt"
assert_file "src/main/kotlin/com/shopsavvy/jetbrains/ShopSavvySearchAction.kt"
assert_file "src/main/kotlin/com/shopsavvy/jetbrains/ShopSavvyCheckPriceAction.kt"
assert_file "src/main/kotlin/com/shopsavvy/jetbrains/ShopSavvySettingsConfigurable.kt"
assert_file "src/main/kotlin/com/shopsavvy/jetbrains/ShopSavvySettingsState.kt"
assert_file "src/main/kotlin/com/shopsavvy/jetbrains/ShopSavvyClient.kt"
assert_file "README.md"
assert_file "LICENSE"
assert_file ".gitignore"

echo ""
echo "--- build.gradle.kts ---"
assert_contains "build.gradle.kts" 'org.jetbrains.intellij'
assert_contains "build.gradle.kts" 'org.jetbrains.kotlin.jvm'
assert_contains "build.gradle.kts" 'okhttp'

echo ""
echo "--- plugin.xml ---"
assert_contains "src/main/resources/META-INF/plugin.xml" 'com.shopsavvy.jetbrains'
assert_contains "src/main/resources/META-INF/plugin.xml" 'ShopSavvyToolWindowFactory'
assert_contains "src/main/resources/META-INF/plugin.xml" 'ShopSavvySearchAction'
assert_contains "src/main/resources/META-INF/plugin.xml" 'ShopSavvySettingsConfigurable'
assert_contains "src/main/resources/META-INF/plugin.xml" 'com.intellij.modules.platform'

echo ""
echo "--- ShopSavvyToolWindowFactory.kt ---"
assert_contains "src/main/kotlin/com/shopsavvy/jetbrains/ShopSavvyToolWindowFactory.kt" 'ToolWindowFactory'
assert_contains "src/main/kotlin/com/shopsavvy/jetbrains/ShopSavvyToolWindowFactory.kt" 'searchProducts'
assert_contains "src/main/kotlin/com/shopsavvy/jetbrains/ShopSavvyToolWindowFactory.kt" 'getOffers'

echo ""
echo "--- ShopSavvySearchAction.kt ---"
assert_contains "src/main/kotlin/com/shopsavvy/jetbrains/ShopSavvySearchAction.kt" 'AnAction'
assert_contains "src/main/kotlin/com/shopsavvy/jetbrains/ShopSavvySearchAction.kt" 'Search Products'

echo ""
echo "--- ShopSavvyCheckPriceAction.kt ---"
assert_contains "src/main/kotlin/com/shopsavvy/jetbrains/ShopSavvyCheckPriceAction.kt" 'AnAction'
assert_contains "src/main/kotlin/com/shopsavvy/jetbrains/ShopSavvyCheckPriceAction.kt" 'Check Price'

echo ""
echo "--- ShopSavvySettingsConfigurable.kt ---"
assert_contains "src/main/kotlin/com/shopsavvy/jetbrains/ShopSavvySettingsConfigurable.kt" 'Configurable'
assert_contains "src/main/kotlin/com/shopsavvy/jetbrains/ShopSavvySettingsConfigurable.kt" 'apiKey'
assert_contains "src/main/kotlin/com/shopsavvy/jetbrains/ShopSavvySettingsConfigurable.kt" 'shopsavvy.com/data'

echo ""
echo "--- ShopSavvySettingsState.kt ---"
assert_contains "src/main/kotlin/com/shopsavvy/jetbrains/ShopSavvySettingsState.kt" 'PasswordSafe'
assert_contains "src/main/kotlin/com/shopsavvy/jetbrains/ShopSavvySettingsState.kt" 'apiKey'

echo ""
echo "--- ShopSavvyClient.kt ---"
assert_contains "src/main/kotlin/com/shopsavvy/jetbrains/ShopSavvyClient.kt" 'searchProducts'
assert_contains "src/main/kotlin/com/shopsavvy/jetbrains/ShopSavvyClient.kt" 'getOffers'
assert_contains "src/main/kotlin/com/shopsavvy/jetbrains/ShopSavvyClient.kt" 'api.shopsavvy.com'

echo ""
echo "--- README.md (no pricing language) ---"
assert_not_contains "README.md" 'credit'
assert_not_contains "README.md" 'pricing'
assert_not_contains "README.md" '\$[0-9]'
assert_not_contains "README.md" 'per month'
assert_not_contains "README.md" 'plan'

echo ""
echo "--- LICENSE ---"
assert_contains "LICENSE" 'MIT License'
assert_contains "LICENSE" 'Monolith Technologies'

echo ""
echo "=== Results: $PASS passed, $FAIL failed ==="
if [ "$FAIL" -gt 0 ]; then
  exit 1
fi
echo "All tests passed!"
