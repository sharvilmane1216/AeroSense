package com.aerosense.dao;

import java.util.Map;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.Firestore;

public class SignUpData {

    

    public static void addData(Map<String,String> data){
        try {

            DocumentReference doc = Firebaseinit.db.collection("users").document(data.get("email"));
            doc.set(data);

            System.out.println("Data Added succesfully");
            
        } catch (Exception e) {
            System.out.println("Failed to add Data");
            
        }
    }
    
}
