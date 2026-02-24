package com.example.talipaapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.talipaapp.adapters.CategoryAdapter;
import com.example.talipaapp.adapters.ProductAdapter;
import com.example.talipaapp.models.Category;
import com.example.talipaapp.models.Product;
import com.example.talipaapp.network.ApiResponse;

import com.example.talipaapp.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MenuActivity extends BaseActivity {

    RecyclerView recyclerProducts, recyclerCategories;
    ProductAdapter productAdapter;
    List<Product> productList = new ArrayList<>();

    ApiService apiService = RetrofitClient.getInstance().create(ApiService.class);

    EditText edtSearch;
    Button btnSearch;

    SharedPreferences sharedPreferences;
    ProgressBar progressBar;


    private int offset = 0;
    private final int limit = 10;
    private boolean isLoading = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setBaseContentView(R.layout.activity_menu);
    initBottomNavigation(R.id.nav_home);
//        setHeaderTitle("Products Menu");
        progressBar = findViewById(R.id.progressBar);
        progressBar.setVisibility(View.VISIBLE);



        sharedPreferences=
                getApplication().getSharedPreferences(
                        "com.example.talipaapp", MODE_PRIVATE
                );
        if(sharedPreferences.getString("loginStatus", "false")
                .equals("false")){
            startActivity(new Intent(getApplicationContext(), LoginActivity.class));
            finish();

        }


        edtSearch = findViewById(R.id.edtSearch);
        btnSearch = findViewById(R.id.btnSearch);


        recyclerProducts = findViewById(R.id.recyclerView);
        recyclerProducts.setLayoutManager(new LinearLayoutManager(this));

        recyclerCategories = findViewById(R.id.recyclerCategories);
        recyclerCategories.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );

        // Initial load — reset offset and fetch first batch
        fetchProducts(null, null, false); // false = not loading more, start fresh

        btnSearch.setOnClickListener(v -> {
            String query = edtSearch.getText().toString().trim();
            // New search resets offset, so loadMore = false
            fetchProducts(null, query.isEmpty() ? null : query, false);
        });

    }

    private void fetchProducts(String category, String search, boolean loadMore) {
        if (isLoading) return;
        isLoading = true;
        progressBar.setVisibility(View.VISIBLE);

        if(!loadMore){
            offset = 0; // reset offset if normal fetch
            productList.clear();
        }

        int userId = sharedPreferences.getInt("user_id", 0);
        String token = "Bearer " + sharedPreferences.getString("token", "");
        apiService.getProducts(token, category, search, userId, limit, offset)
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        progressBar.setVisibility(View.GONE);
                        isLoading = false;
                        if (response.isSuccessful() && response.body() != null) {
                            ApiResponse apiResponse = response.body();

                            // Categories (only first load)
                            if (!loadMore && recyclerCategories.getAdapter() == null) {
                                List<Category> categories = new ArrayList<>();
                                categories.add(new Category("All"));
                                categories.addAll(apiResponse.getCategories());
                                CategoryAdapter categoryAdapter = new CategoryAdapter(MenuActivity.this, categories, clickedCategory -> {
                                    if (clickedCategory.getProduct_category().equals("All")) {
                                        fetchProducts(null, null, false);
                                    } else {
                                        fetchProducts(clickedCategory.getProduct_category(), null, false);
                                    }
                                });
                                recyclerCategories.setAdapter(categoryAdapter);
                            }

                            // Products
                            List<Product> newProducts = apiResponse.getProducts();
                            productList.addAll(newProducts);
                            if (productAdapter == null) {
                                productAdapter = new ProductAdapter(MenuActivity.this, productList);
                                recyclerProducts.setAdapter(productAdapter);
                            } else {
                                productAdapter.notifyDataSetChanged();
                            }

                            // Update offset for next load
                            offset += newProducts.size();

                            // Show "Load More" button if there are more products
                            if (newProducts.size() == limit) {
                                showLoadMoreButton();
                            } else {
                                hideLoadMoreButton();
                            }
                        } else {
                            Toast.makeText(MenuActivity.this, "Failed to load products", Toast.LENGTH_SHORT).show();
                        }
                    }


                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        isLoading = false;
                        Toast.makeText(MenuActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showLoadMoreButton() {
        Button btnLoadMore = findViewById(R.id.btnLoadMore);
        btnLoadMore.setVisibility(View.VISIBLE);
        btnLoadMore.setOnClickListener(v -> fetchProducts(null, edtSearch.getText().toString(), true));
    }

    private void hideLoadMoreButton() {
        Button btnLoadMore = findViewById(R.id.btnLoadMore);
        btnLoadMore.setVisibility(View.GONE);
    }

}
