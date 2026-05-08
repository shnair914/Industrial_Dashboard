package com.dashboard.vacuum_distillation.utiltities;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.BiFunction;

public class ParallelGridSearch {

    public static final ExecutorService executor =
            Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());

    public static <T> List<T> execute(
            List<Double> pressures,
            List<Double> refluxes,
            BiFunction<Double, Double, T> taskFunction,
            Runnable progressCallback
    ) throws InterruptedException, ExecutionException {
        try{
            List<Future<T>> futures = new ArrayList<>();

            for(double pressure: pressures){
                for(double reflux: refluxes){
                    futures.add(executor.submit(() -> {
                        try{
                            return taskFunction.apply(pressure, reflux);
                        }
                        finally{
                            if(progressCallback != null){
                                progressCallback.run();
                            }
                        }
                    }));
                }
            }

            List<T> results = new ArrayList<>();

            for(Future<T> future:futures){
                results.add(future.get());
            }

            return results;

        }
        finally{
            executor.shutdown();
        }

    }
}
