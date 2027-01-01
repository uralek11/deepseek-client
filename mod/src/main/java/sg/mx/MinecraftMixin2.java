package sg.mx;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Minecraft.class)
public interface MinecraftMixin2 {
   @Accessor("rightClickDelay")
   int getRightClickDelay();

   @Accessor("rightClickDelay")
   void setRightClickDelay(int var1);

   @Invoker("startAttack")
   boolean invokeStartAttack();

   @Invoker("startUseItem")
   void invokeStartUseItem();
}
