package baritone.process.elytra;

import dev.babbaj.pathfinder.NetherPathfinder;
import dev.babbaj.pathfinder.Octree;

public final class BlockStateOctreeInterface {
   private final NetherPathfinderContext context;
   private final long contextPtr;
   transient long chunkPtr;
   private int prevChunkX = Integer.MAX_VALUE;
   private int prevChunkZ = Integer.MAX_VALUE;

   public BlockStateOctreeInterface(NetherPathfinderContext var1) {
      this.context = var1;
      this.contextPtr = var1.context;
   }

   public boolean get0(int var1, int var2, int var3) {
      if ((var2 | 127 - var2) < 0) {
         return false;
      }

      int var4 = var1 >> 4;
      int var5 = var3 >> 4;
      if (this.chunkPtr == 0L | (var4 ^ this.prevChunkX | var5 ^ this.prevChunkZ) != 0) {
         this.prevChunkX = var4;
         this.prevChunkZ = var5;
         this.chunkPtr = NetherPathfinder.getOrCreateChunk(this.contextPtr, var4, var5);
      }

      return Octree.getBlock(this.chunkPtr, var1 & 15, var2 & 127, var3 & 15);
   }
}
