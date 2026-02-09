package com.dola.webserver;

import java.net.*;
import java.io.*;

public class MyFirstServer {
    public static void main(String[] args) throws IOException {

       ServerSocket socket= new ServerSocket(8080);

       while(1>0) {
           Socket client = socket.accept();

           InputStream stream = client.getInputStream();
           BufferedReader reader = new BufferedReader(new InputStreamReader(stream));
           String message = reader.readLine();
           System.out.println(message);
           PrintWriter printWriter = new PrintWriter(client.getOutputStream(), true);
           printWriter.println("HTTP/1.1 200 OK");
           printWriter.println("Content-Type: text/html");
           printWriter.println("Content-Length: 21");
           printWriter.println("");  // Empty line
           printWriter.println("Hello from the server");

       }

    }
}
