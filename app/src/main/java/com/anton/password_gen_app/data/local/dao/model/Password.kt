package com.anton.password_gen_app.data.local.dao.model

data class Password(
    val id: Int = 0,
    val value: String,
    val entropy: Double,
    val source: SourceType,
    val charSet: String? = null,
)
