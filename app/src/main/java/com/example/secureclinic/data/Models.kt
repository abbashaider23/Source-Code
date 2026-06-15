package com.example.secureclinic.data

import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val isBiometricEnabled: Boolean = false,
    val is2faEnabled: Boolean = false,
    val password: String = "" // Added for simple Firestore-based login
)

@Serializable
data class LabReport(
    val id: String = "",
    val userId: String = "",
    val date: String = "",
    val reportType: String = "",
    val status: String = "", // e.g. "Results Available", "Pending"
    val isSecure: Boolean = true,
    val downloaded: Boolean = false,
    val detailsText: String = "",
    val doctorName: String = ""
)

@Serializable
data class Appointment(
    val id: String = "",
    val userId: String = "",
    val doctorName: String = "",
    val specialty: String = "",
    val date: String = "",
    val time: String = "",
    val room: String = "",
    val status: String = "", // e.g. "Scheduled", "Canceled"
    val isReminderEnabled: Boolean = true
)

@Serializable
enum class SenderType {
    PATIENT, DOCTOR
}

@Serializable
data class ChatMessage(
    val id: String = "",
    val senderType: SenderType = SenderType.PATIENT,
    val content: String = "",
    val time: String = "",
    val isUploadedFile: Boolean = false,
    val fileName: String? = null
)

@Serializable
data class Doctor(
    val name: String = "",
    val specialty: String = "",
    val isOnline: Boolean = false,
    val availableSlots: List<String> = emptyList()
)

@Serializable
data class NotificationAlert(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val timestamp: String = "",
    val isRead: Boolean = false,
    val type: String = "" // e.g. "appointment", "report", "chat"
)

@Serializable
data class ChatRoom(
    val userId: String = "",
    val doctorName: String = "",
    val messages: List<ChatMessage> = emptyList()
)
