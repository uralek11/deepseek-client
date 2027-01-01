package baritone.api.selection;

import baritone.api.utils.BetterBlockPos;
import net.minecraft.core.Direction;

public interface ISelectionManager {
   ISelection[] getSelections();

   ISelection[] removeAllSelections();

   ISelection getLastSelection();

   ISelection addSelection(ISelection var1);

   ISelection shift(ISelection var1, Direction var2, int var3);

   ISelection contract(ISelection var1, Direction var2, int var3);

   ISelection expand(ISelection var1, Direction var2, int var3);

   ISelection getOnlySelection();

   ISelection removeSelection(ISelection var1);

   ISelection addSelection(BetterBlockPos var1, BetterBlockPos var2);
}
