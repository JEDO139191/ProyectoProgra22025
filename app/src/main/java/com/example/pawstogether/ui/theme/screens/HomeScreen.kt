package com.example.pawstogether.ui.theme.screens
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import com.example.pawstogether.model.PetPost
import com.example.pawstogether.ui.theme.components.*
import com.example.pawstogether.utils.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pawstogether.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController) {
    var currentUserId by remember { mutableStateOf("") }
    var currentUserName by remember { mutableStateOf("") }
    var petPosts by remember { mutableStateOf(listOf<PetPost>()) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()

    LaunchedEffect(Unit) {
        setupUserAndPosts(auth, db) { userId, userName, posts ->
            currentUserId = userId
            currentUserName = userName
            petPosts = posts
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawer(
                drawerState = drawerState,
                navController = navController,
                scope = scope
            )
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Waggy",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = Color.White
                            )
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF003554)
                    ),
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = "Menu",
                                tint = Color.White
                            )
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { navController.navigate("chatbot") },
                    containerColor = Color(0xFF00B4D8)
                ) {
                    Icon(
                        imageVector = Icons.Filled.SmartToy,
                        contentDescription = stringResource(R.string.home_fab_chatbot_desc),
                        tint = Color.White
                    )
                }
            },
            floatingActionButtonPosition = FabPosition.End
        ) { paddingValues ->

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF101820), Color(0xFF182B3A))
                        )
                    )
            ) {
                HomeContent(
                    paddingValues = paddingValues,
                    petPosts = petPosts,
                    currentUserId = currentUserId,
                    currentUserName = currentUserName,
                    onNewPost = { mediaUrl, description ->
                        scope.launch {
                            val newPost = PetPost(
                                id = "",
                                userId = currentUserId,
                                userName = currentUserName,
                                mediaUrl = mediaUrl,
                                description = description,
                                isVideo = false,
                                likes = 0,
                                likedBy = emptyList(),
                                comments = emptyList(),
                                timestamp = System.currentTimeMillis()
                            )
                            handleNewPost(newPost, currentUserId, currentUserName, db)
                        }
                    },
                    onPostInteraction = { action ->
                        scope.launch {
                            handlePostInteraction(action, currentUserId, currentUserName, db)
                        }
                    }
                )
            }
        }
    }
}
