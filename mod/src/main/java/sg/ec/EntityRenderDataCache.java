package sg.ec;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public final class EntityRenderDataCache {
   private static final Map<LivingEntityRenderState, CosmeticEntry> CACHE = new IdentityHashMap<>();

   public static CosmeticEntry removeEntry(LivingEntityRenderState var0) {
      return CACHE.remove(var0);
   }

   public static CosmeticEntry getEntry(LivingEntityRenderState var0) {
      return CACHE.get(var0);
   }

   private EntityRenderDataCache() {
   }

   public static void getEntry(LivingEntityRenderState var0, CosmeticEntry var1) {
      CACHE.put(var0, var1);
   }
}
