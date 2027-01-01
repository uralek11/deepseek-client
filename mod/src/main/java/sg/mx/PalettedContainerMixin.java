package sg.mx;

import baritone.utils.accessor.IPalettedContainer;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import net.minecraft.util.BitStorage;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(PalettedContainer.class)
public abstract class PalettedContainerMixin<T> implements IPalettedContainer<T> {
   private static final MethodHandle DATA_GETTER;
   private static final String PALETTEDCONTAINER_HAS_MORE_THAN_ONE_DATA_FIELD = "PalettedContainer has more than one Data field.";
   private static final String PALETTEDCONTAINER_HAS_NO_DATA_FIELD = "PalettedContainer has no Data field.";
   private static final String PALETTEDCONTAINER_MAY_NOT_ACCESS_ITS_OWN_FIELD = "PalettedContainer may not access its own field?!";

   @Override
   public Palette<T> getPalette() {
      return this.data().getPalette();
   }

   @Override
   public BitStorage getStorage() {
      return this.data().getStorage();
   }

   @Unique
   private IPalettedContainer.IData<T> data() {
      try {
         return (IPalettedContainer.IData<T>)(Object)DATA_GETTER.invoke((PalettedContainer)((PalettedContainer)(Object) this));
      } catch (Throwable var1) {
         throw sneaky(var1, RuntimeException.class);
      }
   }

   @Unique
   private static <T extends Throwable> T sneaky(Throwable var0, Class<T> var1) throws T {
      return var1.cast(var0);
   }

   static {
      Field var0 = null;

      for (Field var4 : PalettedContainer.class.getDeclaredFields()) {
         Class<?> var5 = var4.getType();
         if (IPalettedContainer.IData.class.isAssignableFrom(var5) && (var4.getModifiers() & 24) == 0 && !var4.isSynthetic()) {
            if (var0 != null) {
               throw new IllegalStateException(PALETTEDCONTAINER_HAS_MORE_THAN_ONE_DATA_FIELD);
            }

            var0 = var4;
         }
      }

      if (var0 == null) {
         throw new IllegalStateException(PALETTEDCONTAINER_HAS_NO_DATA_FIELD);
      }

      MethodHandle var1;
      try {
         var1 = MethodHandles.lookup().unreflectGetter(var0);
      } catch (IllegalAccessException var2) {
         throw new IllegalStateException(PALETTEDCONTAINER_MAY_NOT_ACCESS_ITS_OWN_FIELD, var2);
      }

      MethodType var2_2 = MethodType.methodType(IPalettedContainer.IData.class, PalettedContainer.class);
      DATA_GETTER = MethodHandles.explicitCastArguments(var1, var2_2);
   }
}
