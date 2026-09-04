package org.java;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
  private ServerSocket serverSocket;

  public Server(ServerSocket serverSocket) {
    this.serverSocket = serverSocket;
    System.out.println("Server is active");
  }

  public void startServer() {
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
