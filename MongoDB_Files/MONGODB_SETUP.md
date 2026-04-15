# MongoDB Setup Instructions

## 1. Install MongoDB

### Windows
1. Download MongoDB Community Server from https://www.mongodb.com/try/download/community
2. Run the installer and complete installation
3. MongoDB will be installed at `C:\Program Files\MongoDB\Server\[version]\bin`

### Verify Installation
```bash
mongod --version
```

## 2. Start MongoDB Server

```bash
# Create data directory
mkdir C:\data\db

# Start MongoDB server
mongod
```

Keep this terminal open while running the application.

## 3. Add MongoDB Driver to Java Project

### Using Maven (Recommended)
Add to `pom.xml`:
```xml
<dependency>
    <groupId>org.mongodb</groupId>
    <artifactId>mongodb-driver-sync</artifactId>
    <version>4.11.1</version>
</dependency>
```

### Manual Download
1. Download MongoDB Java driver from Maven Repository
2. Add the JAR files to your classpath

## 4. Run the MongoDB App

```bash
cd backend/
# Compile all files
javac -cp ".;*;mongodb-driver-sync-4.11.1.jar" Weather.java WeatherService.java MongoDBConnection.java MongoDBDatabase.java MongoDBWeatherApp.java

# Run
java -cp ".;*;mongodb-driver-sync-4.11.1.jar" MongoDBWeatherApp
```

## 5. MongoDB Compass (Optional GUI)

Download MongoDB Compass from https://www.mongodb.com/products/compass for a visual interface to view your data.

## Database Structure

- **Database Name**: `weather_system`
- **Collection Name**: `search_history`

### Document Schema
```json
{
  "cityName": "London",
  "country": "United Kingdom",
  "temperatureCelsius": 15.5,
  "feelsLikeCelsius": 14.2,
  "humidity": 72,
  "windSpeedKph": 12.5,
  "windDirection": "SW",
  "conditionText": "Partly cloudy",
  "pressureHpa": 1013.0,
  "visibilityKm": 10.0,
  "uvIndex": 3.0,
  "sunrise": "6:45 AM",
  "sunset": "7:30 PM",
  "fetchTimestamp": 1699999999999
}
```

## MongoDB Commands (Quick Reference)

```javascript
// View all databases
show dbs

// Use database
use weather_system

// View all documents
db.search_history.find().pretty()

// Count documents
db.search_history.countDocuments()

// Delete all documents
db.search_history.deleteMany({})

// Find by city
db.search_history.find({cityName: "London"})
```
