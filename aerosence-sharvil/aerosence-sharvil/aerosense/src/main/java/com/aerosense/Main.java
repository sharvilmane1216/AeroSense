package com.aerosense;

import java.util.Scanner;

import org.json.JSONObject;

import com.aerosense.controller.GeoFinder;
import com.aerosense.dao.Firebaseinit;
import com.aerosense.dao.Pro;
import com.aerosense.model.FireBaseModel;
import com.aerosense.view.HomePage;
import com.aerosense.view.SignInPage;

import javafx.application.Application;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        // String cityName ;
        // int aqi = -1;
        // double latitude = 0.0;
        // double longitude = 0.0;
        // Scanner scanner = new Scanner(System.in);
        // System.out.print("Enter your city name: ");
        // cityName = scanner.nextLine();
        
        

       
        // GeoFinder.GeoCoordinates(cityName);
        //  System.out.println(aqi);
        // System.out.println("enter latitude ");

        //  latitude= scanner.nextDouble();
        // System.out.println("enter longitude ");
        //  longitude = scanner.nextDouble();
        // aqi = getAQI(latitude, longitude);
        //  System.out.println(aqi);
        Thread.currentThread().setPriority(10);
        
        System.out.println("=== AEROSENSE APPLICATION STARTING ===");
        
        // Initialize Firebase first
        try {
            Firebaseinit firebaseInit = new Firebaseinit();
            firebaseInit.initFirebase();
            System.out.println("Firebase initialization completed successfully");
        } catch (Exception e) {
            System.err.println("=== FIREBASE INITIALIZATION FAILED ===");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.err.println("Application will continue but Firebase features may not work");
        }
        
        // Load product data after Firebase initialization
        try {
            System.out.println("Loading product data from Firebase...");
            Pro.getProductData();
            System.out.println("Product data loading completed");
        } catch (Exception e) {
            System.err.println("=== PRODUCT DATA LOADING FAILED ===");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.err.println("Application will continue but product data may not be available");
        }
        
        System.out.println("=== LAUNCHING APPLICATION UI ===");
        Application.launch(SignInPage.class, args);
            
        
    }


    public static int getAQI(double lat, double lon) {
    String apiKey = "e5c3776da3b608d90fba0d3829b41b2e";
    String url = String.format("https://api.openweathermap.org/data/2.5/air_pollution?lat=%.6f&lon=%.6f&appid=%s", lat, lon, apiKey);

    OkHttpClient client = new OkHttpClient();

    Request request = new Request.Builder()
            .url(url)
            .build();

    try (Response response = client.newCall(request).execute()) {
        if (response.isSuccessful() && response.body() != null) {
            String jsonResponse = response.body().string();
            JSONObject json = new JSONObject(jsonResponse);
            return json.getJSONArray("list")
                       .getJSONObject(0)
                       .getJSONObject("main")
                       .getInt("aqi");
        } else {
            System.out.println("API call failed: " + response.code());
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return -1; // return -1 if error
}

}