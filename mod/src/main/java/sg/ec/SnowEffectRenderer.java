package sg.ec;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.renderer.WeatherEffectRenderer.ColumnInstance;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;

final class SnowEffectRenderer implements MinecraftAccess {
   private static final float MIN_RADIUS_SCALE = 0.24F;
   private final Map<Long, SnowEffectRenderer.SnowPatch> patches = new LinkedHashMap<>();
   private static final float twoPi = (float) (Math.PI * 2);
   private final Random random = new Random();
   private static final int SEGMENTS_PER_RING = 12;
   private long lastUpdateNanos;
   private static final float MIN_HEIGHT_SCALE = 0.065F;
   private float floatValue;
   private static final float fullTurn = (float) (Math.PI * 2);
   private static final float tau = (float) (Math.PI * 2);
   private static final float MAX_HEIGHT_SCALE = 0.19F;
   private static final float MAX_RADIUS_SCALE = 0.55F;
   private static final float fullCircle = (float) (Math.PI * 2);
   private static final int RING_COUNT = 3;
   private static final int MAX_PATCHES = 20;

   private void spawnSnowflake(WeatherRenderState var1) {
      if (!var1.snowColumns.isEmpty() && mc.level != null) {
         ColumnInstance var2 = (ColumnInstance)var1.snowColumns.get(this.random.nextInt(var1.snowColumns.size()));
         BlockPos var3 = new BlockPos(var2.x(), var2.bottomY() - 1, var2.z());
         if (mc.level.hasChunkAt(var3)) {
            BlockState var4 = mc.level.getBlockState(var3);
            if (mc.level.getFluidState(var3).isEmpty()) {
               VoxelShape var5 = var4.getCollisionShape(mc.level, var3);
               if (!var5.isEmpty()) {
                  long var6 = var3.asLong();
                  SnowEffectRenderer.SnowPatch var8 = this.patches.get(var6);
                  if (var8 != null) {
                     var8.growth = Math.min(1.0F, var8.growth + 0.025F);
                  } else {
                     float var9 = 0.22F + this.random.nextFloat() * 0.56F;
                     float var10 = 0.22F + this.random.nextFloat() * 0.56F;
                     double var11 = var5.max(Axis.Y, var9, var10);
                     if (Double.isFinite(var11) && !(var11 <= 0.0)) {
                        if (this.patches.size() >= 20) {
                           Iterator<Long> var13 = this.patches.keySet().iterator();
                           if (var13.hasNext()) {
                              var13.next();
                              var13.remove();
                           }
                        }

                        float var13_2 = Mth.lerp(this.random.nextFloat(), 0.24F, 0.55F);
                        float var14 = var13_2 * Mth.lerp(this.random.nextFloat(), 0.72F, 1.12F);
                        float var15 = Mth.lerp(this.random.nextFloat(), 0.065F, 0.19F);
                        float var16 = (this.random.nextFloat() - 0.5F) * var13_2 * 0.34F;
                        float var17 = (this.random.nextFloat() - 0.5F) * var14 * 0.34F;
                        float var18 = this.random.nextFloat() * tau;
                        float var19 = Mth.lerp(this.random.nextFloat(), 0.72F, 1.24F);
                        int var20 = 2 + this.random.nextInt(4);
                        int var21 = 5 + this.random.nextInt(5);
                        float var22 = Mth.lerp(this.random.nextFloat(), 0.035F, 0.105F);
                        float var23 = Mth.lerp(this.random.nextFloat(), 0.018F, 0.06F);
                        float var24 = this.random.nextFloat() * twoPi;
                        this.patches
                           .put(
                              var6,
                              new SnowEffectRenderer.SnowPatch(
                                 var3.getX() + var9,
                                 var3.getY() + var11 + 0.004,
                                 var3.getZ() + var10,
                                 var13_2,
                                 var14,
                                 var15,
                                 var16,
                                 var17,
                                 var18,
                                 var19,
                                 var20,
                                 var21,
                                 var22,
                                 var23,
                                 var24,
                                 0.045F
                              )
                           );
                     }
                  }
               }
            }
         }
      }
   }

