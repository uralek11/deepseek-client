package sg.ec;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;

/**
 * Rolex — 3D-часы на руке игрока.
 *
 * Позволяет полностью настраивать положение (X, Y, Z), поворот (X, Y, Z)
 * и размер. Часы рисуются поверх уже отрендеренной модели игрока в третьем лице
 * через HumanoidRenderEvent (та же точка, что использует система косметики).
 */
public final class Rolex extends Module {

   public static final String CLASSIC = "Classic";
   public static final String PEARL = "Pearl";
   public static final String MIDNIGHT = "Midnight";
   public static final String ROSE = "Rose";

   private final ModeSetting style = new ModeSetting("Дизайн часов", CLASSIC, CLASSIC, PEARL, MIDNIGHT, ROSE);
   private final ModeSetting armChoice = new ModeSetting("Рука", "Правая", "Правая", "Левая", "Обе");

   private final NumberSetting scale = new NumberSetting("Размер", 1.0F, 0.4F, 2.5F, 0.05F);

   // Позиция (в пикселях руки, 1 пиксель = 1/16 блока)
   private final NumberSetting posX = new NumberSetting("Позиция X", -1.0F, -10.0F, 10.0F, 0.1F);
   private final NumberSetting posY = new NumberSetting("Позиция Y", 6.8F, -5.0F, 15.0F, 0.1F);
   private final NumberSetting posZ = new NumberSetting("Позиция Z", -2.0F, -10.0F, 10.0F, 0.1F);

   // Поворот (в градусах)
   private final NumberSetting rotX = new NumberSetting("Поворот X", 0.0F, -180.0F, 180.0F, 1.0F);
   private final NumberSetting rotY = new NumberSetting("Поворот Y", 0.0F, -180.0F, 180.0F, 1.0F);
   private final NumberSetting rotZ = new NumberSetting("Поворот Z", 0.0F, -180.0F, 180.0F, 1.0F);

   private final ButtonSetting resetBtn = new ButtonSetting("Сбросить настройки", () -> {
      this.scale.setValue(this.scale.defaultValue);
      this.posX.setValue(this.posX.defaultValue);
      this.posY.setValue(this.posY.defaultValue);
      this.posZ.setValue(this.posZ.defaultValue);
      this.rotX.setValue(this.rotX.defaultValue);
      this.rotY.setValue(this.rotY.defaultValue);
      this.rotZ.setValue(this.rotZ.defaultValue);
   });

   // Собственная белая текстура 1x1: часы рисуются сплошными цветами через вершинный
   // цвет (setColor), текстура нужна только потому, что submitCustomGeometry требует RenderType.
   private static final Identifier WHITE_TEX = Identifier.fromNamespaceAndPath("deepseek", "textures/deepseek/white.png");

   // 1 пиксель модели игрока в блоках (1/16 блока = 0.0625)
   private static final float P = 1.0F / 16.0F;
   private static final int SEGMENTS = 24;

   public Rolex() {
      super("Rolex", "3D-часы на запястье руки", Category.Visuals);
      this.addSettings(this.style, this.armChoice, this.scale,
         this.posX, this.posY, this.posZ,
         this.rotX, this.rotY, this.rotZ,
         this.resetBtn);
      EventBus.subscribe(this, HumanoidRenderEvent.class, this::onHumanoidRender);
      EventBus.subscribe(this, HandRenderEvent.class, this::onHandRender);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      // Звук Rolex зашит жёстко: играет ТОЛЬКО при включении этого модуля,
      // ни от каких общих настроек Sounds не зависит и ни на один другой модуль не влияет.
      SoundUtil.playSoundForced("enabled4", Sounds.volume.get() / 100.0F);
   }

   @Override
   public void onDisable() {
      super.onDisable();
      SoundUtil.playSoundForced("disabled4", Sounds.volume.get() / 100.0F);
   }

   public boolean shouldRenderOn(HumanoidArm var1) {
      if (!this.isEnabled()) {
         return false;
      }

      String var2 = this.armChoice.get();
      if (var2.equals("Обе")) {
         return true;
      } else if (var2.equals("Правая") && var1 == HumanoidArm.RIGHT) {
         return true;
      } else {
         return var2.equals("Левая") && var1 == HumanoidArm.LEFT;
      }
   }

