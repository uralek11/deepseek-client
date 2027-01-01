package sg.mx;

import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemEntityRenderState.class)
public interface ItemEntityRenderStateMixin2 {
   @Accessor("deepseekOnGround")
   boolean deepseek$isOnGround();

   @Accessor("deepseekOnGround")
   void deepseek$setOnGround(boolean var1);
}
