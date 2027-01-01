package sg.ec;

import net.minecraft.client.Camera;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;

public class TargetEspRenderer implements MinecraftAccess {
   private float ghostPhase;
   private LivingEntity ghostTarget;
   private static final String DEEPSEEK = "deepseek";
   private static final double ICON_ANGLE_OPPOSITE = Math.PI;
   private Vec3 diamondPosition;
   private final Animation shineAlphaAnimation;
   private float lightningWidth;
   private final Animation diamondHurtScaleAnimation;
   private long lastShineTargetTime;
   private float diamondHalfHeight;
   private long lastLightningNanos;
   private final Animation ghostAlphaAnimation;
   private LivingEntity diamondTarget;
   private static final double ICON_ANGLE = Math.PI;
   private Vec3 shinePosition;
   private float lightningTime;
   private long lastDiamondTime;
   private static final String SHINE = "Сияние";
   private static final String LIGHTNING = "Молния";
   private static final String ICONS_WORLD_RENDER_TARGET_PNG = "icons/world_render/target.png";
   private final Animation lightningHurtColorAnimation;
   private float lightningHeight;
   private final Animation diamondScaleAnimation;
   private final Animation lightningAlphaAnimation;
   private static final String DIAMOND_SHAPE = "Ромб";
   private long ghostStartTime;
   private LivingEntity shineTarget;
   private static final String GHOSTS = "Призраки";
   private static final float LIGHTNING_TWO_PI = (float) (Math.PI * 2);
   private static final float LIGHTNING_PI = (float) Math.PI;
   private static final Identifier TARGET_ICON = Identifier.fromNamespaceAndPath(DEEPSEEK, ICONS_WORLD_RENDER_TARGET_PNG);
   private static final float PI_FLOAT = (float) Math.PI;
   private static final String ICONS_WORLD_RENDER_GLOW_PNG = "icons/world_render/glow.png";
   private static final float TWO_PI = (float) (Math.PI * 2);
   private final Animation diamondAlphaAnimation = new Animation(0.0F, 6.0F, Easing.linear);
   private LivingEntity circleTarget;
   private final Animation circleHurtColorAnimation;
   private final Animation diamondHurtColorAnimation;
   private final Animation circleAlphaAnimation;
   private static final String CIRCLE = "Кружок";
   private long lastShineFrame;
   private float shinePhase;
   private final Animation ghostHurtColorAnimation;
   private static final float TWO_PI_FLOAT = (float) (Math.PI * 2);
   private static final Identifier GLOW_ICON = Identifier.fromNamespaceAndPath(DEEPSEEK, ICONS_WORLD_RENDER_GLOW_PNG);
   private LivingEntity lightningTarget;
   private Vec3 lightningPosition;
   private double diamondSpinAngle;

   private static float hashNoise(int var0, int var1, int var2) {
      int var3 = var0 * 374761393 + var1 * 668265263 + var2 * 1274126177;
      var3 = (var3 ^ var3 >>> 13) * 1274126177;
      var3 ^= var3 >>> 16;
      return (var3 & 65535) / 32768.0F - 1.0F;
   }

   private void hashNoise(Identifier var1, Vec3 var2, float var3, double var4, int var6) {
      Camera var7 = mc.gameRenderer.mainCamera();
      Vector3fc var8 = var7.leftVector();
      Vector3fc var9 = var7.upVector();
      Vec3 var10 = new Vec3(-var8.x(), -var8.y(), -var8.z());
      Vec3 var11 = new Vec3(var9.x(), var9.y(), var9.z());
      double var12 = Math.cos(var4);
      double var14 = Math.sin(var4);
      Vec3 var16 = var10.scale(var12).add(var11.scale(var14)).scale(var3);
      Vec3 var17 = var11.scale(var12).subtract(var10.scale(var14)).scale(var3);
      Vec3 var18 = var2.subtract(var16).subtract(var17);
      Vec3 var19 = var2.add(var16).subtract(var17);
      Vec3 var20 = var2.add(var16).add(var17);
      Vec3 var21 = var2.subtract(var16).add(var17);
      WorldEspShader.flushShapes(
         var1,
         var18.x,
         var18.y,
         var18.z,
         var19.x,
         var19.y,
         var19.z,
         var20.x,
         var20.y,
         var20.z,
         var21.x,
         var21.y,
         var21.z,
         var6,
         var6,
         var6,
         var6,
         0.0F,
         1.0F,
         1.0F,
         1.0F,
         1.0F,
         0.0F,
         0.0F,
         0.0F
      );
   }

