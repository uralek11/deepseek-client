package sg.ec;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;

public final class SkullModelTransform {
   private static final String MINECRAFT_ITEM_TEMPLATE_SKULL = "minecraft:item/template_skull";

   private SkullModelTransform() {
   }

   public static Matrix4fc applyLegacyHeadTransform(Matrix4fc var0, String var1, boolean var2, boolean var3) {
      return (Matrix4fc)(var2 && !var3 && MINECRAFT_ITEM_TEMPLATE_SKULL.equals(var1)
         ? new Matrix4f(var0).translate(0.5F, 0.0F, 0.5F).rotate(new Quaternionf(1.0F, 0.0F, 0.0F, 0.0F))
         : var0);
   }
}
