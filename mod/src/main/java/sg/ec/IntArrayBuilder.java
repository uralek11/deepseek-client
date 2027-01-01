package sg.ec;

import java.util.Arrays;

public final class IntArrayBuilder {
   private int[] data = new int[1024];
   private int size;

   public int[] toArray() {
      return Arrays.copyOf(this.data, this.size);
   }

   public void addFloat(float var1) {
      this.addInt(Float.floatToIntBits(var1));
   }

   public void addInt(int var1) {
      if (this.size == this.data.length) {
         this.data = Arrays.copyOf(this.data, this.size * 2);
      }

      this.data[this.size++] = var1;
   }

   public boolean contentEquals(int[] var1) {
      return var1 != null && var1.length == this.size && Arrays.equals(this.data, 0, this.size, var1, 0, var1.length);
   }

   public void addString(String var1) {
      this.addInt(var1.length());

      for (int var2 = 0; var2 < var1.length(); var2++) {
         this.addInt(var1.charAt(var2));
      }
   }

   public void clear() {
      this.size = 0;
   }
}
