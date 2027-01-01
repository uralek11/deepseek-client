package baritone.api.process;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public interface IFollowProcess extends IBaritoneProcess {
   List<Entity> following();

   void pickup(Predicate<ItemStack> var1);

   void follow(Predicate<Entity> var1);

   default void cancel() {
      this.onLostControl();
   }

   Predicate<Entity> currentFilter();
}
