package sg.ec;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public class Arrows extends Module {
   private final BooleanGroupSetting display;
   private static final String TEXTURES_TRIANGLE_PNG = "textures/triangle.png";
   private static final String OFFSCREEN_PLAYER_ARROWS = "Отображает стрелки, указывающие на игроков за пределами экрана";
   private final List<Arrows.ArrowTarget> trackedArrows;
   private final Animation strafeOffsetAnimation;
   private final Animation radiusAnimation;
   private final Animation forwardOffsetAnimation;
   private static final String DISTANCE_ACC = "Дистанцию";
   private static final String DISPLAY = "Отображать";
   private static final String NICKNAMES_LIST = "Никнеймы";
   private final NumberSetting size;
   private static final String DEEPSEEK = "deepseek";
   private static final String SIZE = "Размер";
   private static final String CROSSHAIR_DISTANCE = "Дистанция от прицела";
   private static final String INFORMATION = "Информация";
   private static final Identifier TRIANGLE_TEXTURE = Identifier.fromNamespaceAndPath(DEEPSEEK, TEXTURES_TRIANGLE_PNG);
   private static final double DEG_TO_RAD = Math.PI / 180.0;
   private final BooleanSetting information;
   public final NumberSetting crosshairDistance;
   private static final String ARROWS = "Arrows";

   public Arrows() {
      super(ARROWS, OFFSCREEN_PLAYER_ARROWS, Category.Visuals);
      this.crosshairDistance = new NumberSetting(CROSSHAIR_DISTANCE, 25.0F, 1.0F, 50.0F, 1.0F);
      this.size = new NumberSetting(SIZE, 20.0F, 15.0F, 30.0F, 1.0F);
      this.information = new BooleanSetting(INFORMATION, true);
      this.display = new BooleanGroupSetting(
         DISPLAY, this.information::get, new BooleanSetting(NICKNAMES_LIST, true), new BooleanSetting(DISTANCE_ACC, false)
      );
      this.radiusAnimation = new Animation(0.0F, 1.0F, Easing.easeOutExpo);
      this.strafeOffsetAnimation = new Animation(0.0F, 1.333F, Easing.easeOutExpo);
      this.forwardOffsetAnimation = new Animation(0.0F, 1.333F, Easing.easeOutExpo);
      this.trackedArrows = new ArrayList<>();
      EventBus.subscribe(this, HudRenderEvent.class, this::onHudRender);
      this.addSettings(this.information, this.display, this.crosshairDistance, this.size);
   }

   private float getPlayerAngle(Player var1, float var2) {
      Camera var3 = mc.gameRenderer.mainCamera();
      if (var3 == null) {
         return 0.0F;
      }

      double var4 = Mth.lerp(var2, var1.xo, var1.getX()) - var3.position().x();
      double var6 = Mth.lerp(var2, var1.zo, var1.getZ()) - var3.position().z();
      double var8 = var3.yRot() * DEG_TO_RAD;
      double var10 = Mth.cos((float)var8);
      double var12 = Mth.sin((float)var8);
      double var14 = -(var6 * var10 - var4 * var12);
      double var16 = -(var4 * var10 + var6 * var12);
      return (float)(Math.atan2(var14, var16) * 180.0 / Math.PI);
   }

   private void updateMovementAnimations() {
      this.strafeOffsetAnimation.update(mc.player.xxa * 5.0F);
      this.forwardOffsetAnimation.update(mc.player.zza * 5.0F);
   }

   private void fadeRemovedArrows(List<Arrows.ArrowTarget> var1) {
      for (Arrows.ArrowTarget var3 : new ArrayList<>(this.trackedArrows)) {
         boolean var4 = var1.stream().anyMatch(var1x -> var1x.getPlayer() == var3.getPlayer());
         if (!var4) {
            var3.isFadingOut = true;
            var3.getFadeAnimation().update(0.0F);
            if (var3.getFadeAnimation().getValue() > 0.01F) {
               var1.add(var3);
            }
         }
      }
   }

   private List<Arrows.ArrowTarget> collectArrows() {
      List<Arrows.ArrowTarget> var1 = new ArrayList<>();

      for (AbstractClientPlayer var3 : mc.level.players()) {
         Optional<Arrows.ArrowTarget> var4 = this.trackedArrows.stream().filter(var1x -> var1x.getPlayer() == var3).findFirst();
         if (!var4.isPresent() || this.isOtherPlayer(var3)) {
            Arrows.ArrowTarget var5 = var4.orElseGet(() -> new Arrows.ArrowTarget(var3, new Animation(0.0F, 5.0F, Easing.easeOutExpo)));
            var5.isFadingOut = false;
            var1.add(var5);
         }
      }

      return var1;
   }

   public void onHudRender(HudRenderEvent var1) {
      if (mc.player != null && mc.level != null) {
         GuiGraphicsExtractor var2 = var1.getGraphics();
         float var3 = var1.getDeltaTracker().getGameTimeDeltaPartialTick(false);
         this.updateMovementAnimations();
         this.radiusAnimation.update(this.getArrowRadius());
         List<Arrows.ArrowTarget> var4 = this.collectArrows();
         this.fadeRemovedArrows(var4);
         this.trackedArrows.clear();
         this.trackedArrows.addAll(var4);
         float var5 = GuiScaleHelper.getScaledWidth() / 2.0F;
         float var6 = GuiScaleHelper.getScaledHeight() / 2.0F;

         for (Arrows.ArrowTarget var8 : this.trackedArrows) {
            Player var9 = var8.player;
            if (this.isOtherPlayer(var9)) {
               if (!var8.isFadingOut) {
                  var8.fadeAnimation.update(1.0F);
               }

               float var10 = var8.fadeAnimation.getValue();
               float var11 = this.getPlayerAngle(var9, var3);
               float var12 = this.radiusAnimation.getValue() * var10;
               float var13 = var12 * Mth.cos((float)Math.toRadians(var11)) + var5;
               float var14 = var12 * Mth.sin((float)Math.toRadians(var11)) + var6;
               var13 += this.strafeOffsetAnimation.getValue();
               var14 += this.forwardOffsetAnimation.getValue();
               boolean var15 = DeepSeekClient.getInstance().getFriendManager().isFriend(var9.getName().getString());
               int var16 = var15 ? Color.GREEN.getRGB() : ColorUtil.applyAlphaFactor(HudBackgroundRenderer.getAccentColor(), var10);
               int var17 = ColorUtil.applyAlphaFactor(-1, var10);
               float var18 = this.size.get();
               float var19 = (float)Math.toRadians(var11 + 90.0F);
               this.drawArrow(var13, var14, var18, var19, var16);
               if (this.information.get()) {
                  float var20 = var18 / 2.0F;
                  float var21 = 6.0F;
                  if (this.display.enabledFor(NICKNAMES_LIST)) {
                     String var22 = var9.getName().getString();
                     FontManager.semiboldFont[13]
                        .drawComponent(var2, var22, var13 - FontManager.semiboldFont[13].getStringWidth(var22) / 2.0F, var14 + var20 + var21, var17);
                  }

                  if (this.display.enabledFor(DISTANCE_ACC)) {
                     String var22 = (int)mc.player.distanceTo(var9) + "m";
                     FontManager.semiboldFont[13]
                        .drawComponent(var2, var22, var13 - FontManager.semiboldFont[13].getStringWidth(var22) / 2.0F, var14 - var20 - var21, var17);
                  }
               }
            }
         }
      }
   }

   private boolean isOtherPlayer(Player var1) {
      return var1 != mc.player;
   }

   private void drawArrow(float var1, float var2, float var3, float var4, int var5) {
      int var6 = 8;
      float var7 = 0.7F;
      float var8 = 0.1F;

      for (int var9 = var6; var9 >= 1; var9--) {
         float var10 = 1.0F + (var9 - 1) * var8;
         float var11 = var7 / var6 * (var6 - var9 + 1) / var6;
         float var12 = var3 * var10;
         int var13 = (int)((var5 >> 24 & 0xFF) * var11);
         int var14 = var13 << 24 | var5 & 16777215;
         RoundedRectShader.drawBlurRectUniformDefault(TRIANGLE_TEXTURE, var1 - var12 / 2.0F, var2 - var12 / 2.0F, var12, var12, 0.0F, var4, var14);
      }

      RoundedRectShader.drawBlurRectUniformDefault(TRIANGLE_TEXTURE, var1 - var3 / 2.0F, var2 - var3 / 2.0F, var3, var3, 0.0F, var4, var5);
   }

   private float getArrowRadius() {
      float var1 = 35.0F + this.crosshairDistance.get();
      if (mc.gui.screen() instanceof InventoryScreen) {
         var1 += 80.0F;
      }

      if (mc.player.isShiftKeyDown()) {
         var1 -= 20.0F;
      }

      if (MovementUtil.hasMovementInput()) {
         var1 += 10.0F;
      }

      return var1;
   }

   private static class ArrowTarget {
      private final Animation fadeAnimation;
      private boolean isFadingOut;
      private final Player player;

      public Animation getFadeAnimation() {
         return this.fadeAnimation;
      }

      public ArrowTarget(Player var1, Animation var2) {
         this.player = var1;
         this.fadeAnimation = var2;
      }

      public Player getPlayer() {
         return this.player;
      }
   }
}
