package com.aerosense.dao;

import java.io.FileInputStream;
import java.io.InputStream;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;

import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;

public class Firebaseinit {
    

    public static Firestore db;
    public void initFirebase() {
        try{
            System.out.println("=== FIREBASE INITIALIZATION STARTED ===");
            
            // Use relative path instead of hardcoded path
            String firebaseConfigPath = "src/main/resources/firebase.json";
            InputStream serviceAccount = getClass().getClassLoader().getResourceAsStream("firebase.json");
            
            if (serviceAccount == null) {
                // Fallback to file system path
                System.out.println("Resource stream is null, trying file system path...");
                serviceAccount = new FileInputStream(firebaseConfigPath);
            }

            if (serviceAccount == null) {
                throw new RuntimeException("Could not load Firebase configuration file");
            }

            FirebaseOptions options =  FirebaseOptions.builder()
            .setCredentials(GoogleCredentials.fromStream(serviceAccount))
             .setStorageBucket("fir-6ddaf.firebasestorage.app")
            .build();

            // Check if Firebase is already initialized
            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options);
                System.out.println("Firebase app initialized successfully");
            } else {
                System.out.println("Firebase app already initialized");
            }
            
            db = FirestoreClient.getFirestore();
            
            if (db == null) {
                throw new RuntimeException("Failed to get Firestore instance");
            }

            System.out.println("Firebase initialized successfully. Firestore instance: " + (db != null ? "OK" : "NULL"));
            System.out.println("=== FIREBASE INITIALIZATION COMPLETED ===");
            
        } catch (Exception e) {
            System.err.println("=== FIREBASE INITIALIZATION FAILED ===");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Firebase initialization failed", e);
        }
    }
    
}
