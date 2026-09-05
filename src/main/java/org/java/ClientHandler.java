package org.java;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;

public class ClientHandler implements Runnable {
  public static ArrayList<ClientHandler> clientHandlers = new ArrayList<>();
  private final String helpMessage =
      "Enter '\\help' for help. \nEnter '\\exit' to left the chat.\nDon't use \\ in chat message other wise message will not send";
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
      System.out.println(clientUserName + " has enter in Chat !");
      broadcastMessageToIndividualClient(helpMessage, this.clientUserName);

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

      if (!clientHandler.clientUserName.equals(clientUserName)) {
        broadcastMessage(clientHandler, message);
      }
    }
  }

  private void broadcastMessage(ClientHandler clientHandler, String message) {
    try {
      clientHandler.bufferedWriter.write(message);
      clientHandler.bufferedWriter.newLine();
      clientHandler.bufferedWriter.flush();
    } catch (IOException e) {
      System.out.println("Error for user : " + this.clientUserName + " : " + e.getMessage());
      closeEveryThing(socket, bufferedWriter, bufferedReader);
    }
  }

  private void broadcastMessageToIndividualClient(String message, String clientUserName) {
    if (this.clientUserName.equalsIgnoreCase(clientUserName)) {
      broadcastMessage(this, message);
    } else {

      for (ClientHandler clientHandler : clientHandlers) {

        if (clientHandler.clientUserName.equals(clientUserName)) {
          broadcastMessage(clientHandler, message);
        }
      }
    }
  }

  public void leftClientProcess() {
    clientHandlers.remove(this);
    broadcastClientMessage("Server : " + clientUserName + " has left the chat ");
    System.out.println(clientUserName + " has left the chat ");
  }

  @Override
  public void run() {
    String messageFromClient;

    while (socket.isConnected()) {
      try {

        messageFromClient = bufferedReader.readLine();
        if (isMessageActivities(messageFromClient)) continue;
        broadcastClientMessage(messageFromClient);
      } catch (IOException e) {
        System.out.println("Error for user : " + this.clientUserName + " : " + e.getMessage());
        closeEveryThing(socket, this.bufferedWriter, this.bufferedReader);
        break;
      }
    }
  }

  private boolean isMessageActivities(String message) {

    if (!message.contains("\\")) return false;
    if (message.contains("\\exit")) {
      broadcastMessageToIndividualClient("\\exit", this.clientUserName);
      // closeEveryThing(this.socket, this.bufferedWriter, this.bufferedReader);
    } else if (message.contains("\\help")) {
      broadcastMessageToIndividualClient(helpMessage, this.clientUserName);
    } else {
      broadcastMessageToIndividualClient(helpMessage, this.clientUserName);
    }
    return true;
  }
}
