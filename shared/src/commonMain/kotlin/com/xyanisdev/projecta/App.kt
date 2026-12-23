package com.xyanisdev.projecta

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.xyanisdev.projecta.navigation.AppNavHost
import com.xyanisdev.projecta.ui.theme.AppTheme
import com.xyanisdev.projecta.ui.theme.ProjectATheme

@Composable
fun App() {
    ProjectATheme {
        AppNavHost(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.background)
        )
    }
}
