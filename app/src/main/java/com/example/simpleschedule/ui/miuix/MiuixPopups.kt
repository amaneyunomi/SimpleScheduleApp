package com.example.simpleschedule.ui.miuix

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.DropdownDefaults
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.ListPopupColumn
import top.yukonga.miuix.kmp.basic.PopupPositionProvider
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.basic.Check
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog
import top.yukonga.miuix.kmp.window.WindowListPopup

/*
 * Miuix 风格的弹出窗口（下拉菜单 / 对话框）统一封装。
 *
 * 【关键技术结论】
 * `OverlayListPopup` / `OverlayDialog` 内部通过 `MiuixPopupUtils.PopupLayout` / `DialogLayout`
 * 把状态注册进 `LocalPopupStates` / `LocalDialogStates`（这两个 CompositionLocal 有非空默认值），
 * 但真正把这些状态渲染出来的是 `MiuixPopupUtils.MiuixPopupHost()`，而 `MiuixPopupHost()`
 * 只被 Miuix 自己的 `Scaffold` 调用。本项目用的是 Material3 主题 + `MiuixThemeIf`，
 * 没有 Miuix `Scaffold`，所以 Overlay* 系列在这里【不会显示任何东西】。
 *
 * 解决方案：改用 Miuix 0.9.0 提供的 window 级实现 —— `WindowListPopup` / `WindowDialog`。
 * 它们与 Overlay* 共用同一套布局与动画代码（`ListPopupLayout` / `DialogContentLayout`），
 * 只是把宿主换成 Compose 的 `Dialog` 窗口，官方 KDoc 明确标注
 * "rendered at window level without `Scaffold`"。
 * 因此无需在页面外层包 Miuix Scaffold，也不会影响 MainActivity 现有的采样层与导航结构。
 */

/** 下拉菜单项的统一描述，MD3E 与 Miuix 两条路径共用。 */
data class PopupMenuEntry(
    val text: String,
    val onClick: () -> Unit,
    val icon: ImageVector? = null,
    /** 选中态：Miuix 路径会显示 Miuix 的高亮文字色 + 勾选标记。 */
    val selected: Boolean = false,
    /** 文案颜色覆盖（用于「删除」这类危险操作）。null 表示用主题默认色。 */
    val textColor: Color? = null,
    /** 在该项之前插入一条分隔线。 */
    val dividerBefore: Boolean = false,
)

/**
 * 风格自适应的下拉菜单：
 * - Miuix 风格 -> Miuix 官方 `WindowListPopup` + `ListPopupColumn`（圆角、选中态、缩放动画）
 * - MD3E 风格 -> 保持原有的 Material `DropdownMenu` + `DropdownMenuItem`
 *
 * 调用方需把它放在作为锚点的 `Box` 里。
 *
 * @param menuModifier 仅作用于 MD3E 路径的 DropdownMenu（保持原有背景 / 边框写法）。
 */
@Composable
fun StyleDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    entries: List<PopupMenuEntry>,
    menuModifier: Modifier = Modifier,
    materialTextColor: Color = MaterialTheme.colorScheme.onSurface,
    materialDividerColor: Color = MaterialTheme.colorScheme.outlineVariant,
    alignment: PopupPositionProvider.Align = PopupPositionProvider.Align.End,
) {
    if (LocalUseMiuix.current) {
        WindowListPopup(
            show = expanded,
            alignment = alignment,
            onDismissRequest = onDismissRequest,
        ) {
            ListPopupColumn {
                entries.forEachIndexed { index, entry ->
                    MiuixMenuRow(
                        entry = entry,
                        index = index,
                        optionSize = entries.size,
                    )
                }
            }
        }
    } else {
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismissRequest,
            modifier = menuModifier,
        ) {
            entries.forEach { entry ->
                if (entry.dividerBefore) {
                    HorizontalDivider(color = materialDividerColor, thickness = 0.5.dp)
                }
                DropdownMenuItem(
                    text = {
                        Text(
                            entry.text,
                            fontWeight = if (entry.selected) FontWeight.ExtraBold else FontWeight.Bold,
                            color = entry.textColor ?: materialTextColor,
                        )
                    },
                    leadingIcon = entry.icon?.let { icon ->
                        {
                            Icon(
                                icon,
                                contentDescription = null,
                                tint = entry.textColor ?: materialTextColor,
                            )
                        }
                    },
                    onClick = entry.onClick,
                )
            }
        }
    }
}

/**
 * Miuix 下拉菜单项。排版与 Miuix 官方 `DropdownImpl` / `SpinnerItemImpl` 一致：
 * 无硬分隔线、首项上边距 20dp / 末项下边距 20dp / 项间 12dp、左右 20dp、
 * 图标使用次级动作色 `onSurfaceVariantActions`、选中项用 primary 色 + 勾选标记。
 */
