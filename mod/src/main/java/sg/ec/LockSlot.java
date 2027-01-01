package sg.ec;

public class LockSlot extends Module {
   private static final String DROP_SLOT_BLOCKED = "Выброс предмета из слота %s был заблокирован";
   private static final String SELECT_SLOTS = "Выберите слоты";
   private static final String BLOCK_HOTBAR_DROP = "Блокирует выброс предметов с отмеченных слотов хотбара";
   private final BooleanGroupSetting lockedSlots;
   private static final String ONLY_IN_PVP = "Только при пвп";
   private static final String LOCK_SLOT = "Lock Slot";
   private final BooleanSetting onlyInPvp;

   public void onDropItem(DropItemEvent var1) {
      if (mc.player != null && !mc.player.getMainHandItem().isEmpty()) {
         if (!this.onlyInPvp.get() || PvpTimerTracker.isPvpActive()) {
            int var2 = var1.getSlot();
            if (this.lockedSlots.settingAt(var2).get()) {
               var1.setCancelled(true);
               ChatUtil.sendPrefixedMessage(DROP_SLOT_BLOCKED, var2 + 1);
            }
         }
      }
   }

   public LockSlot() {
      super(LOCK_SLOT, BLOCK_HOTBAR_DROP, Category.Player);
      this.onlyInPvp = new BooleanSetting(ONLY_IN_PVP, true);
      this.lockedSlots = new BooleanGroupSetting(
         SELECT_SLOTS,
         new BooleanSetting("1", false),
         new BooleanSetting("2", false),
         new BooleanSetting("3", false),
         new BooleanSetting("4", false),
         new BooleanSetting("5", false),
         new BooleanSetting("6", false),
         new BooleanSetting("7", false),
         new BooleanSetting("8", false),
         new BooleanSetting("9", false)
      );
      EventBus.subscribe(this, DropItemEvent.class, this::onDropItem);
      this.addSettings(this.onlyInPvp, this.lockedSlots);
   }
}
