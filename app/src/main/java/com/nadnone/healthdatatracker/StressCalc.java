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
import android.widget.TextView;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

public class StressCalc {
    private static final int SEUIL_FENETRE_INSTANT_NUIT = 80; // nombre de mesures par nuit max
    private static final int SEUIL_FENETRE_INSTANTANT_JOUR = 80; // nombre de mesures par intervales de 2min

    private Context context;
    private TextView debug;

    StressCalc(Context context, TextView debug) {
        this.context = context;
        this.debug = debug;
    }


    private double calcul_rmssd(double square_sum, int counter) {
        return Math.sqrt(square_sum / counter); // racine carrée de la moyenne des carrés
    }
    public void calcStress() {

        try {
            File file = new File(context.getFilesDir(), Constants.MAIN_DATA_CSV);
            List<String> data = Files.readAllLines(file.toPath());
            ArrayList<StressData> rmssdNuitsList = new ArrayList<>();
            ArrayList<StressData> rmssdjoursList = new ArrayList<>();

            // on calcul les RMSSD
            boolean inNight = false;
            double square_sum_night = 0., square_sum_day = 0.;
            int counter_night = 0, counter_day = 0;
            String date_measure = "";
            long deltaTime = 0;

            // on commence à 1 pour skip le header
            for (int i = 1; i < data.size(); i++) {

                String[] line = data.get(i).split(",");
                ZonedDateTime time = ZonedDateTime.parse(line[Constants.MAIN_CSV_HEADER.time.ordinal()]);

                boolean during_night = time.getHour() >= 22 || time.getHour() < 7;

                // pour vérifier si il y a des trous dans les mesures
                if (i > 1) // on skip le header
                {
                    String[] oldLine = data.get(i - 1).split(",");
                    ZonedDateTime oldTime = ZonedDateTime.parse(oldLine[Constants.MAIN_CSV_HEADER.time.ordinal()]);
                    deltaTime = Duration.between(oldTime, time).getSeconds();
                }


                // si c'est la nuit
                if (during_night) {


                    if (!inNight)
                    {
                        if (counter_day > 0) // la nuit commence, après chaque jour, on calcule le rmssd de la journée
                        {
                            double rmssd = calcul_rmssd(square_sum_day, counter_day);

                            StressData stress = new StressData(rmssd, deltaTime, line[Constants.MAIN_CSV_HEADER.time.ordinal()]);
                            rmssdjoursList.add(stress);
                        }


                        // on reset après chaque nuit pour la nouvelle nuit
                        inNight = true;
                        counter_night = 0;
                        square_sum_night = 0.;
                        date_measure = line[Constants.MAIN_CSV_HEADER.time.ordinal()];

                    }
                    if (counter_night > 0 && (counter_night % SEUIL_FENETRE_INSTANT_NUIT) == 0) {

                        double rmssd = calcul_rmssd(square_sum_night, SEUIL_FENETRE_INSTANT_NUIT);
                        StressData stressData = new StressData(rmssd, deltaTime, line[Constants.MAIN_CSV_HEADER.time.ordinal()]);
                        rmssdNuitsList.add(stressData);

                        square_sum_night = 0.;
                    }


                    // on incrémente la nuit
                    square_sum_night += Double.parseDouble(line[Constants.MAIN_CSV_HEADER.square.ordinal()]);
                    counter_night++;

                }
                // si c'est la journée
                else {

                    square_sum_day += Double.parseDouble(line[Constants.MAIN_CSV_HEADER.square.ordinal()]);
                    counter_day++; // on incrémente le jour

                    if (inNight)
                    {
                        if (counter_night > 0) // le jour se lève, on sauvegarde la nuit
                        {
                            double rmssd = calcul_rmssd(square_sum_night, counter_night);
                            StressData stress = new StressData(rmssd, deltaTime, line[Constants.MAIN_CSV_HEADER.time.ordinal()]);
                            rmssdNuitsList.add(stress);
                        }
                        // on reset les variables de la journée précédentes
                        counter_day = 0;
                        square_sum_day = 0.;
                        inNight = false; // fin de la nuit
                    }

                    if (counter_day > 0 && (counter_day % SEUIL_FENETRE_INSTANTANT_JOUR) == 0) {

                        double rmssdInstantannee = calcul_rmssd(square_sum_day, SEUIL_FENETRE_INSTANTANT_JOUR);
                        StressData stressData = new StressData(rmssdInstantannee, deltaTime, line[Constants.MAIN_CSV_HEADER.time.ordinal()]);
                        rmssdjoursList.add(stressData);

                        square_sum_day = 0.;
                    }

                }
            }

            // Si le fichier se termine avant la fin de la nuit
            if (inNight && counter_night > 0)
            {
                double rmssd = calcul_rmssd(square_sum_night, counter_night);
                StressData stress = new StressData(rmssd, deltaTime, date_measure);
                rmssdNuitsList.add(stress);
            }

            if (rmssdNuitsList.isEmpty() || rmssdNuitsList.size() < 2 || rmssdjoursList.isEmpty() || rmssdjoursList.size() < 2)
            {
                debug.setText("Pas assez de data pour savoir si tu stress");
                return;
            }


            // on calcul la moyenne des nuits
            double[] sommes = {0., 0.};
            for (int i = 0; i < rmssdNuitsList.size(); i++) {
                sommes[0] += rmssdNuitsList.get(i).rmssd;
            }
            for (int i = 0; i < rmssdjoursList.size(); i++) {
                sommes[1] += rmssdjoursList.get(i).rmssd;
            }
            double[] moyennes = new double[2]; // 1 = nuit ; 2 = jour
            moyennes[0] = sommes[0] / rmssdNuitsList.size();
            moyennes[1] = sommes[1] / rmssdjoursList.size();

            // on calcul l'ecart type la nuit
            double[] sommes_carrees = {0., 0.};

            for (int i = 0; i < rmssdNuitsList.size(); i++) {
                double rmssd = rmssdNuitsList.get(i).rmssd;
                double ecart = rmssd - moyennes[0]; // 0 = nuit
                sommes_carrees[0] += ecart * ecart; // 0 = nuit
            }
            for (int i = 0; i < rmssdjoursList.size(); i++) {
                double rmssd = rmssdjoursList.get(i).rmssd;
                double ecart = rmssd - moyennes[1]; // 1 = jour
                sommes_carrees[1] += ecart * ecart; // 1 = jour
            }

            double[] ecart_types = { 0., 0.};
            ecart_types[0] = Math.sqrt( sommes_carrees[0] / rmssdNuitsList.size() ); // nuit
            ecart_types[1] = Math.sqrt( sommes_carrees[1] / rmssdjoursList.size() ); // jour


            File stressfile = new File(context.getFilesDir(), Constants.STRESS_DATA_CSV);
            StringBuilder csvbuilder = new StringBuilder();
            csvbuilder.append(Constants.STRESS_CSV_HEADER_STR);

            for (int i = 0; i < rmssdNuitsList.size(); i++) {

                double rmssd = rmssdNuitsList.get(i).rmssd;
                double zScore;

                if (ecart_types[0] == 0)
                    zScore = 0.;
                else
                    zScore = (rmssd - moyennes[0]) / ecart_types[0];

                rmssdNuitsList.get(i).setZscore(zScore);
            }

            for (int i = 0; i < rmssdjoursList.size(); i++) {

                double rmssd = rmssdjoursList.get(i).rmssd;
                double zScore;

                if (ecart_types[1] == 0)
                    zScore = 0.;
                else
                    zScore = (rmssd - moyennes[1]) / ecart_types[1];

                rmssdjoursList.get(i).setZscore(zScore);
            }

            // on trie
            for (int i = 0; i < rmssdjoursList.size(); i++) {

                StressData jour = rmssdjoursList.get(i);

                // on enregistre les données
                double stress_j = jour.getStress(); // score entre 0 et 100 par paliers de 25

                csvbuilder.append(rmssdjoursList.get(i).date);
                csvbuilder.append(",");
                csvbuilder.append("null");
                csvbuilder.append(",");
                csvbuilder.append(stress_j);
                csvbuilder.append(",");
                csvbuilder.append("null"); // si la nuit n'existe pas, on met null
                csvbuilder.append(",");
                csvbuilder.append(jour.rmssd);
                csvbuilder.append("\n");

            }

            for (int i = 0; i < rmssdNuitsList.size(); i++) {

                StressData nuit = rmssdNuitsList.get(i);

                csvbuilder.append(rmssdjoursList.get(i).date);
                csvbuilder.append(",");
                csvbuilder.append(nuit.getStress());
                csvbuilder.append(",");
                csvbuilder.append("null");
                csvbuilder.append(",");
                csvbuilder.append(nuit.rmssd);
                csvbuilder.append(",");
                csvbuilder.append("null");
                csvbuilder.append("\n");
            }


            // on enregistre finalement les data dans le fichier
            Files.write(stressfile.toPath(), csvbuilder.toString().getBytes(StandardCharsets.UTF_8));
        }
        catch (IOException e) {
            debug.setText("Impossible de lire les données");
        }

    }
}
