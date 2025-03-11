package com.example.javaproject;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.result.UpdateResult;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;

public class AuthenticationService {
    private static final String DATABASE_NAME = "EquiLearnDB";

    /**
     * Authenticates a user by username and password.
     * @param collectionName The collection to use (e.g., "regularstudent", "peers", "teachers").
     * @param username       The user's username.
     * @param password       The user's password.
     * @return true if authentication succeeded, false otherwise.
     */
    public static boolean authenticateUser(String collectionName, String username, String password) {
        MongoCollection<Document> collection = DatabaseConnection.getCollection(DATABASE_NAME, collectionName);

        // Build a query object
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

    /**
     * Overloaded method that accepts a Document as a query (rarely used, but available).
     */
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

    /**
     * Checks if a given username is valid (i.e., exists in the DB).
     */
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

    /**
     * Checks if a given password is valid for the specified username.
     */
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

    /**
     * Inserts a new user document into the specified collection.
     */
    public static void addUser(String collectionName, Document user) {
        MongoCollection<Document> collection = DatabaseConnection.getCollection(DATABASE_NAME, collectionName);
        collection.insertOne(user);

        System.out.println("User added: " + user.getString("username"));
    }

    /**
     * Updates a user's password by matching on the "username" field.
     * Logs matched and modified counts for debugging.
     */
    public static void updatePassword(String collectionName, String username, String newPassword) {
        MongoCollection<Document> collection = DatabaseConnection.getCollection(DATABASE_NAME, collectionName);

        System.out.println("Attempting password update by username: " + username
                + " in collection: " + collectionName
                + " with new password: " + newPassword);

        UpdateResult result = collection.updateOne(
                Filters.eq("username", username),
                Updates.set("password", newPassword)
        );

        long matchedCount = result.getMatchedCount();
        long modifiedCount = result.getModifiedCount();

        if (matchedCount == 0) {
            // No matching document
            System.out.println("No document found with username: " + username + ". Password not updated.");
        } else {
            // At least one document matched
            if (modifiedCount == 0) {
                System.out.println("Document matched, but no change was made. Possibly the same password was set again.");
            } else {
                System.out.println("Password updated for user: " + username);
            }
        }
    }

    /**
     * Updates a user's password by matching on the "email" field.
     * Logs matched and modified counts for debugging.
     */
    public static void updatePasswordByEmail(String collectionName, String email, String newPassword) {
        MongoCollection<Document> collection = DatabaseConnection.getCollection(DATABASE_NAME, collectionName);

        System.out.println("Attempting password update by email: " + email
                + " in collection: " + collectionName
                + " with new password: " + newPassword);

        UpdateResult result = collection.updateOne(
                Filters.eq("email", email),
                Updates.set("password", newPassword)
        );

        long matchedCount = result.getMatchedCount();
        long modifiedCount = result.getModifiedCount();

        if (matchedCount == 0) {
            // No matching document
            System.out.println("No document found with email: " + email + ". Password not updated.");
        } else {
            // At least one document matched
            if (modifiedCount == 0) {
                System.out.println("Document matched, but no change was made. Possibly the same password was set again.");
            } else {
                System.out.println("Password updated for user with email: " + email);
            }
        }
    }

    /**
     * Retrieves the "email" field from a document by matching on "username".
     * Returns null if none is found.
     */
    public static String getEmailByUsername(String collectionName, String username) {
        MongoCollection<Document> collection = DatabaseConnection.getCollection(DATABASE_NAME, collectionName);

        Document query = new Document("username", username);
        Document user = collection.find(query).first();

        if (user != null) {
            String email = user.getString("email");
            System.out.println("Found email: " + email + " for user: " + username);
            return email;
        } else {
            System.out.println("No user found with username: " + username);
            return null;
        }
    }
}
