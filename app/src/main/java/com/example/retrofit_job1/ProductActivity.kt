package com.example.retrofit_job1

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.retrofit_job1.Model.Product
import com.example.retrofit_job1.adapter.ProductAdapter
import com.example.retrofit_job1.databinding.ActivityProductBinding
import com.example.retrofit_job1.network.ApiClient
import com.example.retrofit_job1.utils.NetworkUtils
import retrofit2.Call
import retrofit2.Callback
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import retrofit2.Response

class ProductActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProductBinding
    private val productList = ArrayList<Product>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Horizontal RecyclerView
        binding.recyclerView.layoutManager =

             StaggeredGridLayoutManager(
            6, // number of rows for horizontal scrolling
            StaggeredGridLayoutManager.HORIZONTAL // orientation
        )
        binding.recyclerView.overScrollMode = View.OVER_SCROLL_NEVER

        binding.btnRetry.setOnClickListener {
            fetchProducts()
        }

        fetchProducts()
    }

    @SuppressLint("SetTextI18n")
    private fun fetchProducts() {
        if (!NetworkUtils.isNetworkAvailable(this)) {
            binding.tvError.text = "No Internet Connection!"
            binding.btnRetry.visibility = View.VISIBLE
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.tvError.visibility = View.GONE

        ApiClient.instance.getProducts().enqueue(object : Callback<List<Product>> {
            override fun onResponse(
                call: Call<List<Product>?>,
                response: Response<List<Product>?>
            ) {
                binding.progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    productList.clear()
                    response.body()?.let { productList.addAll(it) }
                    binding.recyclerView.adapter = ProductAdapter(productList)
                } else {
                    binding.tvError.text = "Error loading products!"
                    binding.tvError.visibility = View.VISIBLE
                    binding.btnRetry.visibility = View.VISIBLE
                }
            }

            override fun onFailure(
                call: Call<List<Product>?>,
                t: Throwable
            ) {
                binding.progressBar.visibility = View.GONE
                binding.tvError.text = "Failed: ${t.message}"
                binding.tvError.visibility = View.VISIBLE
                binding.btnRetry.visibility = View.VISIBLE
            }
        })
    }
}
