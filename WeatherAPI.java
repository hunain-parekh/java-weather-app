import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
// Using custom JSON classes instead of external library

/**
 * WeatherAPI class handles communication with OpenWeatherMap API
 * Fetches current weather and forecast data
 */
public class WeatherAPI {
    // API configuration
    private static final String API_KEY = "3dd556b100899e71fa0dd2f0a83547ec"; // Replace with your actual API key
    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5";
    private static final String WEATHER_ENDPOINT = "/weather";
    private static final String FORECAST_ENDPOINT = "/forecast";
    
    // Default parameters
    private static final String UNITS = "metric"; // metric, imperial, or kelvin
    private static final String LANG = "en";
    
    /**
     * Fetch current weather data for a location
     * @param location city name or coordinates
     * @return WeatherData object with current weather information
     * @throws WeatherAPIException if API call fails
     */
    public static WeatherData getCurrentWeather(String location) throws WeatherAPIException {
        try {
            String urlString = buildWeatherURL(location);
            String jsonResponse = makeAPICall(urlString);
            return parseCurrentWeather(jsonResponse);
        } catch (Exception e) {
            throw new WeatherAPIException("Failed to fetch current weather: " + e.getMessage(), e);
        }
    }
    
    /**
     * Fetch 5-day forecast data for a location
     * @param location city name or coordinates
     * @return WeatherData object with forecast information
     * @throws WeatherAPIException if API call fails
     */
    public static WeatherData getForecast(String location) throws WeatherAPIException {
        try {
            String urlString = buildForecastURL(location);
            String jsonResponse = makeAPICall(urlString);
            return parseForecast(jsonResponse);
        } catch (Exception e) {
            throw new WeatherAPIException("Failed to fetch forecast: " + e.getMessage(), e);
        }
    }
    
    /**
     * Fetch both current weather and forecast data
     * @param location city name or coordinates
     * @return WeatherData object with complete weather information
     * @throws WeatherAPIException if API call fails
     */
    public static WeatherData getCompleteWeatherData(String location) throws WeatherAPIException {
        try {
            WeatherData currentWeather = getCurrentWeather(location);
            WeatherData forecastData = getForecast(location);
            
            // Merge forecast data into current weather object
            currentWeather.setForecastList(forecastData.getForecastList());
            
            return currentWeather;
        } catch (Exception e) {
            throw new WeatherAPIException("Failed to fetch complete weather data: " + e.getMessage(), e);
        }
    }
    
    /**
     * Build URL for current weather API call
     * @param location city name or coordinates
     * @return complete API URL
     */
    private static String buildWeatherURL(String location) {
        StringBuilder urlBuilder = new StringBuilder(BASE_URL);
        urlBuilder.append(WEATHER_ENDPOINT);
        urlBuilder.append("?q=").append(URLEncoder.encode(location, StandardCharsets.UTF_8));
        urlBuilder.append("&appid=").append(API_KEY);
        urlBuilder.append("&units=").append(UNITS);
        urlBuilder.append("&lang=").append(LANG);
        
        return urlBuilder.toString();
    }
    
    /**
     * Build URL for forecast API call
     * @param location city name or coordinates
     * @return complete API URL
     */
    private static String buildForecastURL(String location) {
        StringBuilder urlBuilder = new StringBuilder(BASE_URL);
        urlBuilder.append(FORECAST_ENDPOINT);
        urlBuilder.append("?q=").append(URLEncoder.encode(location, StandardCharsets.UTF_8));
        urlBuilder.append("&appid=").append(API_KEY);
        urlBuilder.append("&units=").append(UNITS);
        urlBuilder.append("&lang=").append(LANG);
        
        return urlBuilder.toString();
    }
    
    /**
     * Make HTTP GET request to the API
     * @param urlString complete API URL
     * @return JSON response as string
     * @throws IOException if network error occurs
     * @throws WeatherAPIException if API returns error
     */
    private static String makeAPICall(String urlString) throws IOException, WeatherAPIException {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);
        
        int responseCode = connection.getResponseCode();
        
