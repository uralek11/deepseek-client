package sg.ec;

import net.minecraft.resources.Identifier;

public class GpsArrowRenderer implements MinecraftAccess {
   private static final String TEXTURES_TRIANGLE_PNG = "textures/triangle.png";
   private static final Identifier triangleTexture = Identifier.fromNamespaceAndPath(GpsArrowRenderer.DEEPSEEK, TEXTURES_TRIANGLE_PNG);
   private static final String DEEPSEEK = "deepseek";

   public GpsArrowRenderer() {
      EventBus.subscribe(this, HudRenderEvent.class, this::renderArrow);
   }

   public void renderArrow(HudRenderEvent var1) {
      if (GpsCommand.enabled && mc.player != null) {
         float var2 = 25.0F;
         double var3 = GpsCommand.targetX - mc.player.getX();
         double var5 = GpsCommand.targetZ - mc.player.getZ();
         float var7 = (float)(Math.toDegrees(Math.atan2(var5, var3)) - mc.player.getYRot() - 180.0);
         int var8 = (int)Math.sqrt(var3 * var3 + var5 * var5);
         float var9 = GuiScaleHelper.getScaledWidth();
         float var10 = GuiScaleHelper.getScaledHeight();
         float var11 = var9 / 2.0F;
         float var12 = var10 / 2.0F - 150.0F;
         float var13 = (float)Math.toRadians(var7 + 90.0F);
         int var14 = HudBackgroundRenderer.getAccentColor();
         RoundedRectShader.drawGlowRectCorners(triangleTexture, var11 - var2 / 2.0F, var12 - var2 / 2.0F, var2, var2, 0.0F, var13, var14);
         String var15 = var8 + "m";
         float var16 = FontManager.animatedFont[14].getStringWidth(var15);
         float var17 = var11 - var16 / 2.0F;
         float var18 = var12 + var2 / 2.0F + 3.0F;
         FontManager.animatedFont[14].drawComponent(var1.getGraphics(), var15, var17, var18, -1);
      }
   }
}
