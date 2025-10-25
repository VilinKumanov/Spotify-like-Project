package server.src.main.java.server;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import server.src.main.java.server.UserRepository;

public class ServerMain {
    public static void main(String[] args) throws Exception {
        System.out.println("Server is running...");

        Socket socket = null;
        InputStreamReader input = null;
        OutputStreamWriter output = null;

        BufferedReader reader = null;
        BufferedWriter writer = null;

        ServerSocket serverSocket = new ServerSocket(8080);

        while (true) {
            
            try {

                socket = serverSocket.accept();

                input = new InputStreamReader(socket.getInputStream());
                output = new OutputStreamWriter(socket.getOutputStream());

                reader = new BufferedReader(input);
                writer = new BufferedWriter(output);

                while (true) {
                    String Clientmessage = reader.readLine();
                    if (Clientmessage == null || Clientmessage.equalsIgnoreCase("exit")) {
                        break;
                    }
                    System.out.println("Client: " + Clientmessage);
                    writer.write("Message received: " + Clientmessage);
                    writer.newLine();
                    writer.flush();
                }

                socket.close();
                input.close();
                output.close();
                reader.close();
                writer.close();

            } catch (Exception e) {
                e.printStackTrace();
            } 
                
        }
    }
}