package org.java;

import java.io.IOException;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Collections;
import java.util.Enumeration;

public class Server {
  private ServerSocket serverSocket;

  public Server(ServerSocket serverSocket) {
    this.serverSocket = serverSocket;
    startServer();
  }

  private void startServer() {
    try {
      int port = this.serverSocket.getLocalPort();
      System.out.println("=== CHAT SERVER RUNNING ===");
      System.out.println("If the client is on the SAME computer, use: localhost:" + port);
      System.out.println("If the client is on a DIFFERENT computer (same Wi-Fi), try these IPs:");

      Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
      for (NetworkInterface netint : Collections.list(interfaces)) {
        if (netint.isLoopback() || !netint.isUp()) continue;

        Enumeration<InetAddress> addresses = netint.getInetAddresses();
        for (InetAddress addr : Collections.list(addresses)) {
          if (addr.getHostAddress().contains(":")) continue;

          System.out.println("👉 " + addr.getHostAddress() + ":" + port);
        }
      }
      System.out.println("===========================");
    } catch (Exception e) {
      System.out.println(e.getMessage());
      closeServer();
    }
  }

  public void startedServer() {
    try {
      while (!serverSocket.isClosed()) {
        Socket socket = serverSocket.accept();
        System.out.println("A new client is Connected");

        ClientHandler clientHandler = new ClientHandler(socket);

        Thread thread = new Thread(clientHandler);
        thread.start();
      }
    } catch (IOException e) {
      System.out.println(e.getMessage());
      closeServer();
    }
  }

  public void closeServer() {
    try {
      if (serverSocket != null) serverSocket.close();
    } catch (IOException e) {
      System.out.println(e.getMessage());
    }
  }
}
