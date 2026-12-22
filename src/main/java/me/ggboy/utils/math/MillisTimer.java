package me.ggboy.utils.math;
public class MillisTimer {
   private long lastTime = System.currentTimeMillis();

   public long getElapsedMs() {
      return System.currentTimeMillis() - this.lastTime;
   }

   public boolean hasElapsed(Number number) {
      return System.currentTimeMillis() - this.lastTime >= number.longValue();
   }

   public void reset() {
      this.lastTime = System.currentTimeMillis();
   }
}
