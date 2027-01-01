package sg.ec;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockOverlay extends Module {
   private BlockPos lastBlockPos;
   private static final String NEBULA_MAIN = "Небула: основной";
   private Direction targetedDirection;
   private boolean flag;
   private final IntSetting nebulaShadow;
   private static final String NEBULA_HIGHLIGHT = "Небула: блик";
   private AABB targetBox;
   private final NumberSetting nebulaSpeed;
   private final BooleanSetting onlyTargetedSide;
   private static final String OUTLINE = "Обводка";
   private static final String BLOCK_OVERLAY = "Block Overlay";
   private static final String NEBULA_SHADER_ON_BLOCK = "Накладывает шейдер Небула на выделенный блок";
   private AABB renderBox;
   private final IntSetting nebulaMain;
   private final IntSetting nebulaHighlight;
   private static final String OPACITY = "Прозрачность";
   private AABB currentBox;
   private final BooleanSetting outline;
   private static final String ONLY_TARGETED_SIDE = "Только сторона под прицелом";
   private final BooleanSetting animationEnabled;
   private static final String NEBULA_SPEED = "Небула: скорость";
   private final NumberSetting opacity;
   private static final String NEBULA_SHADOW = "Небула: тень";
   private static final String ANIMATION = "Анимация";
   private final Animation boxAnimation;

   private static void addLine(VertexConsumer var0, Pose var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, float var9) {
      float var10 = var5 - var2;
      float var11 = var6 - var3;
      float var12 = var7 - var4;
      float var13 = (float)(1.0 / Math.sqrt(var10 * var10 + var11 * var11 + var12 * var12));
      float var14 = var10 * var13;
      float var15 = var11 * var13;
      float var16 = var12 * var13;
      var0.addVertex(var1, var2, var3, var4).setColor(var8).setNormal(var1, var14, var15, var16).setLineWidth(var9);
      var0.addVertex(var1, var5, var6, var7).setColor(var8).setNormal(var1, var14, var15, var16).setLineWidth(var9);
   }

   public void onWorldRender(WorldRenderEvent var1) {
      if (this.flag && this.renderBox != null && mc.level != null) {
         AABB var2 = this.renderBox;
         Direction var3 = this.targetedDirection;
         this.flag = false;
         BlockNebulaShader.getInstance()
            .getInstance(
               var2,
               var1.getModelViewMatrix(),
               var1.getProjectionMatrix(),
               this.nebulaMain.get(),
               this.nebulaShadow.get(),
               this.nebulaHighlight.get(),
               this.nebulaSpeed.get(),
               this.opacity.get(),
               var3
            );
      }
   }

   private AABB getAnimatedBox(BlockPos var1, AABB var2) {
      if (!this.animationEnabled.get()) {
         this.lastBlockPos = var1.immutable();
         this.currentBox = var2;
         this.targetBox = var2;
         this.boxAnimation.snapTo(1.0F);
         return var2;
      }

      if (this.targetBox == null) {
         this.lastBlockPos = var1.immutable();
         this.currentBox = var2;
         this.targetBox = var2;
         this.boxAnimation.snapTo(1.0F);
         return var2;
      }

      if (!var1.equals(this.lastBlockPos)) {
         AABB var3 = getAnimatedBox(this.currentBox, this.targetBox, this.boxAnimation.getValue());
         this.currentBox = var3;
         this.targetBox = var2;
         this.lastBlockPos = var1.immutable();
         this.boxAnimation.snapTo(0.0F);
      }

      this.boxAnimation.update(1.0F);
      return getAnimatedBox(this.currentBox, this.targetBox, this.boxAnimation.getValue());
   }

   private void getAnimatedBox(BlockOutlineEvent var1, AABB var2, Direction var3) {
      Vec3 var4 = var1.getCameraPos();
      float var5 = (float)(var2.minX - var4.x);
      float var6 = (float)(var2.minY - var4.y);
      float var7 = (float)(var2.minZ - var4.z);
      float var8 = (float)(var2.maxX - var4.x);
      float var9 = (float)(var2.maxY - var4.y);
      float var10 = (float)(var2.maxZ - var4.z);
      int var11 = ColorUtil.applyAlphaFactor(this.nebulaMain.get(), this.opacity.get());
      float var12 = mc.getWindow().getAppropriateLineWidth();
      PoseStack var13 = var1.getPoseStack();
      var1.getSubmitNodeCollector().submitCustomGeometry(var13, RenderTypes.lines(), (var9x, var10x) -> {
         if (var3 == null) {
            getAnimatedBox(var10x, var9x, var5, var6, var7, var8, var9, var10, var11, var12);
         } else {
            getAnimatedBox(var10x, var9x, var3, var5, var6, var7, var8, var9, var10, var11, var12);
         }
      });
   }

   private static void getAnimatedBox(
      VertexConsumer var0, Pose var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, float var9
   ) {
      addLine(var0, var1, var2, var3, var4, var5, var3, var4, var8, var9);
      addLine(var0, var1, var5, var3, var4, var5, var3, var7, var8, var9);
      addLine(var0, var1, var5, var3, var7, var2, var3, var7, var8, var9);
      addLine(var0, var1, var2, var3, var7, var2, var3, var4, var8, var9);
      addLine(var0, var1, var2, var6, var4, var5, var6, var4, var8, var9);
      addLine(var0, var1, var5, var6, var4, var5, var6, var7, var8, var9);
      addLine(var0, var1, var5, var6, var7, var2, var6, var7, var8, var9);
      addLine(var0, var1, var2, var6, var7, var2, var6, var4, var8, var9);
      addLine(var0, var1, var2, var3, var4, var2, var6, var4, var8, var9);
      addLine(var0, var1, var5, var3, var4, var5, var6, var4, var8, var9);
      addLine(var0, var1, var5, var3, var7, var5, var6, var7, var8, var9);
      addLine(var0, var1, var2, var3, var7, var2, var6, var7, var8, var9);
   }

   private Direction getAnimatedBox(BlockPos var1) {
      return mc.hitResult instanceof BlockHitResult var2 && var1.equals(var2.getBlockPos()) ? var2.getDirection() : null;
   }

   public void getAnimatedBox(BlockOutlineEvent var1) {
      BlockPos var2 = var1.getBlockPos();
      if (this.isEnabled() && mc.level != null && var2 != null) {
         VoxelShape var3 = var1.getShape();
         AABB var4 = var3 != null && !var3.isEmpty()
            ? var3.bounds().move(var2.getX(), var2.getY(), var2.getZ())
            : new AABB(var2.getX(), var2.getY(), var2.getZ(), var2.getX() + 1, var2.getY() + 1, var2.getZ() + 1);
         var4 = var4.inflate(0.001);
         AABB var5 = this.getAnimatedBox(var2, var4);
         Direction var6 = this.onlyTargetedSide.get() ? this.getAnimatedBox(var2) : null;
         this.renderBox = var5;
         this.targetedDirection = var6;
         this.flag = true;
         if (this.outline.get()) {
            this.getAnimatedBox(var1, var5, var6);
         }

         var1.setCancelled(true);
      }
   }

   private static void getAnimatedBox(
      VertexConsumer var0, Pose var1, Direction var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9, float var10
   ) {
      switch (var2) {
         case DOWN:
            addLine(var0, var1, var3, var4, var5, var6, var4, var5, var9, var10);
            addLine(var0, var1, var6, var4, var5, var6, var4, var8, var9, var10);
            addLine(var0, var1, var6, var4, var8, var3, var4, var8, var9, var10);
            addLine(var0, var1, var3, var4, var8, var3, var4, var5, var9, var10);
            break;
         case UP:
            addLine(var0, var1, var3, var7, var5, var6, var7, var5, var9, var10);
            addLine(var0, var1, var6, var7, var5, var6, var7, var8, var9, var10);
            addLine(var0, var1, var6, var7, var8, var3, var7, var8, var9, var10);
            addLine(var0, var1, var3, var7, var8, var3, var7, var5, var9, var10);
            break;
         case NORTH:
            addLine(var0, var1, var3, var4, var5, var6, var4, var5, var9, var10);
            addLine(var0, var1, var6, var4, var5, var6, var7, var5, var9, var10);
            addLine(var0, var1, var6, var7, var5, var3, var7, var5, var9, var10);
            addLine(var0, var1, var3, var7, var5, var3, var4, var5, var9, var10);
            break;
         case SOUTH:
            addLine(var0, var1, var3, var4, var8, var6, var4, var8, var9, var10);
            addLine(var0, var1, var6, var4, var8, var6, var7, var8, var9, var10);
            addLine(var0, var1, var6, var7, var8, var3, var7, var8, var9, var10);
            addLine(var0, var1, var3, var7, var8, var3, var4, var8, var9, var10);
            break;
         case WEST:
            addLine(var0, var1, var3, var4, var5, var3, var4, var8, var9, var10);
            addLine(var0, var1, var3, var4, var8, var3, var7, var8, var9, var10);
            addLine(var0, var1, var3, var7, var8, var3, var7, var5, var9, var10);
            addLine(var0, var1, var3, var7, var5, var3, var4, var5, var9, var10);
            break;
         case EAST:
            addLine(var0, var1, var6, var4, var5, var6, var4, var8, var9, var10);
            addLine(var0, var1, var6, var4, var8, var6, var7, var8, var9, var10);
            addLine(var0, var1, var6, var7, var8, var6, var7, var5, var9, var10);
            addLine(var0, var1, var6, var7, var5, var6, var4, var5, var9, var10);
      }
   }

   private static AABB getAnimatedBox(AABB var0, AABB var1, float var2) {
      float var3 = Mth.clamp(var2, 0.0F, 1.0F);
      return new AABB(
         Mth.lerp(var3, var0.minX, var1.minX),
         Mth.lerp(var3, var0.minY, var1.minY),
         Mth.lerp(var3, var0.minZ, var1.minZ),
         Mth.lerp(var3, var0.maxX, var1.maxX),
         Mth.lerp(var3, var0.maxY, var1.maxY),
         Mth.lerp(var3, var0.maxZ, var1.maxZ)
      );
   }

   @Override
   public void onDisable() {
      this.flag = false;
      this.renderBox = null;
      this.targetedDirection = null;
      super.onDisable();
   }

   public BlockOverlay() {
      super(BLOCK_OVERLAY, NEBULA_SHADER_ON_BLOCK, Category.Visuals);
      this.nebulaMain = new IntSetting(NEBULA_MAIN, false, -13369498);
      this.nebulaShadow = new IntSetting(NEBULA_SHADOW, false, -16777174);
      this.nebulaHighlight = new IntSetting(NEBULA_HIGHLIGHT, false, -5570561);
      this.nebulaSpeed = new NumberSetting(NEBULA_SPEED, 1.0F, 0.0F, 5.0F, 0.1F);
      this.opacity = new NumberSetting(OPACITY, 0.5F, 0.0F, 1.0F, 0.05F);
      this.onlyTargetedSide = new BooleanSetting(ONLY_TARGETED_SIDE, false);
      this.animationEnabled = new BooleanSetting(ANIMATION, true);
      this.outline = new BooleanSetting(OUTLINE, true);
      this.boxAnimation = new Animation(1.0F, 8.0F);
      EventBus.subscribe(this, BlockOutlineEvent.class, this::getAnimatedBox);
      EventBus.subscribe(this, WorldRenderEvent.class, this::onWorldRender);
      this.addSettings(
         this.nebulaMain, this.nebulaShadow, this.nebulaHighlight, this.nebulaSpeed, this.opacity, this.onlyTargetedSide, this.animationEnabled, this.outline
      );
   }
}
