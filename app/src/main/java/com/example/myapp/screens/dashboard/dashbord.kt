package com.example.myapp.screens.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Emergency
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.myapp.R
import kotlinx.coroutines.delay

// Brand Palette matching SplashScreen
private val DeepTeal = Color(0xFF042A38)
private val PrimaryCyan = Color(0xFF00838F)
private val AccentCyan = Color(0xFF26C6DA)
private val SoftCyanBg = Color(0xFFF2FBFD)
private val CardMintBg = Color(0xFFE0F7FA)

data class QuickActionItem(
    val title: String,
    val icon: ImageVector,
    val containerColor: Color,
    val iconTint: Color,
    val route: String
)

data class DepartmentItem(
    val name: String,
    val doctorsCount: String,
    val icon: ImageVector
)

@Composable
fun DashboardScreen(
    navController: NavHostController,
    patientName: String = "Patient"
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var contentVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(100)
        contentVisible = true
    }

    val quickActions = remember {
        listOf(
            QuickActionItem("Book Visit", Icons.Outlined.CalendarMonth, Color(0xFFE0F7FA), Color(0xFF006064), "route_book"),
            QuickActionItem("Telehealth", Icons.Outlined.VideoCall, Color(0xFFE8F5E9), Color(0xFF2E7D32), "route_telehealth"),
            QuickActionItem("Lab Results", Icons.Outlined.Science, Color(0xFFEDE7F6), Color(0xFF4527A0), "route_labs"),
            QuickActionItem("Prescriptions", Icons.Outlined.Medication, Color(0xFFFFF3E0), Color(0xFFE65100), "route_prescriptions")
        )
    }

    val departments = remember {
        listOf(
            DepartmentItem("General Care", "6 Doctors", Icons.Outlined.LocalHospital),
            DepartmentItem("Pediatrics", "4 Doctors", Icons.Outlined.Person),
            DepartmentItem("Diagnostics", "3 Labs", Icons.Outlined.Science),
            DepartmentItem("Dental & Eye", "5 Specialists", Icons.Outlined.Description)
        )
    }

    Scaffold(
        containerColor = SoftCyanBg,
        bottomBar = {
            DashboardBottomBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Top Brand Header
            item {
                DashboardHeader(
                    patientName = patientName,
                    onNotificationClick = { /* Navigate to notifications */ }
                )
            }

            // 2. Upcoming Appointment Hero Card
            item {
                AnimatedVisibility(
                    visible = contentVisible,
                    enter = fadeIn(tween(500)) + slideInVertically(
                        initialOffsetY = { 30 },
                        animationSpec = tween(500, easing = FastOutSlowInEasing)
                    )
                ) {
                    UpcomingAppointmentCard(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        onViewDetailsClick = { /* Navigate to appointment details */ }
                    )
                }
            }

            // 3. Quick Services Grid (2x2)
            item {
                AnimatedVisibility(
                    visible = contentVisible,
                    enter = fadeIn(tween(650, delayMillis = 120)) + slideInVertically(
                        initialOffsetY = { 30 },
                        animationSpec = tween(650, delayMillis = 120, easing = FastOutSlowInEasing)
                    )
                ) {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Text(
                            text = "Clinic Services",
                            color = DeepTeal,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        QuickActionsGrid(
                            actions = quickActions,
                            onActionClick = { action ->
                                // navController.navigate(action.route)
                            }
                        )
                    }
                }
            }

            // 4. Departments Horizontal Carousel
            item {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Departments",
                            color = DeepTeal,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = { /* See all departments */ }) {
                            Text(
                                text = "See all",
                                color = PrimaryCyan,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(departments) { dept ->
                            DepartmentCard(department = dept, onClick = { /* Filter by dept */ })
                        }
                    }
                }
            }

            // 5. Urgent / Emergency Support Banner
            item {
                EmergencyBanner(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    onEmergencyClick = { /* Trigger emergency contact / hotline */ }
                )
            }
        }
    }
}

@Composable
private fun DashboardHeader(
    patientName: String,
    onNotificationClick: () -> Unit
) {
    val headerBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF006064), PrimaryCyan)
    )

    Surface(
        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
        color = Color.Transparent,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerBrush)
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(2.dp, AccentCyan),
                    modifier = Modifier.size(48.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.mobi),
                        contentDescription = "MobifabrosClinic logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "MobifabrosClinic",
                        color = Color(0xFFB2EBF2),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Hello, $patientName",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.16f)
            ) {
                IconButton(onClick = onNotificationClick) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun UpcomingAppointmentCard(
    modifier: Modifier = Modifier,
    onViewDetailsClick: () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFB2EBF2)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CardMintBg
                ) {
                    Text(
                        text = "NEXT APPOINTMENT",
                        color = PrimaryCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "Tomorrow • 10:30 AM",
                    color = DeepTeal,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Dr. Grace Mwangi",
                color = DeepTeal,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "General Consultation • Room 4B",
                color = Color(0xFF455A64),
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onViewDetailsClick,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryCyan),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Manage Appointment",
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun QuickActionsGrid(
    actions: List<QuickActionItem>,
    onActionClick: (QuickActionItem) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        actions.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { item ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onActionClick(item) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = item.containerColor,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title,
                                        tint = item.iconTint,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = item.title,
                                color = DeepTeal,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DepartmentCard(
    department: DepartmentItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(145.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE0F2F1))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Surface(
                shape = CircleShape,
                color = CardMintBg,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = department.icon,
                        contentDescription = department.name,
                        tint = PrimaryCyan,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = department.name,
                color = DeepTeal,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = department.doctorsCount,
                color = Color(0xFF607D8B),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun EmergencyBanner(
    modifier: Modifier = Modifier,
    onEmergencyClick: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onEmergencyClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
        border = BorderStroke(1.dp, Color(0xFFFFCDD2))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFFD32F2F),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Emergency,
                        contentDescription = "24/7 Urgent Care",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "24/7 Urgent Clinic Line",
                    color = Color(0xFFB71C1C),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tap for immediate triage or ambulance dispatch",
                    color = Color(0xFF7F0000),
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun DashboardBottomBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val items = listOf(
        Pair("Home", Icons.Outlined.Home),
        Pair("Visits", Icons.Outlined.CalendarMonth),
        Pair("Records", Icons.Outlined.Description),
        Pair("Profile", Icons.Outlined.Person)
    )

    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 6.dp
    ) {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selectedTab == index,
                onClick = { onTabSelected(index) },
                icon = {
                    Icon(
                        imageVector = item.second,
                        contentDescription = item.first
                    )
                },
                label = {
                    Text(
                        text = item.first,
                        fontSize = 12.sp,
                        fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryCyan,
                    selectedTextColor = PrimaryCyan,
                    indicatorColor = CardMintBg,
                    unselectedIconColor = Color(0xFF607D8B),
                    unselectedTextColor = Color(0xFF607D8B)
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    DashboardScreen(rememberNavController(), patientName = "Alex")
}

