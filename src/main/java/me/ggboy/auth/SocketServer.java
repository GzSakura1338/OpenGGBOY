package me.ggboy.auth;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Objects;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.managers.MainThreadTasks;
import me.ggboy.mixins.accessors.MouseAccessor;
import me.ggboy.modules.Module;
import me.ggboy.modules.misc.SydneyRobotics;
import net.minecraft.client.network.ClientPlayerEntity;
public class SocketServer {
   private ServerSocket serverSocket;
   private Socket socket;
   private BufferedReader reader;

   public void close() throws IOException {
      this.reader.close();
      this.socket.close();
      this.serverSocket.close();
   }

   public void listen(int i) throws IOException {
      this.serverSocket = new ServerSocket(i);
      this.socket = this.serverSocket.accept();
      this.reader = new BufferedReader(new InputStreamReader(this.socket.getInputStream()));

      String s;
      while ((s = this.reader.readLine()) != null) {
         String[] strings = s.split(";");
         if (Objects.equals("module".toUpperCase(), strings[0].toUpperCase()) && strings.length == 3) {
            Module module2 = GGBoyClient.moduleManager.getModuleByName(strings[1]);
            if (module2 != null) {
               MainThreadTasks mainThreadTasks = GGBoyClient.mainThreadTasks;
               Runnable task = () -> module2.setEnabled(Boolean.parseBoolean(strings[2]));
               mainThreadTasks.enqueue(task);
            }
         }

         if (Objects.equals("update".toUpperCase(), strings[0].toUpperCase()) && strings.length == 2) {
            ((SydneyRobotics)GGBoyClient.moduleManager.getModule(SydneyRobotics.class)).setTargetName(strings[1]);
         }

         if (Objects.equals("key".toUpperCase(), strings[0].toUpperCase()) && strings.length == 5 && MinecraftAccess.mc.keyboard != null) {
            GGBoyClient.mainThreadTasks
               .enqueue(
                  () -> MinecraftAccess.mc
                     .keyboard
                     .onKey(
                        MinecraftAccess.mc.getWindow().getHandle(),
                        Integer.parseInt(strings[1]),
                        Integer.parseInt(strings[2]),
                        Integer.parseInt(strings[3]),
                        Integer.parseInt(strings[4])
                     )
               );
         }

         if (Objects.equals("mouse".toUpperCase(), strings[0].toUpperCase()) && strings.length == 4 && MinecraftAccess.mc.mouse != null) {
            GGBoyClient.mainThreadTasks
               .enqueue(
                  () -> ((MouseAccessor)MinecraftAccess.mc.mouse)
                     .invokeOnMouseButton(
                        MinecraftAccess.mc.getWindow().getHandle(), Integer.parseInt(strings[1]), Integer.parseInt(strings[2]), Integer.parseInt(strings[3])
                     )
               );
         }

         if (Objects.equals("yaw".toUpperCase(), strings[0].toUpperCase()) && strings.length == 2 && MinecraftAccess.mc.player != null) {
            MinecraftAccess.mc.player.setYaw(Float.parseFloat(strings[1]));
         }

         if (Objects.equals("pitch".toUpperCase(), strings[0].toUpperCase()) && strings.length == 2 && MinecraftAccess.mc.player != null) {
            ClientPlayerEntity player = MinecraftAccess.mc.player;
            float f = Float.parseFloat(strings[1]);
            player.setPitch(f);
         }

         Class<SydneyRobotics> classValue = SydneyRobotics.class;
         if (!((SydneyRobotics)GGBoyClient.moduleManager.getModule(classValue)).isEnabled()) {
            this.close();
            break;
         }
      }
   }

   @Generated
   public ServerSocket getServerSocket() {
      return this.serverSocket;
   }

   @Generated
   public Socket getSocket() {
      return this.socket;
   }

   @Generated
   public BufferedReader getReader() {
      return this.reader;
   }
}
