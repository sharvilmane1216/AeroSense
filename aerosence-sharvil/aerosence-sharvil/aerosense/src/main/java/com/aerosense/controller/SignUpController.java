package com.aerosense.controller;

import java.util.concurrent.ExecutionException;

import com.aerosense.dao.Firebaseinit;
import com.aerosense.dao.SignUpData;
import com.aerosense.model.SignUpModel;

public class SignUpController {

    public static String errorMessege;
    public static boolean signUp=false;
    public static void handleSignUp(String fullName, String email, String password, String confirmPassword) {
        SignUpModel signUpModel = new SignUpModel(fullName, email, password);

        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            System.out.println("All fields are required.");
            errorMessege = "All fields are required.";
            return ;
        }
        if (!password.equals(confirmPassword)) {
            System.out.println("Passwords do not match.");
            errorMessege = "Passwords do not match.";
            return ;
        }
        if (password.length() < 6) {
            System.out.println("Password must be at least 6 characters long.");
            errorMessege = "Password must be at least 6 characters long.";
            return ;
        }
        if (!email.contains("@")) {
            System.out.println("Invalid email format.");
            errorMessege = "Invalid email format.";
            return ;
        }
        
        
        try {
            if (Firebaseinit.db.collection("users").document(email).get().get().exists()) {
                System.out.println("Email already exists. Please use a different email.");
                System.out.println("true");
                errorMessege = "Email already exists. Please use a different email.";
                return ;
            }
        } catch (Exception e) {
            
            e.printStackTrace();
            return;
        }
        
        SignUpData.addData(signUpModel.getMap());
        System.out.println("Handling sign-up for: " + fullName + ", " + email);
        signUp = true;
    }
    
}
