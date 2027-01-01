package sg.ec;

public class MacroHandler implements MinecraftAccess {
   public void onKeyInput(KeyInputEvent var1) {
      if (mc.gui.screen() == null && var1.isPressed()) {
         if (mc.player != null && mc.player.connection != null) {
            for (MacroManager.MacroTrigger var3 : DeepSeekClient.getInstance().getMacroManager().getMacros()) {
               if (var3.getKey() == var1.getKeyCode()) {
                  this.executeMacro(var3.getCommand());
               }
            }
         }
      }
   }

   public MacroHandler() {
      EventBus.subscribe(this, KeyInputEvent.class, this::onKeyInput);
   }

   private void executeMacro(String var1) {
      if (var1 != null && !var1.isEmpty()) {
         if (var1.startsWith("/")) {
            String var2 = var1.substring(1);
            if (!var2.isEmpty()) {
               mc.player.connection.sendCommand(var2);
            }
         } else {
            mc.player.connection.sendChat(var1);
         }
      }
   }
}
