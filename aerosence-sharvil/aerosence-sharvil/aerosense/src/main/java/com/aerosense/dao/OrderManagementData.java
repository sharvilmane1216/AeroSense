package com.aerosense.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import com.google.api.core.ApiFuture;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.WriteResult;

public class OrderManagementData {
    
    private static Firestore db;
    private static final String ORDERS_COLLECTION = "orders";
    
    static {
        System.out.println("OrderManagementData static block executing...");
        try {
            if (Firebaseinit.db != null) {
                db = Firebaseinit.db;
                System.out.println("OrderManagementData: Firestore database initialized from Firebaseinit");
            } else {
                System.out.println("OrderManagementData: Firestore database is null in static block");
                // Try to initialize Firebase if not already done
                Firebaseinit firebaseInit = new Firebaseinit();
                firebaseInit.initFirebase();
                db = Firebaseinit.db;
                if (db != null) {
                    System.out.println("OrderManagementData: Firestore database initialized after retry");
                } else {
                    System.err.println("OrderManagementData: ERROR - Database still null after retry");
                }
            }
        } catch (Exception e) {
            System.err.println("OrderManagementData: Error in static block: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Ensures the database is initialized
     */
    private static boolean ensureDatabaseInitialized() {
        if (db == null) {
            System.out.println("OrderManagementData: Database is null, trying to get from Firebaseinit...");
            try {
                db = Firebaseinit.db;
                if (db == null) {
                    // Try to reinitialize Firebase
                    Firebaseinit firebaseInit = new Firebaseinit();
                    firebaseInit.initFirebase();
                    db = Firebaseinit.db;
                }
                
                if (db == null) {
                    System.err.println("OrderManagementData: ERROR - Database is still null after trying to get from Firebaseinit");
                    return false;
                } else {
                    System.out.println("OrderManagementData: Database successfully initialized from Firebaseinit");
                    return true;
                }
            } catch (Exception e) {
                System.err.println("OrderManagementData: Error ensuring database initialization: " + e.getMessage());
                e.printStackTrace();
                return false;
            }
        }
        return true;
    }
    
    /**
     * Creates a new order in Firestore
     */
    public static String createOrder(OrderData orderData) {
        try {
            System.out.println("=== OrderManagementData.createOrder() STARTED ===");
            
            // Ensure database is initialized
            if (!ensureDatabaseInitialized()) {
                System.err.println("ERROR: Firestore database not initialized");
                return null;
            }
            
            System.out.println("Firestore database is initialized");
            
            // Generate order ID
            String orderId = "ORD-" + System.currentTimeMillis();
            System.out.println("Generated order ID: " + orderId);
            
            // Create order document
            Map<String, Object> order = new HashMap<>();
            order.put("orderId", orderId);
            order.put("userEmail", orderData.getUserEmail());
            order.put("userName", orderData.getUserName());
            order.put("userPhone", orderData.getUserPhone());
            
            System.out.println("Basic order info set - Email: " + orderData.getUserEmail() + ", Name: " + orderData.getUserName());
            
            // Shipping address
            if (orderData.getShippingAddress() != null) {
                Map<String, Object> shippingAddress = new HashMap<>();
                shippingAddress.put("fullName", orderData.getShippingAddress().getFullName());
                shippingAddress.put("addressLine1", orderData.getShippingAddress().getAddressLine1());
                shippingAddress.put("addressLine2", orderData.getShippingAddress().getAddressLine2());
                shippingAddress.put("city", orderData.getShippingAddress().getCity());
                shippingAddress.put("state", orderData.getShippingAddress().getState());
                shippingAddress.put("zipCode", orderData.getShippingAddress().getZipCode());
                shippingAddress.put("country", orderData.getShippingAddress().getCountry());
                order.put("shippingAddress", shippingAddress);
                System.out.println("Shipping address set successfully");
            } else {
                System.err.println("ERROR: Shipping address is null");
            }
            
            // Order items
            if (orderData.getItems() != null && !orderData.getItems().isEmpty()) {
                List<Map<String, Object>> items = new ArrayList<>();
                for (OrderItem item : orderData.getItems()) {
                    Map<String, Object> itemMap = new HashMap<>();
                    itemMap.put("productId", item.getProductId());
                    itemMap.put("productName", item.getProductName());
                    itemMap.put("productDescription", item.getProductDescription());
                    itemMap.put("quantity", item.getQuantity());
                    itemMap.put("unitPrice", item.getUnitPrice());
                    itemMap.put("totalPrice", item.getTotalPrice());
                    items.add(itemMap);
                }
                order.put("items", items);
                System.out.println("Order items set successfully - " + items.size() + " items");
            } else {
                System.err.println("ERROR: Order items list is null or empty");
            }
            
            // Order totals
            order.put("subtotal", orderData.getSubtotal());
            order.put("deliveryCharge", orderData.getDeliveryCharge());
            order.put("tax", orderData.getTax());
            order.put("totalAmount", orderData.getTotalAmount());
            System.out.println("Order totals set - Subtotal: " + orderData.getSubtotal() + ", Total: " + orderData.getTotalAmount());
            
            // Payment information
            Map<String, Object> payment = new HashMap<>();
            payment.put("paymentMethod", orderData.getPaymentMethod()); // "upi", "card", etc.
            payment.put("transactionId", orderData.getTransactionId());
            payment.put("paymentStatus", "pending"); // pending, verified, failed
            order.put("payment", payment);
            System.out.println("Payment info set - Method: " + orderData.getPaymentMethod() + ", Transaction ID: " + orderData.getTransactionId());
            
            // Order status and timestamps
            order.put("orderStatus", "processing"); // processing, delivered, cancelled
            order.put("adminApproved", false);
            order.put("paymentApproved", false);
            order.put("createdAt", System.currentTimeMillis());
            order.put("lastUpdated", System.currentTimeMillis());
            System.out.println("Order status and timestamps set");
            
            // Save to Firestore
            System.out.println("Attempting to save order to Firestore collection: " + ORDERS_COLLECTION);
            ApiFuture<WriteResult> result = db.collection(ORDERS_COLLECTION).document(orderId).set(order);
            System.out.println("Firestore write operation initiated, waiting for result...");
            
            WriteResult writeResult = result.get();
            System.out.println("Order saved successfully to Firestore!");
            System.out.println("Write result: " + writeResult);
            
            System.out.println("=== OrderManagementData.createOrder() COMPLETED SUCCESSFULLY ===");
            return orderId;
            
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("ERROR: Error creating order: " + e.getMessage());
            e.printStackTrace();
            return null;
        } catch (Exception e) {
            System.err.println("ERROR: Unexpected error creating order: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Get all orders for admin view
     */
    public static List<Map<String, Object>> getAllOrders() {
        List<Map<String, Object>> orders = new ArrayList<>();
        
        try {
            System.out.println("=== OrderManagementData.getAllOrders() STARTED ===");
            
            if (db == null) {
                System.err.println("ERROR: Firestore database not initialized in getAllOrders");
                return orders;
            }
            
            System.out.println("Firestore database is initialized, querying orders collection...");
            System.out.println("Collection name: " + ORDERS_COLLECTION);
            
            com.google.cloud.firestore.Query query = db.collection(ORDERS_COLLECTION)
                .orderBy("createdAt", com.google.cloud.firestore.Query.Direction.DESCENDING);
            
            System.out.println("Executing Firestore query...");
            com.google.cloud.firestore.QuerySnapshot querySnapshot = query.get().get();
            System.out.println("Query completed successfully");
            
            System.out.println("Processing query results...");
            List<com.google.cloud.firestore.QueryDocumentSnapshot> documents = querySnapshot.getDocuments();
            System.out.println("Found " + documents.size() + " documents");
            
            for (com.google.cloud.firestore.QueryDocumentSnapshot document : documents) {
                Map<String, Object> order = document.getData();
                orders.add(order);
                System.out.println("Added order: " + document.getId() + " - " + order.get("orderId"));
            }
            
            System.out.println("Total orders processed: " + orders.size());
            System.out.println("=== OrderManagementData.getAllOrders() COMPLETED SUCCESSFULLY ===");
            
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("ERROR: Error retrieving orders: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("ERROR: Unexpected error in getAllOrders: " + e.getMessage());
            e.printStackTrace();
        }
        
        return orders;
    }
    
    /**
     * Get orders by status
     */
    public static List<Map<String, Object>> getOrdersByStatus(String status) {
        List<Map<String, Object>> orders = new ArrayList<>();
        
        try {
            if (db == null) {
                return orders;
            }
            
            db.collection(ORDERS_COLLECTION)
                .whereEqualTo("orderStatus", status)
                .orderBy("createdAt", com.google.cloud.firestore.Query.Direction.DESCENDING)
                .get()
                .get()
                .getDocuments()
                .forEach(document -> {
                    Map<String, Object> order = document.getData();
                    orders.add(order);
                });
                
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error retrieving orders by status: " + e.getMessage());
        }
        
        return orders;
    }
    
    /**
     * Get pending orders for admin approval
     */
    public static List<Map<String, Object>> getPendingOrders() {
        List<Map<String, Object>> orders = new ArrayList<>();
        
        try {
            if (db == null) {
                return orders;
            }
            
            db.collection(ORDERS_COLLECTION)
                .whereEqualTo("adminApproved", false)
                .orderBy("createdAt", com.google.cloud.firestore.Query.Direction.DESCENDING)
                .get()
                .get()
                .getDocuments()
                .forEach(document -> {
                    Map<String, Object> order = document.getData();
                    orders.add(order);
                });
                
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error retrieving pending orders: " + e.getMessage());
        }
        
        return orders;
    }
    
    /**
     * Approve order by admin
     */
    public static boolean approveOrder(String orderId) {
        try {
            if (db == null) {
                return false;
            }
            
            Map<String, Object> updates = new HashMap<>();
            updates.put("adminApproved", true);
            updates.put("orderStatus", "confirmed");
            updates.put("adminApprovedAt", System.currentTimeMillis());
            updates.put("lastUpdated", System.currentTimeMillis());
            
            ApiFuture<WriteResult> result = db.collection(ORDERS_COLLECTION).document(orderId).update(updates);
            result.get();
            
            System.out.println("Order approved: " + orderId);
            return true;
            
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error approving order: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Approve payment by admin
     */
    public static boolean approvePayment(String orderId) {
        try {
            if (db == null) {
                return false;
            }
            
            Map<String, Object> updates = new HashMap<>();
            updates.put("paymentApproved", true);
            updates.put("payment.paymentStatus", "verified");
            updates.put("paymentApprovedAt", System.currentTimeMillis());
            updates.put("lastUpdated", System.currentTimeMillis());
            
            ApiFuture<WriteResult> result = db.collection(ORDERS_COLLECTION).document(orderId).update(updates);
            result.get();
            
            System.out.println("Payment approved: " + orderId);
            return true;
            
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error approving payment: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Update order status
     */
    public static boolean updateOrderStatus(String orderId, String newStatus) {
        try {
            if (db == null) {
                return false;
            }
            
            Map<String, Object> updates = new HashMap<>();
            updates.put("orderStatus", newStatus);
            updates.put("lastUpdated", System.currentTimeMillis());
            
            ApiFuture<WriteResult> result = db.collection(ORDERS_COLLECTION).document(orderId).update(updates);
            result.get();
            
            System.out.println("Order status updated: " + orderId + " -> " + newStatus);
            return true;
            
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error updating order status: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Update any existing orders with "placed" status to "processing"
     */
    public static void updatePlacedOrdersToProcessing() {
        try {
            if (db == null) {
                System.err.println("ERROR: Firestore database not initialized");
                return;
            }
            
            System.out.println("Updating orders with 'placed' status to 'processing'...");
            
            // Get all orders with "placed" status
            List<com.google.cloud.firestore.QueryDocumentSnapshot> documents = db.collection(ORDERS_COLLECTION)
                .whereEqualTo("orderStatus", "placed")
                .get()
                .get()
                .getDocuments();
            
            System.out.println("Found " + documents.size() + " orders with 'placed' status");
            
            // Update each order to "processing"
            for (com.google.cloud.firestore.QueryDocumentSnapshot document : documents) {
                Map<String, Object> updates = new HashMap<>();
                updates.put("orderStatus", "processing");
                updates.put("lastUpdated", System.currentTimeMillis());
                
                ApiFuture<WriteResult> result = db.collection(ORDERS_COLLECTION)
                    .document(document.getId())
                    .update(updates);
                result.get();
                
                System.out.println("Updated order: " + document.getId() + " from 'placed' to 'processing'");
            }
            
            System.out.println("Successfully updated " + documents.size() + " orders to 'processing' status");
            
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error updating placed orders: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Unexpected error updating placed orders: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Get order statistics for admin dashboard
     */
    public static Map<String, Integer> getOrderStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("total", 0);
        stats.put("pending", 0);
        stats.put("confirmed", 0);
        stats.put("shipped", 0);
        stats.put("delivered", 0);
        stats.put("cancelled", 0);
        
        try {
            if (db == null) {
                return stats;
            }
            
            List<QueryDocumentSnapshot> documents = db.collection(ORDERS_COLLECTION).get().get().getDocuments();
            stats.put("total", documents.size());
            
            for (QueryDocumentSnapshot doc : documents) {
                String status = doc.getString("orderStatus");
                if (status != null) {
                    stats.put(status, stats.getOrDefault(status, 0) + 1);
                }
            }
            
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error getting order statistics: " + e.getMessage());
        }
        
        return stats;
    }
    
    // Helper classes for order data structure
    public static class OrderData {
        private String userEmail;
        private String userName;
        private String userPhone;
        private ShippingAddress shippingAddress;
        private List<OrderItem> items;
        private double subtotal;
        private double deliveryCharge;
        private double tax;
        private double totalAmount;
        private String paymentMethod;
        private String transactionId;
        
        // Constructors, getters, and setters
        public OrderData() {
            this.items = new ArrayList<>();
        }
        
        // Getters and setters
        public String getUserEmail() { return userEmail; }
        public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
        
        public String getUserName() { return userName; }
        public void setUserName(String userName) { this.userName = userName; }
        
        public String getUserPhone() { return userPhone; }
        public void setUserPhone(String userPhone) { this.userPhone = userPhone; }
        
        public ShippingAddress getShippingAddress() { return shippingAddress; }
        public void setShippingAddress(ShippingAddress shippingAddress) { this.shippingAddress = shippingAddress; }
        
        public List<OrderItem> getItems() { return items; }
        public void setItems(List<OrderItem> items) { this.items = items; }
        
        public double getSubtotal() { return subtotal; }
        public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
        
        public double getDeliveryCharge() { return deliveryCharge; }
        public void setDeliveryCharge(double deliveryCharge) { this.deliveryCharge = deliveryCharge; }
        
        public double getTax() { return tax; }
        public void setTax(double tax) { this.tax = tax; }
        
        public double getTotalAmount() { return totalAmount; }
        public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
        
        public String getPaymentMethod() { return paymentMethod; }
        public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
        
        public String getTransactionId() { return transactionId; }
        public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    }
    
    public static class ShippingAddress {
        private String fullName;
        private String addressLine1;
        private String addressLine2;
        private String city;
        private String state;
        private String zipCode;
        private String country;
        
        // Constructors, getters, and setters
        public ShippingAddress() {}
        
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        
        public String getAddressLine1() { return addressLine1; }
        public void setAddressLine1(String addressLine1) { this.addressLine1 = addressLine1; }
        
        public String getAddressLine2() { return addressLine2; }
        public void setAddressLine2(String addressLine2) { this.addressLine2 = addressLine2; }
        
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
        
        public String getState() { return state; }
        public void setState(String state) { this.state = state; }
        
        public String getZipCode() { return zipCode; }
        public void setZipCode(String zipCode) { this.zipCode = zipCode; }
        
        public String getCountry() { return country; }
        public void setCountry(String country) { this.country = country; }
    }
    
    public static class OrderItem {
        private String productId;
        private String productName;
        private String productDescription;
        private int quantity;
        private double unitPrice;
        private double totalPrice;
        
        // Constructors, getters, and setters
        public OrderItem() {}
        
        public String getProductId() { return productId; }
        public void setProductId(String productId) { this.productId = productId; }
        
        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        
        public String getProductDescription() { return productDescription; }
        public void setProductDescription(String productDescription) { this.productDescription = productDescription; }
        
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        
        public double getUnitPrice() { return unitPrice; }
        public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
        
        public double getTotalPrice() { return totalPrice; }
        public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    }
}