   void updateAndRender(Vec3 var1, WeatherRenderState var2, Matrix4f var3, Matrix4f var4, float var5) {
      if (mc.level != null) {
         long var6 = System.nanoTime();
         if (this.lastUpdateNanos != 0L && var6 - this.lastUpdateNanos > 500000000L) {
            this.lastUpdateNanos = var6;
         } else {
            float var8 = this.lastUpdateNanos == 0L ? 0.016666668F : Math.min((float)(var6 - this.lastUpdateNanos) / 1.0E9F, 0.05F);
            this.lastUpdateNanos = var6;
            float var9 = Mth.lerp((var5 - 0.5F) / 1.5F, 0.01F, 0.02F);

            for (SnowEffectRenderer.SnowPatch var11 : this.patches.values()) {
               var11.growth = Math.min(1.0F, var11.growth + var8 * var9);
            }

            this.floatValue = this.floatValue + var8 * Mth.lerp((var5 - 0.5F) / 1.5F, 0.55F, 1.35F);
            int var10 = Math.min(3, (int)this.floatValue);
            this.floatValue -= var10;

            for (int var11_2 = 0; var11_2 < var10; var11_2++) {
               this.spawnSnowflake(var2);
            }

            this.updateAndRender(var1, var2.radius, var3, var4);
         }
      }
   }

   private static float updateAndRender(SnowEffectRenderer.SnowPatch var0, float var1) {
      float var2 = (float)Math.sin(var1 * var0.wobbleFrequency1 + var0.rotation) * var0.wobbleAmplitude1;
      float var3 = (float)Math.sin(var1 * var0.wobbleFrequency2 + var0.wobblePhase2) * var0.wobbleAmplitude2;
      return 1.0F + var2 + var3;
   }

   void reset() {
      this.patches.clear();
      this.floatValue = 0.0F;
      this.lastUpdateNanos = 0L;
   }

   private static int spawnSnowflake(float var0, float var1) {
      float var2 = (float)Mth.smoothstep(Mth.clamp(var0 / 0.24F, 0.0F, 1.0F));
      float var3 = 0.94F + 0.06F * (float)Math.cos(var1 - 0.8F);
      int var4 = Math.round(Mth.lerp(var2, 0.0F, Mth.lerp(var0, 224.0F, 246.0F)));
      int var5 = Math.round(Mth.lerp(var0, 184.0F, 244.0F) * var3);
      int var6 = Math.round(Mth.lerp(var0, 202.0F, 248.0F) * var3);
      int var7 = Math.round(Mth.lerp(var0, 218.0F, 252.0F) * var3);
      var5 = Mth.clamp(var5, 0, 255);
      var6 = Mth.clamp(var6, 0, 255);
      var7 = Mth.clamp(var7, 0, 255);
      return var4 << 24 | var5 << 16 | var6 << 8 | var7;
   }

