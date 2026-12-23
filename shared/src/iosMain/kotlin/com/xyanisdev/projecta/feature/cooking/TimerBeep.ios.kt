package com.xyanisdev.projecta.feature.cooking

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.AudioToolbox.AudioServicesPlayAlertSound

private const val ALARM_SOUND_ID = 1005u

@Composable
actual fun rememberTimerBeep(): () -> Unit = remember { { AudioServicesPlayAlertSound(ALARM_SOUND_ID) } }
