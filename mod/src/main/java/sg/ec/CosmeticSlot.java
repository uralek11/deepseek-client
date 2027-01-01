package sg.ec;

public enum CosmeticSlot {
   FREE,
   BODY,
   HEAD,
   ABOVE_HEAD,
   RIGHT_ARM,
   LEFT_ARM,
   RIGHT_LEG,
   LEFT_LEG;

   public static CosmeticSlot fromOrdinal(int var0) {
      return var0 >= 0 && var0 < values().length ? values()[var0] : BODY;
   }
}
