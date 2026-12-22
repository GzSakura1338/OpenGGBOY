package me.ggboy.managers;
public class TaskThread extends Thread {
   private final Runnable task;

   public TaskThread(Runnable task) {
      this.task = task;
   }

   public void run() {
      this.task.run();
   }
}
