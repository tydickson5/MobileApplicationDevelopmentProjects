package edu.virginia.cs4720.caravyn

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import edu.virginia.cs4720.caravyn.Map.Views.MapScreen
import edu.virginia.cs4720.caravyn.Post.Views.CreatePostScreen
import edu.virginia.cs4720.caravyn.Post.Views.PostDetailScreen
import edu.virginia.cs4720.caravyn.Profile.ProfileViewModel
import edu.virginia.cs4720.caravyn.Profile.Views.AccountScreen
import edu.virginia.cs4720.caravyn.Profile.Views.UserProfileScreen
import edu.virginia.cs4720.caravyn.location.LOCATION_PERMISSIONS
import edu.virginia.cs4720.caravyn.location.hasLocationPermission
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.time.withTimeoutOrNull
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds

private data class Tab(val route: String, val icon: ImageVector, val label: String)

@Composable
fun MainNav(onLoggedOut: () -> Unit) {
    val nav = rememberNavController()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    fun getRoute(view: String?): String{
        return if(view == "camera"){
            MainRoutes.CREATEPOST
        } else {
            MainRoutes.MAP
        }
    }

    val profileVm: ProfileViewModel = viewModel()
    var savedRoute by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (savedRoute == null) {
            val profile = withTimeoutOrNull(3_000.milliseconds) {
                profileVm.profile.filterNotNull().first()
            }
            savedRoute = getRoute(profile?.user_default_view)
        }
    }

    val route = savedRoute
    if (route == null) {
        Box(Modifier.fillMaxSize())
        return
    }

    val context = LocalContext.current
    var askedForLocation by rememberSaveable { mutableStateOf(false) }
    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* the camera screen handles denial later */ }

    // Ask once, the first time the main screens appear after login or signup
    LaunchedEffect(Unit) {
        if (!askedForLocation && !hasLocationPermission(context)) {
            askedForLocation = true
            locationLauncher.launch(LOCATION_PERMISSIONS)
        }
    }

    val goToMap: () -> Unit = {
        nav.navigate(MainRoutes.MAP) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val tabs = listOf(
        Tab(MainRoutes.MAP, Icons.Default.Map, "Map"),
        Tab(MainRoutes.CREATEPOST, Icons.Default.Camera, "Create"),
        Tab(MainRoutes.ACCOUNT, Icons.Default.Person, "Account")
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true,
                        onClick = {
                            nav.navigate(tab.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },

                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = route,
            modifier = Modifier.padding(padding)
        ) {
            composable(MainRoutes.MAP) {
                MapScreen(onPostClick = { id -> nav.navigate(MainRoutes.postDetail(id)) })
            }
            composable(MainRoutes.CREATEPOST) {
                CreatePostScreen(onPosted = goToMap, onDenied = goToMap)
            }
            composable(MainRoutes.ACCOUNT) {
                AccountScreen(
                    onLoggedOut = onLoggedOut,
                    onPostClick = { id -> nav.navigate(MainRoutes.postDetail(id)) }
                )
            }
            composable(MainRoutes.POST_DETAIL) { entry ->
                val postId = entry.arguments?.getString("postId") ?: return@composable
                PostDetailScreen(
                    postId = postId,
                    onBack = { nav.popBackStack() },
                    onUserClick = { id -> nav.navigate(MainRoutes.userProfile(id)) }
                )
            }
            composable(MainRoutes.USER_PROFILE) { entry ->
                val userId = entry.arguments?.getString("userId") ?: return@composable
                UserProfileScreen(
                    userId = userId,
                    onBack = { nav.popBackStack() },
                    onPostClick = { id -> nav.navigate(MainRoutes.postDetail(id)) }
                )
            }
        }
    }
}