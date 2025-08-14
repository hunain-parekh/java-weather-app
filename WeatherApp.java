import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.scene.control.Alert.AlertType;
import javafx.concurrent.Task;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.TextAlignment;

import java.io.File;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * WeatherApp - Main application class for the Weather Information App
 * Provides a comprehensive GUI for weather information display
 */
public class WeatherApp extends Application {
    
    // UI Components
    private TextField searchField;
    private Button searchButton;
    private Label temperatureLabel;
    private Label weatherDescriptionLabel;
    private Label locationLabel;
    private Label humidityLabel;
    private Label windSpeedLabel;
    private Label pressureLabel;
    private Label feelsLikeLabel;
    private ImageView weatherIconView;
    private VBox currentWeatherBox;
    private VBox forecastBox;
    private VBox historyBox;
    private ToggleGroup unitToggleGroup;
    private RadioButton celsiusRadio;
    private RadioButton fahrenheitRadio;
    private RadioButton metricRadio;
    private RadioButton imperialRadio;
    private ProgressIndicator loadingIndicator;
    private Label statusLabel;
    
    // Data
    private WeatherData currentWeatherData;
    private List<SearchHistoryItem> searchHistory;
    private boolean useCelsius = true;
    private boolean useMetric = true;
    
    // Constants
    private static final int WINDOW_WIDTH = 1200;
    private static final int WINDOW_HEIGHT = 800;
    private static final String APP_TITLE = "Weather Information App";
    
    /**
     * Main method to launch the application
     */
    public static void main(String[] args) {
        launch(args);
    }
    
    @Override
    public void start(Stage primaryStage) {
        // Initialize data
        searchHistory = new ArrayList<>();
        
        // Create main layout
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #1a1a2e, #16213e, #0f3460);");
        
        // Create top section with search
        VBox topSection = createTopSection();
        root.setTop(topSection);
        
        // Create center section with weather display
        HBox centerSection = createCenterSection();
        root.setCenter(centerSection);
        
        // Create bottom section with forecast
        VBox bottomSection = createBottomSection();
        root.setBottom(bottomSection);
        
        // Create scene with scroll pane
        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        
        Scene scene = new Scene(scrollPane, WINDOW_WIDTH, WINDOW_HEIGHT);
        // Note: CSS styling is applied inline in this implementation
        
        // Setup stage
        primaryStage.setTitle(APP_TITLE);
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        primaryStage.show();
        
        // Set initial background
        updateBackground();
        
        // Add event handlers
        setupEventHandlers();
        
        // Show welcome message
        showStatus("Welcome! Enter a city name or coordinates to get weather information.");
    }
    
    /**
     * Create the top section with search functionality
     */
    private VBox createTopSection() {
        VBox topSection = new VBox(10);
        topSection.setPadding(new Insets(20));
        topSection.setAlignment(Pos.CENTER);
        
        // Title with weather icon
        HBox titleBox = new HBox(15);
        titleBox.setAlignment(Pos.CENTER);
        
        // Weather icon for title
        Label weatherIcon = new Label("☀");
        weatherIcon.setFont(Font.font("Arial", 32));
        
        Label titleLabel = new Label("Weather Information App");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);
        titleLabel.setEffect(new DropShadow(10, Color.BLACK));
        
        titleBox.getChildren().addAll(weatherIcon, titleLabel);
        
