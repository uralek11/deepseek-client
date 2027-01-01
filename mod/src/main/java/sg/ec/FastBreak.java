package sg.ec;

import sg.mx.MultiPlayerGameModeMixin;

public class FastBreak extends Module {
   private static final String FAST_BLOCK_BREAK = "Ускоряет разрушение блоков на клиенте";
   private static final String FAST_BREAK = "Fast Break";
   private static final String ACCELERATION = "Ускорение";
   private final NumberSetting acceleration;

   public void onBlockDamage(BlockDamageEvent var1) {
      if (mc.player != null && mc.gameMode != null) {
         if (!mc.player.getAbilities().instabuild) {
            MultiPlayerGameModeMixin var2 = (MultiPlayerGameModeMixin)mc.gameMode;
            if (var1.getPhase() == BlockDamageEvent.DamagePhase.START) {
               var2.setDestroyDelay(0);
            } else {
               if (var1.getPhase() == BlockDamageEvent.DamagePhase.STOP && var2.getDestroyProgress() > this.acceleration.get()) {
                  var2.setDestroyProgress(1.0F);
               }
            }
         }
      }
   }

   public FastBreak() {
      super(FAST_BREAK, FAST_BLOCK_BREAK, Category.Player);
      this.acceleration = new NumberSetting(ACCELERATION, 0.8F, 0.1F, 1.0F, 0.1F);
      EventBus.subscribe(this, BlockDamageEvent.class, this::onBlockDamage);
      this.addSettings(this.acceleration);
   }
}
