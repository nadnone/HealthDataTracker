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

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;

public class HealthParser {

    private List<ExercicesData> exerciseSessionRecordsList = new ArrayList<>();
    private List<HeartBeatData> heartRateRecordList = new ArrayList<>();

    private Context context;

    public HealthParser(Context context) {
        this.context = context;
    }

    public List<ExercicesData> getExerciseSessionRecordsList() {
        return exerciseSessionRecordsList;
    }

    public List<HeartBeatData> getHeartRateRecordList() {
        return heartRateRecordList;
    }

    public void parseActivityData(List<ExerciseSessionRecord> recordsList) {

        for (int i = 0; i < recordsList.size(); i++) {

            ExerciseSessionRecord activity = recordsList.get(i);
            ExercicesData note = new ExercicesData(activity.getStartTime().toString(), activity.getEndTime().toString(), activity.getTitle() == null ? "null" : activity.getTitle().toString());
            exerciseSessionRecordsList.add(note);

            //ExercicesNote note = new ExercicesNote(activity.getStartTime().getEpochSecond(), activity.getEndTime().getEpochSecond(), activity.getTitle() == null ? "null" : activity.getTitle().toString());
            //db.DatabaseArrayObject().insert(note);
        }
    }
    public void parseHeartData(List<HeartRateRecord> recordsList) {

        for (int i = 0; i < recordsList.size(); i++) {

            List<HeartRateRecord.HeartRateSample> sampleList = recordsList.get(i).getSamples();

            double oldrrms = Misc.calcRRms(sampleList.get(0));

            for (int j = 1; j < sampleList.size(); j++) {
                HeartRateRecord.HeartRateSample sample = sampleList.get(j);
                double rrMs = Misc.calcRRms(sample);
                double delta = rrMs - oldrrms;
                oldrrms = rrMs;


                HeartBeatData note = new HeartBeatData(sample.getTime().toString(), sample.getBeatsPerMinute(), delta*delta, rrMs);
                heartRateRecordList.add(note);
                //HeartBeatNote note = new HeartBeatNote(sample.getTime().getEpochSecond(), sample.getBeatsPerMinute(), rrMs, delta * delta);
                //db.DatabaseArrayObject().insert(note);

            }
        }


    }

    public void getHealthData(Runnable runnable) {

        HealthConnectManager client = context.getSystemService(HealthConnectManager.class);

        Instant endTime = Instant.now();
        Instant startTime = endTime.minus(Constants.TRAINING_DATA_DAYS, ChronoUnit.DAYS); // la data des trois 120 derniers jours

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

        AtomicInteger workunits = new AtomicInteger(2);

        Runnable workflow = () -> {
            if (workunits.decrementAndGet() == 0 && runnable != null)
                executor.execute(runnable);
        };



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
                        new Thread(() -> {
                            parseActivityData(result.getRecords());
                            workflow.run();
                        }).start();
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
                        new Thread(() -> {
                            parseHeartData(result.getRecords());
                            workflow.run();
                        }).start();
                    }
                }
        );




    }

}
