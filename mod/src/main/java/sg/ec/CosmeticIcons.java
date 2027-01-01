package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class CosmeticIcons {
   private static final String UE009 = "\ue009";
   public static final String ICON_SEARCH = "\ue005";
   private static final String UE001 = "\ue001";
   private static final String UE002 = "\ue002";
   public static final String ICON_E001 = "\ue001";
   public static final String ICON_E004 = "\ue004";
   public static final String ICON_FAVORITE = "\ue006";
   public static final String ICON_E002 = "\ue002";
   public static final String ICON_SETTINGS = "\ue008";
   private static final String UE003 = "\ue003";
   public static final String ICON_SWORD = "\ue009";
   public static final String ICON_HAT = "\ue003";
   public static final String ICON_CHECK = "\ue007";
   private static final String UE00A = "\ue00a";
   public static final String ICON_CAPE = "\ue00a";
   public static final String ICON_ALL = "\ue000";
   private static final String UE004 = "\ue004";

   private CosmeticIcons() {
   }

   public static void drawIcon(GuiGraphicsExtractor var0, String var1, float var2, float var3, int var4, int var5) {
      FontManager.cosmeticIcons[var4].drawComponent(var0, var1, var2, var3, var5);
   }

   public static String drawIcon(CosmeticCategory var0) {
      return switch (var0) {
         case WINGS -> UE001;
         case BODYWEAR -> UE002;
         case CAPE -> UE00A;
         case HAT -> UE003;
         case PET -> UE004;
         case SWORD -> UE009;
      };
   }
}
