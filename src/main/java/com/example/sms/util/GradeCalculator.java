package com.example.sms.util;

/** Small helper that turns marks into a percentage and a letter grade. */
public final class GradeCalculator {

    private GradeCalculator() { }

    public static double percentage(long obtained, long max) {
        if (max <= 0) return 0.0;
        return Math.round(obtained * 10000.0 / max) / 100.0;   // two decimal places
    }

    public static String grade(double percentage) {
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B";
        if (percentage >= 60) return "C";
        if (percentage >= 50) return "D";
        return "F";
    }
}
