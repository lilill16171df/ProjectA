package com.xyanisdev.projecta.feature.cooking

import androidx.compose.runtime.Composable

/** 알람 소리를 한 번 내는 함수. 되풀이는 부르는 쪽이 한다. */
@Composable
expect fun rememberTimerBeep(): () -> Unit
