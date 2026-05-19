package com.example.socialconnect

data class User(
    val userId: String = "",
    val fullName: String = "",
    val bio: String = "Software Developer from Nawabshah", // Default bio
    val email: String = "",
    val profileImageUrl: String = "https://ui-avatars.com/api/?name=User&background=1A73E8&color=fff"
)