        if (responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)
            );
            StringBuilder response = new StringBuilder();
            String line;
            
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            
            return response.toString();
        } else if (responseCode == HttpURLConnection.HTTP_NOT_FOUND) {
            throw new WeatherAPIException("Location not found. Please check the city name or coordinates.");
        } else if (responseCode == HttpURLConnection.HTTP_UNAUTHORIZED) {
            throw new WeatherAPIException("Invalid API key. Please check your OpenWeatherMap API key.");
        } else if (responseCode == 429) {
            throw new WeatherAPIException("API rate limit exceeded. Please try again later.");
        } else {
            throw new WeatherAPIException("API request failed with response code: " + responseCode);
        }
    }
    
    /**
     * Parse current weather JSON response
     * @param jsonResponse JSON string from API
     * @return WeatherData object
     */
    private static WeatherData parseCurrentWeather(String jsonResponse) {
        JSONObject json = new JSONObject(jsonResponse);
        WeatherData weatherData = new WeatherData();
        
        // Parse location information
        weatherData.setCityName(json.getString("name"));
        weatherData.setCountry(json.getJSONObject("sys").getString("country"));
        weatherData.setLatitude(json.getJSONObject("coord").getDouble("lat"));
        weatherData.setLongitude(json.getJSONObject("coord").getDouble("lon"));
        
        // Parse main weather data
        JSONObject main = json.getJSONObject("main");
        weatherData.setTemperature(main.getDouble("temp"));
        weatherData.setFeelsLike(main.getDouble("feels_like"));
        weatherData.setHumidity(main.getInt("humidity"));
        weatherData.setPressure(main.getInt("pressure"));
        
        // Parse wind data
        JSONObject wind = json.getJSONObject("wind");
        weatherData.setWindSpeed(wind.getDouble("speed"));
        if (wind.has("deg")) {
            weatherData.setWindDirection(getWindDirection(wind.getDouble("deg")));
        }
        
        // Parse weather description
        JSONArray weatherArray = json.getJSONArray("weather");
        JSONObject weather = weatherArray.getJSONObject(0);
        weatherData.setWeatherDescription(weather.getString("description"));
        weatherData.setWeatherIcon(weather.getString("icon"));
        
        // Parse timestamp
        long timestamp = json.getLong("dt");
        weatherData.setTimestamp(LocalDateTime.ofInstant(
            Instant.ofEpochSecond(timestamp), ZoneId.systemDefault()
        ));
        
        return weatherData;
    }
    
    /**
     * Parse forecast JSON response
     * @param jsonResponse JSON string from API
     * @return WeatherData object with forecast list
     */
    private static WeatherData parseForecast(String jsonResponse) {
        JSONObject json = new JSONObject(jsonResponse);
        WeatherData weatherData = new WeatherData();
        
        // Parse location information
        weatherData.setCityName(json.getJSONObject("city").getString("name"));
        weatherData.setCountry(json.getJSONObject("city").getString("country"));
        weatherData.setLatitude(json.getJSONObject("city").getJSONObject("coord").getDouble("lat"));
        weatherData.setLongitude(json.getJSONObject("city").getJSONObject("coord").getDouble("lon"));
        
        // Parse forecast list
        JSONArray list = json.getJSONArray("list");
        List<WeatherData.ForecastData> forecastList = new ArrayList<>();
        
        for (int i = 0; i < list.length(); i++) {
            JSONObject item = list.getJSONObject(i);
            WeatherData.ForecastData forecastData = new WeatherData.ForecastData();
            
            // Parse timestamp
            long timestamp = item.getLong("dt");
            forecastData.setDateTime(LocalDateTime.ofInstant(
                Instant.ofEpochSecond(timestamp), ZoneId.systemDefault()
            ));
            
            // Parse main data
            JSONObject main = item.getJSONObject("main");
            forecastData.setTemperature(main.getDouble("temp"));
            forecastData.setFeelsLike(main.getDouble("feels_like"));
            forecastData.setHumidity(main.getInt("humidity"));
            
            // Parse wind data
            JSONObject wind = item.getJSONObject("wind");
            forecastData.setWindSpeed(wind.getDouble("speed"));
            
            // Parse weather description
            JSONArray weatherArray = item.getJSONArray("weather");
            JSONObject weather = weatherArray.getJSONObject(0);
            forecastData.setWeatherDescription(weather.getString("description"));
            forecastData.setWeatherIcon(weather.getString("icon"));
            
            forecastList.add(forecastData);
        }
        
        weatherData.setForecastList(forecastList);
        return weatherData;
    }
    
    /**
     * Convert wind direction degrees to cardinal direction
     * @param degrees wind direction in degrees
     * @return cardinal direction string
     */
    private static String getWindDirection(double degrees) {
        String[] directions = {"N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE",
                              "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW"};
        int index = (int) Math.round(degrees / 22.5) % 16;
        return directions[index];
    }
    
    /**
     * Validate location input
     * @param location location string to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidLocation(String location) {
        return location != null && !location.trim().isEmpty();
    }
    
    /**
     * Check if location is coordinates
     * @param location location string to check
     * @return true if coordinates, false otherwise
     */
    public static boolean isCoordinates(String location) {
        if (location == null) return false;
        
        String[] parts = location.split(",");
        if (parts.length != 2) return false;
        
        try {
            double lat = Double.parseDouble(parts[0].trim());
            double lon = Double.parseDouble(parts[1].trim());
            return lat >= -90 && lat <= 90 && lon >= -180 && lon <= 180;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * Custom exception for API errors
     */
    public static class WeatherAPIException extends Exception {
        public WeatherAPIException(String message) {
            super(message);
        }
        
        public WeatherAPIException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