   public void onHumanoidRender(HumanoidRenderEvent var1) {
      if (this.isEnabled() && var1.getRenderState() instanceof AvatarRenderState var2 && !var2.isSpectator) {
         HumanoidModel<?> var3 = var1.getModel();
         if (var3 != null) {
            if (this.shouldRenderOn(HumanoidArm.RIGHT)) {
               this.renderOnArm(var1.getPoseStack(), var1.getSubmitNodeCollector(), var2.lightCoords, var3.rightArm, true);
            }

            if (this.shouldRenderOn(HumanoidArm.LEFT)) {
               this.renderOnArm(var1.getPoseStack(), var1.getSubmitNodeCollector(), var2.lightCoords, var3.leftArm, false);
            }
         }
      }
   }

   /**
    * От третьего лица (HumanoidRenderEvent) ничего не видно в первом лице — там своя,
    * отдельная отрисовка руки (ItemInHandRenderer), без ModelPart и без HumanoidModel.
    * Поэтому часы от первого лица рисуются отдельно, через HandRenderEvent.
    */
   public void onHandRender(HandRenderEvent var1) {
      if (this.isEnabled() && var1.getSubmitNodeCollector() != null) {
         HumanoidArm var2 = var1.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND
            ? mc.player.getMainArm()
            : mc.player.getMainArm().getOpposite();
         if (this.shouldRenderOn(var2)) {
            this.renderFirstPerson(var1.getPoseStack(), var1.getSubmitNodeCollector(), var1.getLightCoords(), var2 == HumanoidArm.RIGHT);
         }
      }
   }

   /**
    * Рисует часы в пространстве первого лица: в этой точке PoseStack уже находится
    * в локальных координатах руки (после pushPose в submitArmWithItem), поэтому
    * кость руки (armPart) здесь не нужна — применяем те же смещения/поворот/масштаб
    * напрямую. Позиционирование в этом режиме приблизительное: координатная система
    * первого лица отличается от третьего, так что настройки позиции может
    * потребоваться подстроить отдельно под вид от первого лица.
    */
   private void renderFirstPerson(PoseStack var1, SubmitNodeCollector var2, int var3, boolean var4) {
      WatchColors var5 = this.colorsForStyle();
      int var6 = Math.max(var3, 0x00E000E0);

      float var7 = var4 ? 1.0F : -1.0F;
      float var8 = var7 * this.posX.get() * P;
      float var9 = this.posY.get() * P;
      float var10 = this.posZ.get() * P;

      float var11 = this.rotX.get();
      float var12 = var7 * this.rotY.get();
      float var13 = var7 * this.rotZ.get();

      float var14 = this.scale.get();

      var1.pushPose();
      var1.translate(var8, var9, var10);
      if (var11 != 0.0F) {
         var1.mulPose(Axis.XP.rotationDegrees(var11));
      }

      if (var12 != 0.0F) {
         var1.mulPose(Axis.YP.rotationDegrees(var12));
      }

      if (var13 != 0.0F) {
         var1.mulPose(Axis.ZP.rotationDegrees(var13));
      }

      var1.scale(var14, var14, var14);
      int var15 = var6;
      var2.submitCustomGeometry(var1, RenderTypes.entityCutout(WHITE_TEX), (var16, var17) -> this.drawWatchGeometry(var16, var17, var15, var5));
      var1.popPose();
   }

   /**
    * Рисует часы, привязанные к кости руки модели игрока.
    */
   private void renderOnArm(PoseStack var1, SubmitNodeCollector var2, int var3, ModelPart var4, boolean var5) {
      WatchColors var6 = this.colorsForStyle();
      int var7 = Math.max(var3, 0x00E000E0);

      float var8 = var5 ? 1.0F : -1.0F;
      float var9 = var8 * this.posX.get() * P;
      float var10 = this.posY.get() * P;
      float var11 = this.posZ.get() * P;

      float var12 = this.rotX.get();
      float var13 = var8 * this.rotY.get();
      float var14 = var8 * this.rotZ.get();

      float var15 = this.scale.get();

      var1.pushPose();
      var4.translateAndRotate(var1);
      var1.translate(var9, var10, var11);
      if (var12 != 0.0F) {
         var1.mulPose(Axis.XP.rotationDegrees(var12));
      }

      if (var13 != 0.0F) {
         var1.mulPose(Axis.YP.rotationDegrees(var13));
      }

      if (var14 != 0.0F) {
         var1.mulPose(Axis.ZP.rotationDegrees(var14));
      }

      var1.scale(var15, var15, var15);
      int var16 = var7;
      var2.submitCustomGeometry(var1, RenderTypes.entityCutout(WHITE_TEX), (var17, var18) -> this.drawWatchGeometry(var17, var18, var16, var6));
      var1.popPose();
   }

