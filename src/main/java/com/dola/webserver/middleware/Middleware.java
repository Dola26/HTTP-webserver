package com.dola.webserver.middleware;

public interface Middleware {
    void handle(HttpRequest httpRequest,HttpResponse response,Chain chain);
}
