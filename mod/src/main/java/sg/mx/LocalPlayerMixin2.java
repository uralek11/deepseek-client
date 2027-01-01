package sg.mx;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LocalPlayer.class)
public interface LocalPlayerMixin2 {
   @Invoker(value = "deepseek$legacySprintKey", remap = false)
   boolean deepseek$invokeLegacySprintKey(boolean var1);
}
