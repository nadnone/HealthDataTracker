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
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

public class ShowFC {

    public ShowFC(Context context, SimpleGraphicsGenerator graphic) {

            try {
                File fcFile = new File(context.getFilesDir(), Constants.MAIN_DATA_CSV);
                List<String> fcLines = Files.readAllLines(fcFile.toPath());

                ArrayList<PointsGraphics> points = new ArrayList<>();

                // on passe le header
                for (int i = 1; i < fcLines.size(); i++) {

                    String[] line = fcLines.get(i).split(",");

                    String bpm = line[Constants.MAIN_CSV_HEADER.bpm.ordinal()];
                    String date = line[Constants.MAIN_CSV_HEADER.time.ordinal()];

                    ZonedDateTime d = ZonedDateTime.parse(date);
                    ZonedDateTime today = ZonedDateTime.now();

                    // on cap les jours affichés à 2jours
                    long daysLimit = Duration.between(d, today).toHours();
                    if (daysLimit > Constants.TIME_GRAPHIC_RANGE)
                        continue;

                    float s = Float.parseFloat(bpm);

                    PointsGraphics point = new PointsGraphics(s, date, Color.RED);
                    if (d.getHour() >= 22 || d.getHour() < 7)
                        point.color = Color.BLUE;


                    points.add(point);
                }

                // on print le graphique
                graphic.setPoints(points);

            }
            catch (IOException e)
            {
                Log.d("Error: MainActivity.java::lancerPermission; ", e.getMessage());
            }

    }

}
