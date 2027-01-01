package sg.ec;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public class ChatUtil implements MinecraftAccess {
   private static final String CHAT_PREFIX = "DeepSeek Client ⇒";
   private static final String DEEPSEEK_ARROW = "DeepSeek Client ⇒";

   private static void sendPrefixedMessage(String var0, Object var1, Object... var2) {
      MutableComponent var3 = createGradientPrefix(var0).append(Component.literal(" "));
      if (var1 instanceof Component var4) {
         var3.append(var4);
      } else {
         String var5 = var2.length > 0 ? String.format(var1.toString(), var2) : var1.toString();
         var3.append(Component.literal(var5).setStyle(Style.EMPTY.withColor(ColorUtil.rgb(255, 255, 255))));
      }

      mc.gui.hud.getChat().addClientSystemMessage(var3);
   }

   private static MutableComponent createGradientPrefix(String var0) {
      int var1 = ColorUtil.rgb(255, 255, 255);
      int var2 = ColorUtil.parseHex(var1, 0.25F);
      MutableComponent var3 = Component.literal("");
      int var4 = 0;

      for (int var5 = var0.length(); var4 < var5; var4++) {
         char var6 = var0.charAt(var4);
         if (var6 == 8658) {
            var3.append(Component.literal(String.valueOf(var6)).setStyle(Style.EMPTY.withColor(ColorUtil.rgb(135, 135, 135))));
         } else {
            float var7 = (float)var4 / (var5 - 1);
            var3.append(Component.literal(String.valueOf(var6)).setStyle(Style.EMPTY.withColor(ColorUtil.rgb(var1, var2, var7) & 16777215).withBold(true)));
         }
      }

      return var3;
   }

   public static void createGradientPrefix(Object var0, Object... var1) {
      sendPrefixedMessage("[IRC]", var0, var1);
   }

   public static void sendPrefixedMessage(Object var0, Object... var1) {
      sendPrefixedMessage(DEEPSEEK_ARROW, var0, var1);
   }
}