@Composable
private fun MiuixMenuRow(
    entry: PopupMenuEntry,
    index: Int,
    optionSize: Int,
) {
    val dropdownColors = DropdownDefaults.dropdownColors()
    val contentColor = entry.textColor
        ?: if (entry.selected) dropdownColors.selectedContentColor else dropdownColors.contentColor
    val iconTint = entry.textColor
        ?: if (entry.selected) dropdownColors.selectedContentColor else MiuixTheme.colorScheme.onSurfaceVariantActions
    val containerColor = if (entry.selected) dropdownColors.selectedContainerColor else dropdownColors.containerColor
    val topPadding = if (index == 0) 20.dp else 12.dp
    val bottomPadding = if (index == optionSize - 1) 20.dp else 12.dp

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind { drawRect(containerColor) }
            .clickable { entry.onClick() }
            .padding(horizontal = 20.dp)
            .padding(top = topPadding, bottom = bottomPadding),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            entry.icon?.let { icon ->
                MiuixIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            MiuixText(
                text = entry.text,
                fontSize = MiuixTheme.textStyles.body1.fontSize,
                fontWeight = FontWeight.Medium,
                color = contentColor,
            )
        }
        if (entry.selected) {
            MiuixIcon(
                imageVector = MiuixIcons.Basic.Check,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.padding(start = 12.dp).size(20.dp),
            )
        }
    }
}

/**
 * 风格自适应的「标题 + 正文 + 按钮」对话框。
 *
 * - Miuix 风格 -> Miuix 官方 `WindowDialog`（底部滑入、底部大圆角、标题/摘要排版）
 * - MD3E 风格 -> 保持原有的 Material `AlertDialog`
 */
@Composable
fun StyleAlertDialog(
    show: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    text: String? = null,
    confirmText: String? = null,
    onConfirm: (() -> Unit)? = null,
    dismissText: String? = null,
    onDismissButton: (() -> Unit)? = null,
    /** 确认按钮文案颜色；null 用主题默认色。危险操作可传红色。 */
    confirmColor: Color? = null,
    materialContainerColor: Color = MaterialTheme.colorScheme.surface,
    materialTitleColor: Color = MaterialTheme.colorScheme.onSurface,
    materialTextColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    if (!show) return

    if (LocalUseMiuix.current) {
        WindowDialog(
            show = true,
            title = title,
            summary = text,
            onDismissRequest = onDismissRequest,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
            ) {
                if (dismissText != null && onDismissButton != null) {
                    MiuixTextButton(
                        text = dismissText,
                        onClick = onDismissButton,
                    )
                }
                if (confirmText != null && onConfirm != null) {
                    MiuixTextButton(
                        text = confirmText,
                        onClick = onConfirm,
                        colors = if (confirmColor != null) {
                            MiuixButtonDefaults.textButtonColors(textColor = confirmColor)
                        } else {
                            MiuixButtonDefaults.textButtonColorsPrimary()
                        },
                    )
                }
            }
        }
    } else {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            title = { Text(title, fontWeight = FontWeight.Bold) },
            text = text?.let { { Text(it) } },
            confirmButton = {
                if (confirmText != null && onConfirm != null) {
                    TextButton(onClick = onConfirm) {
                        Text(confirmText, color = confirmColor ?: materialTitleColor, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                if (dismissText != null && onDismissButton != null) {
                    TextButton(onClick = onDismissButton) {
                        Text(dismissText, color = materialTextColor.copy(alpha = 0.6f))
                    }
                }
            },
            containerColor = materialContainerColor,
            titleContentColor = materialTitleColor,
            textContentColor = materialTextColor.copy(alpha = 0.8f),
        )
    }
}

/**
 * 风格自适应的自定义内容对话框。
 *
 * - Miuix 风格 -> Miuix 官方 `WindowDialog`，标题 / 摘要由 Miuix 自己排版，
 *   内容区从 [content] 的 `renderTitle = false` 分支开始
 * - MD3E 风格 -> 保持原有的 `Dialog { Surface { Column { ... } } }` 结构，
 *   `renderTitle = true`，标题仍由调用方自己的 `Text` 绘制（零回归）
 *
 * @param materialShape / materialColor / materialBorder / materialOuterModifier / materialContentPadding
 *        仅作用于 MD3E 路径，用于逐个复刻原有外观。
 */
@Composable
fun StyleDialog(
    show: Boolean,
    onDismissRequest: () -> Unit,
    title: String? = null,
    summary: String? = null,
    materialShape: Shape = RoundedCornerShape(12.dp),
    materialColor: Color = MaterialTheme.colorScheme.surface,
    materialBorder: BorderStroke? = null,
    materialOuterModifier: Modifier = Modifier.padding(16.dp),
    materialContentPadding: Dp = 24.dp,
    content: @Composable ColumnScope.(renderTitle: Boolean) -> Unit,
) {
    if (!show) return

    if (LocalUseMiuix.current) {
        WindowDialog(
            show = true,
            title = title,
            summary = summary,
            onDismissRequest = onDismissRequest,
        ) {
            Column(content = { content(false) })
        }
    } else {
        Dialog(onDismissRequest = onDismissRequest) {
            Surface(
                shape = materialShape,
                color = materialColor,
                border = materialBorder,
                modifier = materialOuterModifier,
            ) {
                Column(modifier = Modifier.padding(materialContentPadding), content = { content(true) })
            }
        }
    }
}

/**
 * 供各页面复用的菜单背景 / 边框 Modifier（仅 MD3E 路径使用，保持原有外观）。
 */
fun Modifier.materialMenuBackground(isDark: Boolean, borderColor: Color): Modifier =
    this
        .background(if (isDark) Color(0xFF18181B) else Color.White)
        .border(0.5.dp, borderColor)
