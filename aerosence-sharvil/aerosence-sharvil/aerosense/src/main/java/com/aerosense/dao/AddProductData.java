package com.aerosense.dao;

import java.util.Map;

import com.google.cloud.firestore.DocumentReference;

public class AddProductData {
    
    public static void addData(Map<String,String> data) {
        

        try {

            DocumentReference document =  Firebaseinit.db.collection("productcollection").add(data).get();
            String docId = document.getId();

            System.out.println(docId);

        }catch(Exception e){

        }
    }

}
