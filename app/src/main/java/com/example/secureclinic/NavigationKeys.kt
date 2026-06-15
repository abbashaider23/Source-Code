package com.example.secureclinic

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Splash : NavKey
@Serializable data object Onboarding : NavKey
@Serializable data object Login : NavKey
@Serializable data object SignUp : NavKey
@Serializable data object ForgotPassword : NavKey
@Serializable data class OtpVerify(val contact: String) : NavKey
@Serializable data object Main : NavKey
@Serializable data class ReportDetails(val reportId: String) : NavKey
@Serializable data object BookAppointment : NavKey
@Serializable data class Chat(val doctorName: String) : NavKey
@Serializable data class VideoConsultation(val doctorName: String) : NavKey
@Serializable data object Notifications : NavKey

