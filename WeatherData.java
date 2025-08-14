import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * WeatherData class represents weather information for a location
 * Contains current weather data and forecast information
 */
public class WeatherData {
    // Location information
    private String cityName;
    private String country;
    private double latitude;
    private double longitude;
    
    // Current weather data
    private double temperature;
    private double feelsLike;
    private int humidity;
    private double windSpeed;
    private String windDirection;
    private int pressure;
    private String weatherDescription;
    private String weatherIcon;
    private LocalDateTime timestamp;
    
    // Forecast data
    private List<ForecastData> forecastList;
    
    // Unit preferences
    private boolean useCelsius = true;
    private boolean useMetric = true;
    
    /**
     * Constructor for WeatherData
     */
    public WeatherData() {
        this.forecastList = new ArrayList<>();
        this.timestamp = LocalDateTime.now();
    }
    
    // Getters and Setters
    public String getCityName() { return cityName; }
    public void setCityName(String cityName) { this.cityName = cityName; }
    
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    
    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }
    
    public double getFeelsLike() { return feelsLike; }
    public void setFeelsLike(double feelsLike) { this.feelsLike = feelsLike; }
    
    public int getHumidity() { return humidity; }
    public void setHumidity(int humidity) { this.humidity = humidity; }
    
    public double getWindSpeed() { return windSpeed; }
    public void setWindSpeed(double windSpeed) { this.windSpeed = windSpeed; }
    
    public String getWindDirection() { return windDirection; }
    public void setWindDirection(String windDirection) { this.windDirection = windDirection; }
    
    public int getPressure() { return pressure; }
    public void setPressure(int pressure) { this.pressure = pressure; }
    
    public String getWeatherDescription() { return weatherDescription; }
    public void setWeatherDescription(String weatherDescription) { this.weatherDescription = weatherDescription; }
    
    public String getWeatherIcon() { return weatherIcon; }
    public void setWeatherIcon(String weatherIcon) { this.weatherIcon = weatherIcon; }
    
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    
    public List<ForecastData> getForecastList() { return forecastList; }
    public void setForecastList(List<ForecastData> forecastList) { this.forecastList = forecastList; }
    
    public boolean isUseCelsius() { return useCelsius; }
    public void setUseCelsius(boolean useCelsius) { this.useCelsius = useCelsius; }
    
    public boolean isUseMetric() { return useMetric; }
    public void setUseMetric(boolean useMetric) { this.useMetric = useMetric; }
    
    /**
     * Get temperature in the preferred unit
     * @return temperature string with unit
     */
    public String getTemperatureString() {
        double temp = useCelsius ? temperature : celsiusToFahrenheit(temperature);
        String unit = useCelsius ? "°C" : "°F";
        return String.format("%.1f%s", temp, unit);
    }
    
    /**
     * Get feels like temperature in the preferred unit
     * @return feels like temperature string with unit
     */
    public String getFeelsLikeString() {
        double temp = useCelsius ? feelsLike : celsiusToFahrenheit(feelsLike);
        String unit = useCelsius ? "°C" : "°F";
        return String.format("%.1f%s", temp, unit);
    }
    
    /**
     * Get wind speed in the preferred unit
     * @return wind speed string with unit
     */
    public String getWindSpeedString() {
        double speed = useMetric ? windSpeed : windSpeed * 2.237; // Convert to mph
        String unit = useMetric ? " m/s" : " mph";
        return String.format("%.1f%s", speed, unit);
    }
    
    /**
     * Get pressure in the preferred unit
     * @return pressure string with unit
     */
    public String getPressureString() {
        return pressure + " hPa";
    }
    
    /**
     * Get humidity as string
     * @return humidity string with unit
     */
    public String getHumidityString() {
        return humidity + "%";
    }
    
    /**
     * Get formatted timestamp
     * @return formatted timestamp string
     */
    public String getFormattedTimestamp() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
        return timestamp.format(formatter);
    }
    
    /**
     * Convert Celsius to Fahrenheit
     * @param celsius temperature in Celsius
     * @return temperature in Fahrenheit
     */
    public static double celsiusToFahrenheit(double celsius) {
        return (celsius * 9/5) + 32;
    }
    
    /**
     * Convert Fahrenheit to Celsius
     * @param fahrenheit temperature in Fahrenheit
     * @return temperature in Celsius
     */
    public static double fahrenheitToCelsius(double fahrenheit) {
        return (fahrenheit - 32) * 5/9;
    }
    
    /**
     * Get location display string
     * @return formatted location string
     */
    public String getLocationString() {
        if (country != null && !country.isEmpty()) {
            return cityName + ", " + country;
        }
        return cityName;
    }
    
    /**
     * Get coordinates string
     * @return formatted coordinates string
     */
    public String getCoordinatesString() {
        return String.format("%.4f, %.4f", latitude, longitude);
    }
    
    /**
     * Inner class for forecast data
     */
    public static class ForecastData {
        private LocalDateTime dateTime;
        private double temperature;
        private double feelsLike;
        private int humidity;
        private double windSpeed;
        private String weatherDescription;
        private String weatherIcon;
        
        public ForecastData() {}
        
        // Getters and Setters
        public LocalDateTime getDateTime() { return dateTime; }
        public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }
        
        public double getTemperature() { return temperature; }
        public void setTemperature(double temperature) { this.temperature = temperature; }
        
        public double getFeelsLike() { return feelsLike; }
        public void setFeelsLike(double feelsLike) { this.feelsLike = feelsLike; }
        
        public int getHumidity() { return humidity; }
        public void setHumidity(int humidity) { this.humidity = humidity; }
        
        public double getWindSpeed() { return windSpeed; }
        public void setWindSpeed(double windSpeed) { this.windSpeed = windSpeed; }
        
        public String getWeatherDescription() { return weatherDescription; }
        public void setWeatherDescription(String weatherDescription) { this.weatherDescription = weatherDescription; }
        
        public String getWeatherIcon() { return weatherIcon; }
        public void setWeatherIcon(String weatherIcon) { this.weatherIcon = weatherIcon; }
        
        /**
         * Get temperature string for forecast
         * @param useCelsius whether to use Celsius
         * @return temperature string
         */
        public String getTemperatureString(boolean useCelsius) {
            double temp = useCelsius ? temperature : celsiusToFahrenheit(temperature);
            String unit = useCelsius ? "°C" : "°F";
            return String.format("%.0f%s", temp, unit);
        }
        
        /**
         * Get wind speed string for forecast
         * @param useMetric whether to use metric units
         * @return wind speed string
         */
        public String getWindSpeedString(boolean useMetric) {
            double speed = useMetric ? windSpeed : windSpeed * 2.237;
            String unit = useMetric ? " m/s" : " mph";
            return String.format("%.1f%s", speed, unit);
        }
        
        /**
         * Get formatted date
         * @return formatted date string
         */
        public String getFormattedDate() {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd");
            return dateTime.format(formatter);
        }
        
        /**
         * Get formatted time
         * @return formatted time string
         */
        public String getFormattedTime() {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
            return dateTime.format(formatter);
        }
        
        /**
         * Get day of week
         * @return day of week string
         */
        public String getDayOfWeek() {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE");
            return dateTime.format(formatter);
        }
    }
}
