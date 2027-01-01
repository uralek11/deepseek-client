package sg.ec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;

public class WindHop extends Module {
   private static final String BUTTON = "Кнопка";
   private final KeybindSetting button;
   private final ModeSetting bypass;
   private final NumberSetting rotationSpeed;
   private static final String BYPASS = "Обход";
   private long lastJumpTime;
   private boolean bundleActive;
   private static final String CHECK_BLOCKS_BELOW = "Проверять блоки под собой";
   private static final String WIND_HOP = "wind-hop";
   private static final String WIND_CHARGE_LAUNCH = "Подбрасывает зарядом ветра на максимальную высоту";
   private static final String ROTATION_SPEED = "Скорость поворота";
   private int alignedTicks;
   private static final String GRIM = "Grim";
   private boolean hopTriggered;
   private boolean jumpRequested;
   private static final String WIND_CHARGE_LABEL = "Заряд ветра";
   private final BooleanSetting checkBlocksBelow;
   private static final String WIND_HOP_NAME = "Wind Hop";
   private static final String POST_JUMP_DELAY_MS = "Задержка после прыжка (мс)";
   private final NumberSetting postJumpDelayMs;
   private boolean postJumpDelayActive;

   public void onMovementInput(MovementInputEvent var1) {
      if (this.jumpRequested) {
         var1.setJumpPressed(true);
         this.jumpRequested = false;
         if (this.postJumpDelayActive) {
            this.lastJumpTime = System.currentTimeMillis();
         }
      }
   }

   private boolean isRotationAligned() {
      Angle var1 = new Angle(mc.player.getYRot(), 90.0F);
      float var2 = this.rotationSpeed.get();
      this.getRotationManager().rotateTo(var1, 0.0F, var2, 0.0F, var2, 0.0F, var2, 999);
      boolean var3 = Math.abs(mc.player.getXRot() - 90.0F) <= 2.0F;
      this.alignedTicks = var3 ? this.alignedTicks + 1 : 0;
      return this.alignedTicks >= 2;
   }

   private void jump() {
      if (mc.player != null && mc.player.onGround()) {
         mc.player.jumpFromGround();
      }
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null && mc.gameMode != null) {
         BundleManager var2 = DeepSeekClient.getInstance().getHandlerManager().getBundleManager();
         if (this.bundleActive) {
            if (var2 != null && var2.isBusy(WIND_HOP)) {
               this.isRotationAligned();
               return;
            }

            this.bundleActive = false;
         }

         if (this.hopTriggered && var2 != null && !var2.isBusy(WIND_HOP)) {
            if (this.checkBlocksBelow.get() && !this.hasBlocksBelow()) {
               this.resetState();
            } else {
               WantedItem var3 = this.findWindCharge();
               int var4 = var3 != null ? InteractionHelper.moveItem(var3) : -1;
               if (var3 != null && var4 != -1 && !mc.player.getCooldowns().isOnCooldown(var3.getStack().copy())) {
                  boolean var5 = this.isRotationAligned();
                  long var6 = Math.round(this.postJumpDelayMs.get());
                  if (var6 == 0L) {
                     if (var5) {
                        this.findWindCharge(var2, var3, var4, true);
                     }
                  } else if (!this.postJumpDelayActive) {
                     if (var5) {
                        this.postJumpDelayActive = true;
                        this.jumpRequested = true;
                     }
                  } else if (this.lastJumpTime >= 0L) {
                     if (System.currentTimeMillis() - this.lastJumpTime >= var6) {
                        if (var5) {
                           this.findWindCharge(var2, var3, var4, false);
                        }
                     }
                  }
               } else {
                  this.resetState();
               }
            }
         }
      } else {
         this.resetState();
         this.bundleActive = false;
      }
   }

   private WantedItem findWindCharge() {
      return new WantedItem(Items.WIND_CHARGE.getDefaultInstance(), WIND_CHARGE_LABEL, false).ignoreNameCheck();
   }

   private void findWindCharge(BundleManager var1, WantedItem var2, int var3, boolean var4) {
      this.resetState();
      var1.startSwap(
         WIND_HOP,
         var3,
         mc.player.getInventory().getSelectedSlot(),
         InteractionHand.MAIN_HAND,
         BundleManager.BundleBypassMode.fromSetting(this.bypass),
         var2,
         var4 ? this::jump : null
      );
      this.bundleActive = var1.isBusy(WIND_HOP);
   }

   private void resetState() {
      this.hopTriggered = false;
      this.jumpRequested = false;
      this.postJumpDelayActive = false;
      this.alignedTicks = 0;
      this.lastJumpTime = -1L;
   }

   public WindHop() {
      super(WIND_HOP_NAME, WIND_CHARGE_LAUNCH, Category.Player);
      this.button = new KeybindSetting(BUTTON);
      this.bypass = new ModeSetting(BYPASS, GRIM, BundleManager.BundleBypassMode.MODE_NAMES);
      this.checkBlocksBelow = new BooleanSetting(CHECK_BLOCKS_BELOW, false);
      this.rotationSpeed = new NumberSetting(ROTATION_SPEED, 15.0F, 5.0F, 90.0F, 5.0F);
      this.postJumpDelayMs = new NumberSetting(POST_JUMP_DELAY_MS, 0.0F, 0.0F, 1000.0F, 10.0F);
      this.lastJumpTime = -1L;
      EventBus.subscribe(this, KeyInputEvent.class, this::onMovementInput);
      EventBus.subscribe(this, MovementInputEvent.class, this::onMovementInput);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      this.addSettings(this.button, this.bypass, this.checkBlocksBelow, this.rotationSpeed, this.postJumpDelayMs);
   }

   public void onWorldLoad(WorldLoadEvent var1) {
      this.resetState();
      this.bundleActive = false;
      BundleManager var2 = DeepSeekClient.getInstance().getHandlerManager().getBundleManager();
      if (var2 != null) {
         var2.cancel(WIND_HOP);
      }
   }

   public void onMovementInput(KeyInputEvent var1) {
      if (mc.player != null && mc.gui.screen() == null && var1.isPressed() && !this.hopTriggered && !this.bundleActive) {
         if (this.button.get() == var1.getKeyCode()) {
            if (mc.player.onGround()) {
               WantedItem var2 = this.findWindCharge();
               if (var2 != null && InteractionHelper.moveItem(var2) != -1) {
                  if (!mc.player.getCooldowns().isOnCooldown(var2.getStack().copy())) {
                     this.jumpRequested = false;
                     this.postJumpDelayActive = false;
                     this.hopTriggered = true;
                     this.lastJumpTime = -1L;
                  }
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      super.onDisable();
      BundleManager var1 = DeepSeekClient.getInstance().getHandlerManager().getBundleManager();
      if (var1 != null) {
         var1.cancel(WIND_HOP);
      }

      this.bundleActive = false;
      this.resetState();
   }

   private boolean hasBlocksBelow() {
      if (mc.level == null) {
         return false;
      }

      BlockPos var1 = BlockPos.containing(mc.player.getX(), mc.player.getY() - 0.01, mc.player.getZ());

      for (int var2 = 0; var2 < 4; var2++) {
         BlockPos var3 = var1.below(var2);
         if (!mc.level.getBlockState(var3).isAir() && !mc.level.getBlockState(var3).getCollisionShape(mc.level, var3).isEmpty()) {
            return true;
         }
      }

      return false;
   }
}
