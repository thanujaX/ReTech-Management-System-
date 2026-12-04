package com.retech.util;

import com.retech.exception.ValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.regex.Pattern;

public final class ValidationUtil {

    private static final Pattern MONEY_PATTERN = Pattern.compile("^\\d+(\\.\\d{1,2})?$");

    private static final Pattern WHOLE_NUMBER_PATTERN = Pattern.compile("^\\d+$");

    private static final BigDecimal MAX_MONEY = new BigDecimal("99999999.99");

    private ValidationUtil() {}


    public static String requireText(String value, String fieldName, int maxLength) throws ValidationException {

        String text = value == null ? "" : value.trim();

        if (text.isEmpty()) {
            throw new ValidationException(fieldName + " is required.");
        }

        if (text.length() > maxLength) {
            throw new ValidationException(fieldName + " is too long (maximum " + maxLength + " characters).");
        }

        return text;
    }


    public static String optionalText(String value, String fieldName, int maxLength) throws ValidationException {

        String text = value == null ? "" : value.trim();

        if (text.length() > maxLength) {
            throw new ValidationException(fieldName + " is too long (maximum " + maxLength + " characters).");
        }

        return text.isEmpty() ? null : text;
    }


    public static LocalDate requireDate(LocalDate date, String fieldName) throws ValidationException {

        if (date == null) {
            throw new ValidationException(fieldName + " is required.");
        }

        return date;
    }


    public static BigDecimal parseMoney(String text, String fieldName) throws ValidationException {

        String value = text == null ? "" : text.trim().replace(",", "");

        if (value.isEmpty()) {
            throw new ValidationException(fieldName + " is required.");
        }

        if (value.startsWith("-")) {
            throw new ValidationException(fieldName + " cannot be negative.");
        }

        if (!MONEY_PATTERN.matcher(value).matches()) {
            throw new ValidationException(fieldName + " must be a valid amount (e.g. 2500 or 2500.50).");
        }

        BigDecimal amount = new BigDecimal(value).setScale(2, RoundingMode.HALF_UP);

        if (amount.compareTo(MAX_MONEY) > 0) {
            throw new ValidationException(fieldName + " is too large.");
        }

        return amount;
    }


    public static int parseNonNegativeInt(String text, String fieldName, int maxValue) throws ValidationException {

        String value = text == null ? "" : text.trim();

        if (value.isEmpty()) {
            throw new ValidationException(fieldName + " is required.");
        }

        if (value.startsWith("-")) {
            throw new ValidationException(fieldName + " cannot be negative.");
        }

        if (!WHOLE_NUMBER_PATTERN.matcher(value).matches()) {
            throw new ValidationException(fieldName + " must be a whole number.");
        }

        if (value.length() > 9 || Integer.parseInt(value) > maxValue) {
            throw new ValidationException(fieldName + " is too large (maximum " + maxValue + ").");
        }

        return Integer.parseInt(value);
    }


    public static int parsePositiveInt(String text, String fieldName, int maxValue) throws ValidationException {

        int number = parseNonNegativeInt(text, fieldName, maxValue);

        if (number == 0) {
            throw new ValidationException(fieldName + " must be greater than zero.");
        }

        return number;
    }
}