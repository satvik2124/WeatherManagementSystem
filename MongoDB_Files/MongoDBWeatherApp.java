/**
 * MongoDBWeatherApp.java
 * ─────────────────────────────────────────────────────────────
 * Entry point for the Weather Management System with MongoDB storage.
 * Replaces ArrayList/File I/O with MongoDB database.
 *
 * Author  : CS Student (Your Name)
 * Project : Weather Management System
 * ─────────────────────────────────────────────────────────────
 */

import java.util.Scanner;

public class MongoDBWeatherApp {

    private static final WeatherService    service    = new WeatherService();
    private static final MongoDBDatabase  database   = new MongoDBDatabase();
    private static final Scanner          scanner    = new Scanner(System.in);

    public static void main(String[] args) {
        MongoDBConnection.connect();
        printBanner();

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> fetchAndSave();
                case "2" -> database.displayAll();
                case "3" -> searchHistory();
                case "4" -> deleteRecord();
                case "5" -> sortMenu();
                case "6" -> database.printStats();
                case "7" -> clearHistory();
                case "8" -> { running = false; }
                default  -> System.out.println("  ⚠  Invalid option. Please enter 1-8.");
            }
        }

        System.out.println("\n  Goodbye! Stay weather-aware. ☀\n");
        MongoDBConnection.close();
        scanner.close();
    }

    private static void fetchAndSave() {
        System.out.print("\n  Enter city name: ");
        String city = scanner.nextLine().trim();
        if (city.isEmpty()) { System.out.println("  City name cannot be empty."); return; }

        System.out.println("  Fetching weather for \"" + city + "\"...");
        try {
            Weather w = service.fetchWeather(city);
            System.out.println(w);
            database.addRecord(w);
            System.out.println("\n  ✓  Record saved to MongoDB database.");
        } catch (Exception e) {
            System.out.println("\n  ✗  Error: " + e.getMessage());
        }
    }

    private static void searchHistory() {
        System.out.print("\n  Enter city name to search: ");
        String city = scanner.nextLine().trim();
        var doc = database.getByCity(city);

        if (doc != null) {
            System.out.println("\n  Found in history:");
            System.out.printf("  City: %s, %s%n  Temp: %.1f°C, %s%n  Humidity: %d%%%n",
                doc.getString("cityName"),
                doc.getString("country"),
                doc.getDouble("temperatureCelsius"),
                doc.getString("conditionText"),
                doc.getInteger("humidity")
            );
        } else {
            System.out.println("  Not found. Try fetching fresh data (option 1).");
        }
    }

    private static void deleteRecord() {
        System.out.print("\n  Enter city name to delete: ");
        String city = scanner.nextLine().trim();
        boolean ok = database.deleteRecord(city);
        System.out.println(ok ? "  ✓  Deleted." : "  ✗  Not found.");
    }

    private static void sortMenu() {
        System.out.println("\n  Sort by:");
        System.out.println("  [a] Temperature (coldest first)");
        System.out.println("  [b] Temperature (hottest first)");
        System.out.println("  [c] City name (A–Z)");
        System.out.print("  Choice: ");
        String s = scanner.nextLine().trim().toLowerCase();
        switch (s) {
            case "a" -> database.sortByTemperature(true);
            case "b" -> database.sortByTemperature(false);
            case "c" -> database.sortByCity();
            default  -> System.out.println("  Invalid option.");
        }
    }

    private static void clearHistory() {
        System.out.print("\n  Are you sure? This clears ALL records. (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (confirm.equals("y")) {
            database.clearAll();
            System.out.println("  ✓  All records cleared.");
        } else {
            System.out.println("  Cancelled.");
        }
    }

    private static void printBanner() {
        System.out.println("""

          ╔══════════════════════════════════════════════╗
          ║   WEATHER MANAGEMENT SYSTEM  v2.0 (MongoDB)   ║
          ║          CS Semester Lab Project             ║
          ║   Real-time Weather  |  MongoDB Storage       ║
          ╚══════════════════════════════════════════════╝
        """);
    }

    private static void printMenu() {
        System.out.println("""
          ┌─── MAIN MENU ───────────────────────────────┐
          │  1. Fetch live weather for a city           │
          │  2. View search history                     │
          │  3. Search history by city                  │
          │  4. Delete a record                         │
          │  5. Sort records                            │
          │  6. View statistics                         │
          │  7. Clear all history                       │
          │  8. Exit                                    │
          └─────────────────────────────────────────────┘""");
        System.out.print("  Enter choice: ");
    }
}
