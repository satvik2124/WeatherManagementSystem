# ☁ Weather Management System
**CS Lab Semester Project — Java + Web Technologies + MongoDB**

---

## 📁 Project Structure

```
WeatherManagementSystem/
├── frontend/
│   └── index.html              ← Web App (HTML + CSS + JavaScript + MongoDB API)
│
├── backend/
│   ├── Weather.java            ← Model class (OOP: Encapsulation)
│   ├── WeatherService.java     ← API + HTTP integration
│   ├── WeatherDatabase.java    ← ArrayList-based history + File I/O
│   ├── MongoDBConnection.java  ← MongoDB connection singleton
│   ├── MongoDBDatabase.java    ← MongoDB-based history storage
│   ├── MongoDBWeatherApp.java  ← Console app with MongoDB storage
│   ├── WeatherApiServer.java  ← REST API server for frontend
│   ├── Main.java               ← Console menu-driven app (ArrayList)
│   └── WeatherGUI.java         ← Java Swing GUI (BONUS)
│
├── MONGODB_SETUP.md            ← MongoDB installation guide
└── README.md                   ← This file
```

---

## ⚙️ Setup

### 1. Get Free API Key
- Go to **https://www.weatherapi.com** → Sign Up (free)
- Copy your API key from the dashboard

### 2. MongoDB Setup
See **MONGODB_SETUP.md** for detailed instructions, or:

```bash
# Install MongoDB Community Server from mongodb.com
# Start MongoDB
mongod
```

### 3. Add MongoDB Driver to Java

**Maven** (recommended):
```xml
<dependency>
    <groupId>org.mongodb</groupId>
    <artifactId>mongodb-driver-sync</artifactId>
    <version>4.11.1</version>
</dependency>
```

Or download JAR from Maven Repository and add to classpath.

---

## 🌐 Run the Web App (with MongoDB)

### 1. Start MongoDB Server
```bash
mongod
```

### 2. Start REST API Server
```bash
cd backend/
javac -cp "mongodb-driver-sync-4.11.1.jar" Weather.java WeatherApiServer.java
java -cp ".;mongodb-driver-sync-4.11.1.jar" WeatherApiServer
```

### 3. Open Frontend
Open `frontend/index.html` in browser.

---

## ☕ Run Console Apps

### ArrayList Version
```bash
cd backend/
javac Weather.java WeatherService.java WeatherDatabase.java Main.java
java Main
```

### MongoDB Version
```bash
cd backend/
javac Weather.java WeatherService.java MongoDBConnection.java MongoDBDatabase.java MongoDBWeatherApp.java
java -cp ".;mongodb-driver-sync-4.11.1.jar" MongoDBWeatherApp
```

---

## 🖥 Run the Swing GUI

```bash
cd backend/
javac Weather.java WeatherService.java WeatherDatabase.java WeatherGUI.java
java WeatherGUI
```

---

## 📚 Key Classes Explained

| Class | Purpose | Storage |
|---|---|---|
| `Weather` | Data model | — |
| `WeatherService` | API calls | — |
| `WeatherDatabase` | ArrayList history | In-memory + File |
| `MongoDBConnection` | MongoDB connection | MongoDB |
| `MongoDBDatabase` | MongoDB history | MongoDB |
| `WeatherApiServer` | REST API for frontend | MongoDB |
| `Main` | Console UI | ArrayList |
| `MongoDBWeatherApp` | Console UI | MongoDB |
| `WeatherGUI` | Swing UI | ArrayList |

---

## 🎓 MongoDB Concepts for Viva

- **Database**: `weather_system` (stores all collections)
- **Collection**: `search_history` (stores weather records)
- **Document**: JSON-like structure storing weather data
- **CRUD Operations**: Create, Read, Update, Delete
- **Query**: Filtering with `Filters.eq()`
- **Sort**: Ordering with `Sorts.descending()`

---

*Built with ❤️ as a CS Lab Semester Project*
