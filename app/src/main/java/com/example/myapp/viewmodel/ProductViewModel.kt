package com.example.myapp.viewmodel

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.navigation.NavHostController
import com.example.myapp.models.Product
import com.example.myapp.navigation.ROUTE_PRODUCT_LIST
import com.example.myapp.network.CloudinaryAPI
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ProductViewModel(
    var navController: NavHostController,
    var context: Context
) {
    private val uploadPreset = "operaproducts"
    val databasereference = FirebaseDatabase.getInstance().getReference("Products")

    private val cloudinaryAPI: CloudinaryAPI by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.cloudinary.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CloudinaryAPI::class.java)
    }

    fun addProduct(name: String, price: String, description: String, imageUri: Uri?) {
        val ref = databasereference.push()
        val userId = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val imageUrl = if (imageUri != null) {
                    uploadToCloudinary(context = context, uri = imageUri)
                } else {
                    ""
                }

                val productData = mapOf(
                    "id" to ref.key.orEmpty(),
                    "productname" to name,
                    "price" to price,
                    "description" to description,
                    "userId" to userId,
                    "imageUri" to imageUrl
                )

                ref.setValue(productData).await()

                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Product added successfully", Toast.LENGTH_LONG).show()
                    navController.navigate(ROUTE_PRODUCT_LIST)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Upload failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private suspend fun uploadToCloudinary(context: Context, uri: Uri): String {
        val fileBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw Exception("Image read failed")

        val requestBody = fileBytes.toRequestBody("image/*".toMediaType())
        val filePart = MultipartBody.Part.createFormData("file", "image.jpg", requestBody)
        val preset = uploadPreset.toRequestBody("text/plain".toMediaType())

        val response = cloudinaryAPI.uploadImage(filePart, preset)
        if (response.isSuccessful) {
            return response.body()?.secure_url ?: throw Exception("Image URL not found")
        } else {
            throw Exception("Cloudinary upload failed: ${response.message()}")
        }
    }

    fun allProducts(products: SnapshotStateList<Product>) {
        databasereference.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                products.clear()
                for (snap in snapshot.children) {
                    val retrievedProduct = snap.getValue(Product::class.java)
                    if (retrievedProduct != null) {
                        products.add(retrievedProduct)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
            }
        })
    }

    fun updateProduct(
        productId: String,
        name: String,
        price: String,
        description: String,
        imageUri: Uri?
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val newImageUrl = imageUri?.let { uploadToCloudinary(context, it) }
                val userId = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

                val updates = mutableMapOf<String, Any>(
                    "id" to productId,
                    "productname" to name,
                    "price" to price,
                    "description" to description,
                    "userId" to userId
                )
                if (!newImageUrl.isNullOrEmpty()) {
                    updates["imageUri"] = newImageUrl
                }

                databasereference.child(productId).updateChildren(updates).await()

                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Product updated successfully", Toast.LENGTH_LONG).show()
                    navController.navigate(ROUTE_PRODUCT_LIST)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Update failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    fun deleteProduct(productId: String) {
        databasereference.child(productId).removeValue()
            .addOnSuccessListener {
                Toast.makeText(context, "Product deleted successfully", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(context, "Failed to delete product", Toast.LENGTH_SHORT).show()
            }
    }
}