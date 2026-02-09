package com.dola.webserver.middleware;

public class TimmingMiddleware implements Middleware {
    @Override
    public void handle(HttpRequest request, HttpResponse response, Chain chain) {

       long startTime= System.nanoTime();

        chain.next();

        long endTime= System.nanoTime();

        long durationInNano = endTime - startTime;


        long durationInMillis = durationInNano / 1_000_000;

        System.out.println("Total Execution time: "+durationInMillis);
    }
}
