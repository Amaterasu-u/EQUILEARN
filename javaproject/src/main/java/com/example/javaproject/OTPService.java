package com.example.javaproject;

import java.util.HashMap;
import java.util.Map;

public class OTPService {
    private static Map<String, String> otpStorage = new HashMap<>();

    public static void sendOTP(String email) {
        String otp = EmailSender.generateOTP();
        otpStorage.put(email, otp);
        EmailSender.sendEmail(email, "Your OTP Code", "Your OTP code is: " + otp);
    }

    public static boolean verifyOTP(String email, String enteredOtp) {
        String storedOtp = otpStorage.get(email);
        return storedOtp != null && storedOtp.equals(enteredOtp);
    }
}