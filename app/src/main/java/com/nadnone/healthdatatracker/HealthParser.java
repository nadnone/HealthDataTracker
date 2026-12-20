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
import android.health.connect.AggregateRecordsGroupedByPeriodResponse;
import android.health.connect.AggregateRecordsRequest;
import android.health.connect.AggregateRecordsResponse;
import android.health.connect.HealthConnectException;
import android.health.connect.LocalTimeRangeFilter;
import android.health.connect.ReadRecordsRequest;
import android.health.connect.ReadRecordsResponse;
import android.health.connect.TimeInstantRangeFilter;
import android.health.connect.TimeRangeFilter;
import android.health.connect.datatypes.ExerciseSessionRecord;
import android.health.connect.datatypes.StepsRecord;
import android.os.OutcomeReceiver;
import android.util.Log;

import android.health.connect.ReadRecordsRequestUsingFilters;
import android.health.connect.datatypes.HeartRateRecord;
import android.health.connect.HealthConnectManager;

import androidx.annotation.NonNull;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;

public class HealthParser {

    private List<ExercicesData> exerciseSessionRecordsList = new ArrayList<>();
    private List<HeartBeatData> heartRateRecordList = new ArrayList<>();

    private List<StepsData> stepsDataList = new ArrayList<>();

    private Context context;

    public HealthParser(Context context) {
        this.context = context;
    }

    public List<StepsData> getStepsDataList() {
        return stepsDataList;
    }

    public List<ExercicesData> getExerciseSessionRecordsList() {
        return exerciseSessionRecordsList;
    }

    public List<HeartBeatData> getHeartRateRecordList() {
        return heartRateRecordList;
    }
    public void parseStepsData(List<AggregateRecordsGroupedByPeriodResponse<Long>> recordsList) {

        stepsDataList.clear();

        for (int i = 0; i < recordsList.size(); i++) {

            AggregateRecordsGroupedByPeriodResponse<Long> record = recordsList.get(i);

            try
            {
                Long steps = record.get(StepsRecord.STEPS_COUNT_TOTAL);
                if (steps == null)
                    steps = 0L;

                StepsData note = new StepsData(steps, record.getStartTime().toString());
                stepsDataList.add(note);
            }
            catch (NullPointerException e)
            {
                Log.d("Error HelathParser::parseStepsData()", e.getMessage());
            }

        }
    }
    public void parseActivityData(List<ExerciseSessionRecord> recordsList) {

        exerciseSessionRecordsList.clear();

        for (int i = 0; i < recordsList.size(); i++) {

            ExerciseSessionRecord activity = recordsList.get(i);
            ExercicesData note = new ExercicesData(activity.getStartTime().toString(), activity.getEndTime().toString(), activity.getTitle() == null ? "null" : activity.getTitle().toString());
            exerciseSessionRecordsList.add(note);
        }
    }
    public void parseHeartData(List<HeartRateRecord> recordsList) {

        heartRateRecordList.clear();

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
            }
        }


    }

    public void getHealthData(Runnable runnable) {

        HealthConnectManager client = context.getSystemService(HealthConnectManager.class);

        ZoneId zoneid = ZoneId.systemDefault();
        LocalDateTime endTime = LocalDateTime.now(zoneid);
        LocalDateTime startTraining = endTime.minus(Constants.TRAINING_DATA_DAYS, ChronoUnit.DAYS);
        LocalDateTime startTimeShowing = endTime.minus(Constants.TIME_GRAPHIC_RANGE, ChronoUnit.HOURS).truncatedTo(ChronoUnit.DAYS);

        LocalTimeRangeFilter timeRangeFilterTraining = new LocalTimeRangeFilter.Builder()
                                            .setStartTime(LocalDateTime.ofInstant(startTraining.toInstant(ZoneOffset.UTC),zoneid))
                                            .setEndTime(LocalDateTime.ofInstant(endTime.toInstant(ZoneOffset.UTC), zoneid))
                                            .build();


        LocalTimeRangeFilter timeRangeFilterShowing = new LocalTimeRangeFilter.Builder()
                .setStartTime(LocalDateTime.ofInstant(startTimeShowing.toInstant(ZoneOffset.UTC),zoneid))
                .setEndTime(LocalDateTime.ofInstant(endTime.toInstant(ZoneOffset.UTC), zoneid))
                .build();

        ReadRecordsRequest<HeartRateRecord> heartRequest = new ReadRecordsRequestUsingFilters.Builder<>(HeartRateRecord.class).setTimeRangeFilter(timeRangeFilterTraining).build();

        ReadRecordsRequest<ExerciseSessionRecord> exerciseRequest = new ReadRecordsRequestUsingFilters.Builder<>(ExerciseSessionRecord.class).setTimeRangeFilter(timeRangeFilterShowing).build();

        AggregateRecordsRequest<Long> StepsRquest = new AggregateRecordsRequest.Builder<Long>(timeRangeFilterShowing).addAggregationType(StepsRecord.STEPS_COUNT_TOTAL).build();



        Executor executor = context.getMainExecutor();

        AtomicInteger workunits = new AtomicInteger(3);

        Runnable workflow = () -> {
            if (workunits.decrementAndGet() == 0 && runnable != null)
                executor.execute(runnable);
        };

        client.aggregateGroupByPeriod(
                StepsRquest,
                Period.ofDays(1),
                executor,
                new OutcomeReceiver<>() {

                    @Override
                    public void onError(@NonNull HealthConnectException error) {
                        Log.e("Error", "Erreur de lecture", error);
                    }

                    @Override
                    public void onResult(List<AggregateRecordsGroupedByPeriodResponse<Long>> result) {
                        new Thread( () -> {
                            parseStepsData(result);
                            workflow.run();
                        }).start();
                    }
                }
        );


        client.readRecords(
                exerciseRequest,
                executor,
                new OutcomeReceiver<>() {

                    @Override
                    public void onError(@NonNull HealthConnectException error) {
                        Log.e("Error", "Erreur de lecture", error);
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
                        Log.e("Error", "Erreur de lecture", error);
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
