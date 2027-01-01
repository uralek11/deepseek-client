package sg.mx;

import com.mojang.math.Transformation;
import java.util.Optional;
import net.minecraft.client.renderer.item.SpecialModelWrapper.Unbaked;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import sg.ec.SkullModelTransform;

@Mixin(Unbaked.class)
public abstract class UnbakedMixin {
   @Shadow
   public abstract Identifier base();

   @Shadow
   public abstract Optional<Transformation> transformation();

   @Shadow
   public abstract net.minecraft.client.renderer.special.SpecialModelRenderer.Unbaked<?> specialModel();

   @ModifyArg(
      method = "bake",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/item/SpecialModelWrapper;<init>(Lnet/minecraft/client/renderer/special/SpecialModelRenderer;Lnet/minecraft/client/renderer/item/ModelRenderProperties;Lorg/joml/Matrix4fc;)V"
      ),
      index = 2
   )
   private Matrix4fc restoreLegacyHeadTransform(Matrix4fc var1) {
      return SkullModelTransform.applyLegacyHeadTransform(
         var1,
         this.base().toString(),
         this.specialModel() instanceof net.minecraft.client.renderer.special.PlayerHeadSpecialRenderer.Unbaked,
         this.transformation().isPresent()
      );
   }
}
