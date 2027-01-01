package sg.ec;

import java.util.ArrayList;
import java.util.List;

public final class MacroPanel {
   private static final String CONSUMABLES = "Расходники";
   private static final float CONTENT_PADDING = 6.0F;
   public static final String[] STRING_TABLE = new String[]{"Все", CONSUMABLES, MacroPanel.POTIONS, MacroPanel.OTHER};
   public static final int ADD_BUTTON_ACTION = -1;
   private static final String PAGE = "page";
   private final float mouseX;
   private static final float TAB_INDICATOR_Y = 47.0F;
   private static final String ADD_PLUS = "+ Добавить";
   private static final String TAB_X = "tab-x";
   private final List<MacroPanel.MacroDrawCommand> draws = new ArrayList<>();
   private float opacity;
   private final float mouseY;
   private static final String NO_MACROS_YET = "Пока нет макросов";
   private static final String POTIONS = "Зелья";
   private final List<MacroPanel.ClickRegion> hits = new ArrayList<>();
   private static final String SERVER_HELPER = "Server Helper";
   private static final String OTHER = "Другое";
   public static final int TAB_ACTION_BASE = -10;
   private static final float SCROLLBAR_WIDTH = 2.0F;
   private final MacroPanel.FloatAnimator floatAnimator;
   private static final float MIN_SCROLL = 0.0F;
   private static final String HOVER_ADD = "hover-add";
   public static final float MAX_PANEL_HEIGHT = 278.0F;
   private static final float HEADER_HEIGHT = 54.0F;
   public static final float PANEL_WIDTH = 312.0F;
   private static final String TAB_WIDTH = "tab-width";
   private static final String BACK = "Назад";
   private static final String CLICK_ADD_BUTTON = "Нажмите на кнопку - \"Добавить\", в правом углу менюшки";
   private static final float SECTION_SPACING = 6.0F;
   private final MacroPanel.TextMeasurer textMeasurer;

   public static MacroPanel.MacroPanelLayout createBaseLayout(float var0, float var1) {
      float var2 = computeScale(var0, var1);
      float var3 = var0 / var2;
      float var4 = var1 / var2;
      float var5 = (var3 - 312.0F) / 2.0F;
      float var6 = Math.min(278.0F, var4 - 24.0F / var2);
      float var7 = (var4 - var6) / 2.0F;
      return new MacroPanel.MacroPanelLayout(List.of(), List.of(), var2, var5, var7, var7 + 54.0F, var6 - 54.0F - 0.0F, 0.0F);
   }

   private MacroPanel(MacroPanel.TextMeasurer var1, float var2, float var3, MacroPanel.FloatAnimator var4) {
      this.opacity = 1.0F;
      this.textMeasurer = var1;
      this.mouseX = var2;
      this.mouseY = var3;
      this.floatAnimator = var4;
   }

   public static MacroPanel.MacroPanelLayout createBaseLayout(
      float var0,
      float var1,
      List<MacroPanel.MacroEntry> var2,
      int var3,
      boolean var4,
      int var5,
      String var6,
      boolean var7,
      float var8,
      float var9,
      float var10,
      MacroPanel.TextMeasurer var11
   ) {
      return createBaseLayout(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, (var0x, var1x, var2x) -> var1x);
   }

   private void createBaseLayout(int var1, float var2, float var3, float var4) {
      this.draws
         .add(new MacroPanel.MacroDrawCommand(MacroPanel.DrawPrimitive.ITEM, var2, var3, var4, var4, 0.0F, "", 0, MacroPanel.InkColor.TEXT, this.opacity, var1));
   }

   private void createBaseLayout(String var1, float var2, float var3, int var4, MacroPanel.InkColor var5, float var6) {
      if (!(var6 <= 0.0F)) {
         if (this.textMeasurer.measureWidth(var1, var4) > var6) {
            while (!var1.isEmpty() && this.textMeasurer.measureWidth(var1 + "…", var4) > var6) {
               var1 = var1.substring(0, var1.length() - 1);
            }

            var1 = var1 + "…";
         }

         this.draws.add(new MacroPanel.MacroDrawCommand(MacroPanel.DrawPrimitive.TEXT, var2, var3, var6, 0.0F, 0.0F, var1, var4, var5, this.opacity, -1));
      }
   }

