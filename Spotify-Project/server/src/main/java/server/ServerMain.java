package server.src.main.java.server;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerMain {
    public static void main(String[] args) throws Exception {
        System.out.println("Server is running...");

        ServerSocket serverSocket = new ServerSocket(8080);

        while (true) {
            Socket clientSocket = serverSocket.accept();
            System.out.println("New client connected: " + clientSocket.getInetAddress().getHostAddress());
            // Handle client connection in a separate thread or method
            BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));\
            String message = reader.readLine();
            System.out.println("Received message: " + message);
        }
    }
}