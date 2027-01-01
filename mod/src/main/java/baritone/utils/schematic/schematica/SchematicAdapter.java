package baritone.utils.schematic.schematica;

import baritone.api.schematic.IStaticSchematic;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import sg.ec.SchematicaSchematic;

public final class SchematicAdapter implements IStaticSchematic {
   private final SchematicaSchematic schematic;

   @Override
   public int lengthZ() {
      return this.schematic.getBlockStates().getLength();
   }

   @Override
   public BlockState getDirect(int var1, int var2, int var3) {
      return this.schematic.getBlockStates().getBlockState(new BlockPos(var1, var2, var3));
   }

   @Override
   public int widthX() {
      return this.schematic.getBlockStates().getWidth();
   }

   @Override
   public int heightY() {
      return this.schematic.getBlockStates().getHeight();
   }

   public SchematicAdapter(SchematicaSchematic var1) {
      this.schematic = var1;
   }

   @Override
   public BlockState desiredState(int var1, int var2, int var3, BlockState var4, List<BlockState> var5) {
      return this.getDirect(var1, var2, var3);
   }
}
