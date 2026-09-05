package org.java;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

public class Main {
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
    if (tryEnterRole > 3) {}

    if (role.equalsIgnoreCase("Client")) {
      try {
        Socket socket = new Socket("localhost", 1234);
        System.out.println("Please Enter Your UserName");
        String userName = sc.next();
        sc.nextLine();
        Client client = new Client(socket, userName);
        System.out.println("Welcome to chat " + userName);
        client.listenForMessage();
        client.sedMessage();
      } catch (IOException e) {
        System.out.println(e.getMessage());
      }

    } else if (role.equalsIgnoreCase("Server")) {
      try {
        ServerSocket serverSocket = new ServerSocket(1234);
        Server server = new Server(serverSocket);
        server.startedServer();
      } catch (IOException e) {
        System.out.println(e.getMessage());
      }

    } else {
      System.out.println("Stopping all process]\nBy");
      System.exit(0);
    }
  }
}
