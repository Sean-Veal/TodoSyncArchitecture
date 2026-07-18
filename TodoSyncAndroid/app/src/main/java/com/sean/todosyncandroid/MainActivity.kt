package com.sean.todosyncandroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Shapes
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sean.todosyncandroid.components.TabBarItem
import com.sean.todosyncandroid.ui.theme.TodoSyncAndroidTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.sean.todosyncandroid.entity.Todo
import com.sean.todosyncandroid.screens.TodoListScreen
import com.sean.todosyncandroid.viewmodels.TodoListViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            val tabBarItems = listOf(
                TabBarItem.Home,
                TabBarItem.Settings
            )
            var showBottomSheet by remember { mutableStateOf(false) }
            TodoSyncAndroidTheme {
                Scaffold(modifier = Modifier, topBar = {
                    CenterAlignedTopAppBar(title = {
                        Text("Todo")
                    }, modifier = Modifier, actions = {
                        IconButton(onClick = {
                            showBottomSheet = true
                        }) {
                            Icon(imageVector = Icons.Default.Add,
                                "Adds TODO")
                        }
                    }, colors = TopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        scrolledContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White,
                        titleContentColor = Color.White,
                        subtitleContentColor = Color.White)
                    )
                }, bottomBar = {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination
                    BottomAppBar(actions = {
                        Row(modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly) {
                            tabBarItems.forEach { item ->
                                NavigationBarItem(
                                    selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                                    onClick = {
                                        navController.navigate(item.route) {
                                            // Pop up to the start destination of the graph to
                                            // avoid building up a large stack of destinations
                                            // on the back stack as users select items
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            // Avoid multiple copies of the same destination when
                                            // reselecting the same item
                                            launchSingleTop = true
                                            // Restore state when reselecting a previously selected item
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(imageVector = item.image, contentDescription = "tab item icon") },
                                    label = { Text(item.title) }
                                )
                            }
                        }
                    })
                }) { innerPadding ->
                    val todoListViewModel: TodoListViewModel = hiltViewModel()
                    NavigationHost(
                        navController = navController,
                        viewModel = todoListViewModel,
                        innerPadding = innerPadding
                    )
                    if (showBottomSheet) {
                        ModalBottomSheet(onDismissRequest = {}) {
                            TodoSheet(
                                onSubmit = { todoListViewModel.onSubmit(it)  },
                                onDismiss = { showBottomSheet = false },
                                modifier = Modifier
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NavigationHost(
    navController: NavHostController,
    viewModel: TodoListViewModel,
    innerPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = TabBarItem.Home.route,
        modifier = modifier.padding(paddingValues = innerPadding)
        ) {
        composable(TabBarItem.Home.route) {
            TodoListScreen(
                viewModel = viewModel,
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
            )
        }
        composable(TabBarItem.Settings.route) {
            Text("Settings")
        }
    }
}

@Composable
fun TodoSheet(
    onSubmit: (Todo) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier,
) {
    var id by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var isCompleted by remember { mutableStateOf(false) }
    Column(modifier = modifier, verticalArrangement = Arrangement.Center) {
        OutlinedTextField(value = id, onValueChange = { id = it })
        OutlinedTextField(value = name, onValueChange = { name = it })
        Switch(checked = isCompleted, onCheckedChange = { isCompleted = it })
        Button(
            onClick = {
            onSubmit(Todo(id.toInt(), name, isCompleted))
            onDismiss()
        },
            enabled = id.isNotBlank() && name.isNotBlank()) { Text("Submit") }
    }
}