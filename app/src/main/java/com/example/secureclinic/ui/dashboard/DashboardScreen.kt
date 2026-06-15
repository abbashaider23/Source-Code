package com.example.secureclinic.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavKey
import com.example.secureclinic.BookAppointment
import com.example.secureclinic.Chat
import com.example.secureclinic.Notifications
import com.example.secureclinic.ReportDetails
import com.example.secureclinic.data.Appointment
import com.example.secureclinic.data.DataRepository
import com.example.secureclinic.data.Doctor
import com.example.secureclinic.data.LabReport
import com.example.secureclinic.data.UserProfile
import com.example.secureclinic.theme.MedicalBlue
import com.example.secureclinic.theme.MedicalBlueDark
import com.example.secureclinic.theme.MedicalBlueLight
import com.example.secureclinic.theme.MedicalGrayLight
import com.example.secureclinic.theme.MedicalGreen
import com.example.secureclinic.theme.MedicalGreenLight
import com.example.secureclinic.theme.MedicalWhite
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    repository: DataRepository,
    onNavigate: (NavKey) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Home, 1: Appointments, 2: Reports, 3: Chat, 4: Profile

    val userProfile by repository.userProfile.collectAsState()
    val labReports by repository.labReports.collectAsState()
    val appointments by repository.appointments.collectAsState()
    val doctors by repository.doctors.collectAsState()
    val notifications by repository.notifications.collectAsState()
    val isLoading by repository.isLoading.collectAsState()

    val unreadNotificationsCount = notifications.count { !it.isRead }
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar(
                containerColor = MedicalWhite,
                tonalElevation = 8.dp
            ) {
                val items = listOf("Home", "Appointments", "Reports", "Chat", "Profile")
                val icons = listOf("🏠", "📅", "📄", "💬", "👤")

                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        label = { Text(item, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        icon = { Text(icons[index], fontSize = 20.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MedicalBlue,
                            selectedTextColor = MedicalBlue,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray,
                            indicatorColor = MedicalBlueLight
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                0 -> HomeTab(
                    userProfile = userProfile,
                    appointments = appointments,
                    labReports = labReports,
                    unreadNotificationsCount = unreadNotificationsCount,
                    onNavigate = onNavigate,
                    onViewAllReports = { selectedTab = 2 }
                )
                1 -> AppointmentsTab(
                    appointments = appointments,
                    onBookNew = { onNavigate(BookAppointment) },
                    onCancel = { aptId ->
                        scope.launch { repository.cancelAppointment(aptId) }
                    }
                )
                2 -> ReportsTab(
                    labReports = labReports,
                    onReportClick = { reportId -> onNavigate(ReportDetails(reportId)) }
                )
                3 -> ChatTab(
                    doctors = doctors,
                    onDoctorClick = { docName -> onNavigate(Chat(docName)) }
                )
                4 -> ProfileTab(
                    userProfile = userProfile,
                    onToggle2FA = { enabled ->
                        scope.launch { repository.toggle2FA(enabled) }
                    },
                    onToggleBiometric = { enabled ->
                        scope.launch { repository.toggleBiometrics(enabled) }
                    },
                    onLogout = onLogout
                )
            }

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f))
                        .clickable(enabled = false) {},
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MedicalBlue)
                }
            }
        }
    }
}

