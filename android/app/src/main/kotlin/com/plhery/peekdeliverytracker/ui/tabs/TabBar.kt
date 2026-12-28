package com.plhery.peekdeliverytracker.ui.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.plhery.peekdeliverytracker.ui.draw.CapsuleShape
import com.plhery.peekdeliverytracker.ui.passport.TabDot
import com.plhery.peekdeliverytracker.ui.symbols.PeekSymbol
import com.plhery.peekdeliverytracker.ui.theme.ControlHighlight
import com.plhery.peekdeliverytracker.ui.theme.MaterialBackdrop
import com.plhery.peekdeliverytracker.ui.theme.PeekTheme

/** The test tag shared by the compact and wide tab bars. */
const val TAB_BAR = "tabBar"

/** Legacy test tag retained for compatibility with existing UI tests. */
const val TAB_PILL = "tabPill"

internal val BOTTOM_BAR_HEIGHT = 62.dp
internal val TOP_BAR_HEIGHT = 44.dp

private const val BOTTOM_LABEL = 10f
private const val TOP_LABEL = 17f

/**
 * A simple full-width Android navigation bar: three equal destinations, a clear active red state,
 * neutral inactive items, and a thin divider instead of a floating glass capsule.
 */
@Composable
internal fun BottomTabBar(
    labels: List<String>,
    selection: Int,
    onTap: (Int) -> Unit,
    backdrop: MaterialBackdrop?,
    modifier: Modifier = Modifier,
    dotted: PeekTab? = null,
) {
    val type = PeekTheme.type
    val colors = PeekTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .height(BOTTOM_BAR_HEIGHT)
            .testTag(TAB_BAR)
            .background(colors.paper)
            .drawBehind {
                drawLine(
                    color = colors.separator,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .selectableGroup()
            .semantics { collectionInfo = CollectionInfo(rowCount = 1, columnCount = PeekTab.entries.size) },
    ) {
        for (tab in PeekTab.entries) {
            val index = tab.ordinal
            val selected = index == selection
            val tint = if (selected) colors.accent else colors.secondaryText
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .selectable(
                        selected = selected,
                        interactionSource = null,
                        indication = ControlHighlight(CapsuleShape),
                        role = Role.Tab,
                        onClick = { onTap(index) },
                    )
                    .semantics {
                        contentDescription = labels[index]
                        collectionItemInfo = CollectionItemInfo(
                            rowIndex = 0, rowSpan = 1, columnIndex = index, columnSpan = 1,
                        )
                    }
                    .padding(vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box {
                    PeekSymbol(tab.symbol, font = type.fixed(22f, FontWeight.Medium), tint = tint)
                    if (tab == PeekTab.Passport) {
                        TabDot(
                            dotted == tab && !selected,
                            colors.paper,
                            Modifier.align(Alignment.TopEnd).offset(x = 5.dp, y = (-3).dp),
                        )
                    }
                }
                BasicText(
                    labels[index],
                    Modifier.padding(top = 2.dp),
                    style = type.fixed(BOTTOM_LABEL, if (selected) FontWeight.SemiBold else FontWeight.Medium)
                        .copy(color = tint),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

/** A matching flat navigation strip for wide Android windows, with a red underline for the selected destination. */
@Composable
internal fun TopTabBar(
    labels: List<String>,
    selection: Int,
    onTap: (Int) -> Unit,
    backdrop: MaterialBackdrop?,
    modifier: Modifier = Modifier,
    dotted: PeekTab? = null,
) {
    val type = PeekTheme.type
    val colors = PeekTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .height(TOP_BAR_HEIGHT)
            .testTag(TAB_BAR)
            .background(colors.paper)
            .drawBehind {
                drawLine(
                    color = colors.separator,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .selectableGroup()
            .semantics { collectionInfo = CollectionInfo(rowCount = 1, columnCount = PeekTab.entries.size) },
    ) {
        for (tab in PeekTab.entries) {
            val index = tab.ordinal
            val selected = index == selection
            val tint = if (selected) colors.accent else colors.secondaryText
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .selectable(
                        selected = selected,
                        interactionSource = null,
                        indication = ControlHighlight(CapsuleShape),
                        role = Role.Tab,
                        onClick = { onTap(index) },
                    )
                    .semantics {
                        contentDescription = labels[index]
                        collectionItemInfo = CollectionItemInfo(
                            rowIndex = 0, rowSpan = 1, columnIndex = index, columnSpan = 1,
                        )
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    BasicText(
                        labels[index],
                        style = type.fixed(TOP_LABEL, if (selected) FontWeight.SemiBold else FontWeight.Medium)
                            .copy(color = tint),
                        maxLines = 1,
                        softWrap = false,
                    )
                    if (tab == PeekTab.Passport) {
                        TabDot(
                            dotted == tab && !selected,
                            colors.paper,
                            Modifier.align(Alignment.TopEnd).offset(x = (-8).dp, y = 8.dp),
                        )
                    }
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(if (selected) colors.accent else Color.Transparent),
                )
            }
        }
    }
}