   public static MacroPanel.MacroPanelLayout createBaseLayout(
      float var0,
      float var1,
      List<MacroPanel.MacroEntry> var2,
      int var3,
      boolean var4,
      int var5,
      String var6,
      boolean var7,
      float var8,
      float var9,
      float var10,
      MacroPanel.TextMeasurer var11,
      MacroPanel.FloatAnimator var12,
      int var13,
      float var14,
      float var15
   ) {
      float var16 = computeScale(var0, var1);
      MacroPanel var17 = new MacroPanel(var11, var9 / var16, var10 / var16, var12);
      return var17.createBaseLayout(var0 / var16, var1 / var16, var16, var2, var3, var4, var5, var6, var7, var8, var13, var14, var15);
   }

   private MacroPanel.MacroPanelLayout createBaseLayout(
      float var1,
      float var2,
      float var3,
      List<MacroPanel.MacroEntry> var4,
      int var5,
      boolean var6,
      int var7,
      String var8,
      boolean var9,
      float var10,
      int var11,
      float var12,
      float var13
   ) {
      MacroPanel.MacroPanelLayout var14 = createBaseLayout(var1 * var3, var2 * var3);
      float var15 = var14.x;
      float var16 = var14.y;
      float var17 = var14.bodyY;
      float var18 = var14.bodyHeight;
      this.drawPanel(var15, var16, 312.0F, var14.height());
      this.createBaseLayout(var15 + 11.0F, var16 + 14.0F, 2.0F, 8.0F, 1.0F, MacroPanel.InkColor.ACCENT, 0.65F);
      this.createBaseLayout(var15 + 15.0F, var16 + 10.0F, 2.0F, 12.0F, 1.0F, MacroPanel.InkColor.ACCENT, 1.0F);
      this.createBaseLayout(var15 + 19.0F, var16 + 12.0F, 2.0F, 10.0F, 1.0F, MacroPanel.InkColor.ACCENT, 0.8F);
      this.createBaseLayout(SERVER_HELPER, var15 + 28.0F, var16 + 10.0F, 20, MacroPanel.InkColor.TEXT, 272.0F);
      float var19 = var15 + 10.0F;
      float var20 = 10.0F;
      float var21 = 18.0F;

      for (int var22 = 0; var22 < STRING_TABLE.length; var22++) {
         String var23 = STRING_TABLE[var22];
         float var24 = this.textMeasurer.measureWidth(var23, 17);
         boolean var25 = this.createBaseLayout(-10 - var22, var19 - 3.0F, var16 + 29.0F, var24 + 6.0F, 19.0F);
         float var26 = this.floatAnimator.animate("tab-hover-" + var22, var25 ? 1.0F : 0.0F, 0.0F);
         float var27 = this.floatAnimator.animate("tab-active-" + var22, var11 == var22 ? 1.0F : 0.0F, var11 == var22 ? 1.0F : 0.0F);
         this.createBaseLayout(var23, var19, var16 + 33.0F, 17, MacroPanel.InkColor.MUTED, var24 + 1.0F);
         this.opacity = var27;
         this.createBaseLayout(var23, var19, var16 + 33.0F, 17, MacroPanel.InkColor.ACCENT, var24 + 1.0F);
         this.opacity = 1.0F;
         if (var11 == var22) {
            var20 = var19 - var15;
            var21 = var24;
         }

         var19 += var24 + 14.0F;
      }

      this.createBaseLayout(
         var15 + this.floatAnimator.animate(TAB_X, var20, var20),
         var16 + TAB_INDICATOR_Y,
         this.floatAnimator.animate(TAB_WIDTH, var21, var21),
         1.5F,
         0.75F,
         MacroPanel.InkColor.ACCENT,
         1.0F
      );
      String var22_2 = var6 ? BACK : ADD_PLUS;
      float var23_2 = this.textMeasurer.measureWidth(var22_2, 17);
      float var24 = var15 + 312.0F - 14.0F - var23_2;
      boolean var25 = this.createBaseLayout(-1, var24 - 4.0F, var16 + 29.0F, var23_2 + 8.0F, 19.0F);
      this.createBaseLayout(
         var24 - 4.0F,
         var16 + 29.0F,
         var23_2 + 8.0F,
         19.0F,
         4.0F,
         MacroPanel.InkColor.ACCENT,
         0.1F + 0.1F * this.floatAnimator.animate(HOVER_ADD, var25 ? 1.0F : 0.0F, 0.0F)
      );
      this.createBaseLayout(var22_2, var24 + 0.5F, var16 + 33.0F, 17, var25 ? MacroPanel.InkColor.TEXT : MacroPanel.InkColor.MUTED, var23_2 + 1.0F);
      List<List<MacroPanel.MacroEntry>> var26_2 = new ArrayList<>();
      float var27 = 0.0F;

      for (int var28_2 = 1; var28_2 <= 3; var28_2++) {
         int var29 = var28_2;
         List<MacroPanel.MacroEntry> var30_2 = var4.stream()
            .filter(var3x -> (var6 || var3x.assigned) && var3x.category == var29 && (var5 == 0 || var5 == var29))
            .toList();
         var26_2.add(var30_2);
         if (!var30_2.isEmpty()) {
            var27 += 20 + (var30_2.size() + 1) / 2 * 30 + 6.0F;
         }
      }

      float var28 = Math.max(0.0F, var27 - 6.0F - var18);
      float var29_2 = Math.clamp(var10, 0.0F, var28);
      this.draws
         .add(
            new MacroPanel.MacroDrawCommand(MacroPanel.DrawPrimitive.CLIP, var15 + 8.0F, var17, 296.0F, var18, 0.0F, "", 0, MacroPanel.InkColor.TEXT, 1.0F, -1)
         );
      this.opacity = var12;
      float var30 = var15 + var13;
      if (var27 == 0.0F) {
         this.createBaseLayout(NO_MACROS_YET, var30 + 10.0F, var17 + 16.0F, 18, MacroPanel.InkColor.TEXT, 292.0F);
         this.createBaseLayout(CLICK_ADD_BUTTON, var30 + 10.0F, var17 + 35.0F, 16, MacroPanel.InkColor.MUTED, 292.0F);
      }

      float var31 = var17 - var29_2;
      float var32 = 142.0F;

      for (int var33_2 = 0; var33_2 < var26_2.size(); var33_2++) {
         List<MacroPanel.MacroEntry> var34 = var26_2.get(var33_2);
         if (!var34.isEmpty()) {
            String var35_2 = STRING_TABLE[var33_2 + 1];
            this.createBaseLayout(var35_2, var30 + 10.0F, var31 + 3.0F, 18, MacroPanel.InkColor.MUTED, 292.0F);
            String var36 = Integer.toString(var34.size());
            float var37 = this.textMeasurer.measureWidth(var36, 18);
            this.createBaseLayout(var36, var30 + 312.0F - 13.0F - var37, var31 + 4.0F, 18, MacroPanel.InkColor.MUTED, var37 + 1.0F);
            float var38 = var30 + 18.0F + this.textMeasurer.measureWidth(var35_2, 18);
            this.createBaseLayout(var38, var31 + 9.0F, var30 + 312.0F - 22.0F - var37 - var38, 0.5F, 0.0F, MacroPanel.InkColor.BORDER, 0.85F);
            var31 += 20.0F;

            for (int var39 = 0; var39 < var34.size(); var39++) {
               MacroPanel.MacroEntry var40 = var34.get(var39);
               float var41 = var30 + 10.0F + var39 % 2 * (var32 + 8.0F);
               float var42 = var31 + var39 / 2 * 30;
               if (!(var42 + 28.0F <= var17) && !(var42 >= var17 + var18)) {
                  float var43 = Math.max(var42, var17);
                  float var44 = Math.min(var42 + 28.0F, var17 + var18) - var43;
                  float var45 = Math.max(var41, var15 + 8.0F);
                  float var46 = Math.min(var41 + var32, var15 + 312.0F - 8.0F) - var45;
                  boolean var47 = this.createBaseLayout(var40.id, var45, var43, Math.max(0.0F, var46), var44);
                  boolean var48 = var7 == var40.id;
                  float var49 = this.floatAnimator.animate("hover-row-" + var40.id, var47 ? 1.0F : 0.0F, 0.0F);
                  float var50 = this.floatAnimator.animate("selected-" + var40.id, var48 ? 1.0F : 0.0F, 0.0F);
                  this.createBaseLayout(var41, var42, var32, 28.0F, 4.0F, MacroPanel.InkColor.ROW, 0.3F);
                  this.createBaseLayout(var41, var42, var32, 28.0F, 4.0F, MacroPanel.InkColor.HOVER, 0.55F * var49);
                  this.createBaseLayout(var41, var42, var32, 28.0F, 4.0F, MacroPanel.InkColor.ACCENT, 0.1F * var50);
                  this.createBaseLayout(var41, var42 + 6.0F, 1.5F, 16.0F, 0.75F, MacroPanel.InkColor.ACCENT, 0.95F * var50);
                  this.createBaseLayout(var40.id, var41 + 6.0F - var49 * 0.5F, var42 + 7.0F - var49 * 0.5F, 13.0F + var49);
                  boolean var51 = var48 && var8 != null;
                  String var52 = var51 ? var8 : (var40.assigned ? var40.key : "+");
                  int var53 = 18;
                  float var54 = Math.min(var51 ? 70.0F : 50.0F, this.textMeasurer.measureWidth(var52, var53));
                  this.createBaseLayout(
                     var52, var41 + var32 - 7.0F - var54, var42 + 8.5F, var53, var51 ? MacroPanel.InkColor.MUTED : MacroPanel.InkColor.MUTED, var54 + 1.0F
                  );
                  this.createBaseLayout(
                     var40.name, var41 + 24.0F, var42 + 8.5F, 18, var48 ? MacroPanel.InkColor.TEXT : MacroPanel.InkColor.MUTED, var32 - var54 - 38.0F
                  );
               }
            }

            var31 += (var34.size() + 1) / 2 * 30 + 6.0F;
         }
      }

      this.opacity = 1.0F;
      this.draws.add(new MacroPanel.MacroDrawCommand(MacroPanel.DrawPrimitive.UNCLIP, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, "", 0, MacroPanel.InkColor.TEXT, 1.0F, -1));
      if (var28 > 0.0F) {
         float var33 = var17 + 2.0F;
         float var34_2 = Math.max(0.0F, var18 - 2.0F - 6.0F);
         float var35 = Math.min(var34_2, Math.max(14.0F, var34_2 * var18 / (var27 - 6.0F)));
         this.createBaseLayout(var15 + 312.0F - 5.0F, var33, 2.0F, var34_2, 1.0F, MacroPanel.InkColor.TRACK, 0.45F);
         this.createBaseLayout(var15 + 312.0F - 5.0F, var33 + (var34_2 - var35) * var29_2 / var28, 2.0F, var35, 1.0F, MacroPanel.InkColor.ACCENT, 0.75F);
      }

      return new MacroPanel.MacroPanelLayout(List.copyOf(this.draws), List.copyOf(this.hits), var3, var15, var16, var17, var18, var28);
   }

