package com.abhay.AuthService.Utilities;


public class ValidationUtils {

    public static String validatePassword(String password) {
        if (password.length() < 8) return "Password must be at least 8 characters";
        if (!password.matches(".*[A-Z].*")) return "Must contain uppercase letter";
        if (!password.matches(".*[a-z].*")) return "Must contain lowercase letter";
        if (!password.matches(".*\\d.*")) return "Must contain digit";
        if (!password.matches(".*[@$!%*?&].*")) return "Must contain special character";
        return null; // valid
    }

}
