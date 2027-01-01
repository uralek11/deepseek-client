package sg.ec;

public class Stopwatch {
   private long startTime;
   private final long initTime = System.currentTimeMillis();

   public boolean hasElapsedMs(double var1) {
      return this.getElapsed() >= var1;
   }

   public boolean hasPassedSinceCreation() {
      return this.initTime < System.currentTimeMillis();
   }

   public boolean hasElapsed(long var1) {
      return this.getElapsed() >= var1;
   }

   public void reset() {
      this.startTime = System.currentTimeMillis();
   }

   public Stopwatch() {
      this.reset();
   }

   public void setStartTime(long var1) {
      this.startTime = var1;
   }

   public long getElapsed() {
      return System.currentTimeMillis() - this.startTime;
   }

   public boolean hasElapsedMs(long var1, boolean var3) {
      boolean var4 = this.getElapsed() >= var1;
      if (var4 && var3) {
         this.reset();
      }

      return var4;
   }
}