// 1. HOME TAB
@Composable
fun HomeTab(
    userProfile: UserProfile,
    appointments: List<Appointment>,
    labReports: List<LabReport>,
    unreadNotificationsCount: Int,
    onNavigate: (NavKey) -> Unit,
    onViewAllReports: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedicalBlue) // Soft blue headers
    ) {
        // Welcome Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Good Morning",
                    color = MedicalWhite.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
                Text(
                    text = userProfile.name,
                    color = MedicalWhite,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Notification Bell with Badge
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(MedicalWhite.copy(alpha = 0.15f), shape = CircleShape)
                    .clickable { onNavigate(Notifications) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notifications",
                    tint = MedicalWhite
                )

                if (unreadNotificationsCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(10.dp)
                            .background(Color.Red, shape = CircleShape)
                    )
                }
            }
        }

        // Curved background for dashboard body
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MedicalBlueLight, shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // Action Grid
            Row(modifier = Modifier.fillMaxWidth()) {
                GridCard(
                    title = "View Lab Reports",
                    emoji = "📄",
                    colorTint = MedicalBlue,
                    modifier = Modifier.weight(1f),
                    onClick = onViewAllReports
                )
                Spacer(modifier = Modifier.width(16.dp))
                GridCard(
                    title = "Book Appointment",
                    emoji = "📅",
                    colorTint = MedicalGreen,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(BookAppointment) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                GridCard(
                    title = "Chat with Doctor",
                    emoji = "💬",
                    colorTint = MedicalBlue,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Chat("Dr. Sarah Johnson")) }
                )
                Spacer(modifier = Modifier.width(16.dp))
                GridCard(
                    title = "Video Consultation",
                    emoji = "🎥",
                    colorTint = MedicalGreen,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Chat("Dr. Sarah Johnson")) } // Goes to doctor chat to trigger call
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Upcoming Appointment Card
            Text(
                text = "Upcoming Appointment",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MedicalBlueDark
            )
            Spacer(modifier = Modifier.height(12.dp))

            val activeAppointment = appointments.firstOrNull { it.status == "Scheduled" }
            if (activeAppointment != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MedicalWhite),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Blue calendar icon box
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(MedicalBlueLight, shape = RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.DateRange, contentDescription = null, tint = MedicalBlue)
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeAppointment.doctorName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MedicalBlueDark
                            )
                            Text(
                                text = activeAppointment.specialty,
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("📅 ${activeAppointment.date}", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("🕒 ${activeAppointment.time}", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                            }
                        }

                        Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
                    }
                }
            } else {
                Text(
                    text = "No scheduled appointments.",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Recent Lab Report summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Lab Report",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MedicalBlueDark
                )
                Text(
                    text = "View All",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MedicalBlue,
                    modifier = Modifier.clickable { onViewAllReports() }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val recentReport = labReports.firstOrNull()
            if (recentReport != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(ReportDetails(recentReport.id)) },
                    colors = CardDefaults.cardColors(containerColor = MedicalWhite),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Green document box
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(MedicalGreenLight, shape = RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📄", fontSize = 24.sp)
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = recentReport.reportType,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MedicalBlueDark
                            )
                            Text(
                                text = recentReport.date,
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("✅", fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(recentReport.status, fontSize = 12.sp, color = MedicalGreen, fontWeight = FontWeight.Bold)
                            }
                        }

                        Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun GridCard(
    title: String,
    emoji: String,
    colorTint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(120.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MedicalWhite),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(colorTint.copy(alpha = 0.15f), shape = RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 20.sp)
            }

            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MedicalBlueDark,
                lineHeight = 18.sp
            )
        }
    }
}

// 2. APPOINTMENTS TAB
@Composable
fun AppointmentsTab(
    appointments: List<Appointment>,
    onBookNew: () -> Unit,
    onCancel: (String) -> Unit
) {
    var filterUpcoming by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedicalBlueLight)
            .padding(24.dp)
    ) {
        Text("Appointments", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MedicalBlueDark)
        Text("Manage your appointments", fontSize = 14.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(20.dp))

        // Book New button
        Button(
            onClick = onBookNew,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Book New Appointment", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Tab switcher: Upcoming vs Past
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.LightGray.copy(alpha = 0.3f), shape = RoundedCornerShape(12.dp))
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .background(if (filterUpcoming) MedicalWhite else Color.Transparent, shape = RoundedCornerShape(8.dp))
                    .clickable { filterUpcoming = true },
                contentAlignment = Alignment.Center
            ) {
                Text("Upcoming", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (filterUpcoming) MedicalBlueDark else Color.Gray)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .background(if (!filterUpcoming) MedicalWhite else Color.Transparent, shape = RoundedCornerShape(8.dp))
                    .clickable { filterUpcoming = false },
                contentAlignment = Alignment.Center
            ) {
                Text("Past", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (!filterUpcoming) MedicalBlueDark else Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val filteredList = appointments.filter {
            if (filterUpcoming) it.status == "Scheduled" else it.status == "Canceled" || it.id == "APT-102"
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            filteredList.forEach { apt ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MedicalWhite),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(MedicalBlueLight, shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("👤", fontSize = 18.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(apt.doctorName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MedicalBlueDark)
                                Text(apt.specialty, fontSize = 13.sp, color = Color.Gray)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Column {
                            Text("📅 ${apt.date}", fontSize = 13.sp, color = Color.Gray)
                            Text("🕒 ${apt.time}", fontSize = 13.sp, color = Color.Gray)
                            Text("📍 ${apt.room}", fontSize = 13.sp, color = Color.Gray)
                        }

                        if (filterUpcoming && apt.status == "Scheduled") {
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Text(
                                    text = "Cancel",
                                    color = Color.Red,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clickable { onCancel(apt.id) }
                                        .padding(8.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (filteredList.isEmpty()) {
                Text(
                    text = "No appointments found.",
                    color = Color.Gray,
                    modifier = Modifier.padding(vertical = 24.dp),
                    fontSize = 14.sp
                )
            }
        }
    }
}

// 3. REPORTS TAB
@Composable
fun ReportsTab(
    labReports: List<LabReport>,
    onReportClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedicalBlueLight)
            .padding(24.dp)
    ) {
        Text("Lab Reports", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MedicalBlueDark)
        Text("Access clinical documents securely", fontSize = 14.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            labReports.forEach { report ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable { onReportClick(report.id) },
                    colors = CardDefaults.cardColors(containerColor = MedicalWhite),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    if (report.status == "Results Available") MedicalGreenLight else Color.LightGray.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(8.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📄", fontSize = 20.sp)
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = report.reportType,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MedicalBlueDark
                                )
                                if (report.isSecure) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Secure",
                                        tint = MedicalBlue,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                            Text(report.date, fontSize = 12.sp, color = Color.Gray)

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = report.status,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (report.status == "Results Available") MedicalGreen else Color(0xFFFFA500) // Orange
                            )
                        }

                        Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
                    }
                }
            }
        }
    }
}

