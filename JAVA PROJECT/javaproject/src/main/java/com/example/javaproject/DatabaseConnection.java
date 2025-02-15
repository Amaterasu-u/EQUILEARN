package com.example.javaproject;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class DatabaseConnection {
    private static final String CONNECTION_STRING = "mongodb+srv://ibnatmatin:connectdata@cluster0.y1agf.mongodb.net/?retryWrites=true&w=majority&appName=Cluster0";
    private static MongoClient mongoClient = null;

    public static MongoDatabase getDatabase(String dbName) {
        if (mongoClient == null) {
            mongoClient = MongoClients.create("mongodb+srv://ibnatmatin:connectdata@cluster0.y1agf.mongodb.net/?retryWrites=true&w=majority&appName=Cluster0");
        }
        return mongoClient.getDatabase(dbName);
    }

    public static MongoCollection<Document> getCollection(String dbName, String collectionName) {
        MongoDatabase database = getDatabase(dbName);
        return database.getCollection(collectionName);
    }
}