   private Vec3 hashNoise(LivingEntity var1, WorldRenderEvent var2) {
      float var3 = var2.getDeltaTracker().getGameTimeDeltaPartialTick(false);
      return new Vec3(Mth.lerp(var3, var1.xOld, var1.getX()), Mth.lerp(var3, var1.yOld, var1.getY()), Mth.lerp(var3, var1.zOld, var1.getZ()));
   }

   private void renderGhosts(WorldRenderEvent var1) {
      LivingEntity var2 = this.hashNoise(GHOSTS);
      boolean var3 = var2 != null && var2.isAlive();
      this.ghostAlphaAnimation.update(var3 ? 1.0F : 0.0F);
      if (this.ghostAlphaAnimation.getValue() <= 0.01F) {
         this.ghostTarget = null;
         this.ghostPhase = 0.0F;
         this.ghostStartTime = 0L;
      } else {
         if (var3) {
            if (this.ghostTarget == null) {
               this.ghostStartTime = System.currentTimeMillis();
            }

            this.ghostTarget = var2;
         }

         if (this.ghostTarget != null) {
            long var4 = System.currentTimeMillis();
            this.ghostPhase = this.ghostPhase + 4.0F * (float)(var4 - this.ghostStartTime) / 600.0F;
            this.ghostStartTime = var4;
            Vec3 var6 = this.hashNoise(this.ghostTarget, var1);
            this.ghostHurtColorAnimation.update(this.hurtFlashColor(var3 ? var2 : null));
            int var7 = ColorUtil.applyAlphaFactor(
               this.hurtFlashColor(HudBackgroundRenderer.getAccentColor(), this.ghostHurtColorAnimation.getValue()),
               Mth.clamp(this.ghostAlphaAnimation.getValue(), 0.0F, 1.0F)
            );

            for (int var8 = 0; var8 < 9; var8 += 3) {
               float var9 = var8 * var8;

               for (int var10 = 0; var10 < 12; var10++) {
                  double var11 = 0.8F * Mth.sin(this.ghostPhase + var10 * 0.1F + var9);
                  double var13 = 0.5F + 0.3F * Mth.sin(this.ghostPhase + var10 * 0.2F) + 0.2F * var8;
                  double var15 = 0.8F * Mth.cos(this.ghostPhase + var10 * 0.1F - var9);
                  float var17 = this.ghostAlphaAnimation.getValue() * (0.0035F + var10 / 2000.0F) * 25.0F;
                  if (var17 > 0.0F) {
                     this.hashNoise(GLOW_ICON, var6.add(var11, var13, var15), var17, 0.0, var7);
                  }
               }
            }

            WorldEspShader.render(var1.getModelViewMatrix(), var1.getProjectionMatrix(), true);
         }
      }
   }

   private int hurtFlashColor(int var1, float var2) {
      int var3 = Mth.clamp((int)(ColorUtil.red(var1) * (1.0F - var2) + 200.0F * var2), 0, 255);
      int var4 = Mth.clamp((int)(ColorUtil.pulse(var1) * (1.0F - var2)), 0, 255);
      int var5 = Mth.clamp((int)(ColorUtil.blue(var1) * (1.0F - var2)), 0, 255);
      return ColorUtil.rgb(var3, var4, var5, ColorUtil.getAlpha(var1));
   }

   private static Vec3 hurtFlashColor(Vec3 var0, Vec3 var1) {
      return new Vec3(var0.y * var1.z - var0.z * var1.y, var0.z * var1.x - var0.x * var1.z, var0.x * var1.y - var0.y * var1.x);
   }

   private static int brightenColor(int var0, int var1) {
      return ColorUtil.rgb(
         Math.min(255, ColorUtil.red(var0) + var1),
         Math.min(255, ColorUtil.pulse(var0) + var1),
         Math.min(255, ColorUtil.blue(var0) + var1),
         ColorUtil.getAlpha(var0)
      );
   }

