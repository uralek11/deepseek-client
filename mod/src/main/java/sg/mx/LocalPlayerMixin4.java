package sg.mx;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LocalPlayer.class)
public interface LocalPlayerMixin4 {
   @Invoker("isSlowDueToUsingItem")
   boolean invokeIsSlowDueToUsingItem();

   @Invoker("itemUseSpeedMultiplier")
   float invokeItemUseSpeedMultiplier();

   @Accessor("yRotLast")
   float getYRotLast();

   @Accessor("xRotLast")
   float getXRotLast();

   @Accessor("xLast")
   double getXLast();

   @Accessor("yLast")
   double getYLast();

   @Accessor("zLast")
   double getZLast();

   @Accessor("lastSentInput")
   void setLastSentInput(Input var1);

   @Accessor("wasSprinting")
   void setWasSprinting(boolean var1);

   @Accessor("wasSprinting")
   boolean getWasSprinting();
}
