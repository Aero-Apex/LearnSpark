package com.learnspark.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.learnspark.app.R
import com.learnspark.app.ui.theme.SparkColors
import com.learnspark.app.util.clickableWithSound

enum class BottomTab {
    HOME, SHOP, AI_TUTOR, QUESTS, PROFILE
}

@Composable
fun LearnSparkBottomNav(
    currentTab: BottomTab,
    onTabSelect: (BottomTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(28.dp),
        color = SparkColors.Green,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(
                icon = Icons.Filled.Home,
                label = stringResource(R.string.nav_home),
                selected = currentTab == BottomTab.HOME,
                onClick = { onTabSelect(BottomTab.HOME) }
            )
            NavItem(
                icon = Icons.Filled.ShoppingCart,
                label = stringResource(R.string.nav_shop),
                selected = currentTab == BottomTab.SHOP,
                onClick = { onTabSelect(BottomTab.SHOP) }
            )
            NavItem(
                icon = Icons.Filled.School,
                label = stringResource(R.string.nav_tutor),
                selected = currentTab == BottomTab.AI_TUTOR,
                onClick = { onTabSelect(BottomTab.AI_TUTOR) }
            )
            NavItem(
                icon = Icons.Filled.Star,
                label = stringResource(R.string.nav_stats),
                selected = currentTab == BottomTab.QUESTS,
                onClick = { onTabSelect(BottomTab.QUESTS) }
            )
            NavItem(
                icon = Icons.Filled.Person,
                label = stringResource(R.string.nav_profile),
                selected = currentTab == BottomTab.PROFILE,
                onClick = { onTabSelect(BottomTab.PROFILE) }
            )
        }
    }
}

@Composable
private fun NavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val bg = if (selected) Color.White else Color.Transparent
    val tint = if (selected) SparkColors.GreenDark else Color.White.copy(alpha = 0.85f)

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .clickableWithSound(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
            if (selected) {
                Spacer(Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = SparkColors.GreenDark,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
