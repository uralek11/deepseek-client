package sg.ec;

import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;

public class AutoContract extends Module {
   private static final String TARGET_FOUND = "Цель найдена.";
   private static final String YOUR_TARGET = "Ваша цель";
   private static final String CONTRACT_GET = "/contract get";
   private static final String TARGET_NOT_SET = "Цель не установлена, используйте .autocontract <ник>.";
   private final NumberSetting targetGrief;
   private boolean retryPending;
   private static final String AUTO_CONTRACT = "Автоматическое получение контракта на цель";
   private static final String PVP_MODE_DISABLING = "Активен PvP режим, отключение.";
   private static final String SERVER_FULL = "К сожалению сервер переполнен";
   private static final String TOGGLE_KEY = "Клавиша отключения";
   private boolean targetCheckPending;
   private static final String AUTO_CONTRACT_NAME = "Auto Contract";
   private static final String WAIT_20_SECONDS = "Подождите 20 секунд!";
   private final KeybindSetting toggleKey;
   private static final String LARGE_PLAYER_FLOW = "большой поток игроков";
   private static final String DONT_SPAM = "Не спамь!";
   private static final String FAILED = "Не получилось";
   private static final String GRIEFING = "Гриф";
   private final AtomicBoolean busy;
   private final Stopwatch retryTimer;

   private void abortWithMessage(String var1) {
      if (this.busy.compareAndSet(false, true)) {
         mc.execute(() -> {
            try {
               ChatUtil.sendPrefixedMessage(var1);
               if (this.isEnabled()) {
                  this.setEnabled(false);
               }
            } finally {
               this.busy.set(false);
            }
         });
      }
   }

   @Override
   public void onEnable() {
      if (AutoContractCommand.targetNickname == null) {
         if (mc.player != null) {
            ChatUtil.sendPrefixedMessage(TARGET_NOT_SET);
         }

         this.setSilently(false);
      } else {
         AnarchySwitcher.setTargetGrief(this.targetGrief.get().intValue());
         AnarchySwitcher.startSwitch();
         super.onEnable();
      }
   }

   public void onKeyInput(KeyInputEvent var1) {
      if (mc.gui.screen() == null && var1.isPressed()) {
         if (this.toggleKey.get() != -1 && this.toggleKey.get() == var1.getKeyCode()) {
            this.toggle();
         }
      }
   }

   public void onKeyInput(PacketDirectionEvent var1) {
      if (var1.isReceive()) {
         if (PvpTimerTracker.isPvpActive()) {
            this.abortWithMessage(PVP_MODE_DISABLING);
         } else if (AutoContractCommand.targetNickname == null) {
            this.abortWithMessage(TARGET_NOT_SET);
         } else if (var1.getPacket() instanceof ClientboundLoginPacket) {
            this.targetCheckPending = true;
         } else {
            if (var1.getPacket() instanceof ClientboundSystemChatPacket var2) {
               String var3 = var2.content().getString();
               if (var3.contains(YOUR_TARGET) && var3.contains(AutoContractCommand.targetNickname)) {
                  ChatUtil.sendPrefixedMessage(TARGET_FOUND);
                  this.toggle();
                  return;
               }

               if (var3.contains(YOUR_TARGET) || var3.contains(DONT_SPAM) || var3.contains(FAILED)) {
                  this.targetCheckPending = false;
                  this.retryPending = true;
                  this.retryTimer.reset();
               }

               if (var3.contains(SERVER_FULL) || var3.contains(WAIT_20_SECONDS) || var3.contains(LARGE_PLAYER_FLOW)) {
                  this.retryPending = true;
                  this.retryTimer.reset();
               }
            }
         }
      }
   }

   public AutoContract() {
      super(AUTO_CONTRACT_NAME, AUTO_CONTRACT, Category.Miscellaneous);
      this.targetGrief = new NumberSetting(GRIEFING, 1.0F, 1.0F, 54.0F, 1.0F);
      this.toggleKey = new KeybindSetting(TOGGLE_KEY);
      this.retryTimer = new Stopwatch();
      this.retryPending = false;
      this.targetCheckPending = false;
      this.busy = new AtomicBoolean();
      EventBus.subscribe(this, PacketDirectionEvent.class, this::onKeyInput);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, KeyInputEvent.class, this::onKeyInput);
      this.addSettings(this.targetGrief, this.toggleKey);
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.getConnection() != null) {
         if (this.retryPending && this.retryTimer.hasElapsed(600L)) {
            AnarchySwitcher.setTargetGrief(this.targetGrief.get().intValue());
            AnarchySwitcher.startSwitch();
            this.retryPending = false;
         }

         if (this.targetCheckPending) {
            boolean var2 = false;

            for (PlayerInfo var4 : mc.getConnection().getOnlinePlayers()) {
               if (var4.getProfile().name().equals(AutoContractCommand.targetNickname)) {
                  var2 = true;
                  break;
               }
            }

            if (var2) {
               mc.player.connection.sendChat(CONTRACT_GET);
               this.targetCheckPending = false;
            }
         }
      }
   }
}
