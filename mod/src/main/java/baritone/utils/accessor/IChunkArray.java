package baritone.utils.accessor;

import java.util.concurrent.atomic.AtomicReferenceArray;
import net.minecraft.world.level.chunk.LevelChunk;

public interface IChunkArray {
   void copyFrom(IChunkArray var1);

   int centerX();

   AtomicReferenceArray<LevelChunk> getChunks();

   int viewDistance();

   int centerZ();
}
