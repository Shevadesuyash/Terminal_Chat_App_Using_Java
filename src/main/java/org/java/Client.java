package org.java;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class Client {
  private Socket socket;
  private BufferedWriter bufferedWriter;
  private BufferedReader bufferedReader;
  private String userName;

  public Client(Socket socket, String userName) {
    try {
      this.socket = socket;
      this.userName = userName;
      this.bufferedWriter = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
      this.bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    } catch (IOException e) {
      System.out.println(e.getMessage());
    }
  }

  public void sedMessage() {
    try {
      bufferedWriter.write(userName);
      bufferedWriter.newLine();
      bufferedWriter.flush();

      Scanner sc = new Scanner(System.in);

      while (socket.isConnected()) {
        String messageToSend = sc.nextLine();
        if (messageToSend.isBlank() || messageToSend.isEmpty()) continue;
        bufferedWriter.write(userName + " : " + messageToSend);
        bufferedWriter.newLine();
        bufferedWriter.flush();
      }

    } catch (IOException e) {
      System.out.println(e.getMessage());
    }
  }

  public void listenForMessage() {
    new Thread(
            new Runnable() {
              @Override
              public void run() {
                String msgFromGroupChat;

                while (socket.isConnected()) {
                  try {
                    msgFromGroupChat = bufferedReader.readLine();
                    if (msgFromGroupChat.equals("\\exit")) System.exit(0);
                    System.out.println(msgFromGroupChat);
                  } catch (IOException e) {
                    System.out.println(e.getMessage());
                    closeEveryThings(socket, bufferedReader, bufferedWriter);
                    break;
                  }
                }
              }
            })
        .start();
  }

  private void closeEveryThings(
      Socket socket, BufferedReader bufferedReader, BufferedWriter bufferedWriter) {
    try {
      if (socket != null) socket.close();
      if (bufferedWriter != null) bufferedWriter.close();
      if (bufferedReader != null) bufferedReader.close();
    } catch (IOException e) {
      System.out.println(e.getMessage());
    }
  }
}
