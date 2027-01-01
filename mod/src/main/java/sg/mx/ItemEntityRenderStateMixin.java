package sg.mx;

import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemEntityRenderState.class)
public class ItemEntityRenderStateMixin {
   public boolean deepseekOnGround;
}
