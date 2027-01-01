package baritone.process.elytra;

import baritone.Baritone;
import baritone.api.event.events.BlockChangeEvent;
import baritone.utils.accessor.IPalettedContainer;
import dev.babbaj.pathfinder.NetherPathfinder;
import dev.babbaj.pathfinder.Octree;
import dev.babbaj.pathfinder.PathSegment;
import java.lang.ref.SoftReference;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.util.BitStorage;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PaletteResize;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.phys.Vec3;

public final class NetherPathfinderContext {
   private static final BlockState AIR_BLOCK_STATE = Blocks.AIR.defaultBlockState();
   public final Object cullingLock = new Object();
   final long context;
   private final long seed;
   private final ExecutorService executor;

   public boolean hasChunk(ChunkPos var1) {
      return NetherPathfinder.hasChunkFromJava(this.context, var1.x(), var1.z());
   }

   public void raytrace(int var1, double[] var2, double[] var3, boolean[] var4, double[] var5) {
      NetherPathfinder.raytrace(this.context, NetherPathfinder.CACHE_MISS_SOLID, var1, var2, var3, var4, var5);
   }

   public void queueForPacking(LevelChunk var1) {
      SoftReference<LevelChunk> var2 = new SoftReference<>(var1);
      this.executor.execute(() -> {
         LevelChunk var2x = var2.get();
         if (var2x != null) {
            long var3 = NetherPathfinder.getOrCreateChunk(this.context, var2x.getPos().x(), var2x.getPos().z());
            writeChunkData(var2x, var3);
         }
      });
   }

   public NetherPathfinderContext(long var1) {
      this.context = NetherPathfinder.newContext(var1);
      this.seed = var1;
      this.executor = Executors.newSingleThreadExecutor();
   }

   public void destroy() {
      this.cancel();
      this.executor.shutdownNow();

      try {
         while (!this.executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS)) {
         }
      } catch (InterruptedException var1) {
         var1.printStackTrace();
      }

      NetherPathfinder.freeContext(this.context);
   }

   public static boolean isSupported() {
      return NetherPathfinder.isThisSystemSupported();
   }

   public CompletableFuture<PathSegment> pathFindAsync(BlockPos var1, BlockPos var2) {
      return CompletableFuture.supplyAsync(
         () -> {
            PathSegment var3 = NetherPathfinder.pathFind(
               this.context,
               var1.getX(),
               var1.getY(),
               var1.getZ(),
               var2.getX(),
               var2.getY(),
               var2.getZ(),
               true,
               false,
               10000,
               !Baritone.settings().elytraPredictTerrain.value
            );
            if (var3 == null) {
               throw new PathCalculationException("Path calculation failed");
            } else {
               return var3;
            }
         },
         this.executor
      );
   }

   private static void writeChunkData(LevelChunk var0, long var1) {
      try {
         LevelChunkSection[] var3_2 = var0.getSections();

         for (int var4 = 0; var4 < 8; var4++) {
            LevelChunkSection var5 = var3_2[var4];
            if (var5 != null) {
               PalettedContainer<BlockState> var6 = var5.getStates();
               IPalettedContainer<BlockState> var7 = (IPalettedContainer<BlockState>)var6;
               int var8 = -1;
               if (var7.getPalette().maybeHas(var0x -> var0x.equals(AIR_BLOCK_STATE))) {
                  var8 = var7.getPalette().idFor(AIR_BLOCK_STATE, PaletteResize.noResizeExpected());
               }

               BitStorage var9 = var7.getStorage();
               if (var9 != null) {
                  long[] var10 = var9.getRaw();
                  int var11 = var9.getSize();
                  int var12 = var9.getBits();
                  long var13 = (1L << var12) - 1L;
                  int var15 = var4 << 4;
                  int var16 = 0;

                  for (int var17 = 0; var16 < var10.length && var17 < var11; var16++) {
                     long var18 = var10[var16];

                     for (int var20 = 0; var20 <= 64 - var12 && var17 < var11; var17++) {
                        int var21 = (int)(var18 >> var20 & var13);
                        int var22 = var17 & 15;
                        int var23 = var15 + (var17 >> 8);
                        int var24 = var17 >> 4 & 15;
                        Octree.setBlock(var1, var22, var23, var24, var21 != var8);
                        var20 += var12;
                     }
                  }
               }
            }
         }

         Octree.setIsFromJava(var1);
      } catch (Exception var3) {
         var3.printStackTrace();
         throw new RuntimeException(var3);
      }
   }

   public long getSeed() {
      return this.seed;
   }

   public void queueCacheCulling(int var1, int var2, int var3, BlockStateOctreeInterface var4) {
      this.executor.execute(() -> {
         synchronized (this.cullingLock) {
            var4.chunkPtr = 0L;
            NetherPathfinder.cullFarChunks(this.context, var1, var2, var3);
         }
      });
   }

   public boolean raytrace(Vec3 var1, Vec3 var2) {
      return NetherPathfinder.isVisible(this.context, NetherPathfinder.CACHE_MISS_SOLID, var1.x, var1.y, var1.z, var2.x, var2.y, var2.z);
   }

   public void queueBlockUpdate(BlockChangeEvent var1) {
      this.executor.execute(() -> {
         ChunkPos var2 = var1.getChunkPos();
         long var3 = NetherPathfinder.getChunkPointer(this.context, var2.x(), var2.z());
         if (var3 != 0L) {
            var1.getBlocks().forEach(var2x -> {
               BlockPos var3x = (BlockPos)var2x.first();
               if (var3x.getY() < 128) {
                  boolean var4 = var2x.second() != AIR_BLOCK_STATE;
                  Octree.setBlock(var3, var3x.getX() & 15, var3x.getY(), var3x.getZ() & 15, var4);
               }
            });
         }
      });
   }

   public void cancel() {
      NetherPathfinder.cancel(this.context);
   }

   public boolean raytrace(double var1, double var3, double var5, double var7, double var9, double var11) {
      return NetherPathfinder.isVisible(this.context, NetherPathfinder.CACHE_MISS_SOLID, var1, var3, var5, var7, var9, var11);
   }

   public boolean raytrace(int var1, double[] var2, double[] var3, int var4) {
      switch (var4) {
         case 0:
            return NetherPathfinder.isVisibleMulti(this.context, NetherPathfinder.CACHE_MISS_SOLID, var1, var2, var3, false) == -1;
         case 1:
            return NetherPathfinder.isVisibleMulti(this.context, NetherPathfinder.CACHE_MISS_SOLID, var1, var2, var3, true) == -1;
         case 2:
            return NetherPathfinder.isVisibleMulti(this.context, NetherPathfinder.CACHE_MISS_SOLID, var1, var2, var3, true) != -1;
         default:
            throw new IllegalArgumentException("lol");
      }
   }

   public static final class Visibility {
      public static final int ALL = 0;
      public static final int NONE = 1;
      public static final int ANY = 2;

      private Visibility() {
      }
   }
}
