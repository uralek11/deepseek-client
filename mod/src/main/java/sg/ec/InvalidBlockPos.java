package sg.ec;

import net.minecraft.core.BlockPos;

public class InvalidBlockPos extends BlockPos {
   public int getY() {
      throw new LinkageError("LOL");
   }

   public int getZ() {
      throw new LinkageError("LOL");
   }

   public int getX() {
      throw new LinkageError("LOL");
   }

   InvalidBlockPos() {
      super(6, 6, 6);
   }
}
