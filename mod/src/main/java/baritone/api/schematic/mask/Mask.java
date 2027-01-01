package baritone.api.schematic.mask;

import baritone.api.schematic.mask.operator.BinaryOperatorMask;
import baritone.api.schematic.mask.operator.NotMask;
import baritone.api.utils.BooleanBinaryOperators;
import net.minecraft.world.level.block.state.BlockState;

public interface Mask {
   default Mask union(Mask var1) {
      return new BinaryOperatorMask(this, var1, BooleanBinaryOperators.OR);
   }

   default Mask intersection(Mask var1) {
      return new BinaryOperatorMask(this, var1, BooleanBinaryOperators.AND);
   }

   boolean partOfMask(int var1, int var2, int var3, BlockState var4);

   int lengthZ();

   int widthX();

   int heightY();

   default Mask xor(Mask var1) {
      return new BinaryOperatorMask(this, var1, BooleanBinaryOperators.XOR);
   }

   default Mask not$A1() {
      return new NotMask(this);
   }
}