   private static void updateAndRender(SnowEffectRenderer.SnowPatch var0) {
      float var1 = (float)Mth.smoothstep(var0.growth);
      float var2 = var0.radiusX * (0.34F + var1 * 0.66F);
      float var3 = var0.radiusZ * (0.34F + var1 * 0.66F);
      float var4 = var0.height * (0.18F + var1 * 0.82F);

      for (int var5 = 0; var5 < 3; var5++) {
         float var6 = var5 / 3.0F;
         float var7 = (var5 + 1) / 3.0F;
         float var8 = 1.0F - var6;
         float var9 = 1.0F - var7;
         float var10 = var4 * (float)Math.pow(1.0F - var8 * var8, var0.curve);
         float var11 = var4 * (float)Math.pow(1.0F - var9 * var9, var0.curve);
         float var12 = (float)Mth.smoothstep(var6);
         float var13 = (float)Mth.smoothstep(var7);

         for (int var14 = 0; var14 < 12; var14++) {
            float var15 = var0.rotation + var14 * fullCircle / 12.0F;
            float var16 = var0.rotation + (var14 + 1) * fullTurn / 12.0F;
            float var17 = 1.0F + (updateAndRender(var0, var15) - 1.0F) * (0.3F + var8 * 0.7F);
            float var18 = 1.0F + (updateAndRender(var0, var16) - 1.0F) * (0.3F + var8 * 0.7F);
            double var19 = var0.posX + var0.driftX * var12 + Math.cos(var15) * var2 * var8 * var17;
            double var21 = var0.posZ + var0.driftZ * var12 + Math.sin(var15) * var3 * var8 * var17;
            double var23 = var0.posX + var0.driftX * var12 + Math.cos(var16) * var2 * var8 * var18;
            double var25 = var0.posZ + var0.driftZ * var12 + Math.sin(var16) * var3 * var8 * var18;
            double var27 = var0.posX + var0.driftX * var13 + Math.cos(var16) * var2 * var9 * var18;
            double var29 = var0.posZ + var0.driftZ * var13 + Math.sin(var16) * var3 * var9 * var18;
            double var31 = var0.posX + var0.driftX * var13 + Math.cos(var15) * var2 * var9 * var17;
            double var33 = var0.posZ + var0.driftZ * var13 + Math.sin(var15) * var3 * var9 * var17;
            int var35 = spawnSnowflake(var6, var15);
            int var36 = spawnSnowflake(var6, var16);
            int var37 = spawnSnowflake(var7, var16);
            int var38 = spawnSnowflake(var7, var15);
            WorldEspShader.flushShapes(
               var19,
               var0.posY + var10,
               var21,
               var35,
               var23,
               var0.posY + var10,
               var25,
               var36,
               var27,
               var0.posY + var11,
               var29,
               var37,
               var31,
               var0.posY + var11,
               var33,
               var38
            );
         }
      }
   }

   private void updateAndRender(Vec3 var1, int var2, Matrix4f var3, Matrix4f var4) {
      double var5 = Mth.square(Math.max(12.0, var2 + 5.0));
      Iterator<SnowEffectRenderer.SnowPatch> var7 = this.patches.values().iterator();
      boolean var8 = false;

      while (var7.hasNext()) {
         SnowEffectRenderer.SnowPatch var9 = var7.next();
         BlockPos var10 = BlockPos.containing(var9.posX, var9.posY - 0.02, var9.posZ);
         if (mc.level.hasChunkAt(var10)) {
            if (mc.level.getBlockState(var10).getCollisionShape(mc.level, var10).isEmpty()) {
               var7.remove();
            } else {
               double var11 = var9.posX - var1.x;
               double var13 = var9.posZ - var1.z;
               if (!(var11 * var11 + var13 * var13 > var5)) {
                  updateAndRender(var9);
                  var8 = true;
               }
            }
         }
      }

      if (var8) {
         WorldEspShader.flushShapes(var3, var4, false, true);
      }
   }

   private static final class SnowPatch {
      private final float height;
      private final double posZ;
      private final double posX;
      private final float radiusX;
      private final int wobbleFrequency2;
      private final float wobbleAmplitude1;
      private final float rotation;
      private final float wobblePhase2;
      private final double posY;
      private final float curve;
      private final float wobbleAmplitude2;
      private final int wobbleFrequency1;
      private final float radiusZ;
      private float growth;
      private final float driftX;
      private final float driftZ;

      private SnowPatch(
         double var1,
         double var3,
         double var5,
         float var7,
         float var8,
         float var9,
         float var10,
         float var11,
         float var12,
         float var13,
         int var14,
         int var15,
         float var16,
         float var17,
         float var18,
         float var19
      ) {
         this.posX = var1;
         this.posY = var3;
         this.posZ = var5;
         this.radiusX = var7;
         this.radiusZ = var8;
         this.height = var9;
         this.driftX = var10;
         this.driftZ = var11;
         this.rotation = var12;
         this.curve = var13;
         this.wobbleFrequency1 = var14;
         this.wobbleFrequency2 = var15;
         this.wobbleAmplitude1 = var16;
         this.wobbleAmplitude2 = var17;
         this.wobblePhase2 = var18;
         this.growth = var19;
      }
   }
}
