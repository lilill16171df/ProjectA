package com.xyanisdev.projecta.feature.cooking

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember

@Composable
actual fun rememberTimerBeep(): () -> Unit {
    // 오디오 자원을 얻지 못하는 기기에서는 생성자가 예외를 던진다. 그때는 진동과 화면으로만 알린다.
    val tone = remember {
        try {
            ToneGenerator(AudioManager.STREAM_ALARM, ToneGenerator.MAX_VOLUME)
        } catch (_: RuntimeException) {
            null
        }
    }
    DisposableEffect(tone) { onDispose { tone?.release() } }
    return remember(tone) { { tone?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 900) } }
}