   private void createBaseLayout(float var1, float var2, float var3, float var4, float var5, MacroPanel.InkColor var6, float var7) {
      this.draws.add(new MacroPanel.MacroDrawCommand(MacroPanel.DrawPrimitive.RECT, var1, var2, var3, var4, var5, "", 0, var6, var7 * this.opacity, -1));
   }

   public static float computeScale(float var0, float var1) {
      return Math.max(0.01F, Math.min(0.8F, Math.min((var0 - 24.0F) / 312.0F, (var1 - 24.0F) / 246.0F)));
   }

   private boolean createBaseLayout(int var1, float var2, float var3, float var4, float var5) {
      MacroPanel.ClickRegion var6 = new MacroPanel.ClickRegion(var1, var2, var3, var4, var5);
      if (this.opacity >= 0.5F) {
         this.hits.add(var6);
      }

      return var6.contains(this.mouseX, this.mouseY);
   }

   private void drawPanel(float var1, float var2, float var3, float var4) {
      this.createBaseLayout(var1, var2, var3, var4, 9.0F, MacroPanel.InkColor.PANEL, 1.0F);
      this.draws
         .add(
            new MacroPanel.MacroDrawCommand(
               MacroPanel.DrawPrimitive.OUTLINE, var1, var2, var3, var4, 9.0F, "", 0, MacroPanel.InkColor.BORDER, 0.8F * this.opacity, -1
            )
         );
   }

