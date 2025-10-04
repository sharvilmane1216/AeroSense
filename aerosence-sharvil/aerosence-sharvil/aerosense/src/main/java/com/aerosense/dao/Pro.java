package com.aerosense.dao;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import com.aerosense.model.FireBaseModel;
import com.aerosense.model.ShopPageModel;
import com.google.api.Http;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.storage.Blob;
import com.google.cloud.storage.Bucket;
import com.google.firebase.cloud.StorageClient;

import javafx.stage.FileChooser;

public class Pro {

    public static File selectedFile;
    public static String selectedImagePath;
    public static int mapSize;
    public List<Map<String ,String>> shopDocuments ;
    
    
 
public static List<Map<String, String>> getProductData() {
    List<Map<String, String>> productList = new ArrayList<>();
        try {
            System.out.println("=== GETTING PRODUCT DATA FROM FIREBASE ===");
            
            // Check if Firebase is initialized
            if (Firebaseinit.db == null) {
                System.err.println("ERROR: Firebase database not initialized");
                Firebaseinit firebaseInit = new Firebaseinit();
                firebaseInit.initFirebase();
            }
            
            if (Firebaseinit.db == null) {
                System.err.println("ERROR: Firebase database still null after initialization attempt");
                return productList;
            }

            List<QueryDocumentSnapshot> documents = Firebaseinit.db.collection("productcollection").get().get()
                    .getDocuments();
            FireBaseModel.productCount = documents.size();
            FireBaseModel.documentsFirebase = documents;

            System.out.println("Found " + documents.size() + " products in Firebase");

            for (int i = 0; i < documents.size(); i++) {

                QueryDocumentSnapshot document = documents.get(i);
                String productCategory = document.getString("category");
                String productName = document.getString("productName");
                String productPrice = document.getString("productPrice");
                String productDescription = document.getString("productDescription");
                String productUrl = document.getString("url");
                String indexLong = new String(document.getString("index"));
                String totalStock = document.getString("totalStock");
                
                // Handle null totalStock
                if (totalStock == null || totalStock.isEmpty()) {
                    totalStock = "0"; // Default to 0 if not available
                }

                ShopPageModel product = new ShopPageModel(productCategory, productName, productPrice,
                        productDescription, productUrl);

                Map<String, String> productMap = new HashMap<String, String>();
                productMap.put("productCategory", productCategory);
                productMap.put("productName", productName);
                productMap.put("productPrice", productPrice);
                productMap.put("productDescription", productDescription);
                productMap.put("productUrl", productUrl);
                productMap.put("index", indexLong);
                productMap.put("totalStock", totalStock);

                
                productList.add(productMap);

                System.out.println("Product category " + product.productCategory);
                System.out.println("Product Name: " + product.productName);
                System.out.println("Product Price: " + product.productPrice);
                System.out.println("Product Description: " + product.productDescription);
                System.out.println("Product URL: " + product.productUrl);
                System.out.println("Product Index: " + indexLong);
                System.out.println("-----------------------------");

            }
            System.out.println("Total products loaded: " + documents.size());
            mapSize=documents.size();

            System.out.println("=== PRODUCT DATA LOADING COMPLETED ===");
            return productList;

        } catch (Exception e) {
            System.err.println("=== ERROR LOADING PRODUCT DATA ===");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            return productList;
        }
     

    }

    public List<Map<String, String>> getList() {
        

        return getProductData();
    }



    public static String uploadImage(File imagePath) {

        Bucket bucket = StorageClient.getInstance().bucket();

        String objectName = "post/"+UUID.randomUUID().toString()+"-"+imagePath.getName();

        try(InputStream fileStream = new FileInputStream(imagePath) ){
            Blob blob = bucket.create(objectName,fileStream,"image/jpeg");
            return blob.signUrl(36500,TimeUnit.DAYS).toString();
        } catch(Exception e){
            return "";
        }

       

    }
    
     



   public static void addProductData(String name, String description, String category, String price, String total, String imagePath) {
       
       try {
            Map<String, Object> productData = new HashMap<>();
            productData.put("productName", name);
            productData.put("productDescription", description);
            productData.put("category", category);
            productData.put("productPrice", price);
            productData.put("totalStock", total);
            productData.put("url", imagePath);
            productData.put("index", String.valueOf(System.currentTimeMillis())); // Generate unique index

            // Save to Firebase
            Firebaseinit.db.collection("productcollection").add(productData).get();
            
            System.out.println("Product added successfully: " + name);

        } catch(Exception e){
            System.out.println("Error adding product: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
