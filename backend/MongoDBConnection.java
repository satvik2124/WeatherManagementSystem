import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class MongoDBConnection {

    private static final String CONNECTION_STRING = "mongodb://localhost:27017";
    private static final String DATABASE_NAME = "weather_system";
    private static final String COLLECTION_NAME = "search_history";

    private static MongoClient mongoClient;
    private static MongoDatabase database;
    private static MongoCollection<Document> collection;

    public static void connect() {
        try {
            mongoClient = MongoClients.create(CONNECTION_STRING);
            database = mongoClient.getDatabase(DATABASE_NAME);
            collection = database.getCollection(COLLECTION_NAME);
            System.out.println("[MongoDB] Connected successfully!");
        } catch (Exception e) {
            System.out.println("[MongoDB] Connection failed: " + e.getMessage());
        }
    }

    public static MongoCollection<Document> getCollection() {
        if (collection == null) {
            connect();
        }
        return collection;
    }

    public static void close() {
        if (mongoClient != null) {
            mongoClient.close();
            System.out.println("[MongoDB] Connection closed.");
        }
    }
}
