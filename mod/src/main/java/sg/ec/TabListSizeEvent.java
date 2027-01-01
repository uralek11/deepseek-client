package sg.ec;

public class TabListSizeEvent extends Event {
   private int size;

   public int getSize() {
      return this.size;
   }

   public TabListSizeEvent(int var1) {
      this.size = var1;
   }

   public void setSize(int var1) {
      this.size = var1;
   }
}
