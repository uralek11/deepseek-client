package sg.mx;

import net.minecraft.client.player.ClientInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientInput.class)
public interface ClientInputMixin {
   @Accessor("keyPresses")
   void setKeyPresses(Input var1);

   @Accessor("moveVector")
   void setMoveVector(Vec2 var1);
}
