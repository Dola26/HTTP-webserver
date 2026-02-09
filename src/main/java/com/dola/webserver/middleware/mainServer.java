package com.dola.webserver.middleware;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.concurrent.*;

public class mainServer {
    public static void main(String[] args) throws IOException {
        ExecutorService threadPool = Executors.newFixedThreadPool(10);
        ServerSocket serverSocket = new ServerSocket(8080);
        System.out.println("Server started on port 8080");

        while (true) {
            Socket clientSocket = serverSocket.accept();
            System.out.println("Connected to the client");
            threadPool.execute(new clientHandling(clientSocket));
        }
    }
}

class clientHandling implements Runnable {
    private static final ExecutorService timeoutExecutor = Executors.newCachedThreadPool();
    private Socket currentSocket;

    public clientHandling(Socket clientSocket) {
        this.currentSocket = clientSocket;
    }

    @Override
    public void run() {
        try {
            // Socket read timeout (5 seconds)
            currentSocket.setSoTimeout(5000);

            InputStream stream = currentSocket.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(stream));
            String message = reader.readLine();
            String[] parts = message.split(" ");
            String method = parts[0];
            String route = parts[1];

            HttpRequest request = new HttpRequest(method, route);
            HttpResponse response = new HttpResponse();

            // Build middleware chain
            MiddlewareChain middlewareChain = new MiddlewareChain();
            middlewareChain.addMiddleware(new TimmingMiddleware());
            middlewareChain.addMiddleware(new LoggingMiddleware());
            middlewareChain.addMiddleware(new RoutingMiddleware());

            // Execute with handler timeout (10 seconds)
            Future<?> future = timeoutExecutor.submit(() -> {
                middlewareChain.execute(request, response);
            });

            try {
                future.get(10, TimeUnit.SECONDS);  // Wait max 10 seconds

                // Success! Send the response
                PrintWriter writer = new PrintWriter(currentSocket.getOutputStream(), true);
                writer.println("HTTP/1.1 " + response.getStatusCode());
                writer.println("Content-Type: text/html");
                writer.println("Content-Length: " + response.getBody().length());
                writer.println("");
                writer.println(response.getBody());

            } catch (TimeoutException e) {
                future.cancel(true);  // Cancel the slow handler

                PrintWriter writer = new PrintWriter(currentSocket.getOutputStream(), true);
                writer.println("HTTP/1.1 500 Internal Server Error");
                writer.println("Content-Type: text/html");
                writer.println("Content-Length: 25");
                writer.println("");
                writer.println("Handler execution timeout");

                System.err.println("Handler timeout for: " + route);
            } catch (ExecutionException e) {
                // Handler threw an exception
                throw new RuntimeException("Handler failed", e.getCause());
            }

            currentSocket.close();

        } catch (SocketTimeoutException e) {
            // Socket read timeout
            try {
                PrintWriter writer = new PrintWriter(currentSocket.getOutputStream(), true);
                writer.println("HTTP/1.1 408 Request Timeout");
                writer.println("Content-Type: text/html");
                writer.println("Content-Length: 15");
                writer.println("");
                writer.println("Request timeout");
            } catch (IOException ex) {
                System.err.println("Failed to send timeout response: " + ex.getMessage());
            }
        } catch (Exception e) {
            // General error handling
            try {
                PrintWriter writer = new PrintWriter(currentSocket.getOutputStream(), true);
                writer.println("HTTP/1.1 500 Internal Server Error");
                writer.println("Content-Type: text/html");
                writer.println("Content-Length: 21");
                writer.println("");
                writer.println("Internal server error");
            } catch (IOException ex) {
                System.err.println("Failed to send error response");
            }

            e.printStackTrace();
        }
    }
}