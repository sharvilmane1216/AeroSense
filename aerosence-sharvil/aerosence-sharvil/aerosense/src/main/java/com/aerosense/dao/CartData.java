package com.aerosense.dao;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.WriteResult;

public class CartData {
    
    private static Firestore db;
    
    static {
        System.out.println("CartData static block executing...");
        try {
            if (Firebaseinit.db != null) {
                db = Firebaseinit.db;
                System.out.println("CartData: Firestore database initialized from Firebaseinit");
            } else {
                System.out.println("CartData: Firestore database is null in static block");
                // Try to initialize Firebase if not already done
                Firebaseinit firebaseInit = new Firebaseinit();
                firebaseInit.initFirebase();
                db = Firebaseinit.db;
                if (db != null) {
                    System.out.println("CartData: Firestore database initialized after retry");
                } else {
                    System.err.println("CartData: ERROR - Database still null after retry");
                }
            }
        } catch (Exception e) {
            System.err.println("CartData: Error in static block: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Ensures the database is initialized
     */
    private static boolean ensureDatabaseInitialized() {
        if (db == null) {
            System.out.println("CartData: Database is null, trying to get from Firebaseinit...");
            try {
                db = Firebaseinit.db;
                if (db == null) {
                    // Try to reinitialize Firebase
                    Firebaseinit firebaseInit = new Firebaseinit();
                    firebaseInit.initFirebase();
                    db = Firebaseinit.db;
                }
                
                if (db == null) {
                    System.err.println("CartData: ERROR - Database is still null after trying to get from Firebaseinit");
                    return false;
                } else {
                    System.out.println("CartData: Database successfully initialized from Firebaseinit");
                    return true;
                }
            } catch (Exception e) {
                System.err.println("CartData: Error ensuring database initialization: " + e.getMessage());
                e.printStackTrace();
                return false;
            }
        }
        return true;
    }
    
    /**
     * Save cart item to Firestore
     */
    public static boolean saveCartItem(String userEmail, String productId, String productName, 
                                     String productPrice, String productDescription, int quantity) {
        try {
            if (!ensureDatabaseInitialized()) {
                System.err.println("Firestore database not initialized");
                return false;
            }
            
            // Create cart item data
            Map<String, Object> cartItem = new HashMap<>();
            cartItem.put("userEmail", userEmail);
            cartItem.put("productId", productId);
            cartItem.put("productName", productName);
            cartItem.put("productPrice", productPrice);
            cartItem.put("productDescription", productDescription);
            cartItem.put("quantity", quantity);
            cartItem.put("timestamp", System.currentTimeMillis());
            cartItem.put("status", "active"); // active, completed, cancelled
            
            // Save to cart collection with unique document ID
            String documentId = userEmail + "_" + productId + "_" + System.currentTimeMillis();
            ApiFuture<WriteResult> result = db.collection("cart_items").document(documentId).set(cartItem);
            
            // Wait for operation to complete
            result.get();
            System.out.println("Cart item saved successfully: " + documentId);
            return true;
            
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error saving cart item: " + e.getMessage());
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("Unexpected error saving cart item: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Update cart item quantity
     */
    public static boolean updateCartItemQuantity(String userEmail, String productId, int newQuantity) {
        try {
            if (db == null) {
                System.err.println("Firestore database not initialized");
                return false;
            }
            
            // Query for the cart item
            ApiFuture<DocumentSnapshot> future = db.collection("cart_items")
                .whereEqualTo("userEmail", userEmail)
                .whereEqualTo("productId", productId)
                .whereEqualTo("status", "active")
                .get()
                .get().getDocuments().get(0).getReference().get();
            
            DocumentSnapshot document = future.get();
            if (document.exists()) {
                Map<String, Object> updates = new HashMap<>();
                updates.put("quantity", newQuantity);
                updates.put("lastUpdated", System.currentTimeMillis());
                
                ApiFuture<WriteResult> result = document.getReference().update(updates);
                result.get();
                System.out.println("Cart item quantity updated successfully");
                return true;
            } else {
                System.out.println("Cart item not found for update");
                return false;
            }
            
        } catch (InterruptedException | ExecutionException | IndexOutOfBoundsException e) {
            System.err.println("Error updating cart item quantity: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Remove cart item from database
     */
    public static boolean removeCartItem(String userEmail, String productId) {
        try {
            if (db == null) {
                System.err.println("Firestore database not initialized");
                return false;
            }
            
            // Mark item as removed instead of deleting
            Map<String, Object> updates = new HashMap<>();
            updates.put("status", "removed");
            updates.put("removedAt", System.currentTimeMillis());
            
            // Find and update the document
            db.collection("cart_items")
                .whereEqualTo("userEmail", userEmail)
                .whereEqualTo("productId", productId)
                .whereEqualTo("status", "active")
                .get()
                .get()
                .getDocuments()
                .forEach(doc -> {
                    try {
                        doc.getReference().update(updates).get();
                    } catch (InterruptedException | ExecutionException e) {
                        System.err.println("Error updating document: " + e.getMessage());
                    }
                });
            
            System.out.println("Cart item removed successfully");
            return true;
            
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error removing cart item: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Clear all cart items for a user
     */
    public static boolean clearUserCart(String userEmail) {
        try {
            if (db == null) {
                System.err.println("Firestore database not initialized");
                return false;
            }
            
            Map<String, Object> updates = new HashMap<>();
            updates.put("status", "cleared");
            updates.put("clearedAt", System.currentTimeMillis());
            
            // Mark all active cart items as cleared
            db.collection("cart_items")
                .whereEqualTo("userEmail", userEmail)
                .whereEqualTo("status", "active")
                .get()
                .get()
                .getDocuments()
                .forEach(doc -> {
                    try {
                        doc.getReference().update(updates).get();
                    } catch (InterruptedException | ExecutionException e) {
                        System.err.println("Error clearing cart item: " + e.getMessage());
                    }
                });
            
            System.out.println("User cart cleared successfully");
            return true;
            
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error clearing user cart: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Mark cart items as completed (after successful order)
     */
    public static boolean completeCartItems(String userEmail) {
        try {
            if (db == null) {
                System.err.println("Firestore database not initialized");
                return false;
            }
            
            Map<String, Object> updates = new HashMap<>();
            updates.put("status", "completed");
            updates.put("completedAt", System.currentTimeMillis());
            
            // Mark all active cart items as completed
            db.collection("cart_items")
                .whereEqualTo("userEmail", userEmail)
                .whereEqualTo("status", "active")
                .get()
                .get()
                .getDocuments()
                .forEach(doc -> {
                    try {
                        doc.getReference().update(updates).get();
                    } catch (InterruptedException | ExecutionException e) {
                        System.err.println("Error completing cart item: " + e.getMessage());
                    }
                });
            
            System.out.println("Cart items marked as completed");
            return true;
            
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error completing cart items: " + e.getMessage());
            return false;
        }
    }
}