package com.example.tracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Calendar

// ── Colour Palette ────────────────────────────────────────────────
val BgPage        = Color(0xFFFFFAED)
val CardPurple    = Color(0xFFFEF7DB)
val CardCream     = Color(0xFFFEF7DB)
val AccentPurple  = Color(0xFF8B1A3A)
val ChipActive    = Color(0xFF8B1A3A)
val ChipPast      = Color(0xFFE8E0CC)
val TextPrimary   = Color(0xFF3D0A18)
val TextSecondary = Color(0xFF8B7355)

// ── Data ─────────────────────────────────────────────────────────
data class BusTrip(val departFromRuet: String, val backAtRuet: String)
data class BusRoute(val slNo: Int, val name: String, val route: String, val trips: List<BusTrip>)

val busRoutes = listOf(
    BusRoute(1, "Court Route",
        "RUET → Alupatti → Saheb Bazar → CNB More → Court → Laxmipur → Bornali → Railgate → Vodra → RUET",
        listOf(BusTrip("07:00","8:00 AM"), BusTrip("09:45","10:30 AM"), BusTrip("12:40","1:25 PM"), BusTrip("13:00","2:20 PM"))
    ),
    BusRoute(2, "Charghat More Route",
        "RUET → Vodra → Railgate → Bypass → Charghat More → RUET",
        listOf(BusTrip("07:00","8:00 AM"), BusTrip("09:45","10:30 AM"), BusTrip("13:00","2:30 PM"))
    ),
    BusRoute(3, "Katakhali Route",
        "RUET → Kazla → Binodpur → Vihas → Katakhali → RUET",
        listOf(BusTrip("07:00","8:00 AM"), BusTrip("13:00","2:10 PM"))
    ),
    BusRoute(4, "Amchattar & Nawdapara Route",
        "RUET → Amchattar → Rail Station → Siroil → Sagorpara → Nawdapara → Talaimari → RUET",
        listOf(BusTrip("07:00","7:45 AM"))
    ),
    BusRoute(5, "Female Students Route",
        "Female Hall → RUET (Inside University)",
        listOf(BusTrip("07:45","8:00 AM"), BusTrip("10:30","10:50 AM"), BusTrip("13:00","1:50 PM"), BusTrip("14:10","2:30 PM"))
    ),
    BusRoute(6, "Campus Trip Route",
        "RUET → CNB → Laxmipur → Bornali → Railgate → Vodra → RUET",
        listOf(BusTrip("16:15","5:00 PM"), BusTrip("17:15","6:00 PM"), BusTrip("18:15","7:00 PM"))
    )
)

// ── Helpers ───────────────────────────────────────────────────────
fun parseMin(t: String): Int {
    return try {
        val clean = t.replace(" AM", "").replace(" PM", "")
        val parts = clean.split(":")
        parts[0].toInt() * 60 + parts[1].toInt()
    } catch (e: Exception) { 0 }
}
fun nowMin() = Calendar.getInstance().let { it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE) }
fun countdown(m: Int) = if (m <= 0) "Departing now!" else if (m < 60) "${m}m remaining" else "${m/60}h ${m%60}m remaining"
fun fmtTime(t: String): String {
    return try {
        val parts = t.split(":")
        val h = parts[0].toInt()
        val m = parts[1].filter { it.isDigit() }
        val s = if (h < 12) "AM" else "PM"
        val h12 = when { h == 0 -> 12; h > 12 -> h - 12; else -> h }
        "$h12:$m $s"
    } catch (e: Exception) { t }
}

data class NextBus(val routeName: String, val route: String, val departs: String, val back: String, val minsLeft: Int)
fun getNextBus(now: Int) = busRoutes
    .flatMap { r -> r.trips.map { t -> NextBus(r.name, r.route, t.departFromRuet, t.backAtRuet, parseMin(t.departFromRuet) - now) } }
    .filter { it.minsLeft >= 0 }.minByOrNull { it.minsLeft }

