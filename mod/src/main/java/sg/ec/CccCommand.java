package sg.ec;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.commands.SharedSuggestionProvider;

public class CccCommand extends Command implements MinecraftAccess {
   private static final String A_Z0_9_3_4 = "[a-z0-9]{3,4}";

   private void sendCodeToFriends() {
      if (mc.player != null && mc.player.connection != null && mc.getConnection() != null) {
         for (FriendManager.FriendEntry var2 : DeepSeekClient.getInstance().getFriendManager().getFriends()) {
            String var3 = var2.getName();

            for (PlayerInfo var5 : mc.getConnection().getOnlinePlayers()) {
               if (var5.getProfile().name().equals(var3)) {
                  mc.player.connection.sendChat("/clan invite " + var3);
                  break;
               }
            }
         }
      }
   }

   @Override
   public void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1) {
      var1.executes(var1x -> {
         if (mc.player != null && mc.player.connection != null) {
            String var2 = this.generateCode();
            mc.player.connection.sendChat("/clan create " + var2);
            this.sendCodeToFriends();
            return 1;
         } else {
            return 1;
         }
      });
   }

   private String generateCode() {
      String chars = "abcdefghijklmnopqrstuvwxyz0123456789";
      java.util.concurrent.ThreadLocalRandom rnd = java.util.concurrent.ThreadLocalRandom.current();
      int len = 3 + rnd.nextInt(2); // [a-z0-9]{3,4}
      StringBuilder sb = new StringBuilder(len);
      for (int i = 0; i < len; i++) {
         sb.append(chars.charAt(rnd.nextInt(chars.length())));
      }
      return sb.toString();
   }

   public CccCommand() {
      super("ccc");
   }
}
