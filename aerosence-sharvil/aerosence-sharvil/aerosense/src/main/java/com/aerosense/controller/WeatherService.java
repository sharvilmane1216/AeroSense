package com.aerosense.controller;

import okhttp3.*;
import org.json.JSONObject;

public class WeatherService {
    
    
    private static final String API_KEY = "4c17c11140099cf56b7374ec6528ea3e";
    private static final String WEATHER_BASE_URL = "https://api.openweathermap.org/data/2.5/weather";
    private static final String AQI_BASE_URL = "https://api.openweathermap.org/data/2.5/air_pollution";
    private static final String DEFAULT_LOCATION = "19.0760,72.8777"; // Mumbai, India
    
    private OkHttpClient client;
    
    public WeatherService() {
        // make http client for weather calls
        this.client = new OkHttpClient();
    }
    
    // get weather for a place using OpenWeatherMap API
    public String getWeather(String location) {
        try {
            String[] coords = location.split(",");
            String lat = coords[0].trim();
            String lon = coords[1].trim();
            
            String url = WEATHER_BASE_URL + "?lat=" + lat + "&lon=" + lon 
                + "&appid=" + API_KEY + "&units=metric";
            System.out.println("OpenWeatherMap API Request URL: " + url);
            
            Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
            
            // get weather data
            Response response = client.newCall(request).execute();
            System.out.println("API Response Code: " + response.code());
            
            if (response.isSuccessful()) {
                String responseText = response.body().string();
                System.out.println("API Response: " + responseText.substring(0, Math.min(200, responseText.length())) + "...");
                return parseWeatherData(responseText);
            } else {
                String errorBody = response.body() != null ? response.body().string() : "No error details";
                System.out.println("API Error: " + response.code() + " - " + errorBody);
                
                // handle specific error codes
                if (response.code() == 429) {
                    return "ERROR: Rate limit reached. Please wait before refreshing weather data.";
                } else if (response.code() == 401) {
                    return "ERROR: API key invalid. Please check your weather service configuration.";
                } else if (response.code() == 404) {
                    return "ERROR: Location not found. Please try a different location.";
                } else if (response.code() == 400) {
                    return "ERROR: Invalid location format. Please use 'City, Country' or coordinates like '40.7128,-74.0060'.";
                } else {
                    return "ERROR: Weather service temporarily unavailable (Error " + response.code() + ")";
                }
            }
            
        } catch (Exception e) {
            System.out.println("Weather service exception: " + e.getMessage());
            e.printStackTrace();
            return "ERROR: Weather service connection failed - " + e.getMessage();
        }
    }
    
    // get comprehensive weather info from OpenWeatherMap JSON
    private String parseWeatherData(String responseText) {
        try {
            JSONObject response = new JSONObject(responseText);
            
            // OpenWeatherMap structure
            if (response.has("main") && response.has("wind")) {
                JSONObject main = response.getJSONObject("main");
                JSONObject wind = response.getJSONObject("wind");
                
                // get comprehensive weather info
                double temp = main.getDouble("temp");
                double humidity = main.getDouble("humidity");
                double windSpeed = wind.has("speed") ? wind.getDouble("speed") * 3.6 : 0; // Convert m/s to km/h
                
                // format weather data for display
                String formattedData = String.format("Temperature: %.1f°C, Humidity: %.0f%%, Wind: %.1f km/h", 
                    temp, humidity, windSpeed);
                
                System.out.println("Parsed weather data: " + formattedData);
                return formattedData;
            }
            
            return "ERROR: No weather data found in API response";
            
        } catch (Exception e) {
            System.out.println("Error parsing weather data: " + e.getMessage());
            e.printStackTrace();
            return "ERROR: Unable to parse weather data - " + e.getMessage();
        }
    }
    
    // get weather for default location (Mumbai, India)
    public String getDefaultWeather() {
        return getWeather(DEFAULT_LOCATION);
    }
    
    // get weather for user location with enhanced validation
    public String getWeatherForLocation(String userLocation) {
        if (userLocation == null || userLocation.trim().isEmpty()) {
            return getDefaultWeather();
        }
        
        // Clean and validate the location input
        String cleanLocation = userLocation.trim();
        
        // Check if it's coordinates (lat,lon format)
        if (cleanLocation.matches("^-?\\d+\\.?\\d*,-?\\d+\\.?\\d*$")) {
            return getWeather(cleanLocation);
        }
        
        // For city names, we can use the API directly as it supports geocoding
        return getWeather(cleanLocation);
    }
    
