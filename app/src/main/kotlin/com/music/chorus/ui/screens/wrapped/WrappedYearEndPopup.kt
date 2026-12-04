package pushkar.chorus.music.ui.screens.wrapped

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.navigation.NavController
import pushkar.chorus.music.utils.rememberPreference
import java.time.LocalDate
import java.time.Month

val WrappedDismissedYearKey = intPreferencesKey("wrappedDismissedYear")

fun isWrappedSeason(today: LocalDate = LocalDate.now()): Boolean =
    today.month == Month.DECEMBER

@Composable
fun WrappedYearEndPopup(
    navController: NavController,
) {
    val today = LocalDate.now()
    val currentYear = today.year
    var dismissedYear by rememberPreference(WrappedDismissedYearKey, defaultValue = 0)

    if (isWrappedSeason(today) && dismissedYear < currentYear) {
        AlertDialog(
            onDismissRequest = { dismissedYear = currentYear },
            containerColor = Color(0xFF13131E),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFCBD5E1),
            title = {
                Text(
                    text = "Your $currentYear Chorus Wrapped is Ready",
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                )
            },
            text = {
                Text(
                    text = "Unlock your Listening Age, interactive quizzes, Top 5 song dossiers, listening clock, and your $currentYear persona — built directly from your Chorus Music history.",
                    fontSize = 14.sp,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        dismissedYear = currentYear
                        navController.navigate("wrapped")
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1ED760),
                        contentColor = Color.Black,
                    ),
                ) {
                    Text("Open Wrapped", fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { dismissedYear = currentYear }) {
                    Text("Later", color = Color(0xFF94A3B8))
                }
            },
        )
    }
}

@Composable
fun WrappedYearEndBanner(
    navController: NavController,
    alwaysShow: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val today = LocalDate.now()
    if (!alwaysShow && !isWrappedSeason(today)) return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF1ED760), Color(0xFF00F5D4), Color(0xFF9B5DE5))
                )
            )
            .clickable { navController.navigate("wrapped") }
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CHORUS WRAPPED · ${today.year}",
                    color = Color(0xFF06120B),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Replay your ${today.year} in music",
                    color = Color(0xFF06120B),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                )
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFF06120B))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text("View", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
