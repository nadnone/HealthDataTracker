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
import android.widget.TextView;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

public class ShowStress {

   public ShowStress(Context context, TextView debug, SimpleGraphicsGenerator graphhic) {
        HealthParser.getHealthData(context, () -> {


            StressCalc stressCalc = new StressCalc(context, debug);
            stressCalc.calcStress();

            try {
                File stressFile = new File(context.getFilesDir(), Constants.STRESS_DATA_CSV);
                List<String> StressLines = Files.readAllLines(stressFile.toPath());

                File exercicesFile = new File(context.getFilesDir(), Constants.EXERCICES_DATA_CSV);
                List<String> exercicesLines = Files.readAllLines(exercicesFile.toPath());

                ArrayList<PointsGraphics> points = new ArrayList<>();

                // on passe le header
                for (int i = 1; i < StressLines.size(); i++) {

                    String[] line = StressLines.get(i).split(",");

                    String stress = line[Constants.STRESS_CSV_HEADER.stress_jour.ordinal()];
                    String stress_n = line[Constants.STRESS_CSV_HEADER.stress_nuit.ordinal()];
                    String date = line[Constants.STRESS_CSV_HEADER.date.ordinal()];

                    ZonedDateTime d = ZonedDateTime.parse(date);
                    ZonedDateTime today = ZonedDateTime.now();

                    // on passe le header
                    boolean exerciceFlag = false;
                    for (int j = 1; j < exercicesLines.size(); j++) {

                        String start = exercicesLines.get(j).split(",")[Constants.EXERCICES_CSV_HEADER.start.ordinal()];
                        String stop = exercicesLines.get(j).split(",")[Constants.EXERCICES_CSV_HEADER.stop.ordinal()];

                        ZonedDateTime start_T = ZonedDateTime.parse(start);
                        ZonedDateTime stop_T = ZonedDateTime.parse(stop);

                        // si la mesure est pendant un exercice
                        if(d.isAfter(start_T) && d.isBefore(stop_T))
                        {
                            exerciceFlag = true;
                            break;
                        }
                    }

                    // on cap les jours affichés à 2jours
                    long daysLimit = Duration.between(d, today).toHours();
                    if (daysLimit > Constants.TIME_GRAPHIC_RANGE)
                        continue;
                    if (stress.equals("null") && !stress_n.equals("null"))
                        stress = stress_n;
                    else if (stress.equals("null"))
                        continue;

                    float s = Float.parseFloat(stress);

                    PointsGraphics point = new PointsGraphics(s, date,exerciceFlag ? Color.RED : Color.GREEN);
                    points.add(point);
                }

                // on print le graphique
                graphhic.setPoints(points);


                //conclusion
                String stressed;
                if (points.getLast().value > 90)
                    stressed = "EXTRENEMENT STRESSEE !!!";
                else if (points.getLast().value > 75)
                    stressed = "Stressé !";
                else if (points.getLast().value > 60)
                    stressed = "un peu nerveux..";
                else if (points.getLast().value > 25)
                    stressed = "normal :)";
                else
                    stressed = "BEAUCOUP TROP CALME ! è_é";


                debug.setText("Vous êtes " + stressed);
            }
            catch (IOException e)
            {
                Log.d("Error: MainActivity.java::lancerPermission; ", e.getMessage());
            }

        });

    }
}
