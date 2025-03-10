package com.example.javaproject;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;

public class AuthenticationService {
    private static final String DATABASE_NAME = "EquiLearnDB";

    public static boolean authenticateUser(String collectionName, String username, String password) {
        MongoCollection<Document> collection = DatabaseConnection.getCollection(DATABASE_NAME, collectionName);
        Document query = new Document("username", username).append("password", password);
        Document user = collection.find(query).first();
        if (user != null) {
            System.out.println("User authenticated: " + username);
            return true;
        } else {
            System.out.println("Authentication failed for user: " + username);
            return false;
        }
    }

    public static boolean authenticateUser(String collectionName, Document query) {
        MongoCollection<Document> collection = DatabaseConnection.getCollection(DATABASE_NAME, collectionName);
        Document user = collection.find(query).first();
        if (user != null) {
            System.out.println("User authenticated: " + query.getString("username"));
            return true;
        } else {
            System.out.println("Authentication failed for user: " + query.getString("username"));
            return false;
        }
    }

    public static boolean isUsernameValid(String collectionName, String username) {
        MongoCollection<Document> collection = DatabaseConnection.getCollection(DATABASE_NAME, collectionName);
        Document query = new Document("username", username);
        Document user = collection.find(query).first();
        if (user != null) {
            System.out.println("Username valid: " + username);
            return true;
        } else {
            System.out.println("Username invalid: " + username);
            return false;
        }
    }

    public static boolean isPasswordValid(String collectionName, String username, String password) {
        MongoCollection<Document> collection = DatabaseConnection.getCollection(DATABASE_NAME, collectionName);
        Document query = new Document("username", username).append("password", password);
        Document user = collection.find(query).first();
        if (user != null) {
            System.out.println("Password valid for user: " + username);
            return true;
        } else {
            System.out.println("Password invalid for user: " + username);
            return false;
        }
    }

    public static void addUser(String collectionName, Document user) {
        MongoCollection<Document> collection = DatabaseConnection.getCollection(DATABASE_NAME, collectionName);
        collection.insertOne(user);
        System.out.println("User added: " + user.getString("username"));
    }

    public static void updatePassword(String collectionName, String username, String newPassword) {
        MongoCollection<Document> collection = DatabaseConnection.getCollection(DATABASE_NAME, collectionName);
        collection.updateOne(Filters.eq("username", username), Updates.set("password", newPassword));
        System.out.println("Password updated for user: " + username);
    }
}