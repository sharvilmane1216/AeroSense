package com.aerosense.dao;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.WriteResult;

public class PaymentQRData {
    
    private static Firestore db;
    private static final String COLLECTION_NAME = "payment_qr_settings";
    // private static final String DOCUMENT_ID = "qr_config"; // Reserved for future use
    
    static {
        if (Firebaseinit.db != null) {
            db = Firebaseinit.db;
        }
    }
    
    /**
     * Save or update payment QR code URL
     */
    public static boolean savePaymentQRUrl(String qrType, String qrUrl, String description) {
        try {
            if (db == null) {
                System.err.println("Firestore database not initialized");
                return false;
            }
            
            // Create QR data
            Map<String, Object> qrData = new HashMap<>();
            qrData.put("qrType", qrType); // "paytm", "phonepe", "gpay", etc.
            qrData.put("qrUrl", qrUrl);
            qrData.put("description", description);
            qrData.put("isActive", true);
            qrData.put("lastUpdated", System.currentTimeMillis());
            qrData.put("updatedBy", "admin");
            
            // Save to Firestore with qrType as document ID
            ApiFuture<WriteResult> result = db.collection(COLLECTION_NAME).document(qrType).set(qrData);
            
            // Wait for operation to complete
            result.get();
            System.out.println("Payment QR URL saved successfully: " + qrType);
            return true;
            
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error saving payment QR URL: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Get payment QR code URL by type
     */
    public static String getPaymentQRUrl(String qrType) {
        try {
            if (db == null) {
                System.err.println("Firestore database not initialized");
                return null;
            }
            
            ApiFuture<DocumentSnapshot> future = db.collection(COLLECTION_NAME).document(qrType).get();
            DocumentSnapshot document = future.get();
            
            if (document.exists() && document.getBoolean("isActive") == Boolean.TRUE) {
                return document.getString("qrUrl");
            } else {
                System.out.println("QR URL not found or inactive for type: " + qrType);
                return null;
            }
            
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error retrieving payment QR URL: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Get all active payment QR configurations
     */
    public static Map<String, Map<String, Object>> getAllPaymentQRConfigs() {
        Map<String, Map<String, Object>> configs = new HashMap<>();
        
        try {
            if (db == null) {
                System.err.println("Firestore database not initialized");
                return configs;
            }
            
            db.collection(COLLECTION_NAME)
                .whereEqualTo("isActive", true)
                .get()
                .get()
                .getDocuments()
                .forEach(document -> {
                    Map<String, Object> config = new HashMap<>();
                    config.put("qrType", document.getString("qrType"));
                    config.put("qrUrl", document.getString("qrUrl"));
                    config.put("description", document.getString("description"));
                    config.put("lastUpdated", document.getLong("lastUpdated"));
                    config.put("updatedBy", document.getString("updatedBy"));
                    
                    configs.put(document.getId(), config);
                });
            
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error retrieving payment QR configs: " + e.getMessage());
        }
        
        return configs;
    }
    
    /**
     * Deactivate a payment QR configuration
     */
    public static boolean deactivatePaymentQR(String qrType) {
        try {
            if (db == null) {
                System.err.println("Firestore database not initialized");
                return false;
            }
            
            Map<String, Object> updates = new HashMap<>();
            updates.put("isActive", false);
            updates.put("deactivatedAt", System.currentTimeMillis());
            
            ApiFuture<WriteResult> result = db.collection(COLLECTION_NAME).document(qrType).update(updates);
            result.get();
            
            System.out.println("Payment QR deactivated successfully: " + qrType);
            return true;
            
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error deactivating payment QR: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Delete a payment QR configuration
     */
    public static boolean deletePaymentQR(String qrType) {
        try {
            if (db == null) {
                System.err.println("Firestore database not initialized");
                return false;
            }
            
            ApiFuture<WriteResult> result = db.collection(COLLECTION_NAME).document(qrType).delete();
            result.get();
            
            System.out.println("Payment QR deleted successfully: " + qrType);
            return true;
            
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error deleting payment QR: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get the primary/default payment QR URL (first active one)
     */
    public static String getPrimaryPaymentQRUrl() {
        Map<String, Map<String, Object>> configs = getAllPaymentQRConfigs();
        
        // Return the first active QR URL found
        for (Map<String, Object> config : configs.values()) {
            String url = (String) config.get("qrUrl");
            if (url != null && !url.trim().isEmpty()) {
                return url;
            }
        }
        
        return null; // No active QR URLs found
    }
}