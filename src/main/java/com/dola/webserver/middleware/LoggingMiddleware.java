package com.dola.webserver.middleware;

public class LoggingMiddleware implements Middleware{

    @Override
    public void handle(HttpRequest request, HttpResponse response, Chain chain) {

        System.out.println("[LOG] Request: " + request.getMethod() + " " + request.getPath());

        chain.next();


        System.out.println("[LOG] Response sent");
    }
}
