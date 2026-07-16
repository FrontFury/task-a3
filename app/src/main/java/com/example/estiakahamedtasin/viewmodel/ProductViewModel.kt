package com.example.estiakahamedtasin.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.estiakahamedtasin.model.Product
import com.example.estiakahamedtasin.repository.ProductRepository
import com.example.estiakahamedtasin.utils.Resource
import kotlinx.coroutines.launch
import java.io.IOException

class ProductViewModel : ViewModel() {
    private val repository = ProductRepository()
    val products: MutableLiveData<Resource<List<Product>>> = MutableLiveData()

    init {
        getProducts()
    }

    fun getProducts() = viewModelScope.launch {
        products.postValue(Resource.Loading())
        try {
            val response = repository.getProducts()
            if (response.isSuccessful) {
                response.body()?.let {
                    products.postValue(Resource.Success(it))
                } ?: products.postValue(Resource.Error("Empty response body"))
            } else {
                products.postValue(Resource.Error("Response failed: ${response.message()}"))
            }
        } catch (t: Throwable) {
            when (t) {
                is IOException -> products.postValue(Resource.Error("Network Failure"))
                else -> products.postValue(Resource.Error("Conversion Error: ${t.message}"))
            }
        }
    }
}
