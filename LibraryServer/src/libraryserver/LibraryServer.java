/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package libraryserver;


import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

/**
 *
 * @author sambo
 */
public class LibraryServer {

    public static void main(String[] args) {

        System.out.println("Opening port 5678");

        //create shared LibraryMethods object
        LibraryMethods manager = new LibraryMethods();

        try (ServerSocket serverSocket = new ServerSocket(5678)) {

            System.out.println("Server running. Waiting for clients");

            //Accept multiple clients
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected.");

                //Create a new thread for each connection
                Thread t = new Thread(new ClientConnections(clientSocket, manager));
                t.start();
            }

        } catch (IOException e) {
            System.out.println("Error: Unable to open port.");
            e.printStackTrace();
        }
    }
}
