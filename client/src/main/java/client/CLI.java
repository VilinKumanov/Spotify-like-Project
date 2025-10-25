package client.src.main.java.client;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;
import java.util.Scanner;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.util.regex.*;

import server.src.main.java.server.UserRepository;

import java.io.File;

public class CLI {

    private static Clip currentClip;

    public void commands() {
        System.out.println("Available commands:");
        System.out.println("1. logout");
        System.out.println("2. search <song name/artist/album>");
        System.out.println("3. top");
        System.out.println("4. create_playlist <playlist name>");
        System.out.println("5. add_to_playlist <playlist name> <song name>");
        System.out.println("6. view_playlists");
        System.out.println("7. play <song name>");
        System.out.println("8. stop");
        System.out.println("9. exit");
    }

    public static  void commandPrompt() {
        try (Scanner scanner = new Scanner(System.in)) {
            CLI cli = new CLI();
            boolean running = true;

            while (running) {
                System.out.print("Enter command (type 'help' for list of commands): ");
                String input = scanner.nextLine(); 
                String[] parts = input.split(" ");
                String command = parts[0].toLowerCase(Locale.ROOT);
                String name = String.join(" ", Arrays.copyOfRange(parts, 1, parts.length));

                switch (command) {
                    case "help":
                        cli.commands();
                        break;
                    case "logout":
                        CLI.logoutUser();
                        break;
                    case "search":
                        if (parts.length < 2) {
                            System.out.println("Usage: search <song name/artist/album>");
                        } else {
                            CLI.searchSong(name);
                        }
                        break;
                    case "top":
                        CLI.topSongs();
                        break;
                    case "create_playlist":
                        if (parts.length != 2) {
                            System.out.println("Usage: create_playlist <playlist name>");
                        } else {
                            CLI.createPlaylist(input.substring(input.indexOf(" ") + 1));
                        }
                        break;
                    case "add_to_playlist":
                        if (parts.length != 3) {
                            System.out.println("Usage: add_to_playlist <playlist name> <song name>");
                        } else {
                            CLI.addSongToPlaylist(parts[1], parts[2]);
                        }
                        break;
                    case "view_playlists":
                        CLI.viewPlaylists();
                        break;
                    case "play":
                        if (parts.length < 2) {
                            System.out.println("Usage: play <song name>");
                        } else {
                            CLI.playSong(name);
                        }
                        break;
                    case "stop":
                        CLI.stopSong();
                        break;
                    case "exit":
                        running = false;
                        System.out.println("Exiting application.");
                        break;
                    default:
                        System.out.println("Unknown command. Type 'help' for list of commands.");
                }
            }
        }
    }
    
    // Helper method for email validation
    private static boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$";
        Pattern pattern = Pattern.compile(emailRegex);
        return email != null && pattern.matcher(email).matches();
    }

    public static void registerUser(String email, String password) {
        boolean userExists = false;
        String filePath = "C:\\Users\\Vilin\\JavaProjects\\Spotify-Project\\Spotify-Project\\server\\src\\main\\java\\server\\data\\users.csv";

        // Validate email before proceeding
        if (!isValidEmail(email)) {
            System.out.println("Invalid email address. Please enter a valid email (e.g. name@example.com).");
            return;
        }

        // Check if username exists
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue; 
                    String[] parts = line.split(",", 2);
            if (parts.length > 0 && parts[0].equalsIgnoreCase(email)) {
                userExists = true;
                break;
                }
                
            }
        } catch (FileNotFoundException e) {

        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        if (userExists) {
            System.out.println("Username already exists.");
        } else {
            // Append new user to file
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
                writer.write(email + "," + password);
                writer.newLine();
                System.out.println("User registered successfully.");
                commandPrompt();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    

    public static void loginUser(String email, String password) {
        boolean loginSuccess = false;
        String filePath = "C:\\Users\\Vilin\\JavaProjects\\Spotify-Project\\Spotify-Project\\server\\src\\main\\java\\server\\data\\users.csv";

        // Check if username and password match
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue; // skip empty lines

                String[] parts = line.split(",", 2);
                if (parts.length == 2) {
                    String storedEmail = parts[0].trim();
                    String storedPassword = parts[1].trim();

                    if (storedEmail.equalsIgnoreCase(email.trim()) && storedPassword.equals(password.trim())) {
                        loginSuccess = true;
                        break;
                    }
            }
        }
    } catch (FileNotFoundException e) {
        System.out.println("No users registered yet.");
        return;
    } catch (IOException e) {
        e.printStackTrace();
        return;
    }

    if (loginSuccess) {
        System.out.println("Login successful.");
        commandPrompt(); // your next-step method
    } else {
        System.out.println("Invalid username or password.");
    }
}
    

    public static void logoutUser() {
        System.out.println("Logged out successfully.");
        commandPrompt();
    }

    public static void searchSong(String query) {}

    public static void topSongs() {}

    public static void createPlaylist(String playlistName) {}

    public static void addSongToPlaylist(String playlistName, String songName) {}

    public static void viewPlaylists() {}

    public static void playSong(String songName) {

        String filePath = "C:\\Users\\Vilin\\JavaProjects\\Spotify-Project\\Spotify-Project\\server\\src\\songs\\" + songName + ".wav";

        try {
            File audioFile = new File(filePath);
            if (!audioFile.exists()) {
                System.out.println("Song not found: " + audioFile.getPath());
                return;
            }

            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(audioFile);

            // stop previous clip if playing
            if (currentClip != null && currentClip.isRunning()) {
                currentClip.stop();
                currentClip.close();
            }

            currentClip = AudioSystem.getClip();
            currentClip.open(audioInputStream);
            currentClip.start();
            System.out.println("Playing: " + songName);
            UserRepository.saveTopSongsData();
            
        } catch (Exception e) {
            System.out.println("Error playing song: " + e.getMessage());
        }
    }

    public static void stopSong() {
        if (currentClip != null) {
            if (currentClip.isRunning()) currentClip.stop();
            currentClip.close();
            currentClip = null;
            System.out.println("Playback stopped.");
        } else {
            System.out.println("No song is playing.");
        }
    }
}