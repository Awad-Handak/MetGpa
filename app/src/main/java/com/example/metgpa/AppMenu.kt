package com.example.metgpa

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class AppPage(val title: String) {
    HOME("الرئيسية"),
    REGISTER("تسجيل مواد جديدة"),
    MAP("خريطة المواد"),
    RECOMMEND("الترشيح"),
    CALCULATOR("الحاسبة")
}

private val Navy = Color(0xFF0E1B35)
private val Cream = Color(0xFFFBF8F1)
private val ErrorRed = Color(0xFFB3261E)

@Composable
fun TopMenuBar(
    currentPage: AppPage,
    onPageSelected: (AppPage) -> Unit,
    onLogout: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

        Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Cream)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            currentPage.title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Navy,
            modifier = Modifier.weight(1f)
        )
        Box {
            TextButton(onClick = { menuOpen = true }) {
                Text("☰", fontSize = 22.sp, color = Navy)
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                AppPage.entries.forEach { page ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                page.title,
                                fontWeight = if (page == currentPage) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            menuOpen = false
                            onPageSelected(page)
                        }
                    )
                }
                HorizontalDivider()
                DropdownMenuItem(
                    text = { Text("تسجيل الخروج", color = ErrorRed, fontWeight = FontWeight.Bold) },
                    onClick = {
                        menuOpen = false
                        onLogout()
                    }
                )
            }
        }
    }
}

@Composable
fun PlaceholderPage(title: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream),
        contentAlignment = Alignment.Center
    ) {
        Text("$title: قريبًا", fontSize = 18.sp, color = Navy)
    }
}