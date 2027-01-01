package sg.ec;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public final class ChatNameHighlighter {
   private static List<String> getPartyMemberNames() {
      DeepSeekClient var0 = DeepSeekClient.getInstance();
      if (var0 != null && var0.getPartyManager() != null) {
         PartyManager var1 = var0.getPartyManager();
         return var1.isAvailable() && var1.isInParty()
            ? var1.getMembers()
               .stream()
               .map(PartyManager.PartyMember::name)
               .filter(var0x -> var0x != null && !var0x.isBlank())
               .distinct()
               .sorted(Comparator.comparingInt(String::length).reversed())
               .toList()
            : List.of();
      } else {
         return List.of();
      }
   }

   public static String replaceNameInText(String var0, String var1) {
      if (var0 != null && !var0.isEmpty()) {
         String var2 = getProtectionName();
         if (var1 != null && !var1.isEmpty() && var2 != null && !var2.isEmpty()) {
            String var3 = RankGlyphLookup.normalizeText(var0);
            String var4 = RankGlyphLookup.normalizeText(var1);
            if (!var3.contains(var4)) {
               return var0;
            }

            StringBuilder var5 = new StringBuilder();
            int var6 = 0;

            int var7;
            while ((var7 = var3.indexOf(var4, var6)) != -1) {
               var5.append(var0, var6, var7);
               var5.append(var2);
               var6 = var7 + var4.length();
            }

            var5.append(var0, var6, var0.length());
            return var5.toString();
         } else {
            return var0;
         }
      } else {
         return var0;
      }
   }

   private static Style replaceNameInText(List<ChatNameHighlighter.StyledTextSpan> var0, int var1) {
      int var2 = 0;

      for (ChatNameHighlighter.StyledTextSpan var4 : var0) {
         int var5 = var2 + var4.text.length();
         if (var1 < var5) {
            return var4.style;
         }

         var2 = var5;
      }

      return var0.isEmpty() ? Style.EMPTY : var0.get(var0.size() - 1).style;
   }

   private ChatNameHighlighter() {
   }

   public static String highlightText(String var0) {
      if (var0 != null && !var0.isEmpty() && getProtectionName() != null) {
         String var1 = replaceNameInText(var0, getPlayerName());

         for (String var3 : getPartyMemberNames()) {
            var1 = replaceNameInText(var1, var3);
         }

         return var1;
      } else {
         return var0;
      }
   }

   public static Component replaceNameInText(Component var0, String var1) {
      if (var0 == null) {
         return null;
      }

      String var2 = getProtectionName();
      if (var1 != null && !var1.isEmpty() && var2 != null && !var2.isEmpty()) {
         String var3 = var0.getString();
         String var4 = RankGlyphLookup.normalizeText(var3);
         String var5 = RankGlyphLookup.normalizeText(var1);
         if (!var4.contains(var5)) {
            return var0;
         }

         List<ChatNameHighlighter.StyledTextSpan> var6 = collectSegments(var0);
         if (var6.isEmpty()) {
            return var0;
         }

         MutableComponent var7 = Component.empty();
         int var8 = 0;

         int var9;
         while ((var9 = var4.indexOf(var5, var8)) != -1) {
            collectSegments(var7, var6, var8, var9);
            var7.append(Component.literal(var2).setStyle(replaceNameInText(var6, var9)));
            var8 = var9 + var5.length();
         }

         collectSegments(var7, var6, var8, var3.length());
         return var7;
      } else {
         return var0;
      }
   }

   private static List<ChatNameHighlighter.StyledTextSpan> collectSegments(Component var0) {
      List<ChatNameHighlighter.StyledTextSpan> var1 = new ArrayList<>();
      var0.visit((var1x, var2) -> {
         if (!var2.isEmpty()) {
            var1.add(new ChatNameHighlighter.StyledTextSpan(var2, var1x));
         }

         return Optional.empty();
      }, Style.EMPTY);
      return var1;
   }

   public static Component replaceNameInText(Component var0) {
      if (var0 != null && getProtectionName() != null) {
         Component var1 = replaceNameInText(var0, getPlayerName());

         for (String var3 : getPartyMemberNames()) {
            var1 = replaceNameInText(var1, var3);
         }

         return var1;
      } else {
         return var0;
      }
   }

   private static String getPlayerName() {
      Minecraft var0 = Minecraft.getInstance();
      return var0 != null && var0.getUser() != null ? var0.getUser().getName() : null;
   }

   private static NameProtect replaceNameInText() {
      DeepSeekClient var0 = DeepSeekClient.getInstance();
      if (var0 == null) {
         return null;
      }

      ModuleManager var1 = var0.getModuleManager();
      return var1 == null ? null : var1.getModuleByName(NameProtect.class);
   }

   private static void collectSegments(MutableComponent var0, List<ChatNameHighlighter.StyledTextSpan> var1, int var2, int var3) {
      if (var2 < var3) {
         int var4 = 0;

         for (ChatNameHighlighter.StyledTextSpan var6 : var1) {
            int var7 = var4 + var6.text.length();
            if (var7 <= var2) {
               var4 = var7;
            } else {
               if (var4 >= var3) {
                  break;
               }

               int var8 = Math.max(0, var2 - var4);
               int var9 = Math.min(var6.text.length(), var3 - var4);
               if (var8 < var9) {
                  var0.append(Component.literal(var6.text.substring(var8, var9)).setStyle(var6.style));
               }

               var4 = var7;
            }
         }
      }
   }

   private static String getProtectionName() {
      NameProtect var0 = replaceNameInText();
      if (var0 != null && var0.isEnabled()) {
         String var1 = var0.getReplacementName();
         return var1.isEmpty() ? null : var1;
      } else {
         return null;
      }
   }

   private record StyledTextSpan(String text, Style style) {
   }
}
