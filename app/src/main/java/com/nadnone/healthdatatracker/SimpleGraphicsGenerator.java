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
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;


public class SimpleGraphicsGenerator extends View {

    private ArrayList<PointsGraphics> points = new ArrayList<>();
    private final float textSize = 32f;
    private Paint paint = new Paint();
    private Paint gridpaint = new Paint();
    private Paint textpaint = new Paint();
    private int[] graduation;

    private String unit_X;
    private String unit_Y;

    private ArrayList<Legende> legendes;

    public void setLegend(ArrayList<Legende> legendes) {
        this.legendes = new ArrayList<>();
        this.legendes = (ArrayList<Legende>) legendes.clone();
    }

    private String title;

    public void setGraduation(int[] graduation) {
        this.graduation = graduation;
    }

    public void setUnit_Y(String unit_Y) {
        this.unit_Y = unit_Y;
    }

    public SimpleGraphicsGenerator(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);

        paint.setColor(Color.RED);
        paint.setStrokeWidth(2f);
        paint.setAntiAlias(true);

        gridpaint.setColor(Color.LTGRAY);
        gridpaint.setStrokeWidth(2f);
        gridpaint.setAntiAlias(true);


        textpaint.setColor(Color.DKGRAY);
        textpaint.setStrokeWidth(28f);
        textpaint.setTextSize(textSize);
        textpaint.setAntiAlias(true);

    }

    public void refresh()
    {
        invalidate(); // refresh le canvas
    }

    public void setPoints(ArrayList<PointsGraphics> points) {
        this.points = new ArrayList<>();
        this.points = (ArrayList<PointsGraphics>) points.clone();
    }


    public void setTitle(String title) {
        this.title = title;
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (points.size() < 2) return;

        // on dessine les axes
        float padding = 48f;
        float width = getWidth();
        float height = getHeight();
        float charHeight = getHeight() - padding*2f;
        float charWidth = getWidth() - padding*2f;

        for (int step : graduation) {

            float y = padding + charHeight - (step / (float) Arrays.stream(graduation).max().getAsInt() * charHeight);

            // grille axe Y
            canvas.drawLine(0, y, width, y, gridpaint);

            // légendes de pourcentages
            canvas.drawText(step + unit_Y, 0, y, textpaint);

            float block = charWidth/8f;

            textpaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText( title, charWidth/2f, textSize, textpaint);
            textpaint.setTextAlign(Paint.Align.LEFT);

            for (int i = 0; i < legendes.size(); i++) {
                textpaint.setColor(legendes.get(i).color);
                canvas.drawText(legendes.get(i).text, charWidth - block*i, textSize, textpaint);
            }

            textpaint.setColor(Color.DKGRAY);
        }
        for (int step : graduation) {

            float x = charWidth - (step / (float) Arrays.stream(graduation).max().getAsInt() * charWidth);
            // grille axe X
            canvas.drawLine(x, padding, x, height - padding, gridpaint);
        }


        // affichage des dates sur l'axe X
        ZonedDateTime t0 = ZonedDateTime.parse(points.getFirst().date);
        ZonedDateTime t1 = ZonedDateTime.parse(points.get(points.size() / 2).date);
        ZonedDateTime t2 = ZonedDateTime.parse(points.getLast().date);

        // gauche
        textpaint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText(Misc.getFrenchWeekDay(t0.toLocalDate().getDayOfWeek()) + " " + t0.getHour() + "h",
                padding, height, textpaint);
        // centre
        textpaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(Misc.getFrenchWeekDay(t1.toLocalDate().getDayOfWeek()) + " " + t1.getHour() + "h",
                width/2f, height, textpaint);
        // droite
        textpaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(Misc.getFrenchWeekDay(t2.toLocalDate().getDayOfWeek()) + " " + t2.getHour() + "h",
                width, height, textpaint);


        // on dessine les points
        float stepX = width / (points.size() - 1);

        for (int i = 0; i < points.size() - 1; i++) {

            float startX = i * stepX;
            // inversion, axes Web like
            float startY = height - (points.get(i).value / (float) Arrays.stream(graduation).max().getAsInt() * height) - padding; // conversion en point printable

            float stopX = (i + 1) * stepX;
            float stopY = height - (points.get(i + 1).value / (float) Arrays.stream(graduation).max().getAsInt() * height) - padding;

            ZonedDateTime t = ZonedDateTime.parse(points.get(i).date);

            paint.setColor(points.get(i).color);

            if ((t.getHour() >= 22 || t.getHour() <= 7) && points.get(i).color != Color.RED)
            {
                paint.setColor(Color.BLUE);
            }

            canvas.drawLine(startX, startY, stopX, stopY, paint);

        }
    }
}
