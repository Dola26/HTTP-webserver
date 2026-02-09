package com.dola.webserver;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Routing {
    public static void main(String[] args) throws IOException {
        ExecutorService threadPool = Executors.newFixedThreadPool(10);
        ServerSocket serverSocket = new ServerSocket(8080);

        while (true) {

            Socket clientSocket = serverSocket.accept();
            System.out.println("Connected to the client");


            threadPool.execute(new clientHandlers(clientSocket));

        }

    }
}

class clientHandlers implements Runnable {
    private Socket currentSocket;

    public clientHandlers(Socket clientSocket) {
        this.currentSocket = clientSocket;
    }

    @Override
    public void run() {
        try {

            InputStream stream = currentSocket.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(stream));
            String message = reader.readLine();
            String[] parts = message.split(" ");
            String method = parts[0];
            String route = parts[1];

            PrintWriter printWriter = new PrintWriter(currentSocket.getOutputStream(), true);
            System.out.println(message);
            System.out.println("[" + Thread.currentThread().getName() + "] " + message);
            if (Objects.equals(route, "/")) {

                sendResponse(printWriter, "200 OK", "Welcome to my site");

            } else if (Objects.equals(route, "/about")) {

                sendResponse(printWriter, "200 OK", "About me: I'm learning web servers!");
            } else if (Objects.equals(route, "/contact")) {

                sendResponse(printWriter, "200 OK", "Email: myemail@example.com");
            } else {

                sendResponse(printWriter, "404 NOT FOUND", "404 Not Found");

            }
            currentSocket.close();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void sendResponse(PrintWriter writer, String statusCode, String body) {

        writer.println("HTTP/1.1 " + statusCode);
        writer.println("Content-Type: text/html");
        writer.println("Content-Length: " + body.length());
        writer.println("");
        writer.println(body);

    }

}

