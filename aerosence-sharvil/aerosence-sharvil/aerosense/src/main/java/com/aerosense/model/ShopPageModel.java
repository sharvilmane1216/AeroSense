package com.aerosense.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.cloud.firestore.QueryDocumentSnapshot;

public class ShopPageModel {
  public  String productCategory;
    public String productName;
    public String productPrice;
    public String productDescription;
    public String productUrl;
    public static List<Map<String, String>> shopDocuments;



    
    void setData() {
        Map<String, String> shopDocuments = new HashMap<>();
                        shopDocuments.put("productCategory", productCategory);
                        shopDocuments.put("productName", productName);
                        shopDocuments.put("productPrice", productPrice);
                        shopDocuments.put("productDescription", productDescription);
                        shopDocuments.put("productUrl", productUrl);
    }
      public static List<Map<String, String>>  mapList = new ArrayList<>(); 
    Map<String, String> data = new HashMap<>();
    public ShopPageModel(String productCategory,String productName, String productPrice, String productDescription,String productUrl) {
       this.productCategory=productCategory;
        this.productName = productName;
        this.productPrice = productPrice;
        this.productDescription = productDescription;
        this.productUrl = productUrl;
         data.put("productName", productName);
        data.put("productDescription", productDescription);
        data.put("productPrice", productPrice);
        data.put("productCategory", productCategory);
        data.put("productUrl", productUrl);
        mapList.add(data);
        setData();
    }

  
    public Map<String, String> getMap() {
        

        data.put("productName", productName);
        data.put("productDescription", productDescription);
        data.put("productPrice", productPrice);
        data.put("productCategory", productCategory);
        data.put("productUrl", productUrl);
        

        return data;
    }
    

   
}
