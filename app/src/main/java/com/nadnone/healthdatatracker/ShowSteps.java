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
import android.util.Log;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

public class ShowSteps {

    private ArrayList<PointsGraphics> points = new ArrayList<>();

    public ArrayList<PointsGraphics> getPoints() {
        return (ArrayList<PointsGraphics>) points.clone();
    }

    public ShowSteps(HealthParser healthParser) {


        List<StepsData> stepsData = healthParser.getStepsDataList();

        for (int i = 0; i < stepsData.size(); i++) {

            StepsData data = stepsData.get(i);

            PointsGraphics point = new PointsGraphics(data.getCount(), data.getStartTime(), Color.GREEN);

            points.add(point);
        }

    }

}
