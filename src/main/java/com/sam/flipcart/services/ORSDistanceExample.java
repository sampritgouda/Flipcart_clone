package com.sam.flipcart.services;
import java.io.*;
import java.net.*;
import org.json.*;

public class ORSDistanceExample {
    public static double countDistance(String lat1,String lat2,String lon1,String lon2) throws IOException {
        String apiKey = "eyJvcmciOiI1YjNjZTM1OTc4NTExMTAwMDFjZjYyNDgiLCJpZCI6ImQwMjBlYjhmMjU0YzRhNzViMDdlYTllMDMxNWJmMjk2IiwiaCI6Im11cm11cjY0In0=";
        String start = lat1+","+lon1;
        String end = lat2+","+lon2;
        String urlStr = "https://api.openrouteservice.org/v2/directions/driving-car?api_key=" + apiKey + "&start=" + start + "&end=" + end;

        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        String inputLine;
        StringBuilder content = new StringBuilder();
        while ((inputLine = in.readLine()) != null) content.append(inputLine);
        in.close();

        JSONObject response = new JSONObject(content.toString());
        double distance = response.getJSONArray("features")
                                 .getJSONObject(0)
                                 .getJSONObject("properties")
                                 .getJSONArray("segments")
                                 .getJSONObject(0)
                                 .getDouble("distance");

        System.out.println("Distance (by road): " + (distance / 1000.0) + " KM");
        return distance/1000.0;
    }
    
    public static String[] getLatLongFromPostalCode(String postalCode) {
    	String lat=null;
    	String lon=null;
        try {
            String urlStr = "https://nominatim.openstreetmap.org/search?postalcode=" + postalCode +
                            "&country=India&format=json";

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            // Required headers for Nominatim (avoid 403 error)
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Java App)");

            int responseCode = conn.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(conn.getInputStream()));

                String inputLine;
                StringBuilder response = new StringBuilder();

                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();

                JSONArray jsonArr = new JSONArray(response.toString());

                if (jsonArr.length() > 0) {
                    JSONObject obj = jsonArr.getJSONObject(0);
                     lat = obj.getString("lat");
                     lon = obj.getString("lon");

                    System.out.println("Latitude: " + lat);
                    System.out.println("Longitude: " + lon);
                } else {
                    System.out.println("No results found for postal code: " + postalCode);
                }
            } else {
                System.out.println("GET request failed with response code: " + responseCode);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return new String[] {lat,lon};
    }

}
