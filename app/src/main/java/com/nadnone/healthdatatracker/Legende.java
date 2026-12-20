package com.nadnone.healthdatatracker;

import android.graphics.Color;

public class Legende {
    private String text;
    private int color;

    public void setColorNuit() {
        this.color = Color.BLUE;
    }

    public int getColor() {
        return color;
    }

    public String getText() {
        return text;
    }
    public Legende(String text, int color)
    {
        this.text = text;
        this.color = color;
    }
}
