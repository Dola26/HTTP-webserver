package com.dola.webserver.middleware;

import java.io.PrintWriter;

public class RoutingMiddleware implements Middleware {
    @Override
    public void handle(HttpRequest request, HttpResponse response, Chain chain) {
        String path = request.getPath();

        if (path.equals("/")) {
            response.setStatusCode("200 OK");
            response.setBody("Welcome to my site");
        }
        else if (path.equals("/about")) {
            response.setStatusCode("200 OK");
            response.setBody("About me: I'm learning web servers!");
        }
        else if (path.equals("/contact")) {
            response.setStatusCode("200 OK");
            response.setBody("Email: myemail@example.com");
        }
        else if (path.equals("/slow")) {
            try {
                Thread.sleep(15000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            response.setStatusCode("200 OK");
            response.setBody("This should timeout!");
        }
        else {
            response.setStatusCode("404 NOT FOUND");
            response.setBody("404 Not Found");
        }




    }
}
