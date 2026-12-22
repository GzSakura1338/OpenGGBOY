package me.ggboy.utils.math;
public class FastLatencyTimer {
   private long lastResetMs = System.currentTimeMillis();

   public void clear() {
      this.lastResetMs = 0L;
   }

   public boolean hasPassed(long l) {
      return this.lastResetMs == 0L ? true : System.currentTimeMillis() - this.lastResetMs >= l;
   }

   public void reset() {
      this.lastResetMs = System.currentTimeMillis();
   }
}
