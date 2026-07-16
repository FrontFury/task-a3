package com.example.estiakahamedtasin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.estiakahamedtasin.adapter.ProductAdapter
import com.example.estiakahamedtasin.utils.Resource
import com.example.estiakahamedtasin.viewmodel.ProductViewModel
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView

class ProductActivity : AppCompatActivity() {

    private lateinit var viewModel: ProductViewModel
    private lateinit var productAdapter: ProductAdapter
    private lateinit var rvProducts: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var errorLayout: LinearLayout
    private lateinit var tvError: TextView
    private lateinit var btnRetry: Button
    private lateinit var toolbar: MaterialToolbar
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var shimmerLayout: ShimmerFrameLayout
    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product)

        initViews()
        setupRecyclerView()
        setupViewModel()
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        
        rvProducts = findViewById(R.id.rvProducts)
        progressBar = findViewById(R.id.paginationProgressBar)
        errorLayout = findViewById(R.id.errorLayout)
        tvError = findViewById(R.id.tvError)
        btnRetry = findViewById(R.id.btnRetry)
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout)
        shimmerLayout = findViewById(R.id.shimmerLayout)
        bottomNavigation = findViewById(R.id.bottomNavigation)

        btnRetry.setOnClickListener {
            viewModel.getProducts()
        }

        swipeRefreshLayout.setOnRefreshListener {
            viewModel.getProducts()
        }

        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.home -> true
                R.id.search -> {
                    startActivity(Intent(this, SearchActivity::class.java))
                    true
                }
                R.id.cart -> {
                    startActivity(Intent(this, CartActivity::class.java))
                    true
                }
                R.id.profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter()
        rvProducts.apply {
            adapter = productAdapter
            layoutManager = LinearLayoutManager(this@ProductActivity)
        }
    }

    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[ProductViewModel::class.java]

        viewModel.products.observe(this) { response ->
            when (response) {
                is Resource.Success -> {
                    hideShimmer()
                    hideProgressBar()
                    hideError()
                    swipeRefreshLayout.isRefreshing = false
                    swipeRefreshLayout.visibility = View.VISIBLE
                    response.data?.let { productList ->
                        productAdapter.differ.submitList(productList)
                    }
                }
                is Resource.Error -> {
                    hideShimmer()
                    hideProgressBar()
                    swipeRefreshLayout.isRefreshing = false
                    response.message?.let { message ->
                        showError(message)
                    }
                }
                is Resource.Loading -> {
                    if (!swipeRefreshLayout.isRefreshing) {
                        showShimmer()
                    }
                    hideError()
                }
            }
        }
    }

    private fun showShimmer() {
        shimmerLayout.visibility = View.VISIBLE
        shimmerLayout.startShimmer()
        swipeRefreshLayout.visibility = View.GONE
    }

    private fun hideShimmer() {
        shimmerLayout.stopShimmer()
        shimmerLayout.visibility = View.GONE
    }

    private fun showProgressBar() {
        progressBar.visibility = View.VISIBLE
    }

    private fun hideProgressBar() {
        progressBar.visibility = View.GONE
    }

    private fun showError(message: String) {
        errorLayout.visibility = View.VISIBLE
        tvError.text = message
    }

    private fun hideError() {
        errorLayout.visibility = View.GONE
    }
}
