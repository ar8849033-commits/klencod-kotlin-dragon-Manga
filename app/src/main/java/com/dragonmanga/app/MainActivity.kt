
package com.dragonmanga.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

private val Background = Color(0xFF101018)
private val SurfaceDark = Color(0xFF1C1C29)
private val Purple = Color(0xFF925CFF)
private val White = Color(0xFFF5F3FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            DragonMangaApp()
        }
    }
}

@Composable
fun DragonMangaApp() {
    var selectedTab by remember { mutableIntStateOf(0) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Purple,
            background = Background,
            surface = SurfaceDark
        )
    ) {
        Scaffold(
            containerColor = Background,
            bottomBar = {
                NavigationBar(
                    containerColor = SurfaceDark
                ) {
                    val tabs = listOf(
                        Icons.Default.Home to "الرئيسية",
                        Icons.Default.Explore to "اكتشف",
                        Icons.Default.Bookmark to "مكتبتي",
                        Icons.Default.Person to "حسابي"
                    )

                    tabs.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = {
                                Icon(item.first, contentDescription = null)
                            },
                            label = { Text(item.second) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Purple,
                                selectedTextColor = Purple,
                                indicatorColor = Color(0xFF33264C)
                            )
                        )
                    }
                }
            }
        ) { padding ->

            when (selectedTab) {
                0 -> HomeScreen(
                    Modifier.padding(padding)
                )
                1 -> ReaderLibraryScreen(
                    Modifier.padding(padding)
                )
                2 -> ReaderLibraryScreen(
                    Modifier.padding(padding)
                )
                else -> ProfileScreen(
                    Modifier.padding(padding)
                )
            }
        }
    }
}

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    var openReader by remember { mutableStateOf(false) }

    if (openReader) {
        MangaReaderScreen(
            onBack = { openReader = false }
        )
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
    ) {
        item {
            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "DRAGON MANGA",
                        color = Purple,
                        fontSize = 23.sp
                    )
                    Text(
                        "عالم المانهوا بين يديك",
                        color = Color.LightGray,
                        fontSize = 13.sp
                    )
                }

                Icon(
                    Icons.Default.Notifications,
                    contentDescription = null,
                    tint = White
                )
            }

            Spacer(Modifier.height(25.dp))

            Text(
                "اكتشف عالم المانهوا",
                color = White,
                fontSize = 24.sp
            )

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = { openReader = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Purple
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.MenuBook, null)
                Spacer(Modifier.width(8.dp))
                Text("ابدأ القراءة")
            }

            Spacer(Modifier.height(25.dp))

            Text(
                "المكتبة",
                color = White,
                fontSize = 21.sp
            )

            Spacer(Modifier.height(12.dp))
        }

        items(
            listOf(
                "Solo Leveling",
                "Omniscient Reader",
                "The Beginning After The End"
            )
        ) { manga ->

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clickable { openReader = true },
                colors = CardDefaults.cardColors(
                    containerColor = SurfaceDark
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = Purple
                    )

                    Spacer(Modifier.width(15.dp))

                    Column {
                        Text(manga, color = White)
                        Text(
                            "مانهوا • اضغط للقراءة",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(Modifier.weight(1f))

                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = White
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(20.dp))
            Text(
                "Dragon Manga © 2026",
                color = Color.Gray,
                modifier = Modifier.padding(10.dp)
            )
        }
    }
}

@Composable
fun ReaderLibraryScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            "مكتبتي",
            color = White,
            fontSize = 26.sp
        )

        Spacer(Modifier.height(15.dp))

        Text(
            "ستظهر هنا المانهوا المحفوظة والفصول التي تقرأها.",
            color = Color.LightGray
        )
    }
}

@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            "حسابي",
            color = White,
            fontSize = 26.sp
        )

        Spacer(Modifier.height(15.dp))

        Text(
            "مرحباً بك في Dragon Manga",
            color = Color.LightGray
        )
    }
}

@Composable
fun MangaReaderScreen(onBack: () -> Unit) {
    var selectedImage by remember { mutableStateOf<android.net.Uri?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        selectedImage = uri
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "رجوع",
                    tint = White
                )
            }

            Text(
                "قارئ المانهوا",
                color = White,
                fontSize = 20.sp
            )
        }

        Button(
            onClick = {
                imagePicker.launch("image/*")
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Purple
            )
        ) {
            Icon(Icons.Default.AddPhotoAlternate, null)
            Spacer(Modifier.width(8.dp))
            Text("استيراد صفحة مانهوا")
        }

        Spacer(Modifier.height(15.dp))

        selectedImage?.let { uri ->
            AsyncImage(
                model = uri,
                contentDescription = "صفحة المانهوا",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        } ?: Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "استورد صورة مانهوا للبدء بالقراءة",
                color = Color.LightGray
            )
        }
    }
}
