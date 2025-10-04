
package com.aerosense.controller;

import java.util.List;

import com.aerosense.dao.Firebaseinit;
import com.aerosense.model.FireBaseModel;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.QueryDocumentSnapshot;

public class SignInController {
    public static boolean signIn = false;
    public static boolean admin = false;
    public static String errorMessege = "";
    
    public static void handleSignIn(String email, String password) {
        // Reset flags
        signIn = false;
        admin = false;
        errorMessege = "";
        
        // Input validation
        if(email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            System.out.println("Email or Password cannot be empty");
            errorMessege = "Email or Password cannot be empty";
            return;
        }
        
        if(password.length() < 6) {
            System.out.println("Password must be at least 6 characters long.");
            errorMessege = "Password must be at least 6 characters long.";
            return;
        }
        
        if(!email.contains("@")) {
            System.out.println("Invalid email format.");
            errorMessege = "Invalid email format.";
            return;
        }
        
        try {

            DocumentSnapshot adminDoc =  Firebaseinit.db.collection("admin").document(email).get().get();
            boolean isAdmin = false;
           
            List<QueryDocumentSnapshot> documents = Firebaseinit.db.collection("admin").get().get()
                    .getDocuments();
            String adminEmail = null;
            String adminPassword = null;
            for(int i = 0; i < documents.size(); i++) {
                System.out.println("Checking admin document: " + (i + 1));
                QueryDocumentSnapshot document = documents.get(i);
                 adminEmail = document.getString("email");
                 adminPassword = document.getString("adminpass");
                System.out.println("Admin email: " + email);
                if (email.equals(adminEmail)) {
                    System.out.println("Admin email: " + adminEmail);
                    isAdmin = true;
                    break;
                }

            }
            if (isAdmin) {
               // String adminPassword = adminDoc.getString("password");
                System.out.println("Admin password: " + adminPassword);
                System.out.println("Provided password: " + password);
                if (adminPassword != null && adminPassword.equals(password)) {
                    System.out.println("Admin sign in successful for: " + email);
                    admin = true;
                    return;
                }
            }
            
            // Check users collection
            DocumentSnapshot userDoc = Firebaseinit.db.collection("users").document(email).get().get();
            if (userDoc.exists()) {
                String userPassword = userDoc.getString("password");
                if (userPassword != null && userPassword.equals(password)) {
                    System.out.println("User sign in successful for: " + email);
                    signIn = true;
                    FireBaseModel.email = email;
                    FireBaseModel.name = userDoc.getString("name");
                    return;
                }
            }
            
            // If we reach here, credentials are invalid
            System.out.println("Invalid email or password.");
            errorMessege = "Invalid email or password.";
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Sign in interrupted: " + e.getMessage());
            errorMessege = "Sign in process was interrupted";
        } catch (Exception e) {
            System.err.println("Sign in error: " + e.getMessage());
            e.printStackTrace();
            errorMessege = "An error occurred during sign in";
        }
    }
}
















// package com.aerosense.controller;

// import com.aerosense.dao.Firebaseinit;

// public class SignInController {
//     public static boolean signIn = false;
//     public static boolean admin = false;
    
//     public static String errorMessege = "";
    
    
//     public static void handleSignIn(String email, String password) {
//         if(email.isEmpty() || password.isEmpty()) {
//             System.out.println("Email or Password cannot be empty");
//             errorMessege = "Email or Password cannot be empty";
//             return;
//         }

//         if(password.length() < 6) {
//             System.out.println("Password must be at least 6 characters long.");
//             errorMessege = "Password must be at least 6 characters long.";
//             return;
//             }

//         if(!email.contains("@")) {
//             System.out.println("Invalid email format.");
//             errorMessege = "Invalid email format.";
//             return;
        
//         }


//      try {

//         System.out.println("======================");
//         System.out.println(Firebaseinit.db.collection("admin").document(email).get().get().getString("password").equals(password)+"===================");
//        // System.out.println(Firebaseinit.db.collection("admin").document(email).get().get().getString("password").equals(password)+"===================");
         

//             if (Firebaseinit.db.collection("users").document(email).get().get().exists()&&
//                 Firebaseinit.db.collection("users").document(email).get().get().getString("password").equals(password)) {
//                 System.out.println("Sign in successful for: " + email);
//                 signIn=true;
//                 return ;
//             }else if (Firebaseinit.db.collection("admin").document(email).get().get().exists()&&
//                 Firebaseinit.db.collection("admin").document(email).get().get().getString("password").equals(password)){
//                 admin = true;
//                 return;
//             }else{
//                 System.out.println("Invalid email or password.");
//                 errorMessege = "Invalid email or password.";
//                 return ;
//             }

            
//         } catch (Exception e) {
            
//             e.printStackTrace();
//             return;
//         }


    
// }}