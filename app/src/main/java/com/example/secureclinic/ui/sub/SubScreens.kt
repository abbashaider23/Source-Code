package com.example.secureclinic.ui.sub

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.secureclinic.data.DataRepository
import com.example.secureclinic.data.Doctor
import com.example.secureclinic.data.SenderType
import com.example.secureclinic.theme.MedicalBlue
import com.example.secureclinic.theme.MedicalBlueDark
import com.example.secureclinic.theme.MedicalBlueLight
import com.example.secureclinic.theme.MedicalGrayLight
import com.example.secureclinic.theme.MedicalGreen
import com.example.secureclinic.theme.MedicalGreenLight
import com.example.secureclinic.theme.MedicalWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// 1. REPORT DETAILS SCREEN
@Composable
fun ReportDetailsScreen(
    reportId: String,
    repository: DataRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val labReports by repository.labReports.collectAsState()
    val report = labReports.find { it.id == reportId }
    val scope = rememberCoroutineScope()
    var isDownloading by remember { mutableStateOf(false) }

    ScaffoldHeader(title = "Report Details", onBack = onBack) {
        if (report != null) {
            Column(
                modifier = modifier
                    .background(MedicalBlueLight)
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Secure Locked Lock Banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MedicalWhite),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Certified Encrypted Report", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MedicalBlueDark)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Report Type: ${report.reportType}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MedicalBlueDark)
                        Text("Doctor: ${report.doctorName}", fontSize = 14.sp, color = Color.Gray)
                        Text("Date: ${report.date}", fontSize = 14.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Status: ", fontSize = 14.sp, color = Color.Gray)
                            Text(report.status, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (report.status == "Results Available") MedicalGreen else Color(0xFFFFA500))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Detail Values Description card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MedicalWhite),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Laboratory Findings", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MedicalBlueDark)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = report.detailsText,
                            fontSize = 14.sp,
                            color = MedicalBlueDark,
                            lineHeight = 22.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Download & Share buttons
                Button(
                    onClick = {
                        isDownloading = true
                        scope.launch {
                            delay(1500)
                            repository.downloadReport(reportId)
                            isDownloading = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isDownloading
                ) {
                    Text(
                        text = if (isDownloading) "Downloading PDF..." else if (report.downloaded) "Redownload Certified PDF" else "Download Certified PDF",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                if (report.downloaded && !isDownloading) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("✅", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("File saved in secure vault /Downloads", fontSize = 12.sp, color = MedicalGreen, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .clickable { }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share", tint = MedicalBlue, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share Report Securely", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MedicalBlue)
                }
            }
        }
    }
}

// 2. APPOINTMENT BOOKING SCREEN
@Composable
fun BookAppointmentScreen(
    repository: DataRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val doctors by repository.doctors.collectAsState()
    var selectedDoctor by remember { mutableStateOf<Doctor?>(null) }
    var selectedDate by remember { mutableStateOf("Feb 20, 2026") }
    var selectedTime by remember { mutableStateOf("10:00 AM") }
    var reminderEnabled by remember { mutableStateOf(true) }
    var bookingSuccess by remember { mutableStateOf(false) }
    var isBooking by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    // Pre-populate with first doctor if not set
    if (selectedDoctor == null && doctors.isNotEmpty()) {
        selectedDoctor = doctors.first()
    }

    ScaffoldHeader(title = "Schedule Consultation", onBack = onBack) {
        if (bookingSuccess) {
            // Success view
            Column(
                modifier = modifier
                    .background(MedicalWhite)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(MedicalGreenLight, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = MedicalGreen, modifier = Modifier.size(48.dp))
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text("Appointment Confirmed!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MedicalBlueDark, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "You have successfully booked a session with ${selectedDoctor?.name} on $selectedDate at $selectedTime.",
                    fontSize = 15.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(36.dp))

                Button(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Return to Dashboard", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            // Form view
            Column(
                modifier = modifier
                    .background(MedicalBlueLight)
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Doctor selection row
                Text("Select Specialist", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MedicalBlueDark)
                Spacer(modifier = Modifier.height(10.dp))
                doctors.forEach { doc ->
                    val isSelected = selectedDoctor?.name == doc.name
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { selectedDoctor = doc },
                        colors = CardDefaults.cardColors(containerColor = if (isSelected) MedicalBlueLight else MedicalWhite),
                        shape = RoundedCornerShape(12.dp),
                        border = if (isSelected) BorderStroke(1.5.dp, MedicalBlue) else null
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("👩‍⚕️", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(doc.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MedicalBlueDark)
                                Text(doc.specialty, fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Date selector mock row
                Text("Select Consultation Date", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MedicalBlueDark)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val dates = listOf("Feb 20, 2026", "Feb 21, 2026", "Feb 22, 2026", "Feb 23, 2026")
                    dates.forEach { date ->
                        val isSelected = selectedDate == date
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp)
                                .height(56.dp)
                                .background(if (isSelected) MedicalBlue else MedicalWhite, shape = RoundedCornerShape(10.dp))
                                .border(1.dp, if (isSelected) MedicalBlue else Color.LightGray, RoundedCornerShape(10.dp))
                                .clickable { selectedDate = date },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = date.replace(", 2026", ""),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MedicalWhite else MedicalBlueDark,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Available Time Slots selector row
                Text("Select Available Time", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MedicalBlueDark)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val times = selectedDoctor?.availableSlots ?: listOf("09:00 AM", "10:00 AM", "11:00 AM", "01:00 PM")
                    times.take(4).forEach { time ->
                        val isSelected = selectedTime == time
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp)
                                .height(44.dp)
                                .background(if (isSelected) MedicalBlue else MedicalWhite, shape = RoundedCornerShape(10.dp))
                                .border(1.dp, if (isSelected) MedicalBlue else Color.LightGray, RoundedCornerShape(10.dp))
                                .clickable { selectedTime = time },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = time,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MedicalWhite else MedicalBlueDark
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Reminder switch toggle
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MedicalWhite),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Send Notifications Reminder", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MedicalBlueDark)
                        Switch(
                            checked = reminderEnabled,
                            onCheckedChange = { reminderEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = MedicalGreen, checkedTrackColor = MedicalGreenLight)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                Button(
                    onClick = {
                        isBooking = true
                        scope.launch {
                            delay(1200)
                            repository.bookAppointment(
                                doctorName = selectedDoctor?.name ?: "Dr. Sarah Johnson",
                                specialty = selectedDoctor?.specialty ?: "General Physician",
                                date = selectedDate,
                                time = selectedTime,
                                reminder = reminderEnabled
                            )
                            isBooking = false
                            bookingSuccess = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isBooking
                ) {
                    Text(if (isBooking) "Confirming..." else "Confirm Appointment Slot", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}

// 3. CHAT SCREEN (WhatsApp style layout)
@Composable
fun ChatScreen(
    doctorName: String,
    repository: DataRepository,
    onStartVideoCall: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val chatMessagesMap by repository.chatMessages.collectAsState()
    val messages = chatMessagesMap[doctorName] ?: emptyList()
    var typedText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier.background(MedicalBlueLight)
    ) {
        // Chat Header with status details
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MedicalWhite)
                .padding(top = 28.dp, bottom = 12.dp, start = 12.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Back", tint = MedicalBlueDark)
                }
                Spacer(modifier = Modifier.width(4.dp))
                // Pic bubble
                Box(modifier = Modifier.size(40.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MedicalBlueLight, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👩‍⚕️", fontSize = 20.sp)
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(10.dp)
                            .background(MedicalGreen, shape = CircleShape)
                            .border(1.5.dp, MedicalWhite, CircleShape)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(doctorName, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MedicalBlueDark)
                    Text("Secure clinical consultation", fontSize = 11.sp, color = Color.Gray)
                }
            }

            // Top Video call button
            IconButton(onClick = onStartVideoCall) {
                Icon(Icons.Default.Call, contentDescription = "Video Call", tint = MedicalGreen, modifier = Modifier.size(24.dp))
            }
        }

        // Lock Security Alert
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MedicalBlueLight.copy(alpha = 0.5f))
                .padding(vertical = 6.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Lock, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(10.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("End-to-end encrypted clinic session", fontSize = 10.sp, color = MedicalBlue)
        }

        // Messages list
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState(), reverseScrolling = false)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            messages.forEach { msg ->
                val isPatient = msg.senderType == SenderType.PATIENT
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = if (isPatient) Arrangement.End else Arrangement.Start
                ) {
                    Box(
                        modifier = Modifier
                            .clip(
                                RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isPatient) 16.dp else 0.dp,
                                    bottomEnd = if (isPatient) 0.dp else 16.dp
                                )
                            )
                            .background(if (isPatient) MedicalBlue else MedicalWhite)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Column {
                            Text(
                                text = msg.content,
                                color = if (isPatient) MedicalWhite else MedicalBlueDark,
                                fontSize = 14.sp,
                                lineHeight = 18.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = msg.time,
                                color = if (isPatient) MedicalWhite.copy(alpha = 0.6f) else Color.Gray,
                                fontSize = 9.sp,
                                modifier = Modifier.align(Alignment.End)
                            )
                        }
                    }
                }
            }
        }

        // Bottom input row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MedicalWhite)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mock file attachments
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MedicalBlueLight, shape = CircleShape)
                    .clickable {
                        scope.launch {
                            repository.sendChatMessage(doctorName, "Attached secure prescription request.", isFile = true, fileName = "prescription_req.pdf")
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("➕", fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.width(10.dp))

            OutlinedTextField(
                value = typedText,
                onValueChange = { typedText = it },
                placeholder = { Text("Consult securely...", color = Color.Gray) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MedicalBlue,
                    unfocusedBorderColor = Color.LightGray
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (typedText.isNotEmpty()) {
                            scope.launch {
                                repository.sendChatMessage(doctorName, typedText)
                                typedText = ""
                            }
                        }
                    }
                )
            )

            Spacer(modifier = Modifier.width(10.dp))

            IconButton(
                onClick = {
                    if (typedText.isNotEmpty()) {
                        scope.launch {
                            repository.sendChatMessage(doctorName, typedText)
                            typedText = ""
                        }
                    }
                }
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = MedicalBlue)
            }
        }
    }
}

// 4. VIDEO CONSULTATION SCREEN
@Composable
fun VideoConsultationScreen(
    doctorName: String,
    onEndCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isMuted by remember { mutableStateOf(false) }
    var isCameraOff by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize().background(Color.Black)
    ) {
        // Mock Doctor Video Stream (Large canvas representation)
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("👩‍⚕️", fontSize = 110.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = doctorName,
                    color = MedicalWhite,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Active Clinical Video Call",
                    color = MedicalGreen,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Floating Patient Preview Window
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 40.dp, end = 24.dp)
                .size(width = 100.dp, height = 150.dp)
                .background(MedicalBlueDark, shape = RoundedCornerShape(12.dp))
                .border(2.dp, MedicalWhite, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (isCameraOff) {
                Text("📹 Off", color = Color.Gray, fontSize = 12.sp)
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("👤", fontSize = 48.sp)
                    Text("You (John)", color = MedicalWhite, fontSize = 10.sp)
                }
            }
        }

        // Bottom Call controls layout
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 48.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mute
            IconButton(
                onClick = { isMuted = !isMuted },
                modifier = Modifier
                    .size(56.dp)
                    .background(if (isMuted) Color.Red else MedicalWhite.copy(alpha = 0.2f), shape = CircleShape)
            ) {
                Text(if (isMuted) "🔇" else "🎙️", fontSize = 20.sp)
            }

            // End Call (Red circle button)
            IconButton(
                onClick = onEndCall,
                modifier = Modifier
                    .size(64.dp)
                    .background(Color.Red, shape = CircleShape)
            ) {
                Text("📞", fontSize = 24.sp, modifier = Modifier.background(Color.Transparent))
            }

            // Camera toggle
            IconButton(
                onClick = { isCameraOff = !isCameraOff },
                modifier = Modifier
                    .size(56.dp)
                    .background(if (isCameraOff) Color.Red else MedicalWhite.copy(alpha = 0.2f), shape = CircleShape)
            ) {
                Text(if (isCameraOff) "🚫" else "📹", fontSize = 20.sp)
            }
        }
    }
}

// 5. NOTIFICATIONS SCREEN
@Composable
fun NotificationsScreen(
    repository: DataRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val notifications by repository.notifications.collectAsState()
    val scope = rememberCoroutineScope()

    ScaffoldHeader(title = "Notifications", onBack = onBack) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MedicalBlueLight)
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Clinical Alerts", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MedicalBlueDark)
                Text(
                    text = "Mark all as read",
                    fontSize = 13.sp,
                    color = MedicalBlue,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        scope.launch { repository.markAllNotificationsAsRead() }
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                notifications.forEach { alert ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = MedicalWhite),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        if (alert.isRead) MedicalGrayLight else MedicalBlueLight,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                val icon = when (alert.type) {
                                    "appointment" -> "📅"
                                    "report" -> "📄"
                                    else -> "💬"
                                }
                                Text(icon, fontSize = 16.sp)
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = alert.title,
                                        fontSize = 14.sp,
                                        fontWeight = if (alert.isRead) FontWeight.Normal else FontWeight.Bold,
                                        color = MedicalBlueDark
                                    )
                                    Text(alert.timestamp, fontSize = 10.sp, color = Color.Gray)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(alert.body, fontSize = 12.sp, color = Color.Gray, lineHeight = 16.sp)
                            }
                        }
                    }
                }

                if (notifications.isEmpty()) {
                    Text("No alerts at this moment.", color = Color.Gray, fontSize = 14.sp, modifier = Modifier.padding(vertical = 24.dp))
                }
            }
        }
    }
}

// SHARED HEADER LAYOUT
@Composable
fun ScaffoldHeader(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MedicalWhite)
                .padding(top = 28.dp, bottom = 12.dp, start = 12.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Back", tint = MedicalBlueDark)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MedicalBlueDark)
        }
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
    }
}
