package sg.ec;

import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public class JumpCircle extends Module {
   private static final String JUMP_CIRCLE = "Jump Circle";
   private static final String LIFETIME_SECONDS = "Время жизни (сек)";
   private static final String DEEPSEEK = "deepseek";
   private static final String TEXTURES_JUMPCIRCLE_PNG = "textures/jumpcircle.png";
   private final CopyOnWriteArrayList<JumpCircle.JumpRing> copyOnWriteArrayList;
   private static final Identifier texture = Identifier.fromNamespaceAndPath(DEEPSEEK, TEXTURES_JUMPCIRCLE_PNG);
   private final NumberSetting radiusSetting;
   private static final String JUMP_EFFECT_DESCRIPTION = "Добавляет эффект при прыжке";
   private final NumberSetting lifetimeSeconds;
   private static final String RADIUS_SETTING = "Радиус";

   private int blendColor(int var1, int var2, float var3, float var4) {
      int var5 = ColorUtil.rgb(var1, var2, var3);
      return ColorUtil.applyAlphaFactor(var5, var4);
   }

   public JumpCircle() {
      super(JUMP_CIRCLE, JUMP_EFFECT_DESCRIPTION, Category.Visuals);
      this.radiusSetting = new NumberSetting(RADIUS_SETTING, 1.5F, 1.0F, 2.0F, 0.1F);
      this.lifetimeSeconds = new NumberSetting(LIFETIME_SECONDS, 2.0F, 0.25F, 10.0F, 0.25F);
      this.copyOnWriteArrayList = new CopyOnWriteArrayList<>();
      EventBus.subscribe(this, JumpEvent.class, this::blendColor);
      EventBus.subscribe(this, WorldRenderEvent.class, this::onWorldRender);
      this.addSettings(this.radiusSetting, this.lifetimeSeconds);
   }

   private void onWorldRender(WorldRenderEvent var1) {
      if (!this.copyOnWriteArrayList.isEmpty()) {
         int var2 = HudBackgroundRenderer.getAccentColor();
         int var3 = ColorUtil.parseHex(var2, 0.5F);
         int var4 = 2000;
         int var5 = 15;
         long var6 = System.currentTimeMillis();

         for (JumpCircle.JumpRing var9 : this.copyOnWriteArrayList) {
            if (!var9.expansionComplete) {
               var9.radiusAnimation.update(1.1F);
               if (var9.alphaAnimation.getTarget() != 1.0F || !var9.alphaAnimation.isFinished()) {
                  var9.alphaAnimation.update(1.0F);
               }

               if (var9.radiusAnimation.isFinished()) {
                  var9.expansionComplete = true;
                  var9.radiusAnimation.setValue(1.1F);
                  var9.radiusAnimation.update(1.0F);
               }
            } else {
               var9.radiusAnimation.update(1.0F);
               if (!var9.lifetimeElapsed) {
                  if (var9.alphaAnimation.getTarget() != 1.0F || !var9.alphaAnimation.isFinished()) {
                     var9.alphaAnimation.update(1.0F);
                  }

                  boolean var10_2 = var6 - var9.createdAtMillis >= (long)(this.lifetimeSeconds.get() * 1000.0F);
                  if (var9.alphaAnimation.isFinished() && var10_2) {
                     var9.lifetimeElapsed = true;
                     var9.alphaAnimation.setSpeed(1.0F);
                     var9.alphaAnimation.update(0.0F);
                  }
               } else {
                  if (var9.alphaAnimation.getTarget() != 0.0F || !var9.alphaAnimation.isFinished()) {
                     var9.alphaAnimation.update(0.0F);
                  }

                  if (var9.radiusAnimation.isFinished() && !var9.fadeStarted) {
                     var9.fadeStarted = true;
                     var9.alphaAnimation.setSpeed(3.0F);
                     var9.alphaAnimation.setValue(var9.alphaAnimation.getCurrentValue());
                     var9.alphaAnimation.update(0.0F);
                  }

                  if (var9.alphaAnimation.isFinished()) {
                     this.copyOnWriteArrayList.remove(var9);
                     continue;
                  }
               }
            }

            double var10 = var9.position.x;
            double var12 = var9.position.y + 0.05;
            double var14 = var9.position.z;
            float var16 = (this.radiusSetting.get() + 1.0F) * var9.radiusAnimation.getCurrentValue() * 0.5F;
            float var17 = Math.max(0.001F, var16 * 0.02F);
            float var18 = var9.alphaAnimation.getCurrentValue();
            int var19 = ColorUtil.applyAlphaFactor(var2, var18);
            var19 = ColorUtil.getAlpha(var19) << 24
               | Math.min(255, ColorUtil.red(var19) + var5) << 16
               | Math.min(255, ColorUtil.pulse(var19) + var5) << 8
               | Math.min(255, ColorUtil.blue(var19) + var5);
            float var20 = 18.0F;
            float var21 = (float)(var6 % var4) / var4 * 360.0F;

            for (int var22 = 0; var22 < 20; var22++) {
               float var23 = (float)Math.toRadians(var22 * var20);
               float var24 = (float)Math.toRadians((var22 + 1) * var20);
               float var25 = (float)Math.cos(var23);
               float var26 = (float)Math.sin(var23);
               float var27 = (float)Math.cos(var24);
               float var28 = (float)Math.sin(var24);
               float var29 = (var22 * var20 + var21) % 360.0F / 360.0F;
               float var30 = ((var22 + 1) * var20 + var21) % 360.0F / 360.0F;
               float var31 = this.triangleWave(var29);
               float var32 = this.triangleWave(var30);
               int var33 = this.blendColor(var2, var3, var31, var18);
               int var34 = this.blendColor(var2, var3, var32, var18);
               int var35 = this.brightenColor(var33, var5);
               int var36 = this.brightenColor(var34, var5);
               WorldEspShader.flushShapes(
                  texture,
                  var10 + var25 * var16,
                  var12,
                  var14 + var26 * var16,
                  var10 + var27 * var16,
                  var12,
                  var14 + var28 * var16,
                  var10 + var27 * var17,
                  var12,
                  var14 + var28 * var17,
                  var10 + var25 * var17,
                  var12,
                  var14 + var26 * var17,
                  var35,
                  var36,
                  var19,
                  var19,
                  var25 * 0.5F + 0.5F,
                  var26 * 0.5F + 0.5F,
                  var27 * 0.5F + 0.5F,
                  var28 * 0.5F + 0.5F,
                  0.5F,
                  0.5F,
                  0.5F,
                  0.5F
               );
            }
         }

         WorldEspShader.renderTextured(var1.getModelViewMatrix(), var1.getProjectionMatrix());
      }
   }

   private int brightenColor(int var1, int var2) {
      int var3 = Math.min(255, ColorUtil.red(var1) + var2);
      int var4 = Math.min(255, ColorUtil.pulse(var1) + var2);
      int var5 = Math.min(255, ColorUtil.blue(var1) + var2);
      int var6 = ColorUtil.getAlpha(var1);
      return var6 << 24 | var3 << 16 | var4 << 8 | var5;
   }

   private float triangleWave(float var1) {
      return var1 < 0.5F ? var1 * 2.0F : (1.0F - var1) * 2.0F;
   }

   private void blendColor(JumpEvent var1) {
      if (mc.player != null) {
         Vec3 var2 = new Vec3(mc.player.getX(), mc.player.getY(), mc.player.getZ());
         this.copyOnWriteArrayList.add(new JumpCircle.JumpRing(var2));
         this.copyOnWriteArrayList.add(new JumpCircle.JumpRing(var2));
      }
   }

   private static class JumpRing {
      private boolean lifetimeElapsed;
      private final Animation radiusAnimation;
      private boolean fadeStarted;
      private final Vec3 position;
      private final long createdAtMillis;
      private final Animation alphaAnimation;
      private boolean expansionComplete = false;

      public JumpRing(Vec3 var1) {
         this.lifetimeElapsed = false;
         this.fadeStarted = false;
         this.radiusAnimation = new Animation(0.1F, 3.0F, Easing.easeOutSine);
         this.alphaAnimation = new Animation(0.0F, 3.0F, Easing.easeOutSine);
         this.createdAtMillis = System.currentTimeMillis();
         this.position = var1;
         this.radiusAnimation.update(1.1F);
         this.alphaAnimation.update(1.0F);
      }
   }
}
