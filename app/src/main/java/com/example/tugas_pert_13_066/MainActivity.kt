package com.example.tugas_pert_13_066

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.example.tugas_pert_13_066.data.DatabaseHelper
import com.example.tugas_pert_13_066.data.RemoteApi
import com.example.tugas_pert_13_066.security.TokenManager
import com.example.tugas_pert_13_066.ui.screens.AuthScreen
import com.example.tugas_pert_13_066.ui.screens.CustomerScreen
import com.example.tugas_pert_13_066.ui.screens.OrderScreen
import com.example.tugas_pert_13_066.ui.screens.ProductScreen

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                val tokenManager = remember { TokenManager(this) }
                var isLoggedIn by remember { mutableStateOf(tokenManager.isLoggedIn()) }
                var currentUsername by remember { mutableStateOf(tokenManager.getUsername() ?: "") }
                var currentRole by remember { mutableStateOf(tokenManager.getRole()) }

                LaunchedEffect(Unit) {
                    RemoteApi.setToken(tokenManager.getToken())
                }

                if (!isLoggedIn) {
                    AuthScreen(
                        onAuthSuccess = { result ->
                            tokenManager.saveSession(result.token, result.username, result.role)
                            RemoteApi.setToken(result.token)
                            currentUsername = result.username
                            currentRole = result.role
                            isLoggedIn = true
                        }
                    )
                } else {
                    val db = remember { DatabaseHelper(this) }
                    var selectedTab by remember { mutableIntStateOf(0) }

                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Column {
                                        Text(
                                            text = "RajutKu (066)",
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "$currentUsername • ${currentRole.uppercase()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                actions = {
                                    IconButton(
                                        onClick = {
                                            tokenManager.clearSession()
                                            RemoteApi.setToken(null)
                                            currentUsername = ""
                                            currentRole = "user"
                                            isLoggedIn = false
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ExitToApp,
                                            contentDescription = "Logout"
                                        )
                                    }
                                }
                            )
                        },
                        bottomBar = {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = selectedTab == 0,
                                    onClick = { selectedTab = 0 },
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Default.List,
                                            contentDescription = "Produk"
                                        )
                                    },
                                    label = { Text("Produk") }
                                )
                                NavigationBarItem(
                                    selected = selectedTab == 1,
                                    onClick = { selectedTab = 1 },
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = "Pelanggan"
                                        )
                                    },
                                    label = { Text("Pelanggan") }
                                )
                                NavigationBarItem(
                                    selected = selectedTab == 2,
                                    onClick = { selectedTab = 2 },
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Default.ShoppingCart,
                                            contentDescription = "Pesanan"
                                        )
                                    },
                                    label = { Text("Pesanan") }
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding)) {
                            when (selectedTab) {
                                0 -> ProductScreen(db)
                                1 -> CustomerScreen(db)
                                2 -> OrderScreen(db)
                            }
                        }
                    }
                }
            }
        }
    }
}