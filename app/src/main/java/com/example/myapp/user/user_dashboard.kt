package com.example.myapp.user

import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController



import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserScreen(navController: NavHostController){
    Scaffold(
        topBar = { TopAppBar(
            title = { Text("UserDashboard") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Cyan,
                titleContentColor = Color.Red)

        ) }
    ) {

    }
}
@Preview(showBackground = true)
@Composable
fun UserPreview(){
    UserScreen(rememberNavController())

}