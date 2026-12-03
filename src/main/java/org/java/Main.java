package org.java;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

public class Main {

  public static boolean isValidIpAndPort(String inputAddress) {
    try {
      if (inputAddress == null || !inputAddress.contains(":")) return false;
      String part[] = inputAddress.split(":");
      String ip = part[0];

      int port = Integer.parseInt(part[1]);
      if (port < 1 || port > 65535) return false;

      if (ip.equalsIgnoreCase("localhost")) return true;

      String octets[] = ip.split("\\.");

      if (octets.length != 4) return false;

      for (String octet : octets) {
        int num = Integer.parseInt(octet);
        if (num < 0 || num > 255) return false;
      }
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  public static void main(String[] args) {

    Scanner sc = new Scanner(System.in);

    int tryEnterRole = 1;
    String role = "";
    while (tryEnterRole <= 3) {
      System.out.println("Enter Your Role \nClient\nServer");
      role = sc.next();
      if (role.equalsIgnoreCase("Client") || role.equalsIgnoreCase("Server")) break;
      else {
        System.out.println("Wrong input ! Please try again");
        tryEnterRole++;
      }
    }
    if (tryEnterRole > 3) {
      System.out.println("Your input are not valid !\nStopping all process\nBy");
      System.exit(0);
    }

    if (role.equalsIgnoreCase("Client")) {
      int tryEnterChatServer = 0;

      while (tryEnterChatServer < 3) {
        try {
          System.out.println("Please enter Chat Server Address");
          String chatServerAddress = sc.next();
          Socket socket = null;
          if (isValidIpAndPort(chatServerAddress)) {
            String parts[] = chatServerAddress.split(":");
            String ip = parts[0];
            int port = Integer.parseInt(parts[1]);
            System.out.println("Entered Chat Address is valid! Trying to connect server!");
            socket = new Socket(ip, port);
            System.out.println("Successfully connected to " + chatServerAddress);

          } else {
            System.out.println("Invalid IP:Port format.");
          }
          if (socket == null || !socket.isConnected())
            throw new Exception("Fail to connect server" + chatServerAddress);
          System.out.println("Please Enter Your UserName");
          String userName = sc.next();
          sc.nextLine();
          Client client = new Client(socket, userName);
          System.out.println("Welcome to chat " + userName);
          client.listenForMessage();
          client.sedMessage();
          break;
        } catch (Exception e) {
          tryEnterChatServer++;
          System.out.println("Connection failed: " + e.getMessage());
          if (tryEnterChatServer < 3) {
            System.out.println(
                "Please try again (" + (3 - tryEnterChatServer) + " attempts left).\n");
          } else {
            System.out.println("Max connection attempts reached. Exiting.");
          }
        }
      }

    } else if (role.equalsIgnoreCase("Server")) {
      try {
        int tryEnterPort = 0;
        ServerSocket serverSocket = null; // Must be initialized to null

        while (tryEnterPort < 3) {
          System.out.println(
              "Enter custom port address, '-1' for any available port, or 'e' for exit:");
          String input = sc.next(); // Read as String to safely catch 'e'

          if (input.equalsIgnoreCase("e")) {
            System.out.println("Exiting...");
            System.exit(0);
          }

          try {
            int uPort = Integer.parseInt(input);

            if (uPort == -1) {
              serverSocket = new ServerSocket(0);
            } else {
              serverSocket = new ServerSocket(uPort);
            }

            System.out.println("Server bound to port: " + serverSocket.getLocalPort());
            break;

          } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number or 'e'.");
          } catch (IOException | IllegalArgumentException e) {

            System.out.println("Could not bind to port: " + e.getMessage());
          }

          tryEnterPort++;
        }

        if (serverSocket == null || !serverSocket.isBound()) {
          System.out.println("Failed to start server after 3 attempts. Exiting.");
          System.exit(0);
        }

        Server server = new Server(serverSocket);
        server.startedServer();

      } catch (Exception e) {
        System.out.println("Unexpected error: " + e.getMessage());
      }

    } else {
      System.out.println("Stopping all process\nBy");
      System.exit(0);
    }
  }
}
