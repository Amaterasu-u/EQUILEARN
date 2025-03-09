package com.example.javaproject;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;

public class AuthenticationService {
    private static final String DATABASE_NAME = "EquiLearnDB";

    public static boolean authenticateUser(String collectionName, Document query) {
        MongoCollection<Document> collection = DatabaseConnection.getCollection(DATABASE_NAME, collectionName);
        Document user = collection.find(query).first();
        return user != null;
    }

    public static boolean authenticateUser(String collectionName, String username, String password) {
        MongoCollection<Document> collection = DatabaseConnection.getCollection(DATABASE_NAME, collectionName);
        Document query = new Document("username", username).append("password", password);
        Document user = collection.find(query).first();
        return user != null;
    }

    public static boolean isUsernameValid(String collectionName, String username) {
        MongoCollection<Document> collection = DatabaseConnection.getCollection(DATABASE_NAME, collectionName);
        Document query = new Document("username", username);
        Document user = collection.find(query).first();
        return user != null;
    }

    public static boolean isPasswordValid(String collectionName, String username, String password) {
        MongoCollection<Document> collection = DatabaseConnection.getCollection(DATABASE_NAME, collectionName);
        Document query = new Document("username", username).append("password", password);
        Document user = collection.find(query).first();
        return user != null;
    }

    public static void addUser(String collectionName, Document user) {
        MongoCollection<Document> collection = DatabaseConnection.getCollection(DATABASE_NAME, collectionName);
        collection.insertOne(user);
    }

    public static void updatePassword(String collectionName, String username, String newPassword) {
        MongoCollection<Document> collection = DatabaseConnection.getCollection(DATABASE_NAME, collectionName);
        collection.updateOne(Filters.eq("username", username), Updates.set("password", newPassword));
    }
}