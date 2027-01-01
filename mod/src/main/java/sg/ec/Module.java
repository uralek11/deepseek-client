package sg.ec;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;

public abstract class Module implements MinecraftAccess {
   private String name;
   private Category category;
   private String description;
   private static final String CONST_NULL = "NULL";
   private int bind;
   private List<Setting<?>> settings = new ObjectArrayList();
   private static boolean configLoading = false;
   private boolean enabled;
   private final Animation animation = new Animation(0.0F, 8.0F, Easing.linear);

   public Module(String var1, String var2, Category var3) {
      this.name = var1;
      this.description = var2;
      this.category = var3;
      this.bind = -100;
   }

   public Category getCategory() {
      return this.category;
   }

   public Module(String var1, Category var2, int var3) {
      this.name = var1;
      this.description = CONST_NULL;
      this.category = var2;
      this.bind = var3;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public List<Setting<?>> getSettings() {
      return this.settings;
   }

   public void getName(String var1) {
      this.description = var1;
   }

   public int getBind() {
      return this.bind;
   }

   public void onEnable() {
      this.animation.update(1.0F);
      if (!configLoading) {
         SoundUtil.playSound(Sounds.getToggleSoundName(true));
         NotificationManager.showRoundedColored(NotificationType.SUCCESS, this.name + " включен");
      }

      EventBus.register(this);
   }

   public void setSilently(boolean var1) {
      this.enabled = var1;
      this.animation.snapTo(var1 ? 1.0F : 0.0F);
   }

   public Module(String var1, Category var2) {
      this.name = var1;
      this.description = CONST_NULL;
      this.category = var2;
      this.bind = -100;
   }

   public void addSettings(List<Setting<?>> var1) {
      this.settings = var1;
   }

   public void addSettings(Category var1) {
      this.category = var1;
   }

   public static void setConfigLoading(boolean var0) {
      configLoading = var0;
   }

   public void addSettings(Setting<?>... var1) {
      this.settings.addAll(List.of(var1));
   }

   public void onDisable() {
      this.animation.update(0.0F);
      if (!configLoading) {
         SoundUtil.playSound(Sounds.getToggleSoundName(false));
         NotificationManager.showRoundedColored(NotificationType.ERROR, this.name + " выключен");
      }

      EventBus.unregister(this);
   }

   public final void toggle() {
      this.setEnabled(!this.enabled);
   }

   public final void setEnabled(boolean var1) {
      if (this.enabled != var1) {
         this.enabled = var1;
         if (this.enabled) {
            this.onEnable();
         } else {
            this.onDisable();
         }
      }
   }

   public String getName() {
      return this.name;
   }

   public Animation getAnimation() {
      return this.animation;
   }

   public String setEnabled() {
      return this.description;
   }

   public static boolean isConfigLoading() {
      return configLoading;
   }

   public void setName(String var1) {
      this.name = var1;
   }

   public void setBind(int var1) {
      this.bind = var1;
   }
}
