/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package libraryclient;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.URL;
import java.net.URLConnection;


/**
 *
 * @author sambo
 */
public class LibraryClient {

    public static void main(String[] args) {

        System.out.println("Client Started.");
        
        //Establish TCP connection to the server and prepare input/output streams
        try (
            Socket socket = new Socket("localhost", 5678);
            BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in));
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        ) {
           System.out.println("Connected to server. Enter commands:");
            System.out.println("borrow;name;date;book | return;name;date;book | list;name | import;http;url | STOP");

            String userInput;
            
            //Main client loop
            while (true) {
                System.out.print("> ");
                userInput = keyboard.readLine();

                //Handles HTTP GET import command on the client side
                if (userInput.toLowerCase().startsWith("import;")) {
                    String url = userInput.substring(7).trim();
                    System.out.println(handleImport(url, out, in));
                    continue;
                }

                //Send normal commands to server
                out.println(userInput);

                //STOP terminates only this client connection
                if (userInput.equalsIgnoreCase("STOP")) {
                    System.out.println("Server: " + in.readLine());
                    break;
                }

                //Display server response
                System.out.println("Server: " + in.readLine());
            }

            System.out.println("Client closing connection.");

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    //HTTP GET Import Function
    private static String handleImport(String urlString, PrintWriter out, BufferedReader in) {

        int imported = 0;   //Number of valid lines processed
        int skipped = 0;    //Number of invalid lines
        String borrower = "";

        try {
            URL url = new URL(urlString);
            URLConnection connection = url.openConnection();
            BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream()));

            String line = br.readLine();

            // Validate borrower header
            if (line == null || !line.startsWith("borrower=")) {
                return "Import failed: missing borrower=<Name> header";
            }

            borrower = line.substring(9).trim();

            //Process remaining lines
            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) continue;

                String[] parts = line.split(";");
                if (parts.length != 2) {
                    System.out.println("Skipped invalid line: " + line);
                    skipped++;
                    continue;
                }

                String date = parts[0].trim();
                String book = parts[1].trim();

                //Build and send a borrow command for this record
                String borrowCommand = "borrow; " + borrower + "; " + date + "; " + book;
                out.println(borrowCommand);

                //Display server reply for the borrow
                System.out.println("Server: " + in.readLine());

                imported++;
            }

            br.close();

        } catch (IOException e) {
            return "Import failed: " + e.getMessage();
        }

        return "Imported: " + imported + "; Skipped: " + skipped;
    }
}
