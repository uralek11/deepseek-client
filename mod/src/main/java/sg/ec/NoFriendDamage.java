package sg.ec;

import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.player.Player;

public class NoFriendDamage extends Module {
   private static final String FRIENDLY_FIRE_DESCRIPTION = "Отключает возможность наносить урон друзьям";
   private static final String NO_FRIEND_DAMAGE = "No Friend Damage";

   public void cancelFriendAttack(AttackEvent var1) {
      if (var1.getTarget() instanceof Player var2) {
         String var4 = StringUtil.stripColor(var2.getName().getString());
         if (DeepSeekClient.getInstance().getFriendManager().isFriend(var4)) {
            var1.setCancelled(true);
         }
      }
   }

   public NoFriendDamage() {
      super(NO_FRIEND_DAMAGE, FRIENDLY_FIRE_DESCRIPTION, Category.Combat);
      EventBus.subscribe(this, AttackEvent.class, this::cancelFriendAttack);
   }
}