   private void drawWatchGeometry(PoseStack.Pose var1, VertexConsumer var2, int var3, WatchColors var4) {
      float var5 = 2.10F * P;
      float var6 = 0.55F * P;
      this.drawStrap(var1, var2, var3, var4);
      this.drawLugs(var1, var2, var3, var5, var4.caseColor);
      this.drawCaseAndBezel(var1, var2, var3, var5, var6, var4);
      this.drawDialAndHands(var1, var2, var3, var5, var6, var4);
      this.drawCrown(var1, var2, var3, var5, var6, var4.caseColor);
   }

   private void drawStrap(PoseStack.Pose var1, VertexConsumer var2, int var3, WatchColors var4) {
      float var5 = 2.06F * P;
      float var6 = 1.25F * P;
      float var7 = -var6;
      float var8 = var6;
      int var9 = var4.strap;
      int var10 = var4.stitchColor;

      quadDouble(var1, var2, -var5, var7, 0.0F, var5, var7, 0.0F, var5, var8, 0.0F, -var5, var8, 0.0F, var9, var3, 0, 0, -1);
      quadDouble(var1, var2, var5, var7, 2 * var5, -var5, var7, 2 * var5, -var5, var8, 2 * var5, var5, var8, 2 * var5, var9, var3, 0, 0, 1);
      quadDouble(var1, var2, -var5, var7, 2 * var5, -var5, var7, 0.0F, -var5, var8, 0.0F, -var5, var8, 2 * var5, var9, var3, -1, 0, 0);
      quadDouble(var1, var2, var5, var7, 0.0F, var5, var7, 2 * var5, var5, var8, 2 * var5, var5, var8, 0.0F, var9, var3, 1, 0, 0);

      float var11 = 0.09F * P;
      float var12 = 0.22F * P;
      float var13 = 0.12F * P;
      float var14 = var12 + var13;

      for (float var15 = -var5 + 0.08F * P; var15 + var12 <= var5 - 0.08F * P; var15 += var14) {
         quadDouble(var1, var2,
            var15, var7 + 0.06F * P, -0.003F * P,
            var15 + var12, var7 + 0.06F * P, -0.003F * P,
            var15 + var12, var7 + 0.06F * P + var11, -0.003F * P,
            var15, var7 + 0.06F * P + var11, -0.003F * P,
            var10, var3, 0, 0, -1);
         quadDouble(var1, var2,
            var15, var8 - 0.06F * P - var11, -0.003F * P,
            var15 + var12, var8 - 0.06F * P - var11, -0.003F * P,
            var15 + var12, var8 - 0.06F * P, -0.003F * P,
            var15, var8 - 0.06F * P, -0.003F * P,
            var10, var3, 0, 0, -1);
      }

      for (float var15 = 0.10F * P; var15 + var12 <= 2 * var5 - 0.10F * P; var15 += var14) {
         quadDouble(var1, var2,
            -var5 - 0.003F * P, var7 + 0.06F * P, var15,
            -var5 - 0.003F * P, var7 + 0.06F * P, var15 + var12,
            -var5 - 0.003F * P, var7 + 0.06F * P + var11, var15 + var12,
            -var5 - 0.003F * P, var7 + 0.06F * P + var11, var15,
            var10, var3, -1, 0, 0);
         quadDouble(var1, var2,
            -var5 - 0.003F * P, var8 - 0.06F * P - var11, var15,
            -var5 - 0.003F * P, var8 - 0.06F * P - var11, var15 + var12,
            -var5 - 0.003F * P, var8 - 0.06F * P + var11, var15 + var12,
            -var5 - 0.003F * P, var8 - 0.06F * P, var15,
            var10, var3, -1, 0, 0);
         quadDouble(var1, var2,
            var5 + 0.003F * P, var7 + 0.06F * P, var15 + var12,
            var5 + 0.003F * P, var7 + 0.06F * P, var15,
            var5 + 0.003F * P, var7 + 0.06F * P + var11, var15,
            var5 + 0.003F * P, var7 + 0.06F * P + var11, var15 + var12,
            var10, var3, 1, 0, 0);
         quadDouble(var1, var2,
            var5 + 0.003F * P, var8 - 0.06F * P - var11, var15 + var12,
            var5 + 0.003F * P, var8 - 0.06F * P - var11, var15,
            var5 + 0.003F * P, var8 - 0.06F * P, var15,
            var5 + 0.003F * P, var8 - 0.06F * P, var15 + var12,
            var10, var3, 1, 0, 0);
      }
   }

