package com.samad.critical.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.fragment.app.FragmentActivity
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.paging.compose.collectAsLazyPagingItems
import com.samad.critical.BuildConfig
import com.samad.critical.R
import com.samad.critical.app.navigation.NavRoutes
import com.samad.critical.app.ui.components.CustomSnackBar
import com.samad.critical.app.ui.components.CustomSnackBarType
import com.samad.critical.app.ui.theme.CriticalTheme
import com.samad.critical.presentation.login.LoginScreen
import com.samad.critical.presentation.login.LoginViewModel
import com.samad.critical.presentation.news.ArticleScreen
import com.samad.critical.presentation.news.HeadlinesViewModel
import com.samad.critical.presentation.news.HeadlinesScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CriticalTheme() {
                Surface {
                    AppNavHostContainer()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHostContainer() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarType = remember { mutableStateOf(CustomSnackBarType.DEFAULT) }
    val snackShower: (msg:String, duration: SnackbarDuration, type: CustomSnackBarType)->Unit = { msg, duration, type ->
        coroutineScope.launch {
            snackbarType.value = type
            snackbarHostState.showSnackbar(
                message = msg,
                duration = duration,
            )
        }
    }
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            // Check if there is a screen to go back to in the backstack
            val canPopBack = navBackStackEntry?.destination?.route != NavRoutes.Login.route &&
                    navController.previousBackStackEntry != null

            TopAppBar(
                title = { Text(BuildConfig.SOURCE_NAME) },
                navigationIcon = {
                    if (canPopBack) {
                        IconButton(onClick = {
                            navController.popBackStack()
                        }) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_arrow_left),                                    contentDescription = "Back"
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = {

            SnackbarHost(hostState = snackbarHostState) { snackbarData: SnackbarData ->
                CustomSnackBar(
                    message = snackbarData.visuals.message,
                    type = snackbarType.value
                )
            }

        }
    ) { innerPadding ->

        NavHost(
            modifier=Modifier.padding(innerPadding),
            navController = navController,
            startDestination = NavRoutes.Login.route) {

            composable(NavRoutes.Login.route) {
                val viewModel = hiltViewModel<LoginViewModel>()
                LoginScreen(
                    viewModel = viewModel,
                    navigateTo = { route->
                        navController.navigate(route){
                            popUpTo(0)
                        }
                    },
                )
            }

            composable(NavRoutes.HeadLines.route) { backStackEntry ->

                val viewModel = hiltViewModel<HeadlinesViewModel>()
                val articles = viewModel.articles.collectAsLazyPagingItems()

                HeadlinesScreen(
                    articles = articles,
                    onEvent = viewModel::onEvent,
                    uiActions = viewModel.eventFlow,
                    navigateTo = { route->
                        navController.navigate(route)
                    },
                    showSnack = snackShower
                )
            }

            composable(NavRoutes.Article.route) { backStackEntry ->

                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(NavRoutes.HeadLines.route)
                }

                val viewModel = hiltViewModel<HeadlinesViewModel>(parentEntry)

                val state by viewModel.stateArticle.collectAsState()
                ArticleScreen(
                    state = state,
                )
            }

        }

    }

}
