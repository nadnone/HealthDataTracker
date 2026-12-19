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

import static android.health.connect.HealthPermissions.*;

import android.content.Context;
import android.graphics.Color;
import android.health.connect.HealthConnectManager;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.health.connect.client.PermissionController;

import java.util.ArrayList;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

public class MainActivity extends AppCompatActivity {

    private Context context;
    private TextView debug;

    HealthParser healthParser;

    SimpleGraphicsGenerator graphicsGeneratorStress;
    SimpleGraphicsGenerator graphicsGeneratorFC;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        context = getApplicationContext();
        debug =  findViewById(R.id.debug);
        graphicsGeneratorStress = findViewById(R.id.graphViewStress);
        graphicsGeneratorFC = findViewById(R.id.graphViewActivity);

        Button buttonPermissions = findViewById(R.id.permissionButton);
        buttonPermissions.setOnClickListener(demandePermission());


        healthParser = new HealthParser(context);

    }

    public View.OnClickListener demandePermission() {
        Set<String> permissions = Set.of(READ_HEART_RATE, READ_EXERCISE);
        return v -> lancerPermission.launch(permissions);
    }

    ActivityResultLauncher<Set<String>> lancerPermission = registerForActivityResult(PermissionController.createRequestPermissionResultContract(),
            response -> {


                if (!response.contains(READ_EXERCISE))
                {
                    Log.d("test", "READ_EXERCISE: KO");
                }
                if (!response.contains(READ_HEART_RATE))
                {
                    Log.d("test", "READ_HEART_RATE: KO");
                }

                if (response.contains(READ_HEART_RATE) && response.contains(READ_EXERCISE))
                {

                    //Database db = Database.open(context);

                    Runnable buttonClick = () -> {

                        new Thread(() -> {

                            try {

                                ShowFC fcData = new ShowFC(healthParser);
                                ShowStress stressData = new ShowStress(healthParser);
                                ArrayList<PointsGraphics> stresspoints = stressData.getPoints();
                                ArrayList<PointsGraphics> fcpoints = fcData.getPoints();

                                runOnUiThread(() -> {


                                    Legende actif = new Legende("Exercices", Color.GREEN);
                                    Legende jour = new Legende("Actif", Color.RED);
                                    Legende nuit = new Legende("Nuit", Color.BLUE);
                                    ArrayList<Legende> legendes = new ArrayList<>();
                                    legendes.add(jour);
                                    legendes.add(nuit);

                                    int[] echelle_fc = {0, 50, 100, 150, 200};
                                    graphicsGeneratorFC.setTitle("BPM en fonction du temps");
                                    graphicsGeneratorFC.setUnit_Y("BPM");
                                    graphicsGeneratorFC.setGraduation(echelle_fc);
                                    graphicsGeneratorFC.setPoints(fcpoints);
                                    graphicsGeneratorFC.setLegend(legendes);

                                    legendes.add(actif);

                                    int[] echelle_stress = {0, 25, 50, 75, 100};
                                    graphicsGeneratorStress.setTitle("Stress en fonction du temps");
                                    graphicsGeneratorStress.setUnit_Y("%");
                                    graphicsGeneratorStress.setGraduation(echelle_stress);
                                    graphicsGeneratorStress.setPoints(stresspoints);
                                    graphicsGeneratorStress.setLegend(legendes);


                                    graphicsGeneratorStress.refresh();
                                    graphicsGeneratorFC.refresh();

                                });


                            } catch (Exception e) {
                                Log.e("Erreur", "MainActivity", e.getCause());
                            }

                        }).start();

                    };

                    healthParser.getHealthData(buttonClick);

                    debug.setText("Chargement..");

                }
                else {
                    debug.setText("Permission refusée, analyse impossible");
                }
            });

    @Override
    protected void onResume() {
        super.onResume();
        demandePermission();
    }
}
