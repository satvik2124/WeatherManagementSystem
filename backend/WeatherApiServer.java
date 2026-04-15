import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import com.sun.net.httpserver.*;
import org.bson.Document;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.concurrent.Executors;

public class WeatherApiServer {

    private static final String CONNECTION_STRING = "mongodb://localhost:27017";
    private static final String DATABASE_NAME = "weather_system";
    private static final String COLLECTION_NAME = "search_history";
    private static final int PORT = 8080;

    private static MongoDatabase database;
    private static MongoCollection<Document> collection;

    public static void main(String[] args) throws Exception {
        try {
            var client = MongoClients.create(CONNECTION_STRING);
            database = client.getDatabase(DATABASE_NAME);
            collection = database.getCollection(COLLECTION_NAME);
            System.out.println("[MongoDB] Connected successfully!");
        } catch (Exception e) {
            System.out.println("[MongoDB] Connection failed: " + e.getMessage());
            System.out.println("Make sure MongoDB is running. Starting server anyway...");
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/api/weather", new WeatherHandler());
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
        System.out.println("[Server] Weather API running on http://localhost:" + PORT + "/api/weather");
    }

    static class WeatherHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            String response = "";

            if ("GET".equals(method)) {
                response = getAllWeather();
            } else if ("POST".equals(method)) {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                response = addWeather(body);
            } else {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }

        private String getAllWeather() {
            if (collection == null) return "[]";
            ArrayList<Document> docs = new ArrayList<>();
            collection.find().sort(new Document("fetchTimestamp", -1)).limit(20).into(docs);
            return toJsonArray(docs);
        }

        private String addWeather(String body) {
            if (collection == null) {
                return "{\"error\":\"MongoDB not connected\"}";
            }
            try {
                Document doc = Document.parse(body).append("fetchTimestamp", System.currentTimeMillis());

                String cityName = doc.getString("cityName");
                collection.deleteOne(new Document("cityName", cityName));
                collection.insertOne(doc);

                return "{\"success\":true}";
            } catch (Exception e) {
                return "{\"error\":\"" + e.getMessage() + "\"}";
            }
        }

        private String toJsonArray(ArrayList<Document> docs) {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < docs.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(docs.get(i).toJson());
            }
            sb.append("]");
            return sb.toString();
        }
    }
}
