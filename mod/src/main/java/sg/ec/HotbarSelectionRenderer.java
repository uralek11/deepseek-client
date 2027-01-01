package sg.ec;

import java.util.Set;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

public final class HotbarSelectionRenderer implements MinecraftAccess {
   private static final String HUD_HOTBAR_OFFHAND_RIGHT = "hud/hotbar_offhand_right";
   private boolean customHotbarRendered;
   private static final Set<Identifier> hiddenLayerIds = Set.of(
      Identifier.withDefaultNamespace(HotbarSelectionRenderer.HUD_HOTBAR),
      Identifier.withDefaultNamespace(HotbarSelectionRenderer.HUD_HOTBAR_SELECTION),
      Identifier.withDefaultNamespace(HotbarSelectionRenderer.HUD_HOTBAR_OFFHAND_LEFT),
      Identifier.withDefaultNamespace(HUD_HOTBAR_OFFHAND_RIGHT)
   );
   private static final String HUD_HOTBAR_SELECTION = "hud/hotbar_selection";
   private Player lastPlayer;
   private static final String HUD_HOTBAR_OFFHAND_LEFT = "hud/hotbar_offhand_left";
   private static final String HUD_HOTBAR = "hud/hotbar";
   private long lastRenderTime;
   private float selectedSlotPosition = -1.0F;

   public void onHotbarBackground(HotbarBackgroundEvent var1) {
      if (this.customHotbarRendered && hiddenLayerIds.contains(var1.getSprite())) {
         var1.setCancelled(true);
      }
   }

   public void onHotbarRender(HotbarRenderEvent var1) {
      this.customHotbarRendered = false;
      if (!(mc.getCameraEntity() instanceof Player var2)) {
         this.resetAnimation();
      } else {
         int var13 = var2.getInventory().getSelectedSlot();
         long var4 = System.nanoTime();
         if (!(this.selectedSlotPosition < 0.0F) && var2 == this.lastPlayer && var4 - this.lastRenderTime <= 250000000L) {
            float var6 = (float)(var4 - this.lastRenderTime) / 1.0E9F;
            float var7 = 1.0F - (float)Math.exp(-var6 * 22.0F);
            this.selectedSlotPosition = this.selectedSlotPosition + (var13 - this.selectedSlotPosition) * var7;
            if (Math.abs(var13 - this.selectedSlotPosition) < 0.0025F) {
               this.selectedSlotPosition = var13;
            }
         } else {
            this.selectedSlotPosition = var13;
         }

         this.lastRenderTime = var4;
         this.lastPlayer = var2;
         float var6 = var1.getGraphics().guiWidth() / 2 - 91.0F;
         float var7 = var1.getGraphics().guiHeight() - 23.0F;
         float var8 = var6 + 2.0F + this.selectedSlotPosition * 20.0F;
         float var9 = 1.0F / GuiScaleHelper.getScaleRatio();
         int var10 = ThemeColor.HUD_BACKGROUND.applyAlpha(0.2F);
         int var11 = ThemeColor.HUD_BACKGROUND.applyAlpha(0.4F);
         int var12 = ColorUtil.applyAlphaFactor(ThemeColor.HUD_ACCENT.getColor(), 0.05F * ThemeColor.HUD_BACKGROUND.getAlphaFactor(1.0F));
         RenderTaskQueue.runPass(() -> {
            RoundedRectShader.drawGlowRectCorners(0.0F, 0.0F, 0.0F, 0.0F, var9, 0.0F);

            try {
               RoundedRectShader.drawBlurRectUniformDefault(var6, var7, 182.0F, 22.0F, 6.0F, var11, var11, 6.0F, 1.0F);
               RoundedRectShader.drawBlurRectUniformDefault(var6, var7, 182.0F, 22.0F, 4.0F, var10, 1.0F);
               RoundedRectShader.drawBlurRectUniformDefault(var6, var7, 182.0F, 22.0F, 4.0F, var12);
               RoundedRectShader.drawBlurRectUniformDefault(var8, var7 + 2.0F, 18.0F, 18.0F, 4.0F, var11, 1.0F);
            } finally {
               RoundedRectShader.popTransform();
            }
         }, RenderTaskQueue.RenderStage.HUD);
         this.customHotbarRendered = true;
      }
   }

   public void resetAnimation() {
      this.customHotbarRendered = false;
      this.selectedSlotPosition = -1.0F;
      this.lastRenderTime = 0L;
      this.lastPlayer = null;
   }
}
