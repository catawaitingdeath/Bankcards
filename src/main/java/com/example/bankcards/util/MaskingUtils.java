package com.example.bankcards.util;

public final class MaskingUtils {

    private MaskingUtils() {
    }

    public static String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }
        String lastDigits = cardNumber.substring(cardNumber.length() - 4);
        return "**** **** **** " + lastDigits;
    }
}