// 4. CHAT TAB
@Composable
fun ChatTab(
    doctors: List<Doctor>,
    onDoctorClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedicalBlueLight)
            .padding(24.dp)
    ) {
        Text("Real-Time Chat", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MedicalBlueDark)
        Text("Consult with your clinical staff", fontSize = 14.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            doctors.forEach { doc ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable { onDoctorClick(doc.name) },
                    colors = CardDefaults.cardColors(containerColor = MedicalWhite),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Profile bubble with Online status dot
                        Box(modifier = Modifier.size(48.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MedicalBlueLight, shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("👩‍⚕️", fontSize = 24.sp)
                            }

                            if (doc.isOnline) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(12.dp)
                                        .background(MedicalGreen, shape = CircleShape)
                                        .border(2.dp, MedicalWhite, CircleShape)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = doc.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MedicalBlueDark
                            )
                            Text(doc.specialty, fontSize = 12.sp, color = Color.Gray)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(if (doc.isOnline) "Online" else "Offline", fontSize = 11.sp, color = if (doc.isOnline) MedicalGreen else Color.Gray, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

// 5. PROFILE TAB
@Composable
fun ProfileTab(
    userProfile: UserProfile,
    onToggle2FA: (Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedicalBlueLight)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text("Profile & Settings", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MedicalBlueDark)
        Spacer(modifier = Modifier.height(16.dp))

        // Personal details card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MedicalWhite),
            shape = RoundedCornerShape(18.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(MedicalBlueLight, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("👤", fontSize = 28.sp)
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(userProfile.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MedicalBlueDark)
                    Text(userProfile.email, fontSize = 13.sp, color = Color.Gray)
                    Text(userProfile.phone, fontSize = 13.sp, color = Color.Gray)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Security Settings", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MedicalBlueDark)
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MedicalWhite),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Biometrics toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🧬", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Enable Biometric Login", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MedicalBlueDark)
                    }
                    Switch(
                        checked = userProfile.isBiometricEnabled,
                        onCheckedChange = onToggleBiometric,
                        colors = SwitchDefaults.colors(checkedThumbColor = MedicalGreen, checkedTrackColor = MedicalGreenLight)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 2FA toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🔒", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Enable Two-Factor (2FA)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MedicalBlueDark)
                    }
                    Switch(
                        checked = userProfile.is2faEnabled,
                        onCheckedChange = onToggle2FA,
                        colors = SwitchDefaults.colors(checkedThumbColor = MedicalGreen, checkedTrackColor = MedicalGreenLight)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Privacy Policy & Logout
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MedicalWhite),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Privacy Policy & Terms", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MedicalBlueDark)
                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLogout() }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Log Out", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                    Text("🚪", fontSize = 16.sp)
                }
            }
        }
    }
}
