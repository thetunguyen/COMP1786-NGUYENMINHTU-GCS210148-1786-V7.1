package com.coursework1786.eventmanager.util;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


public final class Dates {

    private static final String INPUT = "dd/MM/yyyy";
    private static final String ISO = "yyyy-MM-dd";

    private Dates() {
    }


    public static String toIso(String ddMonthYYYY) {
        if (ddMonthYYYY == null) {
            return null;
        }
        String value = ddMonthYYYY.trim();
        if (value.length() != 10) {
            return null;
        }
        SimpleDateFormat input = new SimpleDateFormat(INPUT, Locale.US);
        input.setLenient(false);
        ParsePosition position = new ParsePosition(0);
        Date date = input.parse(value, position);
        if (date == null || position.getIndex() != value.length()) {
            return null;
        }
        return new SimpleDateFormat(ISO, Locale.US).format(date);
    }


    public static java.util.Calendar toCalendar(String iso) {
        if (iso == null || iso.isEmpty()) {
            return null;
        }
        SimpleDateFormat input = new SimpleDateFormat(ISO, Locale.US);
        input.setLenient(false);
        try {
            java.util.Calendar calendar = java.util.Calendar.getInstance();
            calendar.setTime(input.parse(iso));
            return calendar;
        } catch (Exception e) {
            return null;
        }
    }


    public static String toDisplay(String iso) {
        if (iso == null || iso.isEmpty()) {
            return "";
        }
        SimpleDateFormat input = new SimpleDateFormat(ISO, Locale.US);
        input.setLenient(false);
        try {
            Date date = input.parse(iso);
            return new SimpleDateFormat(INPUT, Locale.US).format(date);
        } catch (Exception e) {
            return iso;
        }
    }
}