// ── Screen ────────────────────────────────────────────────────────
@Composable
fun ScheduleScreen(onBack: () -> Unit) {
    var now by remember { mutableStateOf(nowMin()) }
    LaunchedEffect(Unit) { while (true) { delay(30_000); now = nowMin() } }
    val next = remember(now) { getNextBus(now) }

    Box(modifier = Modifier.fillMaxSize().background(BgPage)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Adaptive top spacing that accounts for status bar + back button
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars).height(72.dp))

            // Centered title
            Text(
                "Bus Schedule",
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = AccentPurple,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            // ── Next Bus Card ──────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF8A1A3A))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🚌  Next Departure", color = Color.White.copy(0.75f), fontSize = 12.sp, fontWeight = FontWeight.Medium)

                    if (next != null) {
                        Text(next.routeName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(
                                Modifier.weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(0.15f))
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Leaves RUET", color = Color.White.copy(0.7f), fontSize = 11.sp)
                                Spacer(Modifier.height(2.dp))
                                Text(fmtTime(next.departs), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                            Column(
                                Modifier.weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(0.15f))
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Back at RUET", color = Color.White.copy(0.7f), fontSize = 11.sp)
                                Spacer(Modifier.height(2.dp))
                                Text(next.back, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }

                        Box(
                            Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(0.18f))
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⏱  ${countdown(next.minsLeft)}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }

                        Text("🛣  ${next.route}", color = Color.White.copy(0.6f), fontSize = 11.sp, lineHeight = 16.sp)
                    } else {
                        Text("🌙  No more buses today", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }

            // ── Section title ──────────────────────────────────
            Text("All Routes", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = AccentPurple)

            // ── Route Cards ────────────────────────────────────
            busRoutes.forEach { r ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardCream),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ChipActive),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${r.slNo}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(r.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                        }

                        Spacer(Modifier.height(6.dp))
                        Text("🛣  ${r.route}", fontSize = 11.sp, color = TextSecondary, lineHeight = 16.sp)
                        Spacer(Modifier.height(10.dp))

                        Row(Modifier.fillMaxWidth()) {
                            Text("Leaves RUET", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = AccentPurple, textAlign = TextAlign.Center)
                            Spacer(Modifier.width(32.dp))
                            Text("Back at RUET", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = AccentPurple, textAlign = TextAlign.Center)
                        }

                        Spacer(Modifier.height(6.dp))
                        HorizontalDivider(color = ChipPast, thickness = 1.dp)
                        Spacer(Modifier.height(6.dp))

                        r.trips.forEach { trip ->
                            val past = parseMin(trip.departFromRuet) < now
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Departure chip
                                Box(
                                    Modifier.weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (past) ChipPast else ChipActive)
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        fmtTime(trip.departFromRuet),
                                        fontSize = 12.sp,
                                        fontWeight = if (past) FontWeight.Normal else FontWeight.Bold,
                                        color = if (past) TextSecondary else Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                Text("→", modifier = Modifier.padding(horizontal = 8.dp),
                                    color = if (past) TextSecondary else AccentPurple,
                                    fontSize = 14.sp, fontWeight = FontWeight.Bold)

                                // Back chip
                                Box(
                                    Modifier.weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (past) ChipPast else ChipActive)
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        trip.backAtRuet,
                                        fontSize = 12.sp,
                                        fontWeight = if (past) FontWeight.Normal else FontWeight.Bold,
                                        color = if (past) TextSecondary else Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }

        // ── Adaptive Back Button Header ──────────────────────────
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding(),
            color = Color.Transparent
        ) {
            Box(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Surface(
                    modifier = Modifier.align(Alignment.CenterStart),
                    shape = RoundedCornerShape(8.dp),
                    color = CardCream.copy(alpha = 0.95f),
                    shadowElevation = 4.dp
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = AccentPurple
                        )
                    }
                }
            }
        }
    }
}
