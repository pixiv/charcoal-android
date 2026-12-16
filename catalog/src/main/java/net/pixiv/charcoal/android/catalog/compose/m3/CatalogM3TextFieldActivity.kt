package net.pixiv.charcoal.android.catalog.compose.m3

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import net.pixiv.charcoal.android.compose.m3.component.CharcoalDividerDefaults
import net.pixiv.charcoal.android.compose.m3.component.CharcoalTextFieldDefaults
import net.pixiv.charcoal.android.compose.theme.CharcoalTheme

/** TextField / OutlinedTextField の一覧。 */
class CatalogM3TextFieldActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CatalogComposeM3Scaffold(
                title = "TextField",
                onNavigationClick = { finish() },
            ) {
                M3TextFieldCatalog()
            }
        }
    }

    companion object {
        fun createIntent(context: Context): Intent {
            return Intent(context, CatalogM3TextFieldActivity::class.java)
        }
    }
}

/** 入力欄に固定で流す操作の状態。 */
private enum class FixedInteraction { None, Focused }

private const val FILLED_VALUE = "入力済み"

/** TextField と OutlinedTextField を、状態のまとまりごとに縦に並べる。 */
@Composable
private fun M3TextFieldCatalog(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(32.dp),
    ) {
        listOf(false, true).forEach { outlined ->
            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                Text(
                    text = if (outlined) "OutlinedTextField" else "TextField",
                    style = CharcoalTheme.typography.bold20,
                    color = CharcoalTheme.colorToken.text1,
                )
                TextFieldStateGroups.forEach { group ->
                    TextFieldStateGroup(group = group, outlined = outlined)
                }
            }
        }
    }
}

/** カタログに並べる状態。[name] は状態のグループの中での名前。 */
private data class TextFieldStateSpec(
    val name: String,
    val value: String = FILLED_VALUE,
    val enabled: Boolean = true,
    val isError: Boolean = false,
    val interaction: FixedInteraction = FixedInteraction.None,
)

/** M3 の TextField の状態（Enabled / Focused / Error / Disabled）ごとのまとまり。 */
private data class TextFieldStateGroupSpec(
    val name: String,
    val description: String,
    val states: List<TextFieldStateSpec>,
)

private val TextFieldStateGroups = listOf(
    TextFieldStateGroupSpec(
        name = "Enabled",
        description = "操作できる、フォーカスしていない状態",
        states = listOf(
            TextFieldStateSpec("入力なし", value = ""),
            TextFieldStateSpec("入力あり"),
        ),
    ),
    TextFieldStateGroupSpec(
        name = "Focused",
        description = "入力中の状態",
        states = listOf(
            TextFieldStateSpec("入力なし", value = "", interaction = FixedInteraction.Focused),
            TextFieldStateSpec("入力あり", interaction = FixedInteraction.Focused),
        ),
    ),
    TextFieldStateGroupSpec(
        name = "Error",
        description = "isError = true の状態。Focused 中も色は同じ",
        states = listOf(
            TextFieldStateSpec("入力あり", isError = true),
            TextFieldStateSpec("入力あり・Focused", isError = true, interaction = FixedInteraction.Focused),
        ),
    ),
    TextFieldStateGroupSpec(
        name = "Disabled",
        description = "enabled = false の状態",
        states = listOf(
            TextFieldStateSpec("入力なし", value = "", enabled = false),
            TextFieldStateSpec("入力あり", enabled = false),
        ),
    ),
)

/**
 * 1 つの状態のまとまりを、区切り線と見出しを付けて並べる。
 * 各状態について、アイコンなしとアイコンあり（先頭・末尾）の入力欄を並べる。
 * フォーカスの見た目は InteractionSource で固定して描く（実際のフォーカスは 1 つにしか当たらないため）。
 * M3 の TextField は hover / pressed で見た目が変わらないため、その状態は並べない。
 */
@Composable
private fun TextFieldStateGroup(
    group: TextFieldStateGroupSpec,
    outlined: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HorizontalDivider(color = CharcoalDividerDefaults.color)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = group.name,
                style = CharcoalTheme.typography.bold16,
                color = CharcoalTheme.colorToken.text1,
            )
            Text(
                text = group.description,
                style = CharcoalTheme.typography.regular12,
                color = CharcoalTheme.colorToken.text3,
            )
        }
        group.states.forEach { state ->
            listOf(false, true).forEach { withIcons ->
                SampleTextField(
                    caption = if (withIcons) "${state.name}・アイコンあり" else state.name,
                    outlined = outlined,
                    value = state.value,
                    enabled = state.enabled,
                    isError = state.isError,
                    interaction = state.interaction,
                    withIcons = withIcons,
                )
            }
        }
    }
}

/** ラベル・プレースホルダー・補足テキストを付けた入力欄に、見出し（入力の有無・アイコンの有無）を添える。 */
@Composable
private fun SampleTextField(
    caption: String,
    outlined: Boolean,
    modifier: Modifier = Modifier,
    value: String = FILLED_VALUE,
    enabled: Boolean = true,
    isError: Boolean = false,
    interaction: FixedInteraction = FixedInteraction.None,
    withIcons: Boolean = false,
) {
    val textFieldState = rememberTextFieldState(initialText = value)
    val interactionSource = remember(interaction) {
        when (interaction) {
            FixedInteraction.None -> MutableInteractionSource()
            FixedInteraction.Focused -> catalogFocusedInteractionSource()
        }
    }
    // TextFieldState の形は、フォーカスを InteractionSource から判定する。
    // Focused を固定で描く欄は読み取り専用にして、カーソルを出さず、カーソルに合わせたスクロールも起こさない。
    val readOnly = interaction == FixedInteraction.Focused
    val placeholder: @Composable () -> Unit = { Text("プレースホルダー") }
    val supportingText: @Composable () -> Unit = {
        Text(if (isError) "エラーメッセージ" else "補足テキスト")
    }
    val leading: (@Composable () -> Unit)? = if (withIcons) {
        { Icon(imageVector = Icons.Filled.Search, contentDescription = null) }
    } else {
        null
    }
    val trailing: (@Composable () -> Unit)? = if (withIcons) {
        { Icon(imageVector = Icons.Filled.Clear, contentDescription = null) }
    } else {
        null
    }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = caption,
            style = CharcoalTheme.typography.bold12,
            color = CharcoalTheme.colorToken.text1,
        )
        if (outlined) {
            OutlinedTextField(
                state = textFieldState,
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                readOnly = readOnly,
                label = { Text("ラベル") },
                placeholder = placeholder,
                leadingIcon = leading,
                trailingIcon = trailing,
                supportingText = supportingText,
                isError = isError,
                lineLimits = TextFieldLineLimits.SingleLine,
                interactionSource = interactionSource,
            )
        } else {
            TextField(
                state = textFieldState,
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                readOnly = readOnly,
                label = { Text("ラベル") },
                placeholder = placeholder,
                leadingIcon = leading,
                trailingIcon = trailing,
                supportingText = supportingText,
                isError = isError,
                lineLimits = TextFieldLineLimits.SingleLine,
                colors = CharcoalTextFieldDefaults.colors(),
                interactionSource = interactionSource,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun M3TextFieldCatalogPreview() {
    CatalogComposeM3Scaffold(
        title = "TextField",
        onNavigationClick = {},
    ) {
        M3TextFieldCatalog()
    }
}
