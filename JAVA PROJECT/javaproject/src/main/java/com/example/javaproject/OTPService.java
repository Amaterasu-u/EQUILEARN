package com.example.javaproject;

import java.util.HashMap;
import java.util.Map;

public class OTPService {
    private static Map<String, String> otpStorage = new HashMap<>();

    public static void sendOTP(String email) {
        // Generate random OTP
        String otp = EmailSender.generateOTP();

        // Store it in a map
        otpStorage.put(email, otp);

        // Send email
        EmailSender.sendEmail(email, "Your OTP Code", "Your OTP code is: " + otp);
    }

    public static boolean verifyOTP(String email, String enteredOtp) {
        String storedOtp = otpStorage.get(email);
        // Return true if the stored OTP matches what's entered
        return storedOtp != null && storedOtp.equals(enteredOtp);
    }
}
