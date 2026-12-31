package com.example.spotify_activity.repo

import android.util.Log
import com.example.spotify_activity.model.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class UserRepoImpl : UserRepo {

    val auth: FirebaseAuth = FirebaseAuth.getInstance()
    val database: FirebaseDatabase = FirebaseDatabase.getInstance("https://nd-learn-default-rtdb.asia-southeast1.firebasedatabase.app")
    val ref: DatabaseReference = database.getReference("users")

    override fun login(
        email: String,
        password: String,
        callback: (Boolean, String) -> Unit
    ) {
        Log.d("AuthDebug", "Attempting login for: $email")
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("AuthDebug", "Login successful")
                    callback(true, "Login successfully")
                } else {
                    val error = task.exception?.localizedMessage ?: "${task.exception}"
                    Log.e("AuthDebug", "Login failed: $error", task.exception)
                    callback(false, error)
                }
            }
    }

    override fun register(
        email: String,
        password: String,
        callback: (Boolean, String, String) -> Unit
    ) {
        Log.d("AuthDebug", "Attempting registration for: $email")
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = auth.currentUser?.uid ?: ""
                    Log.d("AuthDebug", "Registration successful, UID: $uid")
                    callback(true, "Registered successfully", uid)
                } else {
                    val error = task.exception?.localizedMessage ?: "${task.exception}"
                    Log.e("AuthDebug", "Registration failed: $error", task.exception)
                    callback(false, error, "")
                }
            }
    }

    override fun forgotPassword(
        email: String,
        callback: (Boolean, String) -> Unit
    ) {
        Log.d("AuthDebug", "Attempting password reset for: $email")
        auth.sendPasswordResetEmail(email).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d("AuthDebug", "Password reset email sent")
                callback(true, "Email sent to $email")
            } else {
                val error = task.exception?.localizedMessage ?: "${task.exception}"
                Log.e("AuthDebug", "Password reset failed: $error", task.exception)
                callback(false, error)
            }
        }
    }

    override fun addUserToDatabase(
        id: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        Log.d("AuthDebug", "Adding user to database, ID: $id")
        ref.child(id).setValue(model)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("AuthDebug", "User added to database successfully")
                    callback(true, "User added successfully")
                } else {
                    val error = task.exception?.localizedMessage ?: "${task.exception}"
                    Log.e("AuthDebug", "Failed to add user to database: $error", task.exception)
                    callback(false, error)
                }
            }
    }

    override fun editProfile(
        userId: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(userId).updateChildren(model.toMap())
    }

    override fun deleteUser(
        userId: String,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(userId).removeValue().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                callback(true, "User deleted successfully")
            } else {
                callback(false, "${task.exception}")
            }
        }
    }

    override fun getUserById(
        id: String,
        callback: (Boolean, String, UserModel?) -> Unit
    ) {
        ref.child(id).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val user = try {
                        snapshot.getValue(UserModel::class.java)
                    } catch (_: Exception) {
                        null
                    }
                    if (user != null) {
                        callback(true, "Data fetch", user)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }

    override fun getAllUser(callback: (Boolean, String, List<UserModel>?) -> Unit) {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val allUsers = mutableListOf<UserModel>()
                    for (data in snapshot.children) {
                        val user = try {
                            data.getValue(UserModel::class.java)
                        } catch (_: Exception) {
                            null
                        }
                        if (user != null) {
                            allUsers.add(user)
                        }
                    }
                    callback(true, "Data fetched", allUsers)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }

    override fun logout(callback: (Boolean, String) -> Unit) {
        try {
            auth.signOut()
            callback(true, "Logout successful")
        } catch (e: Exception) {
            callback(false, "${e.message}")
        }
    }
}
