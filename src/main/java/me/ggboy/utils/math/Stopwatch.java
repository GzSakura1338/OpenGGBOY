package me.ggboy.utils.math;
public class Stopwatch {
   private long startNanos = -1L;

   public Stopwatch() {
      this.reset();
   }

   public boolean hasElapsed(long l) {
      return this.hasElapsedNanos(this.millisToNanos(l));
   }

   public void setElapsedMillis(long l) {
      this.startNanos = System.nanoTime() - this.millisToNanos(l);
   }

   public boolean hasElapsedNanos(long l) {
      return System.nanoTime() - this.startNanos >= l;
   }

   public boolean hasElapsedTicks(int i) {
      return this.hasElapsed(i * 50L);
   }

   public boolean hasElapsedMillis(double d) {
      return this.hasElapsed((long)d);
   }

   public boolean hasPassed(long l) {
      return this.hasElapsed(l);
   }

   public boolean hasElapsedSeconds(double d) {
      return this.hasElapsedDouble(d * 1000.0);
   }

   public long millisToNanos(long l) {
      return l * 1000000L;
   }

   public long nanosToMillis(long l) {
      return l / 1000000L;
   }

   public long getElapsedMillis() {
      return this.nanosToMillis(System.nanoTime() - this.startNanos);
   }

   public Stopwatch reset() {
      this.startNanos = System.nanoTime();
      return this;
   }

   public boolean hasElapsedDouble(double d) {
      return this.hasElapsed((long)d);
   }

   public boolean hasTicksPassed(int i) {
      return this.hasElapsed(i * 50L);
   }
}
