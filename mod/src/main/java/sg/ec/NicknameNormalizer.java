package sg.ec;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;

public final class NicknameNormalizer {
   private static final String AECOPXYK = "aecopxyk";
   private static final String AESORHOOK = "аесорхук";

   public static String normalizeComponent(Component var0) {
      return var0 == null ? "" : normalize(StringUtil.stripColor(var0.getString()));
   }

   private NicknameNormalizer() {
   }

   public static String normalize(String var0) {
      if (var0 == null) {
         return "";
      }

      String var1 = var0.toLowerCase(Locale.ROOT);
      StringBuilder var2 = new StringBuilder(var1.length());

      for (int var3 = 0; var3 < var1.length(); var3++) {
         char var4 = var1.charAt(var3);
         int var5 = AECOPXYK.indexOf(var4);
         var2.append(var5 < 0 ? var4 : AESORHOOK.charAt(var5));
      }

      return var2.toString();
   }
}