   public static MacroPanel.MacroPanelLayout createBaseLayout(
      float var0,
      float var1,
      List<MacroPanel.MacroEntry> var2,
      int var3,
      boolean var4,
      int var5,
      String var6,
      boolean var7,
      float var8,
      float var9,
      float var10,
      MacroPanel.TextMeasurer var11,
      MacroPanel.FloatAnimator var12
   ) {
      return createBaseLayout(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var3, var12.animate(PAGE, 1.0F, 1.0F), 0.0F);
   }

   public record ClickRegion(int action, float x, float y, float width, float height) {
      public boolean contains(float var1, float var2) {
         return var1 >= this.x && var1 < this.x + this.width && var2 >= this.y && var2 < this.y + this.height;
      }
   }

   public enum DrawPrimitive {
      RECT,
      OUTLINE,
      TEXT,
      ITEM,
      CLIP,
      UNCLIP;
   }

   @FunctionalInterface
   public interface FloatAnimator {
      float animate(String var1, float var2, float var3);
   }

   public enum InkColor {
      PANEL,
      BORDER,
      ROW,
      HOVER,
      TEXT,
      MUTED,
      ACCENT,
      TRACK,
      KNOB;
   }

   public record MacroDrawCommand(
      MacroPanel.DrawPrimitive kind,
      float x,
      float y,
      float width,
      float height,
      float radius,
      String text,
      int fontSize,
      MacroPanel.InkColor ink,
      float opacity,
      int itemId
   ) {
   }

