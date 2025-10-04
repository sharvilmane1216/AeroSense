package com.aerosense.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.aerosense.dao.Firebaseinit;
import com.google.cloud.firestore.QueryDocumentSnapshot;

import javafx.scene.image.Image;

public class FireBaseModel {

public static List<QueryDocumentSnapshot> documentsFirebase = new ArrayList<>();
    public static  String email;
    public static  String name;
    public static  int productCount;
    public static  List<Map<String,Image>> imageList = new ArrayList<>();
    public static   List<String> quantityList = new ArrayList<>();
    
    
    public void setImage(List<Map<String,Image>> images) {
        imageList= images;
    }

    public static void debugImageList() {
        System.out.println("=== IMAGE LIST DEBUG ===");
        System.out.println("Image list null? " + (imageList == null));
        if (imageList != null) {
            System.out.println("Image list size: " + imageList.size());
            for (int i = 0; i < imageList.size(); i++) {
                Map<String, Image> map = imageList.get(i);
                for (String key : map.keySet()) {
                    Image img = map.get(key);
                    System.out.println("Index: " + key + ", Image error: " + (img != null ? img.isError() : "null"));
                }
            }
        }
        System.out.println("========================");
    }

    public static void clearCart() {
        System.out.println("DEBUG: Clearing cart. Current items: " + quantityList);
        quantityList.clear();
        System.out.println("Cart cleared. Items in cart: " + quantityList.size());
    }


}
