package com.example.retrofit_job1.network


import com.example.retrofit_job1.Model.Product
import retrofit2.Call
import retrofit2.http.GET

interface ApiService {
    @GET("products")
    fun getProducts(): Call<List<Product>>
}
