package com.example.myapp.viewmodel

import android.content.Context
import android.widget.Toast
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.internal.NavContext
import com.example.myapp.models.User
import com.example.myapp.navigation.ROUTE_ADMIN_DASHBOARD
import com.example.myapp.navigation.ROUTE_DASHBOARD
import com.example.myapp.navigation.ROUTE_LOGIN
import com.example.myapp.navigation.ROUTE_REGISTER
import com.example.myapp.navigation.ROUTE_USER_DASHBOARD
import com.example.myapp.navigation.ROUTE_ON_BOARDING
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class AuthViewModel(var navController: NavHostController, var context: Context) {
    var mAuth = FirebaseAuth.getInstance()

    // register and login functions
    fun register(fullname: String, email: String, password: String, confirmpassword: String) {
        val cleanName = fullname.trim()
        val cleanEmail = email.trim()

        // validation
        if (cleanEmail.isBlank() || password.isBlank() || confirmpassword.isBlank()) {
            Toast.makeText(context, "email and password cannot be blank", Toast.LENGTH_LONG).show()
            return
        } else if (password != confirmpassword) {
            Toast.makeText(context, "Password and confirm password do not match", Toast.LENGTH_LONG).show()
            return
        } else {
            // create user
            mAuth.createUserWithEmailAndPassword(cleanEmail, password).addOnCompleteListener {
                if (it.isSuccessful) {
                    val uid = mAuth.currentUser?.uid
                    if (uid == null) {
                        Toast.makeText(context, "User ID missing", Toast.LENGTH_LONG).show()
                        return@addOnCompleteListener
                    }

                    val userData = User(cleanName, cleanEmail, password, uid, "user")
                    // save user data in real time database
                    val realDef = FirebaseDatabase.getInstance().getReference().child("Users/" + uid)
                    realDef.setValue(userData).addOnCompleteListener { dbTask ->
                        if (dbTask.isSuccessful) {
                            Toast.makeText(context, "User registered successfully", Toast.LENGTH_LONG).show()
                            navController.navigate(ROUTE_LOGIN)
                        } else {
                            Toast.makeText(context, "${dbTask.exception?.message}", Toast.LENGTH_LONG).show()
                            navController.navigate(ROUTE_REGISTER)
                        }
                    }
                } else {
                    Toast.makeText(context, "${it.exception?.message ?: "Registration failed"}", Toast.LENGTH_LONG).show()
                    navController.navigate(ROUTE_REGISTER)
                }
            }
        }
    }

    fun login(email: String, password: String) {
        val cleanEmail = email.trim()

        if (cleanEmail.isBlank() || password.isBlank()) {
            Toast.makeText(context, "Email and password cannot be blank", Toast.LENGTH_LONG).show()
            return
        }

        mAuth.signInWithEmailAndPassword(cleanEmail, password).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val userId = mAuth.currentUser?.uid
                if (userId == null) {
                    Toast.makeText(context, "User ID not found", Toast.LENGTH_LONG).show()
                    return@addOnCompleteListener
                }

                // fetch user role
                FirebaseDatabase.getInstance().reference.child("Users")
                    .child(userId).get().addOnSuccessListener { snapshot ->
                        val role = snapshot.child("role").value?.toString() ?: "user"
                        Toast.makeText(context, "Login successful", Toast.LENGTH_LONG).show()
                        // role base navigation
                        if (role == "admin") {
                            navController.navigate(ROUTE_ADMIN_DASHBOARD)
                        } else {
                            navController.navigate(ROUTE_USER_DASHBOARD)
                        }
                    }.addOnFailureListener { e ->
                        Toast.makeText(context, "Failed to load role: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                // navController.navigate(ROUTE_DASHBOARD) {
                // popUpTo(ROUTE_LOGIN) { inclusive = true }
                // }
            } else {
                val errorMessage = task.exception?.message ?: "Login failed"
                Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
            }
        }
    }

    // sign out function
    fun signout() {
        mAuth.signOut()
        navController.navigate(ROUTE_LOGIN) { popUpTo(0) }
    }
}