   private void drawLugs(PoseStack.Pose var1, VertexConsumer var2, int var3, float var4, int var5) {
      float var6 = 0.45F * P;
      float var7 = 0.60F * P;
      float var8 = -0.45F * P;
      float var9 = 1.05F * P;

      drawLugBox(var1, var2, var3, -var9 - var6, -var9, -var4 - var7, -var4 + 0.1F * P, 0.0F, var8, var5);
      drawLugBox(var1, var2, var3, var9, var9 + var6, -var4 - var7, -var4 + 0.1F * P, 0.0F, var8, var5);
      drawLugBox(var1, var2, var3, -var9 - var6, -var9, var4 - 0.1F * P, var4 + var7, 0.0F, var8, var5);
      drawLugBox(var1, var2, var3, var9, var9 + var6, var4 - 0.1F * P, var4 + var7, 0.0F, var8, var5);
   }

   private static void drawLugBox(PoseStack.Pose var1, VertexConsumer var2, int var3,
                                  float var4, float var5, float var6, float var7, float var8, float var9, int var10) {
      quadDouble(var1, var2, var4, var6, var9, var5, var6, var9, var5, var7, var9, var4, var7, var9, var10, var3, 0, 0, -1);
      quadDouble(var1, var2, var4, var6, var8, var4, var6, var9, var4, var7, var9, var4, var7, var8, var10, var3, -1, 0, 0);
      quadDouble(var1, var2, var5, var6, var9, var5, var6, var8, var5, var7, var8, var5, var7, var9, var10, var3, 1, 0, 0);
      quadDouble(var1, var2, var4, var6, var8, var5, var6, var8, var5, var6, var9, var4, var6, var9, var10, var3, 0, -1, 0);
      quadDouble(var1, var2, var4, var7, var9, var5, var7, var9, var5, var7, var8, var4, var7, var8, var10, var3, 0, 1, 0);
   }

   private void drawCaseAndBezel(PoseStack.Pose var1, VertexConsumer var2, int var3, float var4, float var5, WatchColors var6) {
      float var7 = (float) (Math.PI * 2 / SEGMENTS);
      float var8 = -var5;

      for (int var9 = 0; var9 < SEGMENTS; var9++) {
         float var10 = var9 * var7;
         float var11 = (var9 + 1) * var7;
         float var12 = (float) Math.cos(var10) * var4;
         float var13 = (float) Math.sin(var10) * var4;
         float var14 = (float) Math.cos(var11) * var4;
         float var15 = (float) Math.sin(var11) * var4;

         quadDouble(var1, var2, var12, var13, 0.0F, var14, var15, 0.0F, var14, var15, var8, var12, var13, var8,
            var6.caseColor, var3, (float) Math.cos((var10 + var11) / 2), (float) Math.sin((var10 + var11) / 2), 0);
      }

      float var18 = var4 * 0.78F;
      float var19 = var8 - 0.10F * P;

      for (int var9 = 0; var9 < SEGMENTS; var9++) {
         float var10 = var9 * var7;
         float var11 = (var9 + 1) * var7;
         float var20 = (float) Math.cos(var10) * var4;
         float var21 = (float) Math.sin(var10) * var4;
         float var22 = (float) Math.cos(var11) * var4;
         float var23 = (float) Math.sin(var11) * var4;
         float var24 = (float) Math.cos(var10) * var18;
         float var25 = (float) Math.sin(var10) * var18;
         float var26 = (float) Math.cos(var11) * var18;
         float var27 = (float) Math.sin(var11) * var18;

         quadDouble(var1, var2, var20, var21, var8, var22, var23, var8, var26, var27, var19, var24, var25, var19,
            var6.bezel, var3, 0, 0, -1);
      }
   }

