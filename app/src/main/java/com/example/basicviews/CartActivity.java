package com.example.basicviews;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.basicviews.adapters.CartAdapter;
import com.example.basicviews.api.ApiService;
import com.example.basicviews.api.RetrofitClient;
import com.example.basicviews.databinding.ActivityCartBinding;
import com.example.basicviews.models.Cart;
import com.example.basicviews.models.CartListResponse;
import com.example.basicviews.utils.TokenManager;

import java.util.ArrayList;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CartActivity extends AppCompatActivity {

    private ActivityCartBinding binding;
    private CartAdapter adapter;
    private TokenManager tokenManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TokenManager tokenManagerCheck = new TokenManager(this);
        if (tokenManagerCheck.getToken() == null || tokenManagerCheck.getUserId() == -1) {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        binding = ActivityCartBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        tokenManager = new TokenManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("My Cart");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        binding.recyclerCart.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(this, new ArrayList<>());
        binding.recyclerCart.setAdapter(adapter);

        loadCart();

        binding.btnCheckout.setOnClickListener(v -> 
            Toast.makeText(CartActivity.this, "Checkout functionality not implemented", Toast.LENGTH_SHORT).show()
        );
    }

    private void loadCart() {
        int userId = tokenManager.getUserId();
        if (userId == -1) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.progressCart.setVisibility(View.VISIBLE);
        ApiService api = RetrofitClient.getApi();
        api.getUserCarts(userId).enqueue(new Callback<CartListResponse>() {
            @Override
            public void onResponse(Call<CartListResponse> call, Response<CartListResponse> response) {
                binding.progressCart.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && !response.body().carts.isEmpty()) {
                    Cart cart = response.body().carts.get(0);
                    updateUI(cart);
                } else {
                    Toast.makeText(CartActivity.this, "Cart is empty", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<CartListResponse> call, Throwable t) {
                binding.progressCart.setVisibility(View.GONE);
                Log.e("API", "Cart Error: " + t.getMessage());
                Toast.makeText(CartActivity.this, "Failed to load cart", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI(Cart cart) {
        adapter = new CartAdapter(this, cart.products);
        binding.recyclerCart.setAdapter(adapter);
        binding.txtCartTotal.setText(String.format(Locale.US, "$%.2f", cart.total));
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            onBackPressed();
            return true;
        } else if (id == R.id.action_logout) {
            TokenManager tokenManager = new TokenManager(this);
            tokenManager.clearToken();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
