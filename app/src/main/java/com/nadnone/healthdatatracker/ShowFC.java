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

import android.content.Context;
import android.graphics.Color;
import android.util.Log;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

public class ShowFC {

    private ArrayList<PointsGraphics> points;

    public ArrayList<PointsGraphics> getPoints() {
        return points;
    }

    public ShowFC(HealthParser healthParser) {

        List<HeartBeatData> heartBeatNotes = healthParser.getHeartRateRecordList();

        ArrayList<PointsGraphics> points = new ArrayList<>();

        // on passe le header
        for (int i = 1; i < heartBeatNotes.size(); i++) {

            HeartBeatData line = heartBeatNotes.get(i);

            String date = line.getDate();

            ZonedDateTime d = ZonedDateTime.parse(date);
            ZonedDateTime today = ZonedDateTime.now();

            // on cap les jours affichés à 2jours
            long daysLimit = Duration.between(d, today).toHours();
            if (daysLimit > Constants.TIME_GRAPHIC_RANGE)
                continue;

            PointsGraphics point = new PointsGraphics((float) line.getBpm(), d.toString(), Color.RED);
            if (d.getHour() >= 22 || d.getHour() < 7)
                point.color = Color.BLUE;


            points.add(point);
        }

        // on print le graphique
        this.points = (ArrayList<PointsGraphics>) points.clone();


    }

}
