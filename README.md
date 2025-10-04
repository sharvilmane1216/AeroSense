<<<<<<< HEAD
# AeroSense 🌍

AeroSense is a comprehensive environmental monitoring application that provides real-time air quality data, weather information, and personalized health recommendations. Built with JavaFX, the application integrates multiple APIs to deliver accurate environmental insights and health guidance based on current conditions.

## 🌟 Features

### 🌤️ Real-Time Environmental Monitoring
- **Air Quality Index (AQI)** monitoring with detailed health impact analysis
- **Weather Data** including temperature, humidity, wind speed, and conditions
- **Location-based services** with support for multiple cities worldwide
- **24-hour AQI trend charts** for environmental pattern analysis

### 🏥 Health & Safety Recommendations
- **Personalized health advice** based on current AQI and weather conditions
- **Exercise recommendations** with air quality considerations
- **Indoor air quality guidance** for optimal living conditions
- **Critical health alerts** for sensitive groups during poor air quality

### 🤖 AI-Powered Chat Assistant
- **Real-time environmental chat bot** powered by Gemini AI
- **Context-aware responses** using current location weather and AQI data
- **Health consultation** with environmental factors integration
- **24/7 support** for environmental and health queries

### 👤 User Management
- **Firebase Authentication** for secure user accounts
- **User profiles** with personalized settings
- **Admin panel** for system management
- **Secure sign-in/sign-up** with form validation

### 🛒 E-Commerce Integration
- **Product catalog** for air quality and health-related products
- **Shopping cart** functionality
- **Order management** system
- **QR code payment** integration
- **Order tracking** and history

### 📊 Data Visualization
- **Interactive charts** for AQI trends
- **Weather dashboard** with real-time updates
- **Health metrics** visualization
- **Location-based data** comparison

## 🛠️ Technology Stack

- **Frontend**: JavaFX
- **Backend**: Java 17
- **Database**: Firebase Firestore
- **Authentication**: Firebase Auth
- **APIs**: 
  - OpenWeatherMap API (Weather & Air Quality)
  - Google Gemini AI (Chat Assistant)
  - Firebase APIs
- **Build Tool**: Maven
- **HTTP Client**: OkHttp3

## 📋 Prerequisites

Before running the application, ensure you have:

- **Java 17** or higher installed
- **Maven 3.6+** for dependency management
- **Firebase project** with Firestore and Authentication enabled
- **OpenWeatherMap API key**
- **Google Gemini AI API key**

## 🚀 Installation & Setup

### 1. Clone the Repository
```bash
git clone https://github.com/your-username/aerosense.git
cd aerosense
```

### 2. Configure Firebase
1. Create a Firebase project at [Firebase Console](https://console.firebase.google.com/)
2. Enable Firestore Database and Authentication
3. Download the `firebase.json` service account key
4. Place it in `src/main/resources/firebase.json`

### 3. API Configuration
Update the API keys in the following files:

**WeatherService.java**:
```java
private static final String API_KEY = "your_openweathermap_api_key";
```

**Main.java**:
```java
String apiKey = "your_openweathermap_api_key";
```

### 4. Build and Run
```bash
# Install dependencies
mvn clean install

# Run the application
mvn javafx:run
```

## 🏗️ Project Structure

```
aerosense/
├── src/main/java/com/aerosense/
│   ├── Main.java                 # Application entry point
│   ├── controller/               # Business logic controllers
│   │   ├── GeminiService.java    # AI chat service
│   │   ├── WeatherService.java   # Weather & AQI API integration
│   │   ├── SignInController.java # Authentication logic
│   │   └── ...
│   ├── dao/                      # Data Access Objects
│   │   ├── Firebaseinit.java     # Firebase initialization
│   │   ├── SignUpData.java       # User data management
│   │   └── ...
│   ├── model/                    # Data models
│   │   ├── User.java             # User model
│   │   ├── ProductModel.java     # Product model
│   │   └── ...
│   └── view/                     # UI components
│       ├── HomePage.java         # Main dashboard
│       ├── ChatPage.java         # AI chat interface
│       ├── SignInPage.java       # Authentication UI
│       └── ...
├── src/main/resources/
│   ├── firebase.json             # Firebase configuration
│   └── assets/images/            # Application images
├── pom.xml                       # Maven configuration
└── README.md                     # This file
```

## 🔧 Configuration

### Environment Variables
Set the following environment variables or update the source code:

- `OPENWEATHER_API_KEY`: Your OpenWeatherMap API key
- `GEMINI_API_KEY`: Your Google Gemini AI API key
- `FIREBASE_PROJECT_ID`: Your Firebase project ID

### Default Location
The application defaults to Mumbai, India (19.0760, 72.8777). You can change this in:
```java
// WeatherService.java
private static final String DEFAULT_LOCATION = "19.0760,72.8777";
```

## 📱 Usage

### Getting Started
1. **Launch** the application
2. **Sign up** for a new account or **sign in** with existing credentials
3. **Allow location access** for accurate local data
4. **Explore** the dashboard for current environmental conditions

### Key Features Usage

#### Dashboard
- View real-time AQI, temperature, humidity, and wind data
- Check 24-hour AQI trends
- Get personalized health recommendations

#### Chat Assistant
- Ask questions about air quality and health
- Get location-specific environmental advice
- Receive real-time alerts and recommendations

#### Shop
- Browse air quality improvement products
- Add items to cart and manage orders
- Track order status and history

## 🧪 API Endpoints Used

### OpenWeatherMap API
- **Current Weather**: `https://api.openweathermap.org/data/2.5/weather`
- **Air Pollution**: `https://api.openweathermap.org/data/2.5/air_pollution`

### Firebase Services
- **Firestore**: Document-based database for user and application data
- **Authentication**: User sign-up, sign-in, and session management

### Google Gemini AI
- **Chat Completion**: AI-powered environmental health assistant

## 🔒 Security

- **Firebase Authentication** for secure user management
- **API key protection** through environment variables
- **Input validation** for all user inputs
- **Secure HTTP communication** with API endpoints

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👥 Authors

- **Sharvil** - *Initial development* - [GitHub Profile](https://github.com/your-username)

## 🙏 Acknowledgments

- **OpenWeatherMap** for providing comprehensive weather and air quality APIs
- **Google Gemini AI** for powering the intelligent chat assistant
- **Firebase** for robust backend services
- **JavaFX** community for excellent UI framework support

## 📞 Support

For support, email [your-email@example.com] or create an issue in the GitHub repository.

## 🔮 Future Enhancements

- [ ] Mobile app development (Android/iOS)
- [ ] Advanced analytics and reporting
- [ ] Integration with IoT air quality sensors
- [ ] Social features for environmental awareness
- [ ] Machine learning for predictive air quality analysis
- [ ] Multi-language support

---

**AeroSense** - *Breathe Smart, Live Healthy* 🌱
=======
# AeroSense
🌍 AeroSense — A JavaFX-based environmental monitoring app providing real-time air quality, weather data, and personalized health recommendations powered by Firebase, OpenWeatherMap, and Gemini AI.
>>>>>>> b9b576f60e6351a54a3859d9706541b9928a2aa4
