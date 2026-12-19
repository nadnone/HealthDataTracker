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

public class HeartBeatData {
    private double bpm;
    private String date;
    private double square;
    private double rrms;

    public HeartBeatData(String date, double bpm, double square, double rrms) {
        this.date = date;
        this.bpm = bpm;
        this.square = square;
        this.rrms = rrms;
    }

    public void setDate(String date) {
        this.date = date;
    }
    public String getDate() {
        return date;
    }

    public void setBpm(double bpm) {
        this.bpm = bpm;
    }

    public double getBpm() {
        return bpm;
    }

    public void setRrms(double rrms) {
        this.rrms = rrms;
    }

    public double getRrms() {
        return rrms;
    }

    public void setSquare(double square) {
        this.square = square;
    }

    public double getSquare() {
        return square;
    }

}
