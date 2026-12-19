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

import android.graphics.Color;

import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

public class ShowStress {
    private ArrayList<PointsGraphics> points = new ArrayList<>();

    public ArrayList<PointsGraphics> getPoints() {
        return points;
    }

    private String error;

    public String getError() {
        return error;
    }

    public ShowStress(HealthParser healthParser) {

        StressCalc stressCalc = new StressCalc();
        stressCalc.calcStress(healthParser);


        List<StressData> stressNote = stressCalc.getStressDataArrayList();

        List<ExercicesData> exercicesNotes = healthParser.getExerciseSessionRecordsList();

        ArrayList<PointsGraphics> points = new ArrayList<>();

        // on passe le header
        for (int i = 1; i < stressNote.size(); i++) {

            StressData line = stressNote.get(i);

            double stress = line.getStress();
            String date = line.getDate().toString();

            ZonedDateTime d = ZonedDateTime.parse(date);
            ZonedDateTime today = ZonedDateTime.now();

            // on passe le header
            boolean exerciceFlag = false;
            for (int j = 1; j < exercicesNotes.size(); j++) {

                String start = exercicesNotes.get(j).getStartTime();
                String stop = exercicesNotes.get(j).getEndTime();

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

            PointsGraphics point = new PointsGraphics((float)stress, date,exerciceFlag ? Color.RED : Color.GREEN);
            points.add(point);
        }

        // on print le graphique
        this.points = (ArrayList<PointsGraphics>) points.clone();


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

        error = "Vous êtes " + stressed;
    }
}
