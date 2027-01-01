package sg.ec;

import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;

public class ArmorTweaks extends Module {
   private static final String HIDE_PLAYER_ARMOR = "Скрывать броню игроков";
   private static final String DURABILITY_COLOR = "Цвет по прочности";
   private static final String SETTINGS = "Настройки";
   private static final String ARMOR_TWEAKS = "Armor Tweaks";
   private static final String ARMOR_COLOR_DISPLAY = "Настройка цвета и отображения брони";
   public static final ModeSetting displayMode = new ModeSetting(SETTINGS, DURABILITY_COLOR, ArmorTweaks.DURABILITY_COLOR, HIDE_PLAYER_ARMOR);
   private static final float[][] durabilityColors = new float[][]{
      {0.6F, 0.0F, 0.0F},
      {0.8F, 0.0F, 0.0F},
      {1.0F, 0.0F, 0.0F},
      {1.0F, 0.2F, 0.0F},
      {1.0F, 0.4F, 0.0F},
      {1.0F, 0.6F, 0.0F},
      {1.0F, 0.8F, 0.0F},
      {1.0F, 1.0F, 0.0F},
      {0.9F, 1.0F, 0.0F},
      {0.7F, 1.0F, 0.0F},
      {0.5F, 1.0F, 0.0F},
      {0.0F, 0.6F, 0.0F},
      {0.0F, 0.7F, 0.0F},
      {0.0F, 0.8F, 0.0F},
      {0.0F, 0.9F, 0.0F},
      {0.0F, 1.0F, 0.0F},
      {0.2F, 1.0F, 0.2F},
      {0.4F, 1.0F, 0.4F},
      {0.6F, 1.0F, 0.6F},
      {0.8F, 1.0F, 0.8F},
      {1.0F, 1.0F, 1.0F}
   };

   public static float[] getDurabilityColor(float var0) {
      if (!(var0 < 0.0F) && !(var0 > 1.0F)) {
         int var1 = (int)(var0 * 100.0F / 5.0F);
         return durabilityColors[Math.min(var1, durabilityColors.length - 1)];
      } else {
         return new float[]{1.0F, 1.0F, 1.0F};
      }
   }

   public void getDurabilityColor(ArmorRenderEvent var1) {
      if (var1.isHumanoidArmor() && displayMode.isMode(HIDE_PLAYER_ARMOR)) {
         var1.setCancelled(true);
      } else if (displayMode.isMode(DURABILITY_COLOR)) {
         ItemStack var2 = var1.getStack();
         float var3 = 1.0F;
         if (var2.isDamaged()) {
            int var4_2 = var2.getMaxDamage();
            int var5 = var2.getDamageValue();
            var3 = (float)(var4_2 - var5) / var4_2;
         }

         float[] var4 = getDurabilityColor(var3);
         var1.setColor(ARGB.color((int)(var4[0] * 255.0F), (int)(var4[1] * 255.0F), (int)(var4[2] * 255.0F)));
      }
   }

   public ArmorTweaks() {
      super(ARMOR_TWEAKS, ARMOR_COLOR_DISPLAY, Category.Visuals);
      EventBus.subscribe(this, ArmorRenderEvent.class, this::getDurabilityColor);
      this.addSettings(displayMode);
   }
}
