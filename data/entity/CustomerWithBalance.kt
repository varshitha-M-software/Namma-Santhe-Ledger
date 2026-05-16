package com.nammasanthe.ledger.data.entity

data class CustomerWithBalance(
    val id: Long,
    val name: String,
    val phone: String,
    val balance: Double
)
