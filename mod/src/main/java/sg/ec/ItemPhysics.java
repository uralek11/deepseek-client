package sg.ec;

public class ItemPhysics extends Module {
   private static final String ITEM_PHYSICS = "Item Physics";
   private static final String SHRINK_ITEMS = "Уменьшить предметы";
   private final BooleanSetting shrinkItems;
   private static final String DROPPED_ITEM_PHYSICS = "Разбрасывает упавшие предметы с физикой на клиенте";

   public ItemPhysics() {
      super(ITEM_PHYSICS, DROPPED_ITEM_PHYSICS, Category.Visuals);
      this.shrinkItems = new BooleanSetting(SHRINK_ITEMS, false);
      EventBus.subscribe(this, ItemEntityRenderEvent.class, this::applyItemPhysics);
      this.addSettings(this.shrinkItems);
   }

   public void applyItemPhysics(ItemEntityRenderEvent var1) {
      var1.setPhysicsEnabled(true);
      if (this.shrinkItems.get()) {
         var1.setShrinkEnabled(true);
      }
   }
}
