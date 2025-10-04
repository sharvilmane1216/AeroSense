package com.aerosense.model;

import java.util.Map;

import com.aerosense.dao.Pro;

public class ProductModel {
 
    private String productName;
    private String productPrice;
    private String discripsion;
    private String category;
    private String totalStock;
   

    public ProductModel(String productName,String discripsion,String category, String productPrice, String totalStock) {
    
        this.productName = productName;
        this.productPrice = productPrice;
        this.totalStock = totalStock;
        this.discripsion = discripsion;
        this.category = category;      
    }

public Map<String,String> getProductMap() {
        Map<String, String> data = new java.util.HashMap<>();
        data.put("productName", productName);
        data.put("productPrice", productPrice);
        data.put("productDescription", discripsion);
        data.put("category", category);
        data.put("totalStock", totalStock);
        data.put("url", Pro.selectedImagePath);
        data.put("index", String.valueOf(Pro.mapSize));
        System.out.println("ProductModel: " + data);
        return data;
    }

}
