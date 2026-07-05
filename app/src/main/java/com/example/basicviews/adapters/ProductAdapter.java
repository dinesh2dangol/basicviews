package com.example.basicviews.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.basicviews.R;
import com.example.basicviews.api.ApiService;
import com.example.basicviews.api.RetrofitClient;
import com.example.basicviews.models.Cart;
import com.example.basicviews.models.Product;
import com.example.basicviews.utils.CartManager;
import com.example.basicviews.utils.TokenManager;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    Context context;
    List<Product> list;
    TokenManager tokenManager;
    CartManager cartManager;

    public ProductAdapter(Context context, List<Product> list) {
        this.context = context;
        this.list = list;
        this.tokenManager = new TokenManager(context);
        this.cartManager = new CartManager(context);
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = list.get(position);

        holder.txtTitle.setText(product.title);
        holder.txtPrice.setText("$. " + product.price);

        // Load image using Glide
        Glide.with(context)
                .load(product.thumbnail)
                .into(holder.imgProduct);

        holder.btnAddToCart.setOnClickListener(v -> addToCart(product));
    }

    private void addToCart(Product product) {
        // Always save to local cart as requested
        cartManager.addToLocalCart(product);

        if (!cartManager.isUseApi()) {
            Toast.makeText(context, product.title + " added to local cart!", Toast.LENGTH_SHORT).show();
            return;
        }

        int userId = tokenManager.getUserId();
        if (userId == -1) {
            Toast.makeText(context, "Please login to add to cart", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService api = RetrofitClient.getApi();
        
        // Construct a simple request for DummyJSON
        Map<String, Object> cartRequest = new HashMap<>();
        cartRequest.put("userId", userId);
        Map<String, Object> productItem = new HashMap<>();
        productItem.put("id", product.id);
        productItem.put("quantity", 1);
        cartRequest.put("products", Collections.singletonList(productItem));

        api.addCart(cartRequest).enqueue(new Callback<Cart>() {
            @Override
            public void onResponse(Call<Cart> call, Response<Cart> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(context, product.title + " added to cart!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(context, "Failed to add to cart", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Cart> call, Throwable t) {
                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView txtTitle, txtPrice;
        ImageButton btnAddToCart;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtPrice = itemView.findViewById(R.id.txtPrice);
            btnAddToCart = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}
