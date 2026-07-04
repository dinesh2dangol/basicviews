package com.example.basicviews.models;

import java.util.List;

public class Cart {
    public int id;
    public List<CartProduct> products;
    public double total;
    public double discountedTotal;
    public int userId;
    public int totalProducts;
    public int totalQuantity;
}
