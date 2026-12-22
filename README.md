# charcoal-android  ― PIXIV Design System

## Usage
### Android View

```xml
<TextView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="Hello"
    android:textAppearance="@style/TextAppearance.Charcoal.Regular.20"
    android:textColor="?attr/colorCharcoalText1" />

<Button
    style="@style/Widget.Charcoal.Button.Default.M"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="OK" />
```

### Jetpack Compose (Material 3)

`CharcoalM3Theme` を適用すると、素の Material 3 コンポーネントが Charcoal の配色・文字スタイルで描かれる。
ColorScheme / Typography で表現できない差分は `CharcoalXxxDefaults` を渡して補う。

```kotlin
CharcoalM3Theme {
    Surface {
        Column {
            Text(
                text = "Hello",
                color = CharcoalTheme.colorToken.text1,
                style = CharcoalTheme.typography.bold14,
            )

            Checkbox(
                checked = checked,
                onCheckedChange = { checked = it },
                colors = CharcoalCheckboxDefaults.colors(),
            )

            // M3 コンポーネントで表現できないものは Charcoal の専用コンポーネントを提供する
            CharcoalButton(
                onClick = { },
                colors = CharcoalButtonDefaults.primaryButtonColors(),
            ) {
                Text("OK")
            }
        }
    }
}
```

- タイポグラフィは M3 のロールにも割り当てているため、`style` を省略してもロールに応じた
  Charcoal のスタイルが当たる。ロールで表現できないものは配色と同じく Defaults や専用
  コンポーネント側で供給する（例: `CharcoalButton` のラベルは bold14 固定）
- `CharcoalM3Theme` と Material 2 版の `CharcoalTheme` は排他。どちらか一方だけを適用する
- Compose の依存は利用側で宣言する（Compose BOM と `androidx.compose.material3`）
- 全コンポーネントの実装例は `catalog` の Compose Catalog (Material 3) で確認できる

### Jetpack Compose (Material 2)

`CharcoalTheme` を適用すると、Charcoal のカラートークンとタイポグラフィが CompositionLocal で供給される。
Charcoal 固有の見た目が必要なものだけ Charcoal の専用コンポーネントを用意している。

```kotlin
CharcoalTheme {
    Surface {
        Column {
            Text(
                text = "Hello",
                color = CharcoalTheme.colorToken.text1,
                style = CharcoalTheme.typography.regular16,
            )

            CharcoalRadioButton(
                selected = selected,
                onClick = { selected = true },
            )

            CharcoalDivider()
        }
    }
}
```

Material 3 版への移行を進めているため、新規は Material 3 版を推奨する。

## Installation

```groovy
repositories {
    mavenCentral()
}
```

```groovy
ext {
    charcoal_version = "1.1.0"
}

dependencies {
    // Android View
    implementation "net.pixiv.charcoal:charcoal-android-view:$charcoal_version"
    // Compose(Experimental)
    implementation "net.pixiv.charcoal:charcoal-compose:$charcoal_version"
}
```

## Requirements

- minSdk
    - `charcoal-android-view`: 23+
    - `charcoal-compose`: 24+
- compileSdk
    - `charcoal-android-view`: 35+
    - `charcoal-compose`: 37+

## Development

### JDK

JDK 17 をインストールしてください。

## Screenshot test

`charcoal-compose` と `catalog` は [Roborazzi](https://github.com/takahirom/roborazzi) で Composable Preview の
スクリーンショットを生成・比較できます。対象は各モジュール内のすべての `@Preview`（private を含む）で、
テストコードは自動生成されます。

```sh
# スクリーンショットを生成する（charcoal-android-compose/build/outputs/roborazzi/ に出力）
./gradlew :charcoal-android-compose:recordRoborazziDebug

# 前回の生成結果と比較する（差分画像は *_compare.png として出力）
./gradlew :charcoal-android-compose:compareRoborazziDebug

# 差分があればテストを失敗させる
./gradlew :charcoal-android-compose:verifyRoborazziDebug
```

`catalog` の Preview を対象にする場合は、タスクのモジュール名を `:catalog` に置き換えて実行してください
（出力先は `catalog/build/outputs/roborazzi/`）。

基準画像はリポジトリにコミットしていません。変更前後を比較するときは、変更前のコミットで `record` してから
変更後のコミットに切り替えて `compare` を実行してください（出力先は `build/` 配下なので切り替えても残ります）。

通常の `testDebugUnitTest` ではスクリーンショットテストは実行されません。

## Dependency verification

Google・Maven Central 以外のリポジトリから取る依存とプラグインは、取得したファイルの sha256 を
`gradle/verification-metadata.xml` の値と照合します
（[Gradle の Dependency verification](https://docs.gradle.org/current/userguide/securing_dependencies.html)）。
対象は、`settings.gradle` の `exclusiveContent` に書いたグループです。

### 対象のバージョンを上げるとき

新しいバージョンの hash が無いとビルドが失敗するので、同じブランチで hash を書き足します。
Dependabot が作った PR では、PR のブランチを取得して同じ手順を行い、コミットを足します。

```sh
./gradlew --write-verification-metadata sha256 help
```

1. 上のコマンドで、新しいバージョンの `<component>` を書き足す
2. 古いバージョンの `<component>` を消す
3. 書き足された hash を確かめ、`origin` に確かめた方法と日付を書く
    - 取得元から直接ダウンロードしたファイルの `shasum -a 256` の値と比べる
    - GitHub のリリースに同じファイルが付いている場合は、その値とも比べる
4. リリースノートと、更新前後の `./gradlew buildEnvironment` の差分を確かめる
5. `./gradlew :catalog:assembleDebug ktlintCheck` が通ることを確かめる

### 対象のグループを足す・外すとき

`settings.gradle` の `exclusiveContent` と、`verification-metadata.xml` の `trust` の正規表現を同じグループにそろえ、
上の手順で hash を生成します。外したグループの `<component>` は消します。

### 照合で失敗したとき

- 失敗の内容は `build/reports/dependency-verification/` のレポートで確認できます
- バージョンを変えていないのに失敗したときは、hash を書き換える前に、取得元のファイルが変わった理由を調べます

## Documentation

- [Android View](https://pixiv.github.io/charcoal-android/android_view/)
- [Jetpack Compose](https://pixiv.github.io/charcoal-android/compose/)

