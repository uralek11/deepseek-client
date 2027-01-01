package sg.ec;

import net.minecraft.core.BlockPos;

public class SendCoords extends Module {
   private static final String MODULE_NAME = "Send Coords";
   private static final long COOLDOWN_MS = 1000L;
   private static final String MODULE_DESCRIPTION = "Отправляет свои координаты в чат по бинду";
   private long lastSendTime;
   private final KeybindSetting sendCoordinates;
   private static final String BUTTON_SEND_COORDS = "Отправить координаты";

   public void onKeyInput(KeyInputEvent var1) {
      if (mc.player != null && mc.getConnection() != null && mc.gui.screen() == null && var1.setKeyCode()) {
         int var2 = this.sendCoordinates.get();
         boolean var3 = KeybindSetting.isChordKey(var2)
            ? (var1.getKeyCode() == KeybindSetting.getPrimaryKey(var2) || var1.getKeyCode() == KeybindSetting.getSecondaryKey(var2)) && KeyName.isKeyDown(var2)
            : var2 >= 0 && var2 == var1.getKeyCode();
         if (var3 && System.currentTimeMillis() - this.lastSendTime >= COOLDOWN_MS) {
            BlockPos var4 = mc.player.blockPosition();
            String var5 = "!" + var4.getX() + " " + var4.getY() + " " + var4.getZ();
            this.lastSendTime = System.currentTimeMillis();
            mc.getConnection().sendChat(var5);
         }
      }
   }

   public SendCoords() {
      super(MODULE_NAME, MODULE_DESCRIPTION, Category.Miscellaneous);
      this.sendCoordinates = new KeybindSetting(BUTTON_SEND_COORDS).withChord();
      EventBus.subscribe(this, KeyInputEvent.class, this::onKeyInput);
      this.addSettings(this.sendCoordinates);
   }
}
