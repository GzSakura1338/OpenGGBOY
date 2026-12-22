package me.ggboy.managers;

import java.util.ArrayList;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
public class MainThreadTasks implements MinecraftAccess {
   private final ArrayList<Runnable> tasks = new ArrayList<>();

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (!this.tasks.isEmpty()) {
         ((Runnable)this.tasks.getFirst()).run();
         this.tasks.removeFirst();
      }
   }

   public MainThreadTasks() {
      GGBoyClient.EVENT_BUS.subscribe(this);
   }

   public void enqueue(Runnable task) {
      this.tasks.add(task);
   }
}
