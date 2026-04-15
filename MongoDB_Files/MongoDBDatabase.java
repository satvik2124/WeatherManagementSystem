import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.util.ArrayList;
import java.util.Comparator;

public class MongoDBDatabase {

    private MongoCollection<Document> collection;
    private static final int MAX_RECORDS = 50;

    public MongoDBDatabase() {
        this.collection = MongoDBConnection.getCollection();
        System.out.println("[MongoDBDatabase] Initialized with MongoDB storage.");
    }

    public void addRecord(Weather weather) {
        Document doc = weatherToDocument(weather);

        Bson filter = Filters.eq("cityName", weather.getCityName());
        Document existing = collection.find(filter).first();

        if (existing != null) {
            collection.deleteOne(filter);
            System.out.println("[DB] Updated existing record for: " + weather.getCityName());
        }

        collection.insertOne(doc);
        System.out.println("[DB] Saved to MongoDB. Total records: " + collection.countDocuments());

        trimRecords();
    }

    public Document getByCity(String cityName) {
        return collection.find(Filters.eq("cityName", cityName)).first();
    }

    public boolean deleteRecord(String cityName) {
        Document deleted = collection.findOneAndDelete(Filters.eq("cityName", cityName));
        if (deleted != null) {
            System.out.println("[DB] Deleted record for: " + cityName);
            return true;
        }
        System.out.println("[DB] City not found: " + cityName);
        return false;
    }

    public ArrayList<Document> getAllRecords() {
        ArrayList<Document> records = new ArrayList<>();
        collection.find().sort(Sorts.descending("fetchTimestamp")).into(records);
        return records;
    }

    public void displayAll() {
        ArrayList<Document> records = getAllRecords();
        if (records.isEmpty()) {
            System.out.println("  No records found in database.");
            return;
        }
        System.out.println("\n  ══════════════ WEATHER HISTORY ══════════════");
        for (int i = 0; i < records.size(); i++) {
            Document w = records.get(i);
            System.out.printf("  [%2d] %-18s %5.1f°C  %-20s  Humidity: %d%%%n",
                i + 1,
                w.getString("cityName"),
                w.getDouble("temperatureCelsius"),
                w.getString("conditionText"),
                w.getInteger("humidity")
            );
        }
        System.out.println("  ════════════════════════════════════════════");
    }

    public void sortByTemperature(boolean ascending) {
        ArrayList<Document> records = new ArrayList<>();
        if (ascending) {
            collection.find().sort(Sorts.ascending("temperatureCelsius")).into(records);
        } else {
            collection.find().sort(Sorts.descending("temperatureCelsius")).into(records);
        }

        System.out.println("[DB] Sorted by temperature (" + (ascending ? "asc" : "desc") + ").");
        if (records.isEmpty()) {
            System.out.println("  No records found.");
            return;
        }
        System.out.println("\n  ══════════════ WEATHER HISTORY ══════════════");
        for (int i = 0; i < records.size(); i++) {
            Document w = records.get(i);
            System.out.printf("  [%2d] %-18s %5.1f°C  %-20s%n",
                i + 1,
                w.getString("cityName"),
                w.getDouble("temperatureCelsius"),
                w.getString("conditionText")
            );
        }
        System.out.println("  ════════════════════════════════════════════");
    }

    public void sortByCity() {
        ArrayList<Document> records = new ArrayList<>();
        collection.find().sort(Sorts.ascending("cityName")).into(records);
        System.out.println("[DB] Sorted alphabetically by city.");

        if (records.isEmpty()) {
            System.out.println("  No records found.");
            return;
        }
        System.out.println("\n  ══════════════ WEATHER HISTORY ══════════════");
        for (int i = 0; i < records.size(); i++) {
            Document w = records.get(i);
            System.out.printf("  [%2d] %-18s %5.1f°C  %-20s%n",
                i + 1,
                w.getString("cityName"),
                w.getDouble("temperatureCelsius"),
                w.getString("conditionText")
            );
        }
        System.out.println("  ════════════════════════════════════════════");
    }

    public void printStats() {
        ArrayList<Document> records = getAllRecords();
        if (records.isEmpty()) {
            System.out.println("  No data available.");
            return;
        }

        double sum = 0, min = Double.MAX_VALUE, max = Double.MIN_VALUE;
        Document hottest = null, coldest = null;

        for (Document w : records) {
            double t = w.getDouble("temperatureCelsius");
            sum += t;
            if (t > max) { max = t; hottest = w; }
            if (t < min) { min = t; coldest = w; }
        }

        System.out.printf("%n  ── Statistics ─────────────────────────────%n");
        System.out.printf("  Total records : %d%n", records.size());
        System.out.printf("  Avg Temp      : %.1f°C%n", sum / records.size());
        if (hottest != null)
            System.out.printf("  Hottest city  : %s (%.1f°C)%n", hottest.getString("cityName"), max);
        if (coldest != null)
            System.out.printf("  Coldest city  : %s (%.1f°C)%n", coldest.getString("cityName"), min);
        System.out.println("  ────────────────────────────────────────────");
    }

    public void clearAll() {
        collection.deleteMany(new Document());
        System.out.println("[DB] All records cleared from MongoDB.");
    }

    public int getSize() {
        return (int) collection.countDocuments();
    }

    public boolean isEmpty() {
        return collection.countDocuments() == 0;
    }

    private void trimRecords() {
        long count = collection.countDocuments();
        if (count > MAX_RECORDS) {
            ArrayList<Document> oldest = new ArrayList<>();
            collection.find()
                .sort(Sorts.ascending("fetchTimestamp"))
                .limit((int) (count - MAX_RECORDS))
                .into(oldest);

            for (Document doc : oldest) {
                collection.deleteOne(Filters.eq("_id", doc.getObjectId("_id")));
            }
        }
    }

    private Document weatherToDocument(Weather w) {
        return new Document()
            .append("cityName", w.getCityName())
            .append("country", w.getCountry())
            .append("temperatureCelsius", w.getTemperatureCelsius())
            .append("feelsLikeCelsius", w.getFeelsLikeCelsius())
            .append("humidity", w.getHumidity())
            .append("windSpeedKph", w.getWindSpeedKph())
            .append("windDirection", w.getWindDirection())
            .append("conditionText", w.getConditionText())
            .append("pressureHpa", w.getPressureHpa())
            .append("visibilityKm", w.getVisibilityKm())
            .append("uvIndex", w.getUvIndex())
            .append("sunrise", w.getSunrise())
            .append("sunset", w.getSunset())
            .append("fetchTimestamp", System.currentTimeMillis());
    }
}
