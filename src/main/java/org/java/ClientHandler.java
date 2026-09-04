package org.java;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;

public class ClientHandler implements Runnable {
  public static ArrayList<ClientHandler> clientHandlers = new ArrayList<>();
  private Socket socket;
  private BufferedWriter bufferedWriter;
  private BufferedReader bufferedReader;
  private String clientUserName;

  public ClientHandler(Socket socket) {
    try {
      this.socket = socket;
      this.bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
      this.bufferedWriter = new BufferedWriter((new OutputStreamWriter(socket.getOutputStream())));
      this.clientUserName = bufferedReader.readLine();
      clientHandlers.add(this);
      broadcastClientMessage("Server : " + clientUserName + " has enter in Chat !");

    } catch (IOException e) {
      System.out.println("Error for user : " + this.clientUserName + " : " + e.getMessage());
      closeEveryThing(socket, bufferedWriter, bufferedReader);
    }
  }

  private void closeEveryThing(
      Socket socket, BufferedWriter bufferedWriter, BufferedReader bufferedReader) {

    try {
      if (this.socket != null || !socket.isClosed()) socket.close();
      if (bufferedWriter != null) bufferedWriter.close();
      if (bufferedReader != null) bufferedReader.close();
      leftClientProcess();
    } catch (IOException e) {
      System.out.println("Error for user : " + this.clientUserName + " : " + e.getMessage());
    }
  }

  private void broadcastClientMessage(String message) {
    for (ClientHandler clientHandler : clientHandlers) {
      try {
        if (!clientHandler.clientUserName.equals(clientUserName)) {
          clientHandler.bufferedWriter.write(message);
          clientHandler.bufferedWriter.newLine();
          clientHandler.bufferedWriter.flush();
        }
      } catch (IOException e) {
        System.out.println("Error for user : " + this.clientUserName + " : " + e.getMessage());
        closeEveryThing(socket, bufferedWriter, bufferedReader);
      }
    }
  }

  public void leftClientProcess() {
    clientHandlers.remove(this);
    broadcastClientMessage("Server : " + clientUserName + " has left the chat ");
  }

  @Override
  public void run() {
    String messageFromClient;

    while (socket.isConnected()) {
      try {

        messageFromClient = bufferedReader.readLine();
        broadcastClientMessage(messageFromClient);
      } catch (IOException e) {
        System.out.println("Error for user : " + this.clientUserName + " : " + e.getMessage());
        closeEveryThing(socket, this.bufferedWriter, this.bufferedReader);
        break;
      }
    }
  }
}
