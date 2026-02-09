package com.dola.webserver.middleware;

import java.util.ArrayList;
import java.util.List;

public class MiddlewareChain implements Chain{
    private List<Middleware> middlewares = new ArrayList<>();
    private int currentIndex = 0;
    private HttpRequest request;   // Store these
    private HttpResponse response;  // Store these

    public void addMiddleware(Middleware m) {
        middlewares.add(m);
    }

    public void execute(HttpRequest req, HttpResponse res) {
        this.request = req;
        this.response = res;
        this.currentIndex = 0;
        next();  // Start the chain
    }

    @Override
    public void next() {
        if (currentIndex < middlewares.size()) {
            Middleware current = middlewares.get(currentIndex);
            currentIndex++;  // Move to next BEFORE calling handle
            current.handle(request, response, this);
        }
    }
}
