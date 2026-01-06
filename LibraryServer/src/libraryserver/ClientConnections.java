/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package libraryserver;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;


/**
 *
 * @author sambo
 */
public class ClientConnections implements Runnable {

    private Socket socket;
    private LibraryMethods manager;

    public ClientConnections(Socket socket, LibraryMethods manager) {
        this.socket = socket;
        this.manager = manager;
    }

    @Override
    public void run() {

        //set up input and output streams for this client connection
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        ) {
            String msg;

            //Main server loop
            while ((msg = in.readLine()) != null) {

                //STOP only closes this client
                if (msg.equalsIgnoreCase("STOP")) {
                    out.println("TERMINATE");
                    break;
                }

                String response = handleCommand(msg);
                out.println(response);
            }

        } catch (IOException e) {
            System.out.println("Client disconnected.");
        } finally {
            //ALways closse the socket when finished
            try { socket.close(); } catch (IOException ignored) {}
        }
    }


    // Parses and validates client commands
    private String handleCommand(String msg) {

        String[] parts = msg.split(";");
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
        }

        String action = parts[0].toLowerCase();

        try {
            switch (action) {

                case "borrow":
                    if (parts.length != 4)
                        throw new InvalidCommandException("borrow requires 4 fields");
                    return manager.borrowBook(parts[1], parts[2], parts[3]);

                case "return":
                    if (parts.length != 4)
                        throw new InvalidCommandException("return requires 4 fields");
                    return manager.returnBook(parts[1], parts[2], parts[3]);

                case "list":
                    if (parts.length < 2)
                        throw new InvalidCommandException("list requires borrower name");
                    return manager.listBooks(parts[1]);

                default:
                    throw new InvalidCommandException("action must be borrow/return/list");
            }

        } catch (InvalidCommandException e) {
            return "InvalidCommandException: " + e.getMessage();
        }
    }
}
