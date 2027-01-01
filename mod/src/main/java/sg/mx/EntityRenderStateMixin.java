package sg.mx;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityRenderState.class)
public interface EntityRenderStateMixin {
   @Accessor("deepseekEntityId")
   int deepseek$getEntityId();

   @Accessor("deepseekEntityId")
   void deepseek$setEntityId(int var1);
}
