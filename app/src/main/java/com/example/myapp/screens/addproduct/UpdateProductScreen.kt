package com.example.myapp.screens.admin

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.myapp.R
import com.example.myapp.models.Product
import com.example.myapp.viewmodel.ProductViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateProductScreen(
    navController: NavHostController,
    productId: String
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current

    var name by remember { mutableStateOf(if (isPreview) "Sample Product" else "") }
    var price by remember { mutableStateOf(if (isPreview) "0.00" else "") }
    var description by remember { mutableStateOf(if (isPreview) "Sample description" else "") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var imageUrl by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) imageUri = uri
    }

    val vm = if (!isPreview) remember(navController, context) { ProductViewModel(navController, context) } else null

    LaunchedEffect(productId, isPreview) {
        if (isPreview || productId.isBlank() || vm == null) return@LaunchedEffect
        vm.databasereference.child(productId).get().addOnSuccessListener { snap ->
            snap.getValue(Product::class.java)?.let {
                name = it.productname
                price = it.price
                description = it.description
                imageUrl = it.imageUri
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Update Product", fontFamily = FontFamily.Monospace) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Cyan, titleContentColor = Color.Red),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.Black)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.Cyan, contentColor = Color.White) {
                NavigationBarItem(false, { navController.popBackStack() }, { Icon(Icons.Default.Home, "Home") }, label = { Text("Home") })
                NavigationBarItem(false, {}, { Icon(Icons.Default.Settings, "Settings") }, label = { Text("Settings") })
                NavigationBarItem(false, {}, { Icon(Icons.Default.Person, "Profile") }, label = { Text("Profile") })
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().background(Color.White).verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(name, { name = it }, label = { Text("Product Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(price, { price = it }, label = { Text("Price") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(description, { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())

            Card(shape = CircleShape, modifier = Modifier.size(140.dp).clickable { picker.launch("image/*") }) {
                AsyncImage(
                    model = imageUri ?: imageUrl?.ifEmpty { null } ?: R.drawable.favlogo,
                    contentDescription = "Product",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(140.dp)
                )
            }
            Button({ picker.launch("image/*") }) { Text("Select an Image") }

            Button(
                enabled = !isSaving && productId.isNotBlank(),
                onClick = {
                    val viewModel = vm ?: return@Button
                    isSaving = true
                    viewModel.updateProduct(productId, name.trim(), price.trim(), description.trim(), imageUri)
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red, contentColor = Color.Black),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(if (isSaving) "Updating..." else "Update Product", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun UpdateProductScreenPreview() {
    UpdateProductScreen(rememberNavController(), "2")
}