   private void drawDialAndHands(PoseStack.Pose var1, VertexConsumer var2, int var3, float var4, float var5, WatchColors var6) {
      float var7 = (float) (Math.PI * 2 / SEGMENTS);
      float var8 = var4 * 0.77F;
      float var9 = -var5 - 0.04F * P;

      for (int var10 = 0; var10 < SEGMENTS; var10++) {
         float var11 = var10 * var7;
         float var12 = (var10 + 1) * var7;
         float var13 = (float) Math.cos(var11) * var8;
         float var14 = (float) Math.sin(var11) * var8;
         float var15 = (float) Math.cos(var12) * var8;
         float var16 = (float) Math.sin(var12) * var8;

         quadDouble(var1, var2, 0.0F, 0.0F, var9, var13, var14, var9, var15, var16, var9, 0.0F, 0.0F, var9,
            var6.dial, var3, 0, 0, -1);
      }

      float var29 = -var5 * 0.015F * P;

      // 12 часовых делений
      float var17 = var9 - 0.015F * P;
      for (int var18 = 0; var18 < 12; var18++) {
         float var19 = (float) (var18 * Math.PI * 2 / 12.0 - Math.PI / 2);
         float var20 = var8 * 0.70F;
         float var21 = var8 * 0.94F;
         float var22 = 0.045F * P;
         float var23 = (float) Math.cos(var19);
         float var24 = (float) Math.sin(var19);
         float var25 = -var24 * var22;
         float var26 = var23 * var22;

         quadDouble(var1, var2,
            var23 * var20 - var25, var24 * var20 - var26, var17,
            var23 * var20 + var25, var24 * var20 + var26, var17,
            var23 * var21 + var25, var24 * var21 + var26, var17,
            var23 * var21 - var25, var24 * var21 - var26, var17,
            var6.markers, var3, 0, 0, -1);
      }

      long var30 = System.currentTimeMillis();
      double var32 = var30 / 1000.0;
      double var34 = var32 / 60.0;
      float var36 = (float) (Math.PI * 2 * (var34 % 1.0) - Math.PI / 2);
      float var37 = (float) (Math.PI * 2 * ((var34 / 12.0) % 1.0) - Math.PI / 2);
      float var38 = var17 - 0.02F * P;

      drawClockHand(var1, var2, var3, var38, var37, var8 * 0.44F, 0.065F * P, var6.hands);
      drawClockHand(var1, var2, var3, var38 - 0.008F * P, var36, var8 * 0.74F, 0.040F * P, var6.hands);

      float var39 = 0.12F * P;
      float var40 = var38 - 0.015F * P;
      for (int var18 = 0; var18 < 8; var18++) {
         float var19 = (float) (var18 * Math.PI * 2 / 8);
         float var20 = (float) ((var18 + 1) * Math.PI * 2 / 8);
         quadDouble(var1, var2,
            0.0F, 0.0F, var40,
            (float) Math.cos(var19) * var39, (float) Math.sin(var19) * var39, var40,
            (float) Math.cos(var20) * var39, (float) Math.sin(var20) * var39, var40,
            0.0F, 0.0F, var40,
            var6.hands, var3, 0, 0, -1);
      }
   }

   private static void drawClockHand(PoseStack.Pose var1, VertexConsumer var2, int var3,
                                     float var4, float var5, float var6, float var7, int var8) {
      float var9 = (float) Math.cos(var5);
      float var10 = (float) Math.sin(var5);
      float var11 = -var10 * var7;
      float var12 = var9 * var7;

      quadDouble(var1, var2,
         -var11, -var12, var4,
         var11, var12, var4,
         var9 * var6 + var11, var10 * var6 + var12, var4,
         var9 * var6 - var11, var10 * var6 - var12, var4,
         var8, var3, 0, 0, -1);
   }

