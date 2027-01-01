package sg.ec;

import net.minecraft.world.entity.player.Player;

public class AutoLeave extends Module {
   private static final String SPAWN = "/spawn";
   private static final String HOME = "Домой";
   private final NumberSetting health;
   private static final String LEAVE_TYPE = "Тип ухода";
   private static final String HEALTH = "Здоровье";
   private static final String AUTO_LEAVE = "Auto Leave";
   private static final String ADMIN_VANISHED = "Администратор в ванише";
   private final BooleanSetting leaveOnlyAtPvpEnd;
   private static final String LOW_HEALTH = "Мало здоровья";
   private static final String PLAYER_NEARBY = "Рядом игрок";
   private static final String LEAVE_CONDITIONS_DESCRIPTION = "Выход по командам при малом HP, рядом с игроком или ванише модератора";
   private static final String HOME_COMMAND = "/home";
   private static final String SPAWN_LABEL = "Спавн";
   private static final String LEAVE_ONLY_AT_PVP_END = "Ливать только в конце пвп";
   private static final String LEAVE_IF = "Ливать если";
   private final ModeSetting leaveType;
   private final NumberSetting radiusSetting;
   private final BooleanGroupSetting leaveIf;
   private static final String RADIUS_SETTING = "Радиус";

   private boolean isAnyConditionEnabled() {
      return Boolean.TRUE.equals(this.leaveIf.enabledFor(LOW_HEALTH))
         || Boolean.TRUE.equals(this.leaveIf.enabledFor(PLAYER_NEARBY))
         || Boolean.TRUE.equals(this.leaveIf.enabledFor(ADMIN_VANISHED));
   }

   private void leaveServer() {
      if (!this.leaveOnlyAtPvpEnd.get() || PvpTimerTracker.isPvpActive()) {
         if (mc.player != null && mc.player.connection != null) {
            switch ((String)this.leaveType.get()) {
               case SPAWN_LABEL:
                  mc.player.connection.sendChat(SPAWN);
                  break;
               case HOME:
                  mc.player.connection.sendChat(HOME_COMMAND);
                  break;
               case "Хаб":
                  mc.player.connection.sendChat("/hub");
            }

            this.toggle();
         }
      }
   }

   public AutoLeave() {
      super(AUTO_LEAVE, LEAVE_CONDITIONS_DESCRIPTION, Category.Player);
      this.leaveIf = new BooleanGroupSetting(
         LEAVE_IF, new BooleanSetting(LOW_HEALTH, true), new BooleanSetting(PLAYER_NEARBY, true), new BooleanSetting(ADMIN_VANISHED, true)
      );
      this.leaveType = new ModeSetting(LEAVE_TYPE, SPAWN_LABEL, this::isAnyConditionEnabled, SPAWN_LABEL, HOME, "Хаб");
      this.leaveOnlyAtPvpEnd = new BooleanSetting(LEAVE_ONLY_AT_PVP_END, false, this::isAnyConditionEnabled);
      this.health = new NumberSetting(HEALTH, 15.0F, 1.0F, 20.0F, 1.0F, () -> Boolean.TRUE.equals(this.leaveIf.enabledFor(LOW_HEALTH)));
      this.radiusSetting = new NumberSetting(RADIUS_SETTING, 10.0F, 1.0F, 50.0F, 1.0F, () -> Boolean.TRUE.equals(this.leaveIf.enabledFor(PLAYER_NEARBY)));
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.leaveIf, this.leaveType, this.leaveOnlyAtPvpEnd, this.health, this.radiusSetting);
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null) {
         if (Boolean.TRUE.equals(this.leaveIf.enabledFor(LOW_HEALTH)) && mc.player.getHealth() <= this.health.get()) {
            this.leaveServer();
         } else if (Boolean.TRUE.equals(this.leaveIf.enabledFor(PLAYER_NEARBY)) && this.isPlayerNearby()) {
            this.leaveServer();
         } else {
            if (Boolean.TRUE.equals(this.leaveIf.enabledFor(ADMIN_VANISHED)) && this.isStaffVanished()) {
               this.leaveServer();
            }
         }
      }
   }

   private boolean isStaffVanished() {
      StaffListManager var1 = StaffListManager.getOnlinePlayerNames();
      if (var1 != null) {
         for (StaffEntry var3 : var1.getEntries()) {
            if (var3.isVanished()) {
               return true;
            }
         }
      }

      return !StaffListManager.getStaffEntries().isEmpty();
   }

   private boolean isPlayerNearby() {
      FriendManager var1 = DeepSeekClient.getInstance().getFriendManager();
      float var2 = this.radiusSetting.get();

      for (Player var4 : mc.level.players()) {
         if (var4 != mc.player && (var1 == null || !var1.isFriend(var4.getName().getString())) && mc.player.distanceTo(var4) <= var2) {
            return true;
         }
      }

      return false;
   }
}