   private LivingEntity hashNoise(String var1) {
      AttackAura var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AttackAura.class);
      return var2.isEnabled() && var2.getTargetDisplay().isMode(var1) ? var2.findTarget() : null;
   }

   private float hurtFlashColor(LivingEntity var1) {
      return var1 != null && var1.hurtTime > 0 && var1.hurtDuration > 0 ? Mth.clamp((float)var1.hurtTime / var1.hurtDuration, 0.0F, 1.0F) : 0.0F;
   }

   private void renderCircle(WorldRenderEvent var1) {
      LivingEntity var2 = this.hashNoise(CIRCLE);
      boolean var3 = var2 != null && var2.isAlive();
      this.circleAlphaAnimation.update(var3 ? 1.0F : 0.0F);
      if (this.circleAlphaAnimation.getValue() <= 0.01F) {
         this.circleTarget = null;
      } else {
         if (var3) {
            this.circleTarget = var2;
         }

         if (this.circleTarget != null) {
            this.circleHurtColorAnimation.update(this.hurtFlashColor(var3 ? var2 : null));
            int var4 = this.hurtFlashColor(HudBackgroundRenderer.getAccentColor(), this.circleHurtColorAnimation.getValue());
            float var5 = Mth.clamp(this.circleAlphaAnimation.getValue(), 0.0F, 1.0F);
            float var6 = (float)(System.currentTimeMillis() % 1800L) / 1800.0F;
            boolean var7 = var6 > 0.5F;
            float var8 = var7 ? 1.0F - var6 * 2.0F % 1.0F : var6 * 2.0F;
            float var9 = 0.45F * Mth.sin(var8 * PI_FLOAT);
            float var10 = 0.6F;
            float var11 = 0.35F * var5;
            float var12 = 0.675F * var5;
            int var13 = ColorUtil.parseHex(var4, 0.2F);
            Vec3 var14 = this.hashNoise(this.circleTarget, var1).add(0.0, (this.circleTarget.getBbHeight() + 0.4F) * var8, 0.0);
            double var15 = var14.y + (var7 ? 0.0 : var9);
            int var17 = Math.max(1, (int)(360.0F / (40.0F * var10)));

            for (int var18 = 0; var18 < 360; var18 += var17) {
               int var19 = Math.min(var18 + var17, 360);
               double var20 = Math.toRadians(var18);
               double var22 = Math.toRadians(var19);
               double var24 = Math.sin(var20) * var10;
               double var26 = Math.cos(var20) * var10;
               double var28 = Math.sin(var22) * var10;
               double var30 = Math.cos(var22) * var10;
               int var32 = ColorUtil.currentTimeBlend(3, var18 * 4, var4, var13);
               int var33 = ColorUtil.currentTimeBlend(3, var19 * 4, var4, var13);
               int var34 = ColorUtil.applyAlphaFactor(var32, var7 ? var11 : 0.0F);
               int var35 = ColorUtil.applyAlphaFactor(var33, var7 ? var11 : 0.0F);
               int var36 = ColorUtil.applyAlphaFactor(var32, var7 ? 0.0F : var11);
               int var37 = ColorUtil.applyAlphaFactor(var33, var7 ? 0.0F : var11);
               WorldEspShader.flushShapes(
                  var14.x + var24,
                  var14.y,
                  var14.z + var26,
                  var34,
                  var14.x + var24,
                  var14.y + var9,
                  var14.z + var26,
                  var36,
                  var14.x + var28,
                  var14.y + var9,
                  var14.z + var30,
                  var37,
                  var14.x + var28,
                  var14.y,
                  var14.z + var30,
                  var35
               );
               WorldEspShader.flushShapes(
                  var14.x + var24,
                  var15,
                  var14.z + var26,
                  ColorUtil.applyAlphaFactor(var32, var12),
                  var14.x + var28,
                  var15,
                  var14.z + var30,
                  ColorUtil.applyAlphaFactor(var33, var12)
               );
            }

            WorldEspShader.flushShapes(var1.getModelViewMatrix(), var1.getProjectionMatrix(), true);
         }
      }
   }

   private void renderShine(WorldRenderEvent var1) {
      AttackAura var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AttackAura.class);
      boolean var3 = var2.isEnabled() && var2.getTargetDisplay().isMode(SHINE);
      LivingEntity var4 = var3 ? var2.findTarget() : null;
      boolean var5 = var4 != null && var4.isAlive();
      long var6 = System.currentTimeMillis();
      if (var5) {
         this.shineTarget = var4;
         this.lastShineTargetTime = var6;
      }

      boolean var8 = this.shineTarget != null && var6 - this.lastShineTargetTime <= 420L;
      this.shineAlphaAnimation.update(!var3 || !var5 && !var8 ? 0.0F : 1.0F);
      if ((!var3 || !var5 && !var8) && this.shineAlphaAnimation.getValue() <= 0.01F) {
         this.shineTarget = null;
         this.shinePosition = null;
         this.lastShineTargetTime = 0L;
      } else if (this.shineTarget != null) {
         Vec3 var9 = this.hashNoise(this.shineTarget, var1);
         this.shinePosition = this.shinePosition == null ? var9 : this.shinePosition.lerp(var9, 0.24);
         if (this.lastShineFrame == 0L) {
            this.lastShineFrame = var6;
         }

         float var10 = Mth.clamp((float)(var6 - this.lastShineFrame) / 1000.0F, 0.0F, 0.05F);
         this.lastShineFrame = var6;
         this.shinePhase = (this.shinePhase + var10 * 2.0F) % TWO_PI;
         int var11 = HudBackgroundRenderer.getAccentColor();
         float var12 = Mth.clamp(this.shineAlphaAnimation.getValue(), 0.0F, 1.0F);
         float var13 = 0.9F + 0.1F * Mth.sin(this.shinePhase * 2.2F);

         for (int var14 = 0; var14 < 3; var14++) {
            float var15 = 0.45F + var14 * 0.2F;
            float var16 = (this.shineTarget.getBbWidth() * 0.52F + 0.16F * var14) * var13;
            double var17 = this.shinePosition.y + this.shineTarget.getBbHeight() * (0.3F + var14 * 0.19F);
            int var19 = ColorUtil.withAlpha(var11, (int)((120 - var14 * 26) * var12));

            for (int var20 = 0; var20 < 8; var20++) {
               float var21 = var20 * TWO_PI_FLOAT / 8.0F + this.shinePhase * (0.9F + var14 * 0.25F);
               Vec3 var22 = new Vec3(this.shinePosition.x + Mth.cos(var21) * var16, var17, this.shinePosition.z + Mth.sin(var21) * var16);
               this.hashNoise(GLOW_ICON, var22, var15 * 0.5F, 0.0, var19);
            }
         }

         WorldEspShader.render(var1.getModelViewMatrix(), var1.getProjectionMatrix(), true);
      }
   }

   private void hashNoise(Vec3 var1, Vec3 var2, int var3, int var4, int var5, int var6, float var7, int var8, float var9) {
      Vec3 var10 = var2.subtract(var1);
      double var11 = var10.length();
      if (var3 > 0 && !(var11 < 1.0E-4)) {
         Vec3 var13_2 = var10.scale(1.0 / var11);
         Vec3 var14_2 = Math.abs(var13_2.y) < 0.9 ? new Vec3(0.0, 1.0, 0.0) : new Vec3(1.0, 0.0, 0.0);
         Vec3 var15_2 = hurtFlashColor(var13_2, var14_2).normalize();
         Vec3 var16 = hurtFlashColor(var13_2, var15_2).normalize();
         float var17 = hashNoise(var4, 0, var6, var7);
         float var18 = hashNoise(var4, 1, var6, var7);
         Vec3 var19 = var1.add(var2).scale(0.5).add(var15_2.scale(var17 * var11 * 0.3)).add(var16.scale(var18 * var11 * 0.3));
         float var20 = var9;
         this.hashNoise(var1, var19, var3 - 1, var4 * 2 + 7, var5, var6, var7, var8, var9);
         this.hashNoise(var19, var2, var3 - 1, var4 * 2 + 9, var5, var6, var7, var8, var20);
         if (var5 < 2 && var3 >= 2 && hashNoise(var4, 2, var6, var7) > 0.45F) {
            Vec3 var21 = var13_2.scale(0.4).add(var15_2.scale(hashNoise(var4, 3, var6, var7))).add(var16.scale(hashNoise(var4, 4, var6, var7))).normalize();
            Vec3 var22 = var19.add(var21.scale(var11 * 0.75));
            this.hashNoise(var19, var22, Math.min(var3 - 1, 3), var4 * 3 + 13, var5 + 1, var6, var7, var8, var9 * 0.55F);
         }
      } else {
         int var13 = ColorUtil.applyAlphaFactor(brightenColor(var8, 75), var9 * 0.08F);
         int var14 = ColorUtil.applyAlphaFactor(brightenColor(var8, 45), var9 * 0.28F);
         int var15 = ColorUtil.applyAlphaFactor(brightenColor(var8, 105), var9);
         WorldEspShader.flushShapes(var1.x, var1.y, var1.z, var13, var2.x, var2.y, var2.z, var13, 0.0075F);
         WorldEspShader.flushShapes(var1.x, var1.y, var1.z, var14, var2.x, var2.y, var2.z, var14, 0.0042F);
         WorldEspShader.flushShapes(var1.x, var1.y, var1.z, var15, var2.x, var2.y, var2.z, var15, 0.00135F);
      }
   }

   private void renderDiamond(WorldRenderEvent var1) {
      LivingEntity var2 = this.hashNoise(DIAMOND_SHAPE);
      boolean var3 = var2 != null;
      this.diamondAlphaAnimation.update(var3 ? 1.0F : 0.0F);
      this.diamondScaleAnimation.update(var3 ? 1.0F : 2.0F);
      if (!var3 && this.diamondAlphaAnimation.getValue() <= 0.01F) {
         this.diamondTarget = null;
         this.diamondPosition = null;
      } else {
         LivingEntity var4 = var3 ? var2 : this.diamondTarget;
         if (var4 != null && var4.isAlive()) {
            this.diamondPosition = this.hashNoise(var4, var1);
            this.diamondHalfHeight = var4.getBbHeight() / 2.0F;
         }

         if (this.diamondPosition != null) {
            if (var3) {
               this.diamondTarget = var2;
            }

            float var5 = this.hurtFlashColor(var3 ? var2 : null);
            this.diamondHurtScaleAnimation.update(Mth.lerp(var5, 1.0F, 0.25F));
            this.diamondHurtColorAnimation.update(var5);
            float var6 = this.diamondScaleAnimation.getValue() * this.diamondHurtScaleAnimation.getValue() / 2.0F;
            long var7 = System.currentTimeMillis();
            double var9 = this.lastDiamondTime == 0L ? 0.0 : (var7 - this.lastDiamondTime) / 1000.0;
            this.lastDiamondTime = var7;
            this.diamondSpinAngle += 2.0 * (var3 ? 1.0 : 1.5) * var9;
            int var11 = ColorUtil.applyAlphaFactor(
               this.hurtFlashColor(HudBackgroundRenderer.getAccentColor(), this.diamondHurtColorAnimation.getValue()),
               Mth.clamp(this.diamondAlphaAnimation.getValue(), 0.0F, 1.0F)
            );
            Vec3 var12 = this.diamondPosition.add(0.0, this.diamondHalfHeight, 0.0);
            this.hashNoise(TARGET_ICON, var12, var6, Math.sin(this.diamondSpinAngle) * ICON_ANGLE, var11);
            this.hashNoise(TARGET_ICON, var12, var6, Math.sin(this.diamondSpinAngle) * ICON_ANGLE_OPPOSITE, brightenColor(var11, 45));
            WorldEspShader.render(var1.getModelViewMatrix(), var1.getProjectionMatrix(), true);
         }
      }
   }

   public TargetEspRenderer() {
      this.diamondScaleAnimation = new Animation(1.0F, 6.0F, Easing.linear);
      this.diamondHurtScaleAnimation = new Animation(1.0F, 6.0F, Easing.linear);
      this.diamondHurtColorAnimation = new Animation(0.0F, 6.0F, Easing.linear);
      this.ghostAlphaAnimation = new Animation(0.0F, 6.0F, Easing.linear);
      this.ghostHurtColorAnimation = new Animation(0.0F, 6.0F, Easing.linear);
      this.circleAlphaAnimation = new Animation(0.0F, 6.0F, Easing.easeInOutCubic);
      this.circleHurtColorAnimation = new Animation(0.0F, 6.0F, Easing.linear);
      this.shineAlphaAnimation = new Animation(0.0F, 6.0F, Easing.easeInOutCubic);
      this.lightningAlphaAnimation = new Animation(0.0F, 6.0F, Easing.easeInOutCubic);
      this.lightningHurtColorAnimation = new Animation(0.0F, 7.0F, Easing.linear);
      EventBus.subscribe(this, WorldRenderEvent.class, this::renderDiamond);
      EventBus.subscribe(this, WorldRenderEvent.class, this::renderGhosts);
      EventBus.subscribe(this, WorldRenderEvent.class, this::renderCircle);
      EventBus.subscribe(this, WorldRenderEvent.class, this::renderShine);
      EventBus.subscribe(this, WorldRenderEvent.class, this::renderLightning);
   }

   private static float hashNoise(int var0, int var1, int var2, float var3) {
      float var4 = hashNoise(var0, var1, var2);
      float var5 = hashNoise(var0, var1, var2 + 1);
      float var6 = var3 * var3 * (3.0F - 2.0F * var3);
      return Mth.lerp(var6, var4, var5);
   }

   private void renderLightning(WorldRenderEvent var1) {
      LivingEntity var2 = this.hashNoise(LIGHTNING);
      boolean var3 = var2 != null && var2.isAlive();
      this.lightningAlphaAnimation.update(var3 ? 1.0F : 0.0F);
      this.lightningHurtColorAnimation.update(this.hurtFlashColor(var3 ? var2 : null));
      long var4 = System.nanoTime();
      float var6 = this.lastLightningNanos == 0L ? 0.016666668F : Math.min((float)(var4 - this.lastLightningNanos) / 1.0E9F, 0.05F);
      this.lastLightningNanos = var4;
      this.lightningTime += var6;
      if (var3) {
         this.lightningTarget = var2;
         this.lightningPosition = this.hashNoise(var2, var1);
         this.lightningHeight = var2.getBbHeight();
         this.lightningWidth = var2.getBbWidth();
      }

      float var7 = Mth.clamp(this.lightningAlphaAnimation.getValue(), 0.0F, 1.0F);
      if (this.lightningTarget != null && this.lightningPosition != null && !(var7 <= 0.01F)) {
         int var8 = this.hurtFlashColor(HudBackgroundRenderer.getAccentColor(), this.lightningHurtColorAnimation.getValue());
         int var9 = (int)(this.lightningTime * 6.0F);
         float var10 = this.lightningTime * 6.0F - var9;

         for (int var11 = 0; var11 < 3; var11++) {
            float var12 = this.lightningTime * 1.3F + var11 / 3.0F;
            int var13 = Mth.floor(var12);
            float var14 = var12 - var13;
            float var15 = Mth.clamp(var14 / 0.08F, 0.0F, 1.0F);
            float var16 = 1.0F - Mth.clamp((var14 - 0.42F) / 0.3F, 0.0F, 1.0F);
            float var17 = Mth.clamp(0.55F + 0.45F * hashNoise(var11, 900, var9, var10), 0.0F, 1.0F);
            float var18 = var7 * var15 * var16 * var17;
            if (!(var18 <= 0.01F)) {
               float var19 = hashNoise(var11, 11, var13, 0.0F) * LIGHTNING_PI;
               float var20 = 0.6F + 0.5F * Math.abs(hashNoise(var11, 12, var13, 0.0F));
               float var21 = hashNoise(var11, 13, var13, 0.0F) >= 0.0F ? 1.0F : -1.0F;
               float var22 = this.lightningHeight * (0.85F + 0.05F * hashNoise(var11, 14, var13, 0.0F));
               float var23 = this.lightningHeight * 0.67F;
               float var24 = (this.lightningWidth * 0.75F + 0.16F) * (1.0F + 0.12F * hashNoise(var11, 15, var13, 0.0F));
               float var25 = this.lightningHeight * 0.16F * Mth.sin(this.lightningTime * 1.7F + var11 * 2.1F);
               Vec3 var26 = null;

               for (int var27 = 0; var27 <= 3; var27++) {
                  float var28 = var27 / 3.0F;
                  float var29 = var19 + this.lightningTime * 0.9F + var21 * var20 * LIGHTNING_TWO_PI * var28;
                  Vec3 var30 = this.lightningPosition.add(Math.cos(var29) * var24, var22 - var23 * var28 + var25, Math.sin(var29) * var24);
                  if (var26 != null) {
                     this.hashNoise(var26, var30, 4, (var11 * 131 + var27) * 17 + var13 * 101 | 1, 0, var9, var10, var8, var18);
                  }

                  var26 = var30;
               }
            }
         }

         WorldEspShader.flushShapes(var1.getModelViewMatrix(), var1.getProjectionMatrix(), true, false);
      } else {
         this.lightningTarget = null;
         this.lightningPosition = null;
      }
   }
}
