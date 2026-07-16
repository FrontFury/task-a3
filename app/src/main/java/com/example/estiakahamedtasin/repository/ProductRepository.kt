package com.example.estiakahamedtasin.repository

import com.example.estiakahamedtasin.network.RetrofitInstance

class ProductRepository {
    suspend fun getProducts() = RetrofitInstance.api.getProducts()
}
