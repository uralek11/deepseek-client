package sg.ec;

import net.minecraft.world.entity.LivingEntity;

public class HitBoxes extends Module {
   private static final String HITBOX_SIZE = "Изменяет размеры хитбоксов существ";
   private static final String HIT_BOXES = "Hit Boxes";
   private static final String SIZE = "Размер";
   public static final NumberSetting size = new NumberSetting(SIZE, 0.2F, 0.0F, 1.0F, 0.05F);
   private final BooleanSetting showHitbox;
   private static final String SHOW_HITBOX = "Показывать хитбокс";

   public HitBoxes() {
      super(HIT_BOXES, HITBOX_SIZE, Category.Combat);
      this.showHitbox = new BooleanSetting(SHOW_HITBOX, true);
      EventBus.subscribe(this, PickRadiusEvent.class, this::applyEntityHitbox);
      EventBus.subscribe(this, EntityHitboxEvent.class, this::applyEntityHitbox);
      this.addSettings(size, this.showHitbox);
   }

   public void applyEntityHitbox(EntityHitboxEvent var1) {
      if (var1.getEntity() instanceof LivingEntity) {
         if (this.showHitbox.get()) {
            var1.setExpansion(size.get());
         }
      }
   }

   public void applyEntityHitbox(PickRadiusEvent var1) {
      if (var1.getEntity() instanceof LivingEntity) {
         var1.setRadius(size.get());
      }
   }
}
