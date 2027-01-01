package sg.ec;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Camera;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;

public final class BloomParticleRenderer implements MinecraftAccess {
   private static final String DEEPSEEK = "deepseek";
   private static final Identifier bloomTexture = Identifier.fromNamespaceAndPath(DEEPSEEK, BloomParticleRenderer.TEXTURES_PARTICLES_BLOOM_PNG);
   private static final double twoPi = Math.PI * 2;
   private final List<BloomParticleRenderer.BloomParticle> particles = new ArrayList<>();
   private static final float twoPiFloat = (float) (Math.PI * 2);
   private static final String TEXTURES_PARTICLES_BLOOM_PNG = "textures/particles/bloom.png";
   private long lastSpawnTime;
   private static final BloomParticleRenderer instance = new BloomParticleRenderer();

   private void drawQuad(Vec3 var1, Vec3 var2, Vec3 var3, float var4, int var5) {
      Vec3 var6 = var2.scale(var4 * 0.5F);
      Vec3 var7 = var3.scale(var4 * 0.5F);
      Vec3 var8 = var1.subtract(var6).subtract(var7);
      Vec3 var9 = var1.add(var6).subtract(var7);
      Vec3 var10 = var1.add(var6).add(var7);
      Vec3 var11 = var1.subtract(var6).add(var7);
      WorldEspShader.flushShapes(
         bloomTexture,
         var8.x,
         var8.y,
         var8.z,
         var9.x,
         var9.y,
         var9.z,
         var10.x,
         var10.y,
         var10.z,
         var11.x,
         var11.y,
         var11.z,
         var5,
         var5,
         var5,
         var5,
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

   public void clear() {
      this.particles.clear();
      this.lastSpawnTime = 0L;
   }

   private void drawQuad(float var1, long var2) {
      ThreadLocalRandom var4 = ThreadLocalRandom.current();
      double var5 = var4.nextDouble(twoPi);
      double var7 = Math.sqrt(var4.nextDouble()) * var1;
      int var9 = (int)Math.floor(mc.player.getX() + Math.cos(var5) * var7);
      int var10 = (int)Math.floor(mc.player.getZ() + Math.sin(var5) * var7);
      int var11 = mc.level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var9, var10);
      if (!(Math.abs(var11 - mc.player.getY()) > 12.0) && var11 > mc.level.getMinY()) {
         BlockPos var12 = new BlockPos(var9, var11, var10);
         if (mc.level.getBlockState(var12).isAir() && mc.level.getFluidState(var12).isEmpty()) {
            Vec3 var13 = new Vec3(var9 + var4.nextDouble(0.15, 0.85), var11 + var4.nextDouble(0.35, 2.25), var10 + var4.nextDouble(0.15, 0.85));
            long var14 = var4.nextLong(4500L, 9000L);
            this.particles
               .add(
                  new BloomParticleRenderer.BloomParticle(
                     var13, var2, var2 + var14, var4.nextFloat() * twoPiFloat, var4.nextFloat(2.2F, 4.8F), var4.nextDouble(0.12, 0.48)
                  )
               );
         }
      }
   }

   private int withAlpha(int var1, float var2) {
      int var3 = Math.max(0, Math.min(255, Math.round(var2 * 255.0F)));
      return var3 << 24 | var1 & 16777215;
   }

   public static BloomParticleRenderer drawQuad() {
      return instance;
   }

   private boolean isNightTime() {
      long var1 = Math.floorMod(mc.level.getDefaultClockTime(), 24000L);
      return var1 >= 12500L && var1 <= 23500L;
   }

   public void drawQuad(WorldRenderEvent var1, boolean var2, boolean var3, int var4, float var5, float var6, int var7) {
      if (var2 && mc.level != null && mc.player != null && (!var3 || this.isNightTime())) {
         long var8 = System.currentTimeMillis();
         Iterator<BloomParticleRenderer.BloomParticle> var10 = this.particles.iterator();

         while (var10.hasNext()) {
            BloomParticleRenderer.BloomParticle var11 = var10.next();
            if (var8 >= var11.deathTime || var11.origin.distanceToSqr(mc.player.position()) > (var5 + 8.0F) * (var5 + 8.0F)) {
               var10.remove();
            }
         }

         if (this.particles.size() < var4 && var8 - this.lastSpawnTime >= Math.max(35L, 600L / Math.max(1, var4))) {
            this.drawQuad(var5, var8);
            this.lastSpawnTime = var8;
         }

         if (!this.particles.isEmpty()) {
            Camera var11_2 = mc.gameRenderer.mainCamera();
            Vector3fc var12 = var11_2.leftVector();
            Vector3fc var13 = var11_2.upVector();
            Vec3 var14 = new Vec3(-var12.x(), -var12.y(), -var12.z());
            Vec3 var15 = new Vec3(var13.x(), var13.y(), var13.z());

            for (BloomParticleRenderer.BloomParticle var17 : this.particles) {
               float var18 = (float)(var8 - var17.birthTime) / 1000.0F;
               float var19 = (float)(var8 - var17.birthTime) / (float)(var17.deathTime - var17.birthTime);
               float var20 = Math.min(1.0F, Math.min(var19 * 5.0F, (1.0F - var19) * 5.0F));
               float var21 = 0.45F + 0.55F * (float)Math.pow(0.5 + 0.5 * Math.sin(var18 * var17.pulseSpeed + var17.phase), 2.0);
               float var22 = Math.max(0.0F, var20 * var21);
               Vec3 var23 = var17.origin
                  .add(
                     Math.sin(var18 * 0.7F + var17.phase) * var17.drift,
                     Math.sin(var18 * 1.15F + var17.phase * 1.7F) * 0.22,
                     Math.cos(var18 * 0.62F + var17.phase) * var17.drift
                  );
               float var24 = var6 * (0.65F + var21 * 0.35F);
               this.drawQuad(var23, var14, var15, var24 * 2.8F, this.withAlpha(var7, var22 * 0.16F));
               this.drawQuad(var23, var14, var15, var24, this.withAlpha(var7, var22));
            }

            WorldEspShader.renderTextured(var1.getModelViewMatrix(), var1.getProjectionMatrix());
         }
      } else {
         this.particles.clear();
      }
   }

   private record BloomParticle(Vec3 origin, long birthTime, long deathTime, float phase, float pulseSpeed, double drift) {
   }
}
