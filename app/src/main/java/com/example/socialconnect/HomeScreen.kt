package com.example.socialconnect

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

@Composable
fun HomeScreen(
    onNavigateToProfile: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onLogout: () -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current
    val userId = auth.currentUser?.uid

    var userName by remember { mutableStateOf("User") }
    var userBio by remember { mutableStateOf("No bio added") }
    var profileUrl by remember { mutableStateOf("") }
    var postText by remember { mutableStateOf("") }
    var posts by remember { mutableStateOf(listOf<Post>()) }

    LaunchedEffect(userId) {
        if (userId != null) {
            db.collection("users").document(userId).addSnapshotListener { doc, _ ->
                if (doc != null) {
                    userName = doc.getString("fullName") ?: "User"
                    userBio = doc.getString("bio") ?: "No bio added"
                    profileUrl = doc.getString("profileImageUrl") ?: ""
                }
            }

            db.collection("posts")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null) {
                        posts = snapshot.toObjects(Post::class.java)
                    }
                }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA)).padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = profileUrl,
                    contentDescription = "Profile",
                    modifier = Modifier.size(55.dp).clip(CircleShape).border(2.dp, Color(0xFF1A73E8), CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(userName, style = MaterialTheme.typography.titleLarge, color = Color(0xFF1A73E8))
                    Text(userBio, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
            IconButton(onClick = onLogout) {
                Text("Logout", color = Color.Red, style = MaterialTheme.typography.labelSmall)
            }
        }

        Spacer(modifier = Modifier.height(15.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onNavigateToProfile,
                modifier = Modifier.weight(1f).height(45.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A73E8).copy(alpha = 0.1f))
            ) {
                Text("Edit Profile", color = Color(0xFF1A73E8))
            }

            Button(
                onClick = onNavigateToSearch,
                modifier = Modifier.weight(1f).height(45.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A73E8))
            ) {
                Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Find Friends")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(15.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = postText,
                    onValueChange = { postText = it },
                    placeholder = { Text("What's on your mind?") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                Button(
                    onClick = {
                        if (postText.isNotEmpty() && userId != null) {
                            val newPost = Post(
                                postId = db.collection("posts").document().id,
                                userId = userId,
                                userName = userName,
                                content = postText
                            )
                            db.collection("posts").document(newPost.postId).set(newPost).addOnSuccessListener {
                                postText = ""
                                Toast.makeText(context, "Post Shared!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.align(Alignment.End).padding(top = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A73E8))
                ) { Text("Post") }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(posts) { post ->
                val isLiked = post.likes.contains(userId)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(post.userName, style = MaterialTheme.typography.labelLarge, color = Color(0xFF1A73E8))
                        Text(post.content, style = MaterialTheme.typography.bodyMedium)

                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                            IconButton(onClick = {
                                if (userId != null) {
                                    val updatedLikes = if (isLiked) post.likes - userId else post.likes + userId
                                    db.collection("posts").document(post.postId).update("likes", updatedLikes)
                                }
                            }) {
                                Icon(
                                    imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = null,
                                    tint = if (isLiked) Color(0xFF1A73E8) else Color.Gray
                                )
                            }
                            Text("${post.likes.size} Likes", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}
