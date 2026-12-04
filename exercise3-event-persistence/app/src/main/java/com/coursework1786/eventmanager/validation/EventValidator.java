package com.coursework1786.eventmanager.validation;

import com.coursework1786.eventmanager.model.Event;
import com.coursework1786.eventmanager.model.EventType;
import com.coursework1786.eventmanager.model.EventStatus;

import java.util.regex.Pattern;

public final class EventValidator {

    private static final Pattern DATE_PATTERN =
            Pattern.compile("^(0[1-9]|[12][0-9]|3[01])/(0[1-9]|1[0-2])/\\d{4}$");

    private EventValidator() {
    }


    public static String validate(Event event) {
        StringBuilder errors = new StringBuilder();

        String name = event.getName() == null ? "" : event.getName().trim();
        if (name.isEmpty()) {
            errors.append("Please enter an event name.\n");
        }

        String date = event.getDate() == null ? "" : event.getDate().trim();
        if (date.isEmpty()) {
            errors.append("Please enter an event date.\n");
        } else if (!DATE_PATTERN.matcher(date).matches()) {
            errors.append("Date must be in DD/MM/YYYY format (e.g., 15/12/2026).\n");
        } else if (!isValidDate(date)) {
            errors.append("Invalid date (for example, February does not have 30 days).\n");
        }

        String location = event.getLocation() == null ? "" : event.getLocation().trim();
        if (location.isEmpty()) {
            errors.append("Please enter a location.\n");
        }

        String organiser = event.getOrganiser() == null ? "" : event.getOrganiser().trim();
        if (organiser.isEmpty()) {
            errors.append("Please enter the organiser.\n");
        }

        EventType type = event.getType();
        if (type == null || !isValidType(type)) {
            errors.append("Please select an event type.\n");
        }

        EventStatus status = event.getStatus();
        if (status == null) {
            errors.append("Please select an event status.\n");
        }

        return errors.toString().trim();
    }


    private static boolean isValidType(EventType type) {
        return type == EventType.CONFERENCE
                || type == EventType.WORKSHOP
                || type == EventType.SEMINAR
                || type == EventType.SOCIAL
                || type == EventType.OTHER;
    }


    private static boolean isValidDate(String date) {
        String[] parts = date.split("/");
        if (parts.length != 3) {
            return false;
        }
        int day = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        int year = Integer.parseInt(parts[2]);
        if (month < 1 || month > 12) {
            return false;
        }
        int maxDay = getMaxDay(month, year);
        return day >= 1 && day <= maxDay;
    }

    private static int getMaxDay(int month, int year) {
        switch (month) {
            case 2:
                boolean leap = (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
                return leap ? 29 : 28;
            case 4:
            case 6:
            case 9:
            case 11:
                return 30;
            default:
                return 31;
        }
    }
}