    // validate location format
    public boolean isValidLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            return false;
        }
        
        String cleanLocation = location.trim();
        
        // Check coordinates format
        if (cleanLocation.matches("^-?\\d+\\.?\\d*,-?\\d+\\.?\\d*$")) {
            return true;
        }
        
        // Check city name format (basic validation)
        if (cleanLocation.matches("^[a-zA-Z\\s,.-]+$") && cleanLocation.length() >= 2) {
            return true;
        }
        
        return false;
    }
    
    // get loading message
    public String getLoadingMessage() {
        return "⏳ Loading weather data...";
    }
    
    // check if response is an error
    public boolean isErrorResponse(String response) {
        return response != null && response.startsWith("ERROR:");
    }
    
    // get detailed weather for health recommendations with specific location
    public String getDetailedWeatherForHealth(String coordinates) {
        try {
            String[] coords = coordinates.split(",");
            String lat = coords[0].trim();
            String lon = coords[1].trim();
            
            String url = WEATHER_BASE_URL + "?lat=" + lat + "&lon=" + lon 
                + "&appid=" + API_KEY + "&units=metric";
            
            Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
            
            Response response = client.newCall(request).execute();
            
            if (response.isSuccessful()) {
                String responseText = response.body().string();
                return parseDetailedWeatherForHealth(responseText);
            } else {
                return "ERROR: Unable to get detailed weather data (Error " + response.code() + ")";
            }
            
        } catch (Exception e) {
            return "ERROR: Weather service unavailable - " + e.getMessage();
        }
    }
    
    // get detailed weather for health recommendations
    public String getDetailedWeatherForHealth() {
        return getDetailedWeatherForHealth(DEFAULT_LOCATION);
    }
    
    // refresh weather data for given location
    public String refreshWeatherData(String coordinates) {
        if (coordinates == null || coordinates.isEmpty()) {
            coordinates = DEFAULT_LOCATION; // default to Mumbai
        }
        
        return getWeather(coordinates);
    }
    
    // refresh detailed weather for health recommendations
    public String refreshDetailedWeatherForHealth(String coordinates) {
        if (coordinates == null || coordinates.isEmpty()) {
            coordinates = DEFAULT_LOCATION; // default to Mumbai
        }
        
        return getDetailedWeatherForHealth(coordinates);
    }
    
    // parse weather data for comprehensive health advice
    private String parseDetailedWeatherForHealth(String responseText) {
        try {
            JSONObject response = new JSONObject(responseText);
            
            // OpenWeatherMap API structure
            if (response.has("main") && response.has("wind")) {
                JSONObject main = response.getJSONObject("main");
                JSONObject wind = response.getJSONObject("wind");
                
                // get all weather info for health recommendations
                double temp = main.getDouble("temp");
                double humidity = main.getDouble("humidity");
                double windSpeed = wind.has("speed") ? wind.getDouble("speed") * 3.6 : 0; // Convert m/s to km/h
                
                StringBuilder healthWeather = new StringBuilder();
                healthWeather.append(String.format("🌡️ Current conditions: %.1f°C, %.0f%% humidity, %.1f km/h wind", 
                                                 temp, humidity, windSpeed));
                
                // Enhanced temperature health alerts
                if (temp > 35) {
                    healthWeather.append(" | 🚨 EXTREME HEAT - Heat stroke risk, stay indoors");
                } else if (temp > 30) {
                    healthWeather.append(" | 🔥 HOT weather - Heat stress risk, stay hydrated");
                } else if (temp < 0) {
                    healthWeather.append(" | 🧊 FREEZING - Frostbite risk, dress warmly");
                } else if (temp < 5) {
                    healthWeather.append(" | ❄️ COLD weather - Hypothermia risk, layer clothing");
                } else if (temp >= 20 && temp <= 25) {
                    healthWeather.append(" | 😊 Comfortable temperature for outdoor activities");
                }
                
                // Enhanced humidity health alerts
                if (humidity > 85) {
                    healthWeather.append(" | 💧 VERY HIGH humidity - Breathing difficulties possible");
                } else if (humidity > 70) {
                    healthWeather.append(" | 💧 HIGH humidity - May feel uncomfortable");
                } else if (humidity < 20) {
                    healthWeather.append(" | 🏜️ VERY LOW humidity - Skin/respiratory irritation possible");
                } else if (humidity < 30) {
                    healthWeather.append(" | 🏜️ LOW humidity - Stay hydrated, moisturize skin");
                }
                
                // Wind health information
                if (windSpeed > 50) {
                    healthWeather.append(" | 🌪️ STRONG winds - Avoid outdoor activities");
                } else if (windSpeed > 25) {
                    healthWeather.append(" | 🌬️ Windy conditions - Secure loose items");
                }
                
                return healthWeather.toString();
            }
            
            return "ERROR: No detailed weather data available in API response";
            
        } catch (Exception e) {
            System.out.println("Error parsing detailed weather: " + e.getMessage());
            e.printStackTrace();
            return "ERROR: Error processing weather data - " + e.getMessage();
        }
    }
    
    // get AQI data for location using OpenWeatherMap Air Pollution API
    public String getAQIData(String coordinates) {
        try {
            String[] coords = coordinates.split(",");
            String lat = coords[0].trim();
            String lon = coords[1].trim();
            
            String url = AQI_BASE_URL + "?lat=" + lat + "&lon=" + lon + "&appid=" + API_KEY;
            
            Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
            
            Response response = client.newCall(request).execute();
            
            if (response.isSuccessful()) {
                String responseText = response.body().string();
                return parseAQIData(responseText);
            } else {
                return "AQI: Unavailable";
            }
            
        } catch (Exception e) {
            System.out.println("Error fetching AQI: " + e.getMessage());
            return "AQI: Error";
        }
    }
    
    // parse AQI data from OpenWeatherMap response
    private String parseAQIData(String responseText) {
        try {
            JSONObject response = new JSONObject(responseText);
            
            if (response.has("list") && response.getJSONArray("list").length() > 0) {
                JSONObject data = response.getJSONArray("list").getJSONObject(0);
                JSONObject main = data.getJSONObject("main");
                
                int aqi = main.getInt("aqi"); // 1=Good, 2=Fair, 3=Moderate, 4=Poor, 5=Very Poor
                
                String[] aqiLabels = {"", "Good", "Fair", "Moderate", "Poor", "Very Poor"};
                int[] aqiValues = {0, 25, 50, 100, 150, 300}; // Approximate AQI values
                
                if (aqi >= 1 && aqi <= 5) {
                    return aqiValues[aqi] + " (" + aqiLabels[aqi] + ")";
                }
            }
            
            return "AQI: Unavailable";
            
        } catch (Exception e) {
            System.out.println("Error parsing AQI: " + e.getMessage());
            return "AQI: Error";
        }
    }
}
