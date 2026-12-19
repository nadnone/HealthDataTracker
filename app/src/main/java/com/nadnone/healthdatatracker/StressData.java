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

import java.time.ZonedDateTime;

public class StressData {
    public double rmssd;
    public ZonedDateTime date;
    public double ecart;

    public ZonedDateTime getDate() {
        return date;
    }

    private double zscore;

    public double getRmssd() {
        return rmssd;
    }

    private double stress;

    StressData(double rmssd, double ecart, String date) {
        this.rmssd = rmssd;
        this.date = ZonedDateTime.parse(date);
        this.ecart = ecart;

    }

    public void setZscore(double zscore) {
        this.stress = Math.max(.0, 50 - zscore * (100f/9f)); // conversion zscore en stress en paliers de 6.25%
        this.zscore = zscore;
    }

    public double getStress() {
        return stress;
    }

    public double getZscore() {
        return zscore;
    }
}
