package sg.ec;


public enum NotificationType {
   SUCCESS("T", -16711936),
   WARNING("V", -23296),
   ERROR("U", -65536);

   private final String symbol;
   private final int color;

   NotificationType(String var3, int var4) {
      this.symbol = var3;
      this.color = var4;
   }

   public String getSymbol() {
      return this.symbol;
   }

   public int getColor() {
      return this.color;
   }
}