   public record MacroEntry(int id, String name, String key, int category, boolean assigned, boolean wind, boolean wheel) {
   }

   public record MacroPanelLayout(
      List<MacroPanel.MacroDrawCommand> draws, List<MacroPanel.ClickRegion> hits, float scale, float x, float y, float bodyY, float bodyHeight, float maxScroll
   ) {
      public MacroPanel.MacroPanelLayout opening(float var1) {
         return this.withPosition(this.x, this.y + 8.0F * (1.0F - var1) / this.scale);
      }

      public MacroPanel.MacroPanelLayout withPosition(float var1, float var2) {
         float var3 = var1 - this.x;
         float var4 = var2 - this.y;
         return new MacroPanel.MacroPanelLayout(
            this.draws
               .stream()
               .map(
                  var2x -> new MacroPanel.MacroDrawCommand(
                     var2x.kind,
                     var2x.x + var3,
                     var2x.y + var4,
                     var2x.width,
                     var2x.height,
                     var2x.radius,
                     var2x.text,
                     var2x.fontSize,
                     var2x.ink,
                     var2x.opacity,
                     var2x.itemId
                  )
               )
               .toList(),
            this.hits.stream().map(var2x -> new MacroPanel.ClickRegion(var2x.action, var2x.x + var3, var2x.y + var4, var2x.width, var2x.height)).toList(),
            this.scale,
            var1,
            var2,
            this.bodyY + var4,
            this.bodyHeight,
            this.maxScroll
         );
      }

      public float height() {
         return this.bodyY - this.y + this.bodyHeight + 0.0F;
      }
   }

   @FunctionalInterface
   public interface TextMeasurer {
      float measureWidth(String var1, int var2);
   }
}
