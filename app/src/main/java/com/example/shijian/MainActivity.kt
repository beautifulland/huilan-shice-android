package com.example.shijian

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import com.example.shijian.data.Session
import com.example.shijian.data.Settings
import com.example.shijian.ui.components.AuthBackground
import com.example.shijian.ui.components.InkCarouselBackdrop
import com.example.shijian.ui.screens.LoginScreen
import com.example.shijian.ui.screens.MainScreen
import com.example.shijian.ui.screens.RegisterScreen
import com.example.shijian.ui.theme.ShiJianTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 只有一个 Activity,换页面就是改这个 page
        setContent {
            val session = remember { Session(this@MainActivity) }
            val settings = remember { Settings(this@MainActivity) }

            // 之前登录过就直接进主界面
            val pageState = remember { mutableStateOf(if (session.isLoggedIn()) "main" else "login") }
            val userIdState = remember { mutableStateOf(session.userId()) }
            val accountState = remember { mutableStateOf(session.account()) }
            // 注册完回登录页,账号先填好
            val prefillState = remember { mutableStateOf("") }

            // 0 跟系统 1 浅色 2 深色
            val themeModeState = remember { mutableStateOf(settings.themeMode()) }
            val systemDark = isSystemInDarkTheme()
            val darkNow = when (themeModeState.value) {
                1 -> false
                2 -> true
                else -> systemDark
            }

            // 状态栏的字也要跟着深浅变,不然看不见
            SideEffect {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !darkNow
                controller.isAppearanceLightNavigationBars = !darkNow
            }

            ShiJianTheme(darkTheme = darkNow) {
                val page = pageState.value

                val screen: @Composable () -> Unit = {
                    // 这里统一避让状态栏和底部手势条
                    Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
                        if (page == "login") {
                            LoginScreen(
                                prefillAccount = prefillState.value,
                                onLoginSuccess = { account ->
                                    userIdState.value = session.userId()
                                    accountState.value = account
                                    prefillState.value = ""
                                    pageState.value = "main"
                                },
                                onGoRegister = {
                                    pageState.value = "register"
                                }
                            )
                        } else if (page == "register") {
                            RegisterScreen(
                                onRegisterSuccess = { account, password ->
                                    prefillState.value = account
                                    // 注册完先把账号密码记上,省得再输
                                    session.setRemember(true, account, password)
                                    pageState.value = "login"
                                },
                                onBack = {
                                    pageState.value = "login"
                                }
                            )
                        } else {
                            MainScreen(
                                userId = userIdState.value,
                                account = accountState.value,
                                themeMode = themeModeState.value,
                                onThemeChange = { mode ->
                                    settings.setThemeMode(mode)
                                    themeModeState.value = mode
                                },
                                onLogout = {
                                    session.logout()
                                    pageState.value = "login"
                                }
                            )
                        }
                    }
                }

                if (page == "login" || page == "register") {
                    AuthBackground { screen() }
                } else {
                    InkCarouselBackdrop { screen() }
                }
            }
        }
    }
}