   private void drawCrown(PoseStack.Pose var1, VertexConsumer var2, int var3, float var4, float var5, int var6) {
      float var7 = var4;
      float var8 = 0.38F * P;
      float var9 = 0.22F * P;
      float var10 = -var5 * 0.5F;

      quadDouble(var1, var2,
         var7 + var8, -var9, var10 - var9, var7 + var8, var9, var10 - var9,
         var7 + var8, var9, var10 + var9, var7 + var8, -var9, var10 + var9,
         var6, var3, 1, 0, 0);
      quadDouble(var1, var2,
         var7, -var9, var10 - var9, var7 + var8, -var9, var10 - var9,
         var7 + var8, -var9, var10 + var9, var7, -var9, var10 + var9,
         var6, var3, 0, -1, 0);
      quadDouble(var1, var2,
         var7, var9, var10 - var9, var7 + var8, var9, var10 - var9,
         var7 + var8, var9, var10 + var9, var7, var9, var10 + var9,
         var6, var3, 0, 1, 0);
      quadDouble(var1, var2,
         var7, -var9, var10 - var9, var7 + var8, -var9, var10 - var9,
         var7 + var8, var9, var10 - var9, var7, var9, var10 - var9,
         var6, var3, 0, 0, -1);
   }

   private static void quadDouble(PoseStack.Pose var1, VertexConsumer var2,
                                  float var3, float var4, float var5,
                                  float var6, float var7, float var8,
                                  float var9, float var10, float var11,
                                  float var12, float var13, float var14,
                                  int var15, int var16,
                                  float var17, float var18, float var19) {
      var2.addVertex(var1, var3, var4, var5).setColor(var15).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(var16).setNormal(var1, var17, var18, var19);
      var2.addVertex(var1, var6, var7, var8).setColor(var15).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(var16).setNormal(var1, var17, var18, var19);
      var2.addVertex(var1, var9, var10, var11).setColor(var15).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(var16).setNormal(var1, var17, var18, var19);
      var2.addVertex(var1, var12, var13, var14).setColor(var15).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(var16).setNormal(var1, var17, var18, var19);

      var2.addVertex(var1, var12, var13, var14).setColor(var15).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(var16).setNormal(var1, -var17, -var18, -var19);
      var2.addVertex(var1, var9, var10, var11).setColor(var15).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(var16).setNormal(var1, -var17, -var18, -var19);
      var2.addVertex(var1, var6, var7, var8).setColor(var15).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(var16).setNormal(var1, -var17, -var18, -var19);
      var2.addVertex(var1, var3, var4, var5).setColor(var15).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(var16).setNormal(var1, -var17, -var18, -var19);
   }

   private WatchColors colorsForStyle() {
      if (this.style.isMode(PEARL)) {
         return WatchColors.PEARL;
      } else if (this.style.isMode(MIDNIGHT)) {
         return WatchColors.MIDNIGHT;
      } else {
         return this.style.isMode(ROSE) ? WatchColors.ROSE : WatchColors.CLASSIC;
      }
   }

   private enum WatchColors {
      CLASSIC(0xFFD4A017, 0xFFF0CB52, 0xFF0C2448, 0xFFFFFFFF, 0xFFFFD700, 0xFF1A1A1A, 0xFFE0E0E0),
      PEARL(0xFFDCDCDC, 0xFFF5F5F5, 0xFFFFFFFF, 0xFF222222, 0xFF1A1A1A, 0xFF8A8A8A, 0xFFB0B0B0),
      MIDNIGHT(0xFF262626, 0xFF3B3B3B, 0xFF0F0F0F, 0xFF00E5FF, 0xFF00E5FF, 0xFF141414, 0xFF00E5FF),
      ROSE(0xFFC57C85, 0xFFE29DA6, 0xFFF5E8D4, 0xFF52222A, 0xFF52222A, 0xFFC57C85, 0xFFF5E8D4);

      final int caseColor;
      final int bezel;
      final int dial;
      final int markers;
      final int hands;
      final int strap;
      final int stitchColor;

      WatchColors(int var3, int var4, int var5, int var6, int var7, int var8, int var9) {
         this.caseColor = var3;
         this.bezel = var4;
         this.dial = var5;
         this.markers = var6;
         this.hands = var7;
         this.strap = var8;
         this.stitchColor = var9;
      }
   }
}