        // Search section
        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER);
        
        searchField = new TextField();
        searchField.setPromptText("📍 Enter city name or coordinates (e.g., London or 40.7128,-74.0060)");
        searchField.setPrefWidth(400);
        searchField.setStyle("-fx-font-size: 14px; -fx-padding: 12px; -fx-background-color: rgba(255,255,255,0.1); -fx-text-fill: white; -fx-border-color: #4CAF50; -fx-border-radius: 8px; -fx-background-radius: 8px;");
        
        searchButton = new Button("🔍 Get Weather");
        searchButton.setStyle("-fx-font-size: 14px; -fx-padding: 12px 20px; -fx-background-color: linear-gradient(to right, #4CAF50, #45a049); -fx-text-fill: white; -fx-background-radius: 8px; -fx-cursor: hand;");
        searchButton.setEffect(new DropShadow(5, Color.BLACK));
        
        loadingIndicator = new ProgressIndicator();
        loadingIndicator.setVisible(false);
        loadingIndicator.setPrefSize(20, 20);
        
        searchBox.getChildren().addAll(searchField, searchButton, loadingIndicator);
        
        // Status label
        statusLabel = new Label();
        statusLabel.setFont(Font.font("Arial", 12));
        statusLabel.setTextFill(Color.WHITE);
        statusLabel.setAlignment(Pos.CENTER);
        
        topSection.getChildren().addAll(titleBox, searchBox, statusLabel);
        
        return topSection;
    }
    
    /**
     * Create the center section with current weather and history
     */
    private HBox createCenterSection() {
        HBox centerSection = new HBox(20);
        centerSection.setPadding(new Insets(20));
        centerSection.setAlignment(Pos.CENTER);
        
        // Current weather section
        currentWeatherBox = createCurrentWeatherBox();
        
        // History section
        historyBox = createHistoryBox();
        
        centerSection.getChildren().addAll(currentWeatherBox, historyBox);
        HBox.setHgrow(currentWeatherBox, Priority.ALWAYS);
        HBox.setHgrow(historyBox, Priority.NEVER);
        
        return centerSection;
    }
    
    /**
     * Create the current weather display box
     */
    private VBox createCurrentWeatherBox() {
        VBox weatherBox = new VBox(15);
        weatherBox.setPadding(new Insets(20));
        weatherBox.setAlignment(Pos.CENTER);
        weatherBox.setStyle("-fx-background-color: rgba(26, 26, 46, 0.9); -fx-background-radius: 15; -fx-border-color: #4CAF50; -fx-border-width: 2px; -fx-border-radius: 15;");
        weatherBox.setEffect(new DropShadow(10, Color.BLACK));
        
        // Location with icon
        HBox locationBox = new HBox(10);
        locationBox.setAlignment(Pos.CENTER);
        
        Label locationIcon = new Label("📍");
        locationIcon.setFont(Font.font("Arial", 20));
        
        locationLabel = new Label("Enter a location to see weather");
        locationLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        locationLabel.setTextFill(Color.WHITE);
        locationLabel.setAlignment(Pos.CENTER);
        
        locationBox.getChildren().addAll(locationIcon, locationLabel);
        
        // Weather icon
        weatherIconView = new ImageView();
        weatherIconView.setFitWidth(100);
        weatherIconView.setFitHeight(100);
        weatherIconView.setPreserveRatio(true);
        
        // Temperature with icon
        HBox tempBox = new HBox(10);
        tempBox.setAlignment(Pos.CENTER);
        
        Label tempIcon = new Label("🌡");
        tempIcon.setFont(Font.font("Arial", 40));
        
        temperatureLabel = new Label("--°C");
        temperatureLabel.setFont(Font.font("Arial", FontWeight.BOLD, 48));
        temperatureLabel.setTextFill(Color.WHITE);
        temperatureLabel.setAlignment(Pos.CENTER);
        
        tempBox.getChildren().addAll(tempIcon, temperatureLabel);
        
        // Weather description with icon
        HBox descBox = new HBox(10);
        descBox.setAlignment(Pos.CENTER);
        
        Label descIcon = new Label("☁");
        descIcon.setFont(Font.font("Arial", 20));
        
        weatherDescriptionLabel = new Label("Weather description");
        weatherDescriptionLabel.setFont(Font.font("Arial", 16));
        weatherDescriptionLabel.setTextFill(Color.WHITE);
        weatherDescriptionLabel.setAlignment(Pos.CENTER);
        
        descBox.getChildren().addAll(descIcon, weatherDescriptionLabel);
        
        // Feels like with icon
        HBox feelsBox = new HBox(10);
        feelsBox.setAlignment(Pos.CENTER);
        
        Label feelsIcon = new Label("🌡");
        feelsIcon.setFont(Font.font("Arial", 16));
        
        feelsLikeLabel = new Label("Feels like: --°C");
        feelsLikeLabel.setFont(Font.font("Arial", 14));
        feelsLikeLabel.setTextFill(Color.WHITE);
        feelsLikeLabel.setAlignment(Pos.CENTER);
        
        feelsBox.getChildren().addAll(feelsIcon, feelsLikeLabel);
        
        // Unit conversion controls
        VBox unitControls = createUnitControls();
        
        // Weather details
        VBox detailsBox = createWeatherDetailsBox();
        
        weatherBox.getChildren().addAll(
            locationBox, weatherIconView, tempBox, 
            descBox, feelsBox, unitControls, detailsBox
        );
        
        return weatherBox;
    }
    
    /**
     * Create unit conversion controls
     */
    private VBox createUnitControls() {
        VBox unitBox = new VBox(10);
        unitBox.setAlignment(Pos.CENTER);
        
        Label unitLabel = new Label("⚙ Units:");
        unitLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        unitLabel.setTextFill(Color.WHITE);
        
        // Temperature units
        HBox tempUnits = new HBox(10);
        tempUnits.setAlignment(Pos.CENTER);
        
        unitToggleGroup = new ToggleGroup();
        celsiusRadio = new RadioButton("🌡 Celsius");
        fahrenheitRadio = new RadioButton("🌡 Fahrenheit");
        celsiusRadio.setTextFill(Color.WHITE);
        fahrenheitRadio.setTextFill(Color.WHITE);
        celsiusRadio.setToggleGroup(unitToggleGroup);
        fahrenheitRadio.setToggleGroup(unitToggleGroup);
        celsiusRadio.setSelected(true);
        
        tempUnits.getChildren().addAll(celsiusRadio, fahrenheitRadio);
        
        // Wind speed units
        HBox windUnits = new HBox(10);
        windUnits.setAlignment(Pos.CENTER);
        
        metricRadio = new RadioButton("💨 m/s");
        imperialRadio = new RadioButton("💨 mph");
        metricRadio.setTextFill(Color.WHITE);
        imperialRadio.setTextFill(Color.WHITE);
        metricRadio.setToggleGroup(new ToggleGroup());
        imperialRadio.setToggleGroup(new ToggleGroup());
        metricRadio.setSelected(true);
        
        windUnits.getChildren().addAll(metricRadio, imperialRadio);
        
        unitBox.getChildren().addAll(unitLabel, tempUnits, windUnits);
        
        return unitBox;
    }
    
    /**
     * Create weather details box
     */
    private VBox createWeatherDetailsBox() {
        VBox detailsBox = new VBox(8);
        detailsBox.setAlignment(Pos.CENTER);
        detailsBox.setStyle("-fx-background-color: rgba(15, 52, 96, 0.8); -fx-background-radius: 10; -fx-padding: 15; -fx-border-color: #4CAF50; -fx-border-radius: 10; -fx-border-width: 1px;");
        
        humidityLabel = new Label("💧 Humidity: --%");
        windSpeedLabel = new Label("💨 Wind: -- m/s");
        pressureLabel = new Label("📊 Pressure: -- hPa");
        
        Font detailFont = Font.font("Arial", 12);
        humidityLabel.setFont(detailFont);
        windSpeedLabel.setFont(detailFont);
        pressureLabel.setFont(detailFont);
        
        humidityLabel.setTextFill(Color.WHITE);
        windSpeedLabel.setTextFill(Color.WHITE);
        pressureLabel.setTextFill(Color.WHITE);
        
        detailsBox.getChildren().addAll(humidityLabel, windSpeedLabel, pressureLabel);
        
        return detailsBox;
    }
    
    /**
     * Create search history box
     */
    private VBox createHistoryBox() {
        VBox historyBox = new VBox(10);
        historyBox.setPadding(new Insets(20));
        historyBox.setPrefWidth(250);
        historyBox.setStyle("-fx-background-color: rgba(26, 26, 46, 0.9); -fx-background-radius: 15; -fx-border-color: #4CAF50; -fx-border-width: 2px; -fx-border-radius: 15;");
        historyBox.setEffect(new DropShadow(10, Color.BLACK));
        
        Label historyTitle = new Label("📚 Search History");
        historyTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        historyTitle.setTextFill(Color.WHITE);
        historyTitle.setAlignment(Pos.CENTER);
        
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setPrefHeight(400);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        
        VBox historyContent = new VBox(5);
        historyContent.setPadding(new Insets(10));
        
        scrollPane.setContent(historyContent);
        scrollPane.setFitToWidth(true);
        
        historyBox.getChildren().addAll(historyTitle, scrollPane);
        
        return historyBox;
    }
    
    /**
     * Create the bottom section with forecast
     */
    private VBox createBottomSection() {
        VBox bottomSection = new VBox(10);
        bottomSection.setPadding(new Insets(20));
        
        Label forecastTitle = new Label("📅 5-Day Forecast");
        forecastTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        forecastTitle.setTextFill(Color.WHITE);
        forecastTitle.setAlignment(Pos.CENTER);
        
        // Create scrollable forecast box
        ScrollPane forecastScrollPane = new ScrollPane();
        forecastScrollPane.setPrefHeight(200);
        forecastScrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        forecastScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        forecastScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        
        forecastBox = new VBox(10);
        forecastBox.setAlignment(Pos.CENTER);
        forecastBox.setStyle("-fx-background-color: rgba(26, 26, 46, 0.9); -fx-background-radius: 15; -fx-padding: 15; -fx-border-color: #4CAF50; -fx-border-width: 2px; -fx-border-radius: 15;");
        forecastBox.setEffect(new DropShadow(10, Color.BLACK));
        
        Label noForecastLabel = new Label("☀ Forecast will appear here after searching for a location");
        noForecastLabel.setAlignment(Pos.CENTER);
        noForecastLabel.setFont(Font.font("Arial", 14));
        noForecastLabel.setTextFill(Color.WHITE);
        forecastBox.getChildren().add(noForecastLabel);
        
        forecastScrollPane.setContent(forecastBox);
        forecastScrollPane.setFitToWidth(true);
        
        bottomSection.getChildren().addAll(forecastTitle, forecastScrollPane);
        
        return bottomSection;
    }
    
    /**
     * Setup event handlers for the application
     */
    private void setupEventHandlers() {
        // Search button click
        searchButton.setOnAction(e -> performSearch());
        
        // Enter key in search field
        searchField.setOnAction(e -> performSearch());
        
        // Unit conversion handlers
        celsiusRadio.setOnAction(e -> {
            useCelsius = true;
            updateWeatherDisplay();
        });
        
        fahrenheitRadio.setOnAction(e -> {
            useCelsius = false;
            updateWeatherDisplay();
        });
        
        metricRadio.setOnAction(e -> {
            useMetric = true;
            updateWeatherDisplay();
        });
        
        imperialRadio.setOnAction(e -> {
            useMetric = false;
            updateWeatherDisplay();
        });
    }
    
    /**
     * Perform weather search
     */
    private void performSearch() {
        String location = searchField.getText().trim();
        
        if (!WeatherAPI.isValidLocation(location)) {
            showError("Invalid Location", "Please enter a valid city name or coordinates.");
            return;
        }
        
        // Show loading
        setLoading(true);
        showStatus("Fetching weather data for " + location + "...");
        
        // Create background task
        Task<WeatherData> task = new Task<WeatherData>() {
            @Override
            protected WeatherData call() throws Exception {
                return WeatherAPI.getCompleteWeatherData(location);
            }
        };
        
        // Handle task completion
        task.setOnSucceeded(e -> {
            WeatherData weatherData = task.getValue();
            currentWeatherData = weatherData;
            currentWeatherData.setUseCelsius(useCelsius);
            currentWeatherData.setUseMetric(useMetric);
            
            updateWeatherDisplay();
            updateForecastDisplay();
            addToHistory(location, weatherData);
            updateBackground();
            
            setLoading(false);
            showStatus("Weather data updated successfully for " + location);
        });
        
        // Handle task failure
        task.setOnFailed(e -> {
            Throwable exception = task.getException();
            String errorMessage = "Failed to fetch weather data.";
            
            if (exception instanceof WeatherAPI.WeatherAPIException) {
                errorMessage = exception.getMessage();
            }
            
            showError("Weather API Error", errorMessage);
            setLoading(false);
            showStatus("Failed to fetch weather data. Please try again.");
        });
        
        // Start the task
        new Thread(task).start();
    }
    
    /**
     * Update the weather display with current data
     */
    private void updateWeatherDisplay() {
        if (currentWeatherData == null) return;
        
        Platform.runLater(() -> {
            // Update location
            locationLabel.setText(currentWeatherData.getLocationString());
            
            // Update temperature
            temperatureLabel.setText(currentWeatherData.getTemperatureString());
            
            // Update weather description
            weatherDescriptionLabel.setText(currentWeatherData.getWeatherDescription());
            
            // Update feels like
            feelsLikeLabel.setText("Feels like: " + currentWeatherData.getFeelsLikeString());
            
            // Update details
            humidityLabel.setText("Humidity: " + currentWeatherData.getHumidityString());
            windSpeedLabel.setText("Wind: " + currentWeatherData.getWindSpeedString());
            pressureLabel.setText("Pressure: " + currentWeatherData.getPressureString());
            
            // Update weather icon (placeholder - would need actual icon files)
            updateWeatherIcon(currentWeatherData.getWeatherIcon());
        });
    }
    
    /**
     * Update the forecast display
     */
    private void updateForecastDisplay() {
        if (currentWeatherData == null || currentWeatherData.getForecastList().isEmpty()) {
            return;
        }
        
        Platform.runLater(() -> {
            forecastBox.getChildren().clear();
            
            // Create forecast grid with better layout
            HBox forecastGrid = new HBox(15);
            forecastGrid.setAlignment(Pos.CENTER);
            forecastGrid.setPadding(new Insets(10));
            
            // Group forecast by day and show daily forecast
            List<WeatherData.ForecastData> dailyForecasts = getDailyForecasts();
            
            for (WeatherData.ForecastData forecast : dailyForecasts) {
                VBox dayBox = createForecastDayBox(forecast);
                forecastGrid.getChildren().add(dayBox);
            }
            
            // Add some spacing at the end
            Region spacer = new Region();
            spacer.setPrefWidth(20);
            forecastGrid.getChildren().add(spacer);
            
            forecastBox.getChildren().add(forecastGrid);
        });
    }
    
    /**
     * Get daily forecasts (one per day)
     */
    private List<WeatherData.ForecastData> getDailyForecasts() {
        List<WeatherData.ForecastData> dailyForecasts = new ArrayList<>();
        List<WeatherData.ForecastData> allForecasts = currentWeatherData.getForecastList();
        
        if (allForecasts.isEmpty()) return dailyForecasts;
        
        // Get forecasts for noon each day
        for (int i = 0; i < allForecasts.size(); i++) {
            WeatherData.ForecastData forecast = allForecasts.get(i);
            LocalDateTime forecastTime = forecast.getDateTime();
            
            // Check if this is around noon (between 10 AM and 2 PM)
            if (forecastTime.getHour() >= 10 && forecastTime.getHour() <= 14) {
                dailyForecasts.add(forecast);
                if (dailyForecasts.size() >= 5) break; // Limit to 5 days
            }
        }
        
        // If we don't have enough noon forecasts, take the first available
        if (dailyForecasts.size() < 5) {
            dailyForecasts.clear();
            for (int i = 0; i < Math.min(5, allForecasts.size()); i++) {
                dailyForecasts.add(allForecasts.get(i));
            }
        }
        
        return dailyForecasts;
    }
    
    /**
     * Create a forecast day box
     */
    private VBox createForecastDayBox(WeatherData.ForecastData forecast) {
        VBox dayBox = new VBox(5);
        dayBox.setPadding(new Insets(10));
        dayBox.setAlignment(Pos.CENTER);
        dayBox.setStyle("-fx-background-color: rgba(15, 52, 96, 0.8); -fx-background-radius: 8; -fx-border-color: #4CAF50; -fx-border-radius: 8; -fx-border-width: 1px;");
        dayBox.setPrefWidth(120);
        
        Label dayLabel = new Label("📅 " + forecast.getDayOfWeek());
        dayLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        dayLabel.setTextFill(Color.WHITE);
        
        Label dateLabel = new Label(forecast.getFormattedDate());
        dateLabel.setFont(Font.font("Arial", 10));
        dateLabel.setTextFill(Color.WHITE);
        
        Label tempLabel = new Label("🌡 " + forecast.getTemperatureString(useCelsius));
        tempLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        tempLabel.setTextFill(Color.WHITE);
        
        Label descLabel = new Label(forecast.getWeatherDescription());
        descLabel.setFont(Font.font("Arial", 10));
        descLabel.setTextFill(Color.WHITE);
        descLabel.setWrapText(true);
        descLabel.setTextAlignment(TextAlignment.CENTER);
        
        Label windLabel = new Label("💨 " + forecast.getWindSpeedString(useMetric));
        windLabel.setFont(Font.font("Arial", 10));
        windLabel.setTextFill(Color.WHITE);
        
        dayBox.getChildren().addAll(dayLabel, dateLabel, tempLabel, descLabel, windLabel);
        
        return dayBox;
    }
    
    /**
     * Add search to history
     */
    private void addToHistory(String location, WeatherData weatherData) {
        SearchHistoryItem item = new SearchHistoryItem(location, weatherData.getLocationString(), LocalDateTime.now());
        searchHistory.add(0, item); // Add to beginning
        
        // Keep only last 10 searches
        if (searchHistory.size() > 10) {
            searchHistory.remove(searchHistory.size() - 1);
        }
        
        updateHistoryDisplay();
    }
    
    /**
     * Update the history display
     */
    private void updateHistoryDisplay() {
        Platform.runLater(() -> {
            VBox historyContent = (VBox) ((ScrollPane) historyBox.getChildren().get(1)).getContent();
            historyContent.getChildren().clear();
            
            for (SearchHistoryItem item : searchHistory) {
                VBox historyItem = createHistoryItem(item);
                historyContent.getChildren().add(historyItem);
            }
        });
    }
    
    /**
     * Create a history item
     */
    private VBox createHistoryItem(SearchHistoryItem item) {
        VBox itemBox = new VBox(2);
        itemBox.setPadding(new Insets(5));
        itemBox.setStyle("-fx-background-color: rgba(15, 52, 96, 0.8); -fx-background-radius: 5; -fx-border-color: #4CAF50; -fx-border-radius: 5; -fx-border-width: 1px;");
        
        Label locationLabel = new Label("📍 " + item.getDisplayName());
        locationLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        locationLabel.setTextFill(Color.WHITE);
        
        Label timeLabel = new Label("🕐 " + item.getFormattedTime());
        timeLabel.setFont(Font.font("Arial", 10));
        timeLabel.setTextFill(Color.LIGHTGRAY);
        
        itemBox.getChildren().addAll(locationLabel, timeLabel);
        
        // Add click handler to re-search
        itemBox.setOnMouseClicked(e -> {
            searchField.setText(item.getOriginalQuery());
            performSearch();
        });
        
        itemBox.setOnMouseEntered(e -> {
            itemBox.setStyle("-fx-background-color: rgba(76, 175, 80, 0.3); -fx-background-radius: 5; -fx-border-color: #4CAF50; -fx-border-radius: 5; -fx-border-width: 2px;");
        });
        
        itemBox.setOnMouseExited(e -> {
            itemBox.setStyle("-fx-background-color: rgba(15, 52, 96, 0.8); -fx-background-radius: 5; -fx-border-color: #4CAF50; -fx-border-radius: 5; -fx-border-width: 1px;");
        });
        
        return itemBox;
    }
    
    /**
     * Update weather icon (placeholder implementation)
     */
    private void updateWeatherIcon(String iconCode) {
        // In a real implementation, you would load actual weather icons
        // For now, we'll use a placeholder
        weatherIconView.setImage(null);
    }
    
    /**
     * Update background based on time and weather
     */
    private void updateBackground() {
        LocalTime currentTime = LocalTime.now();
        String backgroundStyle;
        
        if (currentTime.isAfter(LocalTime.of(6, 0)) && currentTime.isBefore(LocalTime.of(18, 0))) {
            // Day time - dark theme
            backgroundStyle = "-fx-background-color: linear-gradient(to bottom, #1a1a2e, #16213e, #0f3460);";
        } else {
            // Night time - darker theme
            backgroundStyle = "-fx-background-color: linear-gradient(to bottom, #0f0f23, #1a1a2e, #16213e);";
        }
        
        Platform.runLater(() -> {
            Scene scene = searchField.getScene();
            if (scene != null) {
                scene.getRoot().setStyle(backgroundStyle);
            }
        });
    }
    
    /**
     * Set loading state
     */
    private void setLoading(boolean loading) {
        Platform.runLater(() -> {
            searchButton.setDisable(loading);
            searchField.setDisable(loading);
            loadingIndicator.setVisible(loading);
        });
    }
    
    /**
     * Show status message
     */
    private void showStatus(String message) {
        Platform.runLater(() -> {
            statusLabel.setText(message);
        });
    }
    
    /**
     * Show error dialog
     */
    private void showError(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
    
    /**
     * Inner class for search history items
     */
    private static class SearchHistoryItem {
        private String originalQuery;
        private String displayName;
        private LocalDateTime timestamp;
        
        public SearchHistoryItem(String originalQuery, String displayName, LocalDateTime timestamp) {
            this.originalQuery = originalQuery;
            this.displayName = displayName;
            this.timestamp = timestamp;
        }
        
        public String getOriginalQuery() { return originalQuery; }
        public String getDisplayName() { return displayName; }
        public LocalDateTime getTimestamp() { return timestamp; }
        
        public String getFormattedTime() {
            return timestamp.format(java.time.format.DateTimeFormatter.ofPattern("MMM dd HH:mm"));
        }
    }
}
