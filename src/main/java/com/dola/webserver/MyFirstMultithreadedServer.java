package com.dola.webserver;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MyFirstMultithreadedServer {

    public static void main(String[] args) throws IOException {
        ExecutorService threadPool = Executors.newFixedThreadPool(10);
        ServerSocket serverSocket = new ServerSocket(8080);

        while (true) {

            Socket clientSocket = serverSocket.accept();
            System.out.println("Connected to the client");


            threadPool.execute(new clientHandler(clientSocket));

        }

    }
}
    class clientHandler implements Runnable{
        private Socket currentSocket;

        public clientHandler(Socket clientSocket){
            this.currentSocket=clientSocket;
        }

        @Override
        public  void run(){
            try{
                Thread.sleep(5000);
                InputStream stream = currentSocket.getInputStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(stream));
                String message = reader.readLine();
                System.out.println(message);
                System.out.println("[" + Thread.currentThread().getName() + "] " + message);
                PrintWriter printWriter = new PrintWriter(currentSocket.getOutputStream(), true);
                printWriter.println("HTTP/1.1 200 OK");
                printWriter.println("Content-Type: text/html");
                printWriter.println("Content-Length: 21");
                printWriter.println("");  // Empty line
                printWriter.println("Hello from the server");

                currentSocket.close();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

