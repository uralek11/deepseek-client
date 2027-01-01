package sg.mx;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(targets = "net.minecraft.world.item.ItemCooldowns$CooldownInstance")
public interface ItemCooldownsCooldownInstanceMixin {
   @Invoker("startTime")
   int callStartTime();

   @Invoker("endTime")
   int callEndTime();
}
