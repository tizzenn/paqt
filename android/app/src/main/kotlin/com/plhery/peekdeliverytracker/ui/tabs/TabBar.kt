package com.plhery.peekdeliverytracker.ui.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.contentDescription
import com.plhery.peekdeliverytracker.ui.passport.TabDot
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.plhery.peekdeliverytracker.ui.draw.CapsuleShape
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

/**
 * What an item adds to its label's width. UIKit adds 32.2 to SF's width of the label; Roboto, spaced to SF's widths on
 * average, comes out narrower or wider than SF word by word, so these are what make the bars here the iPhone's and the
 * iPad's from Roboto's widths: the iPhone's 280 in German (its 274 in English is three of the narrowest items), the
 * iPad's 308 in English. The glass's edge is the shape's, inside the dark line drawn just outside it.
 */
private const val BOTTOM_LABEL_ROOM = 33.75f
private const val TOP_LABEL_ROOM = 31.25f

/** The narrowest item of the bottom bar. */
private const val BOTTOM_MIN_ITEM = 86f

private const val BOTTOM_LABEL = 10f
private const val TOP_LABEL = 17f

/** The symbols' size: the point size at which SF draws the three as large as the iPhone's tab bar does. */
private const val BOTTOM_ICON = 23.3f

/** The symbols' baseline under the capsule's top, which puts each symbol's middle 24 under it. */
private const val BOTTOM_ICON_BASELINE = 32.3f

/** Where the dot's 10 stand from an item's top and middle: by the symbol's top corner, else by the label's. */
private val BOTTOM_DOT = DpOffset(14.dp, 7.dp)
private val TOP_DOT = DpOffset(0.dp, 4.dp)
private const val BOTTOM_LABEL_BASELINE = 48.7f
private const val TOP_LABEL_BASELINE = 28f

/** The pill's room above and below it, in either bar. */
private const val PILL_INSET = 4f

/** What the pill takes off the glass, measured on the iPhone's bar and the iPad's. */
private const val BOTTOM_PILL_SHADE = 0.09f
private const val TOP_PILL_SHADE = 0.075f
