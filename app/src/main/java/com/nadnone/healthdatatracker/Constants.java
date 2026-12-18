/*
 * HealthDataTracker — Health data tracker
 * Copyright (C) 2026 Nadir Felder
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.nadnone.healthdatatracker;
public class Constants {
    public static final int TIME_GRAPHIC_RANGE = 48;
    public static final String STRESS_CSV_HEADER_STR = "date, stress-nuit, stress-jour, rmssd-nuit, rmssd-jour\n";
    public static final String STRESS_DATA_CSV = "stess.csv";
    public enum STRESS_CSV_HEADER {
        date,
        stress_nuit,
        stress_jour,
        rmssd_nuit,
        rmssd_jout
    }
    public static final String MAIN_CSV_HEADER_STR = "time, bpm, rrms, square\n";
    public static final String MAIN_DATA_CSV = "data.csv";
    public enum MAIN_CSV_HEADER {
        time,
        bpm,
        rrms,
        square
    };

    public static final String EXERCICES_CSV_HEADER_STR = "date_start, date_stop, title\n";
    public static final String EXERCICES_DATA_CSV = "exercices.csv";
    public enum EXERCICES_CSV_HEADER {
        start,
        stop,
        title

    };

}