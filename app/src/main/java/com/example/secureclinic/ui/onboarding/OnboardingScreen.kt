package com.example.secureclinic.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.secureclinic.theme.MedicalBlue
import com.example.secureclinic.theme.MedicalBlueLight
import com.example.secureclinic.theme.MedicalGreen
import com.example.secureclinic.theme.MedicalWhite

data class OnboardingPage(
    val title: String,
    val description: String,
    val iconEmoji: String
)

@Composable
fun OnboardingScreen(
    onGetStarted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pages = listOf(
        OnboardingPage(
            title = "Secure Access to Reports",
            description = "Access and download your certified lab results immediately. Encrypted and protected with standard medical security protocols.",
            iconEmoji = "📄"
        ),
        OnboardingPage(
            title = "Easy Appointment Booking",
            description = "Schedule, reschedule or cancel medical appointments in seconds. Pick a slot that fits your day directly from our live calendar.",
            iconEmoji = "📅"
        ),
        OnboardingPage(
            title = "Real-time Doctor Chat",
            description = "Get direct access to your doctor for followups and daily questions. Send details, ask about symptoms and upload photos securely.",
            iconEmoji = "💬"
        ),
        OnboardingPage(
            title = "Video Consultations",
            description = "Avoid travel and join telemedicine video sessions from home. Clean full-screen interface with active high-quality audio and video.",
            iconEmoji = "🎥"
        )
    )

    var currentPageIndex by remember { mutableStateOf(0) }
    val page = pages[currentPageIndex]

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MedicalWhite)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Skip Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = "Skip",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MedicalBlue,
                modifier = Modifier
                    .clickable { onGetStarted() }
                    .padding(8.dp)
            )
        }

        // Illustration Box (Stylized Emoji container)
        AnimatedContent(
            targetState = page,
            transitionSpec = {
                fadeIn(tween(300)) togetherWith fadeOut(tween(300))
            },
            label = "PageIllustration"
        ) { currentPage ->
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .background(MedicalBlueLight, shape = RoundedCornerShape(110.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = currentPage.iconEmoji,
                    fontSize = 96.sp
                )
            }
        }

        // Title and Description Section
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            AnimatedContent(
                targetState = page,
                transitionSpec = {
                    fadeIn(tween(300)) togetherWith fadeOut(tween(300))
                },
                label = "PageText"
            ) { currentPage ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = currentPage.title,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = currentPage.description,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Slide Dots
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                pages.forEachIndexed { index, _ ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (index == currentPageIndex) 12.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (index == currentPageIndex) MedicalBlue else MedicalBlueLight)
                    )
                }
            }
        }

        // CTA Section
        Button(
            onClick = {
                if (currentPageIndex < pages.lastIndex) {
                    currentPageIndex++
                } else {
                    onGetStarted()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MedicalBlue,
                contentColor = MedicalWhite
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (currentPageIndex == pages.lastIndex) "Get Started" else "Next",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
