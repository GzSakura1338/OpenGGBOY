package me.ggboy.auth;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import lombok.Generated;
public class SocketBroadcaster {
   private Socket socket;
   private PrintWriter primaryWriter;
   private Socket secondarySocket;
   private PrintWriter secondaryWriter;
   private Socket tertiarySocket;
   private PrintWriter tertiaryWriter;

   public void broadcast(String s) throws IOException {
      this.primaryWriter.println(s);
      this.secondaryWriter.println(s);
      this.tertiaryWriter.println(s);
   }

   @Generated
   public Socket getTertiarySocket() {
      return this.tertiarySocket;
   }

   @Generated
   public PrintWriter getTertiaryWriter() {
      return this.tertiaryWriter;
   }

   @Generated
   public PrintWriter getPrimaryWriter() {
      return this.primaryWriter;
   }

   @Generated
   public Socket getSocket() {
      return this.socket;
   }

   public void connect(String s, int i) throws IOException {
      this.socket = new Socket(s, i);
      this.primaryWriter = new PrintWriter(this.socket.getOutputStream(), true);
      this.secondarySocket = new Socket(s, i + 1);
      this.secondaryWriter = new PrintWriter(this.secondarySocket.getOutputStream(), true);
      this.tertiarySocket = new Socket(s, i + 2);
      this.tertiaryWriter = new PrintWriter(this.tertiarySocket.getOutputStream(), true);
   }

   @Generated
   public Socket getSecondarySocket() {
      return this.secondarySocket;
   }

   @Generated
   public PrintWriter getSecondaryWriter() {
      return this.secondaryWriter;
   }

   public void close() throws IOException {
      this.primaryWriter.close();
      this.socket.close();
   }
}
