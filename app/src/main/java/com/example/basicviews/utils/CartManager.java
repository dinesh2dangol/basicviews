package com.example.basicviews.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.basicviews.models.CartProduct;
import com.example.basicviews.models.Product;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class CartManager {
    private static final String PREF_NAME = "LocalCartPrefs";
    private static final String KEY_CART_ITEMS = "cart_items";
    private static final String KEY_USE_API = "use_api";
    
    private SharedPreferences prefs;
    private Gson gson;

    public CartManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public void setUseApi(boolean useApi) {
        prefs.edit().putBoolean(KEY_USE_API, useApi).apply();
    }

    public boolean isUseApi() {
        return prefs.getBoolean(KEY_USE_API, false); // Default to local
    }

    public void addToLocalCart(Product product) {
        List<CartProduct> items = getLocalCartItems();
        boolean found = false;
        for (CartProduct item : items) {
            if (item.id == product.id) {
                item.quantity++;
                item.total = item.quantity * item.price;
                found = true;
                break;
            }
        }

        if (!found) {
            CartProduct newItem = new CartProduct();
            newItem.id = product.id;
            newItem.title = product.title;
            newItem.price = product.price;
            newItem.quantity = 1;
            newItem.total = product.price;
            newItem.thumbnail = product.thumbnail;
            items.add(newItem);
        }

        saveLocalCart(items);
    }

    public List<CartProduct> getLocalCartItems() {
        String json = prefs.getString(KEY_CART_ITEMS, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<List<CartProduct>>() {}.getType();
        return gson.fromJson(json, type);
    }

    private void saveLocalCart(List<CartProduct> items) {
        String json = gson.toJson(items);
        prefs.edit().putString(KEY_CART_ITEMS, json).apply();
    }

    public void clearLocalCart() {
        prefs.edit().remove(KEY_CART_ITEMS).apply();
    }
    
    public double getLocalCartTotal() {
        List<CartProduct> items = getLocalCartItems();
        double total = 0;
        for (CartProduct item : items) {
            total += item.total;
        }
        return total;
    }
}
