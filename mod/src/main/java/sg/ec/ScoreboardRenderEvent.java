package sg.ec;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.scores.Objective;

public class ScoreboardRenderEvent extends CancellableEvent {
   private final Objective objective;
   private final List<ScoreboardRenderEvent.ScoreboardLine> lines;
   private Component title;

   public void replaceTitleText(String var1, Component var2) {
      this.title = ScoreboardRenderEvent.ScoreboardLine.withReplacedText(this.title, var1, var2);
   }

   public Component getTitle() {
      return this.title;
   }

   public void replaceTitleText(String var1, String var2) {
      this.replaceTitleText(var1, Component.literal(var2));
   }

   public List<ScoreboardRenderEvent.ScoreboardLine> getLines() {
      return this.lines;
   }

   public void replaceTitleText(Component var1) {
      this.title = var1;
   }

   public Objective getObjective() {
      return this.objective;
   }

   public ScoreboardRenderEvent(Objective var1, Component var2, List<ScoreboardRenderEvent.ScoreboardLine> var3) {
      this.objective = var1;
      this.title = var2;
      this.lines = new ArrayList<>(var3);
   }

   public String getTitleText() {
      return this.title.getString();
   }

   public static class ScoreboardLine {
      private Component name;
      private Component text;

      public void replaceText(String var1, Component var2, String var3) {
         this.name = withReplacedText(this.name, var1, var2, var3);
      }

      static MutableComponent withReplacedText(Component var0, String var1, Component var2, String var3) {
         String var4 = var0.getString();
         int var5 = var4.indexOf(var1);
         if (var5 == -1) {
            return var0.copy();
         }

         int var6 = var5 + var1.length();
         int var7 = var3 == null ? var4.length() : var4.indexOf(var3, var6);
         if (var7 == -1) {
            var7 = var4.length();
         }

         List<ScoreboardRenderEvent.ScoreboardTextSpan> var8 = splitIntoSpans(var0);
         MutableComponent var9 = Component.empty();
         int var10 = 0;
         Style var11 = Style.EMPTY;
         boolean var12 = false;

         for (ScoreboardRenderEvent.ScoreboardTextSpan var14 : var8) {
            int var15 = var10 + var14.text.length();
            if (var15 > var6) {
               if (var10 < var6) {
                  int var16 = var6 - var10;
                  if (var16 > 0) {
                     var9.append(Component.literal(var14.text.substring(0, var16)).setStyle(var14.style));
                  }

                  var11 = var14.style;
                  var12 = true;
               } else {
                  var11 = var14.style;
                  var12 = true;
               }
               break;
            }

            var9.append(Component.literal(var14.text).setStyle(var14.style));
            var10 = var15;
         }

         if (!var12 && !var8.isEmpty()) {
            var11 = var8.get(var8.size() - 1).style;
         }

         MutableComponent var13 = var2.copy();
         if (var13.getStyle().isEmpty()) {
            var13.setStyle(var11);
         }

         var9.append(var13);
         appendSpans(var9, var8, var7, var4.length());
         return var9;
      }

      static MutableComponent withReplacedText(Component var0, String var1, Component var2) {
         return withReplacedText(var0, var1, var2, null);
      }

      public ScoreboardLine(Component var1, Component var2) {
         this.name = var1;
         this.text = var2;
      }

      private static List<ScoreboardRenderEvent.ScoreboardTextSpan> splitIntoSpans(Component var0) {
         List<ScoreboardRenderEvent.ScoreboardTextSpan> var1 = new ArrayList<>();
         var0.visit((var1x, var2) -> {
            if (!var2.isEmpty()) {
               var1.add(new ScoreboardRenderEvent.ScoreboardTextSpan(var2, var1x));
            }

            return Optional.empty();
         }, Style.EMPTY);
         return var1;
      }

      public void replaceText(String var1, String var2) {
         this.replaceText(var1, Component.literal(var2));
      }

      public ScoreboardLine(Component var1) {
         this(var1, Component.empty());
      }

      public void replaceText(String var1, String var2, String var3) {
         this.replaceText(var1, Component.literal(var2), var3);
      }

      public void replaceText(String var1, Component var2) {
         this.name = withReplacedText(this.name, var1, var2);
      }

      public Component getName() {
         return this.name;
      }

      private static void appendSpans(MutableComponent var0, List<ScoreboardRenderEvent.ScoreboardTextSpan> var1, int var2, int var3) {
         if (var2 < var3) {
            int var4 = 0;

            for (ScoreboardRenderEvent.ScoreboardTextSpan var6 : var1) {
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

      public void setName(Component var1) {
         this.name = var1;
      }

      public String getNameText() {
         return this.name.getString();
      }

      public Component getText() {
         return this.text;
      }

      public void setText(Component var1) {
         this.text = var1;
      }
   }

   private record ScoreboardTextSpan(String text, Style style) {
   }
}
