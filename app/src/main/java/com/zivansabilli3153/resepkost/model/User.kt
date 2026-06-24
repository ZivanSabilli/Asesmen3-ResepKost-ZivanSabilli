package com.zivansabilli3153.resepkost.model

data class User(
    val name: String = "",
    val email: String = "",
    val photoUrl: String = ""
) {
    val isLoggedIn: Boolean
        get() = email.isNotBlank()
}
