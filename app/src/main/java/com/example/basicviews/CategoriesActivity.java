package com.example.basicviews;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.util.Log;
import android.widget.Toast;

import com.example.basicviews.api.ApiService;
import com.example.basicviews.api.RetrofitClient;
import com.example.basicviews.models.Category;
import com.example.basicviews.utils.TokenManager;
import com.google.android.material.snackbar.Snackbar;

import android.view.Menu;
import android.view.MenuItem;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoriesActivity extends AppCompatActivity {

    ListView listView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TokenManager tokenManager = new TokenManager(this);
        if (tokenManager.getToken() == null || tokenManager.getUserId() == -1) {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_categories);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Categories");
        }

        listView = findViewById(R.id.listViewCategories);

        loadCategories();
    }

    private void loadCategories2() {
        List<String> names = new ArrayList<>();
        names.add("Apple");
        names.add("Banana");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                CategoriesActivity.this,
                android.R.layout.simple_list_item_1,
                names
        );

        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            String selectedItem = names.get(position);
            if ("Apple".equals(selectedItem)) {
                TokenManager tokenManager = new TokenManager(CategoriesActivity.this);
                String token = tokenManager.getToken();
                String message = "Selected: " + selectedItem + (token != null ? "\nToken: " + token.substring(0, 10) + "..." : "");
                Snackbar.make(listView, message, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void loadCategories() {
        ApiService apiService = RetrofitClient.getApi();

        apiService.getCategories().enqueue(new Callback<List<Category>>() {
            @Override
            public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                if (response.isSuccessful() && response.body() != null) {

                    List<Category> categories = response.body();

                    if (categories == null) {
                        Toast.makeText(CategoriesActivity.this, "No data", Toast.LENGTH_SHORT).show();
                        return;
                    }


                    List<String> names = new ArrayList<>();
//                    names.add("Apple");
//                    names.add("Banana");
                    for (Category c : categories) {
                        names.add(c.name);
                    }
                    List<String> displayNames = new ArrayList<>();
                    for (Category c: categories){
                        displayNames.add(c.name + "\n" + c.url);
                    }
                    Log.e("sss", "Category names: " + names);


                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            CategoriesActivity.this,
                            android.R.layout.simple_list_item_1,
                            displayNames
                    );

                    listView.setAdapter(adapter);

                    listView.setOnItemClickListener((parent, view, position, id) -> {
                        String selectedCategory = names.get(position);
                        Toast.makeText(CategoriesActivity.this, selectedCategory, Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(CategoriesActivity.this, ProductsActivity.class);
                        intent.putExtra("categoryName", selectedCategory);
                        startActivity(intent);
                    });
                }
            }

            @Override
            public void onFailure(Call<List<Category>> call, Throwable t) {
                Log.e("API", "Error: " + t.getMessage());
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_logout) {
            TokenManager tokenManager = new TokenManager(this);
            tokenManager.clearToken();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        } else if (id == R.id.action_refresh) {
            loadCategories();
            return true;
        } else if (id == R.id.action_cart) {
            Intent intent = new Intent(this, CartActivity.class);
            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
