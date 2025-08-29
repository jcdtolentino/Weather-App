# Weather App

A modern Android weather application built with Jetpack Compose that provides current weather information, 5-day forecasts, and weather history tracking.

## Features

- **User Authentication**: Secure registration and sign-in functionality with local database storage
- **Current Weather Display**: 
  - Current location (City and Country)
  - Temperature in Celsius with dynamic color gradients
  - Weather description and conditions
  - Sunrise and sunset times with visual indicators
  - Detailed weather metrics (feels like, humidity, pressure, wind speed, visibility)
  - Dynamic weather icons (sun/moon/clouds/rain based on conditions and time)
- **5-Day Weather Forecast**:
  - 3-hour interval predictions
  - Temperature trends
  - Weather conditions for each time slot
  - Precipitation probability
- **Location Support**:
  - Automatic location detection with permission handling
  - Manual city search via geocoding API
  - Zip code support
  - Location-based weather updates
- **Weather History**: 
  - Track previously fetched weather data
  - View historical weather information
  - Organized list view with timestamps
- **Navigation**:
  - Bottom navigation bar (Weather, History)
  - Navigation drawer with settings access
  - Settings screen for app configuration

## Setup Instructions

### Prerequisites

- Android Studio Arctic Fox or later
- Minimum SDK: 24
- Target SDK: 36
- OpenWeather API Key (free tier available)

### Getting an OpenWeather API Key

1. Visit [OpenWeatherMap](https://openweathermap.org/api)
2. Sign up for a free account
3. Navigate to your API keys section
4. Copy your API key

### Configuration

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd weatherapp
   ```

2. **Add your API key**
   
   Open `local.properties` file in the project root and add:
   ```properties
   weather.api.key=YOUR_OPENWEATHER_API_KEY_HERE
   ```
   
   **Important**: Replace `YOUR_OPENWEATHER_API_KEY_HERE` with your actual API key.
   
   Alternative: If `local.properties` doesn't exist or you prefer not to use it, the API key can be configured in:
   - `app/build.gradle.kts` - Update the `buildConfigField` line with your key

3. **Build and run the project**
   ```bash
   ./gradlew assembleDebug
   ```

## Architecture & Design Patterns

### Core Architecture
- **MVVM + MVI**: Clean architecture pattern with unidirectional data flow
- **Hilt**: Dependency injection framework
- **Retrofit + Moshi**: Network layer with type-safe JSON parsing
- **Room**: Local database for user authentication and weather history
- **Coroutines + Flow**: Asynchronous operations and reactive streams
- **Jetpack Compose**: Modern declarative UI toolkit
- **DataStore**: User preferences and session management
- **Material 3**: Latest Material Design components

### Design Patterns

#### 1. **MVVM (Model-View-ViewModel)**
- **Model**: Data layer with repositories, DAOs, and API services
- **View**: Composable UI components that observe state
- **ViewModel**: Business logic and state management with StateFlow

#### 2. **MVI (Model-View-Intent)**
- **Intent**: User actions modeled as sealed classes (e.g., `WeatherIntent`, `AuthIntent`)
- **State**: Immutable data classes representing UI state
- **Reducer**: ViewModels process intents and emit new states
- **Unidirectional Data Flow**: Actions → ViewModel → State → UI

#### 3. **Repository Pattern**
- Abstracts data sources (API, Database, DataStore)
- Single source of truth for data operations
- Handles data caching and synchronization

#### 4. **Atomic Design Pattern (UI Components)**
- **Atoms**: Basic UI elements (buttons, icons, text fields)
- **Molecules**: Simple component groups (weather cards, input fields with labels)
- **Organisms**: Complex components (weather history cards, settings sections)
- **Screens**: Full page compositions

#### 5. **Dependency Injection**
- Constructor injection via Hilt
- Module-based provision of dependencies
- Scoped instances (@Singleton, @ViewModelScoped)

#### 6. **Observer Pattern**
- StateFlow for reactive state management
- Compose's collectAsStateWithLifecycle for lifecycle-aware observations

## Project Structure

```
app/src/main/java/com/example/myapplication/
│
├── data/                       # Data Layer
│   ├── api/                   # Retrofit API interfaces
│   ├── dao/                   # Room Database Access Objects
│   ├── database/              # Room Database definitions
│   ├── datastore/             # DataStore preferences
│   ├── model/                 # Data models and entities
│   ├── network/               # Network configuration
│   └── repository/            # Repository implementations
│
├── di/                        # Dependency Injection Modules
│
├── navigation/                # Navigation setup
│
├── presentation/              # Presentation Layer
│   ├── auth/                  # Authentication feature
│   ├── components/            # Reusable UI Components (Atomic Design)
│   │   ├── atoms/             # Basic UI elements
│   │   ├── molecules/         # Composite components
│   │   └── organisms/         # Complex components
│   ├── settings/              # Settings feature
│   └── weather/               # Weather features
│       ├── currentWeather/    # Current weather & forecast
│       └── historyWeather/    # Weather history
│
├── ui/theme/                  # Material 3 theming
│
├── util/                      # Utility classes
│
├── App.kt                     # Application class
└── MainActivity.kt            # Main activity
```

## API Endpoints Used

### Weather Data
- Current weather by coordinates: `/data/2.5/weather?lat={lat}&lon={lon}&units=metric`
- Current weather by city: `/data/2.5/weather?q={city}&units=metric`
- 5-day forecast by coordinates: `/data/2.5/forecast?lat={lat}&lon={lon}&units=metric`
- 5-day forecast by city: `/data/2.5/forecast?q={city}&units=metric`

### Geocoding
- City search: `/geo/1.0/direct?q={city}&limit=5`
- Zip code: `/geo/1.0/zip?zip={zip}`

## Permissions

The app requires the following permissions:
- `INTERNET`: For fetching weather data
- `ACCESS_FINE_LOCATION`: For detecting current location
- `ACCESS_COARSE_LOCATION`: Fallback for location detection

## Security Note

**Never commit your API key to version control!** The app is configured to read the API key from `local.properties` which should be added to `.gitignore`.

## Testing

Run tests with:
```bash
./gradlew test
```

## License

This project is for educational purposes.