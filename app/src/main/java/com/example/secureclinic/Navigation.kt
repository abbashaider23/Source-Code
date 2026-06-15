package com.example.secureclinic

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.secureclinic.data.DefaultDataRepository
import com.example.secureclinic.ui.splash.SplashScreen
import com.example.secureclinic.ui.onboarding.OnboardingScreen
import com.example.secureclinic.ui.auth.LoginScreen
import com.example.secureclinic.ui.auth.SignUpScreen
import com.example.secureclinic.ui.auth.ForgotPasswordScreen
import com.example.secureclinic.ui.auth.OtpVerifyScreen
import com.example.secureclinic.ui.dashboard.DashboardScreen
import com.example.secureclinic.ui.sub.ReportDetailsScreen
import com.example.secureclinic.ui.sub.BookAppointmentScreen
import com.example.secureclinic.ui.sub.ChatScreen
import com.example.secureclinic.ui.sub.VideoConsultationScreen
import com.example.secureclinic.ui.sub.NotificationsScreen

@Composable
fun MainNavigation() {
  val repository = remember { DefaultDataRepository() }
  val backStack = rememberNavBackStack(Splash)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryProvider =
      entryProvider {
        entry<Splash> {
          SplashScreen(
            onNavigateToOnboarding = {
              backStack.removeLastOrNull()
              backStack.add(Onboarding)
            },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<Onboarding> {
          OnboardingScreen(
            onGetStarted = {
              backStack.removeLastOrNull()
              backStack.add(Login)
            },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<Login> {
          LoginScreen(
            repository = repository,
            onLoginSuccess = {
              backStack.removeLastOrNull()
              backStack.add(Main)
            },
            onNavigateToSignUp = { backStack.add(SignUp) },
            onNavigateToForgotPassword = { backStack.add(ForgotPassword) },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<SignUp> {
          SignUpScreen(
            repository = repository,
            onSignUpSuccess = { contact ->
              backStack.removeLastOrNull()
              backStack.add(OtpVerify(contact))
            },
            onBack = { backStack.removeLastOrNull() },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<ForgotPassword> {
          ForgotPasswordScreen(
            onResetLinkSent = { contact ->
              backStack.removeLastOrNull()
              backStack.add(OtpVerify(contact))
            },
            onBack = { backStack.removeLastOrNull() },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<OtpVerify> { key ->
          OtpVerifyScreen(
            contact = key.contact,
            onVerifySuccess = {
              // Clear auth stack and navigate to Main
              backStack.removeLastOrNull()
              backStack.add(Main)
            },
            onBack = { backStack.removeLastOrNull() },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<Main> {
          DashboardScreen(
            repository = repository,
            onNavigate = { navKey -> backStack.add(navKey) },
            onLogout = {
              // Log out and return to Login screen
              backStack.removeLastOrNull()
              backStack.add(Login)
            },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<ReportDetails> { key ->
          ReportDetailsScreen(
            reportId = key.reportId,
            repository = repository,
            onBack = { backStack.removeLastOrNull() },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<BookAppointment> {
          BookAppointmentScreen(
            repository = repository,
            onBack = { backStack.removeLastOrNull() },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<Chat> { key ->
          ChatScreen(
            doctorName = key.doctorName,
            repository = repository,
            onStartVideoCall = { backStack.add(VideoConsultation(key.doctorName)) },
            onBack = { backStack.removeLastOrNull() },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<VideoConsultation> { key ->
          VideoConsultationScreen(
            doctorName = key.doctorName,
            onEndCall = { backStack.removeLastOrNull() },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<Notifications> {
          NotificationsScreen(
            repository = repository,
            onBack = { backStack.removeLastOrNull() },
            modifier = Modifier.fillMaxSize()
          )
        }
      },
  )
}
