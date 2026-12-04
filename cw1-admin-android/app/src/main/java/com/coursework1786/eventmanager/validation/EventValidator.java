package com.coursework1786.eventmanager.validation;

import android.content.Context;
import android.util.Patterns;

import com.coursework1786.eventmanager.R;
import com.coursework1786.eventmanager.util.Dates;

import java.util.LinkedHashMap;
import java.util.Map;




public final class EventValidator {

    private EventValidator() {
    }

    public static Map<String, String> validate(Context context,
                                              String name,
                                              String dateInput,
                                              String location,
                                              String organiser,
                                              String email,
                                              String phone) {
        Map<String, String> errors = new LinkedHashMap<>();

        if (isBlank(name)) {
            errors.put("name", context.getString(R.string.validation_name));
        }
        if (isBlank(dateInput)) {
            errors.put("date", context.getString(R.string.validation_date));
        } else if (Dates.toIso(dateInput) == null) {
            errors.put("date", context.getString(R.string.validation_date_format));
        }
        if (isBlank(location)) {
            errors.put("location", context.getString(R.string.validation_location));
        }
        if (isBlank(organiser)) {
            errors.put("organiser", context.getString(R.string.validation_organiser));
        }
        if (!isBlank(email) && !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            errors.put("email", context.getString(R.string.validation_email));
        }
        if (!isBlank(phone) && !isValidPhone(phone.trim())) {
            errors.put("phone", context.getString(R.string.validation_phone));
        }
        return errors;
    }

    public static Map<String, String> validateSession(Context context, String name, String time) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (isBlank(name)) {
            errors.put("name", context.getString(R.string.validation_session_name));
        }
        if (isBlank(time)) {
            errors.put("time", context.getString(R.string.validation_session_time));
        }
        return errors;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static boolean isValidPhone(String phone) {
        if (!phone.matches("[0-9+()\\-\\s]+")) {
            return false;
        }
        int digits = 0;
        for (char c : phone.toCharArray()) {
            if (Character.isDigit(c)) {
                digits++;
            }
        }
        return digits >= 7 && digits <= 15;
    }
}