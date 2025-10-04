 package com.aerosense.controller;

 import java.io.BufferedReader;
 
 import java.io.InputStreamReader;
 import java.net.HttpURLConnection;
 import java.net.URL;
 import java.net.URLEncoder;

 import org.json.JSONArray;
 import org.json.JSONObject;

 public class GeoFinder {

 private static final String API_KEY = "77735298819ec4b6c0e4ff36c17c0599";
 private static final String BASE_URL =
 "https://api.openweathermap.org/geo/1.0/direct";
 static double longitude;
 static double latitude;
 static String currentCity;

public static void GeoCoordinates(String cityName) {

 try {
 String urlStr = BASE_URL + "?q=" + URLEncoder.encode(cityName, "UTF-8") +
 "&limit=1&appid=" + API_KEY;
 System.out.println("Fetching coordinates for city: " + urlStr);
 URL url = new URL(urlStr);
 HttpURLConnection conn = (HttpURLConnection) url.openConnection();
 conn.setRequestMethod("GET");

 int responseCode = conn.getResponseCode();

 if (responseCode == HttpURLConnection.HTTP_OK) {
 BufferedReader in = new BufferedReader(new
 InputStreamReader(conn.getInputStream()));
 String inputLine;
 StringBuilder response = new StringBuilder();

 while ((inputLine = in.readLine()) != null) {
 response.append(inputLine);
 }
 in.close();


 JSONArray jsonArray = new JSONArray(response.toString());
 if (!jsonArray.isEmpty()) {
 JSONObject cityData = jsonArray.getJSONObject(0);
 String name = cityData.getString("name");
 double lat = cityData.getDouble("lat");
 double lon = cityData.getDouble("lon");
 System.out.println(name + ": Latitude = " + lat + ", Longitude = " + lon);
 latitude = lat;
 longitude = lon;
 currentCity = name;

 } else {
 System.out.println(cityName + ": No location data found.");
 }

 } else {
 System.out.println("GET request failed for city: " + cityName + " | HTTP responsecode:" + responseCode);
 }
 } catch (Exception e) {
 System.out.println("Error processing city: " + cityName);
 e.printStackTrace();
 }

 }
 }
