package client.src.main.java.client;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Locale;
import java.util.Scanner;

import server.src.main.java.server.UserRepository;

public class ClientMain {

    private boolean running = true;
    private boolean loggedIn = false;
    private String currentUserEmail = null;

    public static void main(String[] args) throws Exception {
        System.out.println("Client is running...");
        
        Socket socket = null;
        InputStreamReader input = null;
        OutputStreamWriter output = null;

        BufferedReader reader = null;
        BufferedWriter writer = null;

        try {

            socket = new Socket("localhost", 8080);

            input = new InputStreamReader(socket.getInputStream());
            output = new OutputStreamWriter(socket.getOutputStream());

            reader = new BufferedReader(input);
            writer = new BufferedWriter(output);

            Scanner scanner = new Scanner(System.in);

            while(true) {
                System.out.print("Enter message (register or login): ");
                String message = scanner.nextLine();
                if (message.equalsIgnoreCase("exit")) {
                    break;
                }
                if (message.equalsIgnoreCase("register")) {
                    System.out.print("Enter email: ");
                    String email = scanner.nextLine();
                    System.out.print("Enter password: ");
                    String password = scanner.nextLine();
                    CLI.registerUser(email, password);
                    continue;
                } else if (message.equalsIgnoreCase("login")) {
                    System.out.print("Enter email: ");
                    String email = scanner.nextLine();
                    System.out.print("Enter password: ");
                    String password = scanner.nextLine();
                    CLI.loginUser(email, password);
                    continue;
                }

                writer.write(message);
                writer.newLine();
                writer.flush();

            }

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (reader != null) reader.close();
                if (writer != null) writer.close();
                if (socket != null) socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

    }
    
}