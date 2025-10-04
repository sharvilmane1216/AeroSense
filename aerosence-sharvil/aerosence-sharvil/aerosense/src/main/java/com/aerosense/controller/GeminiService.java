package com.aerosense.controller;

import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;

public class GeminiService {
    
    // my gemini api key 
    private static final String API_KEY = "AIzaSyDgolGwCrzWH1drf4D9eEmHgIN321ugohA";
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash-latest:generateContent?key=" + API_KEY;
    
    private OkHttpClient client;
    private WeatherService weatherService; // for weather data
    
    public GeminiService() {
        // make http client for api calls
        this.client = new OkHttpClient();
        this.weatherService = new WeatherService(); // start weather service
    }
    
    // send message to gemini and get response back
    public String sendMessage(String userMessage) {
        try {
            // get current weather data for health recommendations
            String weatherData = weatherService.getDetailedWeatherForHealth();
            
            // make json for gemini api
            JSONObject requestBody = new JSONObject();
            JSONArray contents = new JSONArray();
            JSONObject content = new JSONObject();
            JSONArray parts = new JSONArray();
            JSONObject part = new JSONObject();
            
            // put user message + weather data in json
            String promptWithWeather = "You are AeroSense AI assistant. Help with air quality, weather, and health tips. " +
                "Always consider current weather conditions when giving health advice. " +
                weatherData + ". " +
                "Keep answers short and helpful. User asks: " + userMessage;
            
            part.put("text", promptWithWeather);
            parts.put(part);
            content.put("parts", parts);
            contents.put(content);
            requestBody.put("contents", contents);
            
            
            RequestBody body = RequestBody.create(
                requestBody.toString(), 
                MediaType.parse("application/json")
            );
            
            Request request = new Request.Builder()
                .url(API_URL)
                .post(body)
                .addHeader("Content-Type", "application/json")
                .build();
            
            // send request and get response
            Response response = client.newCall(request).execute();
            
            if (response.isSuccessful()) {
                String responseText = response.body().string();
                return parseGeminiResponse(responseText);
            } else {
                return "Sorry, I'm having trouble connecting right now. Try again!";
            }
            
        } catch (Exception e) {
            // if something goes wrong
            return "Oops! Something went wrong. Please try again!";
        }
    }
    
    // get the text from gemini response json
    private String parseGeminiResponse(String responseText) {
        try {
            JSONObject response = new JSONObject(responseText);
            JSONArray candidates = response.getJSONArray("candidates");
            
            if (candidates.length() > 0) {
                JSONObject candidate = candidates.getJSONObject(0);
                JSONObject content = candidate.getJSONObject("content");
                JSONArray parts = content.getJSONArray("parts");
                
                if (parts.length() > 0) {
                    JSONObject part = parts.getJSONObject(0);
                    return part.getString("text");
                }
            }
            
            return "I couldn't understand that. Can you try asking differently?";
            
        } catch (Exception e) {
            return "Something went wrong processing the response!";
        }
    }
}
