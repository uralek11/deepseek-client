package sg.ec;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class EntityCache implements MinecraftAccess {
   private static List<Entity> entities = List.of();
   private static List<LivingEntity> livingEntities = List.of();

   public EntityCache() {
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
   }

   public static LivingEntity findLivingEntity(Predicate<LivingEntity> var0) {
      for (LivingEntity var2 : livingEntities) {
         if (var0.test(var2)) {
            return var2;
         }
      }

      return null;
   }

   public static List<Entity> getEntities() {
      return entities;
   }

   public static List<LivingEntity> getLivingEntities() {
      return livingEntities;
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.level != null && mc.player != null) {
         List<Entity> var2 = new ArrayList<>();
         List<LivingEntity> var3 = new ArrayList<>();

         for (Entity var5 : mc.level.entitiesForRendering()) {
            var2.add(var5);
            if (var5 instanceof LivingEntity var6 && var6 != mc.player && var6.isAlive()) {
               var3.add(var6);
            }
         }

         var3.sort(Comparator.comparingDouble(var0 -> var0.distanceTo(mc.player)));
         entities = var2;
         livingEntities = var3;
      } else {
         entities = List.of();
         livingEntities = List.of();
      }
   }

   public void onWorldLoad(WorldLoadEvent var1) {
      FakePlayerCommand.discardFakePlayer();
      entities = List.of();
      livingEntities = List.of();
   }
}
