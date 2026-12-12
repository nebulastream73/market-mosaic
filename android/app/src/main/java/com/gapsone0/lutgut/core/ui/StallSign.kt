package com.gapsone0.lutgut.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gapsone0.lutgut.core.theme.BorderSand
import com.gapsone0.lutgut.core.theme.CreamBase
import com.gapsone0.lutgut.core.theme.Sage
import com.gapsone0.lutgut.core.theme.ShadeUmber
import com.gapsone0.lutgut.core.theme.Terracotta
import com.gapsone0.lutgut.core.theme.TextTertiary

@Composable
fun StallSign(
    label: String,
    value: String,
    satisfied: Boolean,
    tally: Int,
    total: Int,
    description: String,
    stateLabel: String,
    modifier: Modifier = Modifier
) {
    val accent by animateColorAsState(
        targetValue = if (satisfied) Sage else Terracotta,
        animationSpec = tween(260),
        label = "signAccent"
    )
    val shape = RoundedCornerShape(8.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .padding(horizontal = 2.dp)
            .clip(shape)
            .background(CreamBase)
            .border(1.5.dp, accent, shape)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .semantics {
                contentDescription = description
                stateDescription = stateLabel
            }
    ) {
        Spacer(
            modifier = Modifier
                .size(3.dp)
                .clip(CircleShape)
                .background(BorderSand)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextTertiary,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = accent,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(3.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            for (index in 0 until total) {
                Spacer(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(if (index < tally) ShadeUmber else BorderSand)
                )
            }
        }
    }
}
