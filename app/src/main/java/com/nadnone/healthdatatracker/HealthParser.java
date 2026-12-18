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
import android.health.connect.HealthConnectException;
import android.health.connect.ReadRecordsRequest;
import android.health.connect.ReadRecordsResponse;
import android.health.connect.TimeInstantRangeFilter;
import android.health.connect.datatypes.ExerciseSessionRecord;
import android.os.OutcomeReceiver;
import android.util.Log;

import android.health.connect.ReadRecordsRequestUsingFilters;
import android.health.connect.datatypes.HeartRateRecord;
import android.health.connect.HealthConnectManager;

import androidx.annotation.NonNull;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.Executor;

public class HealthParser {

    public static void parseActivityData(List<ExerciseSessionRecord> recordsList, Context context) {

        StringBuilder csvString = new StringBuilder();
        csvString.append(Constants.EXERCICES_CSV_HEADER_STR);

        for (int i = 0; i < recordsList.size(); i++) {

            ExerciseSessionRecord activity = recordsList.get(i);

            csvString.append(activity.getStartTime());
            csvString.append(",");
            csvString.append(activity.getEndTime());
            csvString.append(",");
            csvString.append(activity.getTitle());
            csvString.append("\n");

        }

        try {
            File file = new File(context.getFilesDir(), Constants.EXERCICES_DATA_CSV);
            Files.write(file.toPath(), csvString.toString().getBytes(StandardCharsets.UTF_8));
        }
        catch (IOException e) {
            Log.d("Error-Exception","HealthParser.java:parseHealthData() - " + e.getMessage());
        }

    }
    public static void parseHeartData(List<HeartRateRecord> recordsList, Context context) {

        StringBuilder csvString = new StringBuilder();

        csvString.append(Constants.MAIN_CSV_HEADER_STR);

        for (int i = 0; i < recordsList.size(); i++) {

            List<HeartRateRecord.HeartRateSample> sampleList = recordsList.get(i).getSamples();

            double oldrrms = Misc.calcRRms(sampleList.get(0));

            for (int j = 1; j < sampleList.size(); j++) {
                HeartRateRecord.HeartRateSample sample = sampleList.get(j);
                double rrMs = Misc.calcRRms(sample);
                double delta = rrMs - oldrrms;
                oldrrms = rrMs;

                csvString.append(sample.getTime()); // time
                csvString.append(",");
                csvString.append(sample.getBeatsPerMinute()); // bpm
                csvString.append(",");
                csvString.append(rrMs); // rrms
                csvString.append(",");
                csvString.append(delta * delta);// square
                csvString.append("\n");
            }
        }

        try {
            File file = new File(context.getFilesDir(), Constants.MAIN_DATA_CSV);
            Files.write(file.toPath(), csvString.toString().getBytes(StandardCharsets.UTF_8));
        }
        catch (IOException e) {
           Log.d("Error-Exception","HealthParser.java:parseHealthData() - " + e.getMessage());
        }


    }

    public static void getHealthData(Context context, Runnable onComplete)
    {

        HealthConnectManager client = context.getSystemService(HealthConnectManager.class);

        Instant endTime = Instant.now();
        Instant startTime = endTime.minus(120, ChronoUnit.DAYS); // la data des trois 90 derniers jours

        ReadRecordsRequest<HeartRateRecord> heartRequest = new ReadRecordsRequestUsingFilters.Builder<>(HeartRateRecord.class).setTimeRangeFilter(
                      new TimeInstantRangeFilter.Builder()
                              .setStartTime(startTime)
                              .setEndTime(endTime)
                              .build()
        ).build();

        ReadRecordsRequest<ExerciseSessionRecord> exerciseRequest = new ReadRecordsRequestUsingFilters.Builder<>(ExerciseSessionRecord.class).setTimeRangeFilter(
                new TimeInstantRangeFilter.Builder()
                        .setStartTime(startTime)
                        .setEndTime(endTime)
                        .build()
        ).build();


        Executor executor = context.getMainExecutor();

        client.readRecords(
                exerciseRequest,
                executor,
                new OutcomeReceiver<>() {

                    @Override
                    public void onError(@NonNull HealthConnectException error) {
                        Log.e("debug", "Erreur de lecture", error);
                    }
                    @Override
                    public void onResult(ReadRecordsResponse<ExerciseSessionRecord> result) {

                        parseActivityData(result.getRecords(), context);
                    }



                }
        );

        client.readRecords(
                heartRequest,
                executor,
                new OutcomeReceiver<>() {

                    @Override
                    public void onError(HealthConnectException error) {
                        Log.e("debug", "Erreur de lecture", error);
                    }

                    @Override
                    public void onResult(ReadRecordsResponse<HeartRateRecord> result) {

                        parseHeartData(result.getRecords(), context);
                    }
                }
        );



        // quand tout est fini
        onComplete.run();

    }

}
