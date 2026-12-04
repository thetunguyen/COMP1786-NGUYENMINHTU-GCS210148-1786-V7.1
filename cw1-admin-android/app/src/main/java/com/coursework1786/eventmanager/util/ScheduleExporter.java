package com.coursework1786.eventmanager.util;

import android.content.Context;

import com.coursework1786.eventmanager.data.Event;
import com.coursework1786.eventmanager.data.Session;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public final class ScheduleExporter {

    private static final String UTC = "UTC";

    private ScheduleExporter() {
    }

    public static String buildIcs(Event event, java.util.List<Session> sessions) {
        StringBuilder calendar = new StringBuilder();
        calendar.append("BEGIN:VCALENDAR\r\n");
        calendar.append("VERSION:2.0\r\n");
        calendar.append("PRODID:-//Event Manager//EN\r\n");
        calendar.append("CALSCALE:GREGORIAN\r\n");
        calendar.append("METHOD:PUBLISH\r\n");

        appendEvent(calendar, "event-" + event.getId(), event.getName(), event.getDate(), "09:00",
                "Organiser: " + event.getOrganiser() + "\n"
                        + "Location: " + event.getLocation() + "\n"
                        + description(event.getDescription()));

        for (Session session : sessions) {
            appendEvent(calendar, "session-" + session.getId(), session.getName(), event.getDate(),
                    session.getTime() == null || session.getTime().isEmpty() ? "09:00" : session.getTime(),
                    "Speaker: " + description(session.getSpeaker())
                            + "\nRoom: " + description(session.getRoom()) + "\n"
                            + description(session.getDescription()));
        }

        calendar.append("END:VCALENDAR\r\n");
        return calendar.toString();
    }

    public static File write(Context context, String ics) throws IOException {
        File directory = new File(context.getCacheDir(), "exports");
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IOException("Could not create the export directory");
        }
        File file = new File(directory, "event-schedule.ics");
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(ics);
        }
        return file;
    }

    private static void appendEvent(StringBuilder calendar, String uid, String summary, String date,
                                   String time, String details) {
        Calendar start = start(date, time);
        if (start == null) {
            return;
        }
        calendar.append("BEGIN:VEVENT\r\n");
        calendar.append("UID:").append(uid).append("@eventmanager\r\n");
        calendar.append("DTSTAMP:").append(utcNow()).append("\r\n");
        calendar.append("SUMMARY:").append(escape(summary)).append("\r\n");
        calendar.append("DTSTART:").append(utcFormat(start)).append("\r\n");
        Calendar end = (Calendar) start.clone();
        end.add(Calendar.HOUR_OF_DAY, 1);
        calendar.append("DTEND:").append(utcFormat(end)).append("\r\n");
        if (details != null && !details.isEmpty()) {
            calendar.append("DESCRIPTION:").append(escape(details)).append("\r\n");
        }
        calendar.append("END:VEVENT\r\n");
    }

    private static Calendar start(String dateIso, String time) {
        try {
            Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone(UTC), Locale.US);
            calendar.setLenient(false);
            String[] parts = dateIso.split("-");
            String[] clock = time.split(":");
            calendar.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1,
                    Integer.parseInt(parts[2]), Integer.parseInt(clock[0]), Integer.parseInt(clock[1]), 0);
            return calendar;
        } catch (Exception e) {
            return null;
        }
    }

    private static String utcNow() {
        return new SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'", Locale.US)
                .format(new Date());
    }

    private static String utcFormat(Calendar calendar) {
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone(UTC));
        return format.format(calendar.getTime());
    }

    private static String description(String value) {
        return value == null ? "" : value.trim();
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\")
                .replace(";", "\\;")
                .replace(",", "\\,")
                .replace("\n", "\\n");
    }
}