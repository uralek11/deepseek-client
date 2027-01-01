package baritone.api.selection;

import baritone.api.utils.BetterBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.AABB;

public interface ISelection {
   BetterBlockPos pos1();

   ISelection contract(Direction var1, int var2);

   ISelection expand(Direction var1, int var2);

   BetterBlockPos max();

   ISelection shift(Direction var1, int var2);

   BetterBlockPos pos2();

   AABB aabb();

   BetterBlockPos min();

   Vec3i size();
}
