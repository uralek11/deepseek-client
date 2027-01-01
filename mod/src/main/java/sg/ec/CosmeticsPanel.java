package sg.ec;

import java.util.EnumMap;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class CosmeticsPanel {
   private float positionY;
   private final EnumMap<CosmeticCategory, Animation> enumMap;
   private static final String OTHER = "ПРОЧЕЕ";
   private static final String CAPES = "Плащи";
   private static final String PETS = "Питомцы";
   private float width;
   private static final String ON_BACK = "На спину";
   private final EnumMap<CosmeticCategory, Animation> enumMap2 = new EnumMap<>(CosmeticCategory.class);
   private static final String ON_HEAD = "На голову";
   private static final String WINGS_LABEL = "Крылья";
   private static final String COSMETICS = "КОСМЕТИКА";
   private float positionX;
   private static final String SWORDS = "Мечи";

   public void setBounds(float var1, float var2, float var3) {
      this.positionX = var1;
      this.positionY = var2;
      this.width = var3;
   }

   private boolean isRowHovered(float var1, float var2, float var3) {
      return HoverUtil.isHovered(var1, var2, this.positionX + 6.0F, var3, this.width - 12.0F, 21.0F);
   }

   public CosmeticsPanel() {
      this.enumMap = new EnumMap<>(CosmeticCategory.class);

      for (CosmeticCategory var4 : CosmeticCategory.values()) {
         this.enumMap2.put(var4, new Animation(var4 == CosmeticCategory.WINGS ? 1.0F : 0.0F, 4.25F, Easing.easeOutSine));
         this.enumMap.put(var4, new Animation(0.0F, 5.0F, Easing.easeOutSine));
      }
   }

   private void isRowHovered(
      GuiGraphicsExtractor var1, float var2, float var3, CosmeticCategory var4, String var5, float var6, CosmeticCategory var7, float var8
   ) {
      boolean var9 = var4 == var7;
      boolean var10 = this.isRowHovered(var2, var3, var6);
      Animation var11 = this.enumMap2.get(var4);
      Animation var12 = this.enumMap.get(var4);
      var11.update(var9 ? 1.0F : 0.0F);
      var12.update(var10 && !var9 ? 1.0F : 0.0F);
      float var13 = var11.getValue();
      float var14 = var12.getValue();
      float var15 = Math.max(var13, var14);
      float var16 = this.positionX + 6.0F;
      float var17 = this.width - 12.0F;
      if (var15 > 0.01F) {
         RoundedRectShader.drawBlurRectUniformDefault(
            var16, var6, var17, 21.0F, 4.5F, GuiTheme.drawBackground(GuiTheme.getModuleBackground(), var8 * (var14 * 0.9F + var13 * 0.62F))
         );
         RoundedRectShader.drawBlurRectUniformDefault(
            var16, var6, var17, 21.0F, 4.5F, GuiTheme.drawBackground(GuiTheme.drawBackground(), var8 * (var13 * 0.16F + var14 * 0.07F))
         );
         RoundedRectShader.drawGlowRectCorners(var16, var6, var17, 21.0F, 4.5F, 0.55F, GuiTheme.drawBackground(), var8 * Math.max(var13 * 0.85F, var14 * 0.32F));
      }

      CosmeticIcons.drawIcon(
         var1, CosmeticIcons.drawIcon(var4), this.positionX + 15.0F, var6 + 5.0F, 22, GuiTheme.drawBackground(GuiTheme.getInactiveText(), var8 * 0.82F)
      );
      CosmeticIcons.drawIcon(
         var1,
         CosmeticIcons.drawIcon(var4),
         this.positionX + 15.0F,
         var6 + 5.0F,
         22,
         GuiTheme.drawBackground(GuiTheme.drawBackground(), var8 * Math.max(var13, var14 * 0.72F))
      );
      FontManager.semiboldFont[14].drawComponent(var1, var5, this.positionX + 33.0F, var6 + 6.0F, GuiTheme.drawBackground(GuiTheme.getInactiveText(), var8));
      FontManager.semiboldFont[14]
         .drawComponent(var1, var5, this.positionX + 33.0F, var6 + 6.0F, GuiTheme.drawBackground(GuiTheme.getHeaderText(), var8 * Math.max(var13, var14)));
      CursorManager.setHandCursor(var10);
   }

   private void isRowHovered(GuiGraphicsExtractor var1, String var2, float var3, float var4) {
      FontManager.semiboldFont[12].drawComponent(var1, var2, this.positionX + 10.0F, var3, GuiTheme.drawBackground(GuiTheme.getDimmedText(), var4));
   }

   public void isRowHovered(GuiGraphicsExtractor var1, float var2, float var3, CosmeticCategory var4, float var5) {
      this.isRowHovered(var1, COSMETICS, this.positionY + 13.0F, var5);
      this.isRowHovered(var1, var2, var3, CosmeticCategory.WINGS, WINGS_LABEL, this.positionY + 25.0F, var4, var5);
      this.isRowHovered(var1, var2, var3, CosmeticCategory.BODYWEAR, ON_BACK, this.positionY + 50.0F, var4, var5);
      this.isRowHovered(var1, var2, var3, CosmeticCategory.CAPE, CAPES, this.positionY + 75.0F, var4, var5);
      this.isRowHovered(var1, var2, var3, CosmeticCategory.HAT, ON_HEAD, this.positionY + 100.0F, var4, var5);
      this.isRowHovered(var1, OTHER, this.positionY + 132.0F, var5);
      this.isRowHovered(var1, var2, var3, CosmeticCategory.PET, PETS, this.positionY + 144.0F, var4, var5);
      this.isRowHovered(var1, var2, var3, CosmeticCategory.SWORD, SWORDS, this.positionY + 169.0F, var4, var5);
   }

   public CosmeticCategory isRowHovered(float var1, float var2) {
      if (this.isRowHovered(var1, var2, this.positionY + 25.0F)) {
         return CosmeticCategory.WINGS;
      } else if (this.isRowHovered(var1, var2, this.positionY + 50.0F)) {
         return CosmeticCategory.BODYWEAR;
      } else if (this.isRowHovered(var1, var2, this.positionY + 75.0F)) {
         return CosmeticCategory.CAPE;
      } else if (this.isRowHovered(var1, var2, this.positionY + 100.0F)) {
         return CosmeticCategory.HAT;
      } else if (this.isRowHovered(var1, var2, this.positionY + 144.0F)) {
         return CosmeticCategory.PET;
      } else {
         return this.isRowHovered(var1, var2, this.positionY + 169.0F) ? CosmeticCategory.SWORD : null;
      }
   }
}
