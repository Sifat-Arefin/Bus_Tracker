package com.example.tracker.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tracker.R
import com.example.tracker.ui.viewModel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

private val HomeBg          = Color(0xFFFFF8ED)
private val HomeAccent      = Color(0xFF8B1A3A)
private val HomeTextPrimary = Color(0xFF3D0A18)
private val HomeTextMuted   = Color(0xFF8B7355)
private val CardBg          = Color(0xFFF5EDD8)

@Composable
fun HomeScreen(
    onDriverClick: () -> Unit,
    onUserClick: () -> Unit,
    onScheduleClick: () -> Unit,
    onProfileClick: () -> Unit,
    onLogout: () -> Unit,
    authViewModel: AuthViewModel
) {
    var showMenu by remember { mutableStateOf(false) }
    val isLoggedIn = FirebaseAuth.getInstance().currentUser != null
    val userDetails by authViewModel.userDetails.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        authViewModel.fetchUserDetails()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Color.Transparent
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeBg)
                .padding(padding)
        ) {
            // Main Content Scrollable Column
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .systemBarsPadding()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Spacer(modifier = Modifier.height(60.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f / 1.01f)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.home_image),
                        contentDescription = "Bus Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Transparent,
                                        Color(0x33000000)
                                    )
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Bus Tracker",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = HomeTextPrimary,
                    lineHeight = 40.sp
                )
                Text(
                    text = "RUET Campus Bus Service",
                    fontSize = 14.sp,
                    color = HomeTextMuted,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val isStudent = userDetails?.role == "student"
                    SmallCard(
                        modifier = Modifier.weight(1f),
                        label = "USER VIEW",
                        title = "See Locations\nof Buses",
                        icon = Icons.Default.LocationOn,
                        enabled = isStudent,
                        onClick = {
                            if (isStudent) {
                                onUserClick()
                            } else {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Student login required for this.")
                                }
                            }
                        }
                    )
                    SmallCard(
                        modifier = Modifier.weight(1f),
                        label = "TRANSIT INFO",
                        title = "Bus\nSchedule",
                        icon = Icons.Default.DateRange,
                        onClick = onScheduleClick
                    )
                }

                Spacer(modifier = Modifier.height(15.dp))

                val isDriver = userDetails?.role == "driver"
                Button(
                    onClick = {
                        if (isDriver) {
                            onDriverClick()
                        } else {
                            scope.launch {
                                snackbarHostState.showSnackbar("Driver login required for this.")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDriver) HomeAccent else Color.Gray,
                        disabledContainerColor = Color.Gray
                    ),
                    elevation = ButtonDefaults.buttonElevation(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                "DRIVER PORTAL",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Share Live Location",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(25.dp))

                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth(),
                    thickness = 0.5.dp,
                    color = HomeTextMuted.copy(alpha = 0.20f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "crafted by",
                        fontSize = 11.sp,
                        color = HomeTextMuted.copy(alpha = 0.55f),
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.4.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Soumitro, Sifat & Imran",
                        fontSize = 13.sp,
                        color = HomeTextPrimary.copy(alpha = 0.45f),
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.3.sp
                    )
                }
            }

            // Profile Button at Top Right
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(16.dp)
                    .size(48.dp)
                    .zIndex(1f)
                    .shadow(elevation = 6.dp, shape = CircleShape)
                    .background(CardBg, CircleShape)
                    .clip(CircleShape)
                    .clickable { 
                        if (isLoggedIn) showMenu = true else onProfileClick()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = HomeAccent,
                    modifier = Modifier.size(28.dp)
                )

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier = Modifier.background(CardBg)
                ) {
                    DropdownMenuItem(
                        text = { Text("Profile", color = HomeTextPrimary) },
                        onClick = {
                            showMenu = false
                            onProfileClick()
                        },
                        leadingIcon = { Icon(Icons.Default.Person, null, tint = HomeAccent) }
                    )
                    DropdownMenuItem(
                        text = { Text("Logout", color = HomeTextPrimary) },
                        onClick = {
                            showMenu = false
                            onLogout()
                        },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = HomeAccent) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallCard(
    modifier: Modifier = Modifier,
    label: String,
    title: String,
    icon: ImageVector,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(130.dp),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (enabled) CardBg else Color.LightGray,
            contentColor = if (enabled) HomeTextPrimary else Color.DarkGray
        ),
        elevation = ButtonDefaults.buttonElevation(2.dp),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (enabled) Color(0xFFEAD8C0) else Color.Gray),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) HomeAccent else Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    label,
                    color = if (enabled) HomeTextMuted else Color.DarkGray,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    title,
                    color = if (enabled) HomeTextPrimary else Color.DarkGray,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 19.sp
                )
            }
        }
    }
}
