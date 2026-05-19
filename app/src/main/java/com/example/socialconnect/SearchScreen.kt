package com.example.socialconnect

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun SearchScreen(onBack: () -> Unit) {
    val db = FirebaseFirestore.getInstance()
    var searchQuery by remember { mutableStateOf("") }
    var userList by remember { mutableStateOf(listOf<User>()) }

    LaunchedEffect(searchQuery) {
        if (searchQuery.isNotEmpty()) {
            db.collection("users")
                .orderBy("fullName")
                .startAt(searchQuery)
                .endAt(searchQuery + "\uf8ff")
                .get()
                .addOnSuccessListener { snapshot ->
                    userList = snapshot.toObjects(User::class.java)
                }
        } else {
            userList = emptyList()
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA)).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) {
                Text("Back", color = Color.Gray)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Search People", style = MaterialTheme.typography.headlineSmall, color = Color(0xFF1A73E8))
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Enter name to search...") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF1A73E8)) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF1A73E8),
                unfocusedContainerColor = Color.White, // containerColor ko unfocusedContainerColor se badal diya
                focusedContainerColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(userList) { user ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = user.profileImageUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .size(45.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, Color(0xFF1A73E8), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(user.fullName, style = MaterialTheme.typography.titleMedium, color = Color.Black)
                            Text(user.bio, style = MaterialTheme.typography.bodySmall, color = Color.Gray, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun SearchScreenPreview() {
    // Aapka main composable function jiska naam 'SearchScreen' hai
    SearchScreen(onBack = {})
}