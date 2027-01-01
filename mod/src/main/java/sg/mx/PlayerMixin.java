package sg.mx;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Player.class)
public interface PlayerMixin {
   @Accessor("isInWeb")
   boolean isInWeb();

   @Accessor("isInWeb")
   void setIsInWeb(boolean var1);
}
