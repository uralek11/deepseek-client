package sg.ec;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import sg.mx.ItemCooldownsCooldownInstanceMixin;
import sg.mx.ItemCooldownsMixin;

public class CooldownsElement implements HudElement {
   private final Animation visibilityAnimation;
   private final Animation heightAnimation;
   private final Map<Item, CooldownsElement.CooldownAnimState> cooldownAnimations = new HashMap<>();
   private final Animation widthAnimation = new Animation(0.0F, 10.0F);
   private static final String COOLDOWNS = "Cooldowns";
   private final HudPanel panel;

   @Override
   public void render(HudRenderEvent var1) {
      GuiGraphicsExtractor var2 = var1.getGraphics();
      List<CooldownsElement.CooldownEntry> var3 = this.collectCooldowns();
      boolean var4 = var3.isEmpty();
      boolean var5 = mc.gui.screen() instanceof ChatScreen;
      float var6 = this.panel.getCurrentX();
      float var7 = this.panel.getCurrentY();
      float var8 = 16.0F;
      float var9 = 5.0F;
      this.visibilityAnimation.update(var4 && !var5 ? 0.0F : 1.0F);
      float var10 = this.visibilityAnimation.getValue();
      if (var10 <= 0.0F) {
         this.panel.setWidth(0.0F);
         this.panel.setHeight(0.0F);
      } else {
         float var11 = 75.0F;
         int var12 = var3.size();

         for (CooldownsElement.CooldownEntry var14_2 : var3) {
            float var15 = FontManager.semiboldFont[13].getStringWidth(var14_2.name());
            float var16 = FontManager.semiboldFont[13].getStringWidth(var14_2.timeStr());
            var11 = Math.max(var11, var15 + var16 + 30.0F);
         }

         this.widthAnimation.update(var11);
         this.heightAnimation.update(4.0F + var12 * 11.0F);
         float var13 = this.widthAnimation.getValue();
         float var14 = var8 + this.heightAnimation.getValue();
         this.panel.setWidth(var13);
         this.panel.setHeight(var14);
         HudBackgroundRenderer.drawGradientBackground(var6, var7, var13, var14, var10, var9, var9, var9, var9);
         ScissorStack.push(var6, var7, var13, var14);
         float var15 = FontManager.guiIcons[16].getStringWidth("v");
         FontManager.semiboldFont[14].drawComponent(var2, COOLDOWNS, var6 + 5.0F, var7 + 5.0F, HudBackgroundRenderer.getTextColorWithAlpha(var10));
         FontManager.guiIcons[18].drawComponent(var2, "v", var6 + var13 - var15 - 4.5F, var7 + 5.0F, HudBackgroundRenderer.getAccentColorWithAlpha(var10));
         boolean var16_2 = RenderTaskQueue.isPassActive();
         if (var16_2 && !var3.isEmpty()) {
            RenderTaskQueue.commitTasks();
         }

         int var17 = 0;

         for (CooldownsElement.CooldownEntry var19 : var3) {
            Item var20 = var19.item();
            CooldownsElement.CooldownAnimState var21 = this.cooldownAnimations.computeIfAbsent(var20, var0 -> new CooldownsElement.CooldownAnimState());
            var21.fadeAnimation.update(1.0F);
            float var22 = var21.fadeAnimation.getValue();
            float var23 = var17 * 11.0F;
            if (var21.slideAnimation.getValue() == 0.0F && var22 < 0.1F) {
               var21.slideAnimation.snapTo(var23);
            } else {
               var21.slideAnimation.update(var23);
            }

            String var24 = var19.name();
            String var25 = var19.timeStr();
            float var26 = FontManager.semiboldFont[13].getStringWidth(var25);
            float var27 = var7 + var21.slideAnimation.getValue() + 18.0F;
            RoundedRectShader.drawGlowRectCorners(var2, new ItemStack(var20), var6 + 5.0F, var27 + 1.0F, 8.0F, var22);
            if (var16_2 && !var3.isEmpty() && var17 == 0) {
               RenderTaskQueue.runTaskLists(RenderTaskQueue.RenderStage.HUD);
            }

            FontManager.semiboldFont[13].drawComponent(var2, var24, var6 + 16.0F, var27 + 1.5F, HudBackgroundRenderer.getTextColorWithAlpha(var22));
            FontManager.semiboldFont[13]
               .drawComponent(var2, var25, var6 + var13 - var26 - 4.5F, var27 + 1.5F, HudBackgroundRenderer.getAccentColorWithAlpha(var22));
            var17++;
         }

         this.cooldownAnimations.keySet().removeIf(var1x -> var3.stream().noneMatch(var1xx -> var1xx.item() == var1x));
         ScissorStack.pop();
      }
   }

   private List<CooldownsElement.CooldownEntry> collectCooldowns() {
      List<CooldownsElement.CooldownEntry> var1 = new ArrayList<>();
      if (mc.player == null) {
         return var1;
      }

      ItemCooldowns var2 = mc.player.getCooldowns();
      ItemCooldownsMixin var3 = (ItemCooldownsMixin)var2;
      Map<Identifier, ?> var4 = var3.getCooldowns();
      int var5 = var3.getTickCount();

      for (Entry<Identifier, ?> var7 : var4.entrySet()) {
         Item var8 = BuiltInRegistries.ITEM.get(var7.getKey()).<Item>map(Reference::value).orElse(null);
         if (var8 != null) {
            ItemStack var9 = new ItemStack(var8);
            ItemCooldownsCooldownInstanceMixin var10 = (ItemCooldownsCooldownInstanceMixin)var7.getValue();
            int var11 = var10.callStartTime();
            int var12 = var10.callEndTime();
            int var13 = var12 - var11;
            int var14 = var12 - var5;
            if (var13 > 0 && var14 > 0) {
               String var15 = this.formatTime(var14 / 20.0F);
               String var16 = var9.getHoverName().getString().replace("[", "").replace("]", "");
               if (!var15.isEmpty()) {
                  var1.add(new CooldownsElement.CooldownEntry(var8, var16, var15, var14));
               }
            }
         }
      }

      var1.sort((var0, var1x) -> {
         float var2x = FontManager.semiboldFont[13].getStringWidth(var0.name()) + FontManager.semiboldFont[13].getStringWidth(var0.timeStr());
         float var3x = FontManager.semiboldFont[13].getStringWidth(var1x.name()) + FontManager.semiboldFont[13].getStringWidth(var1x.timeStr());
         return Float.compare(var3x, var2x);
      });
      return var1;
   }

   public CooldownsElement(HudPanel var1) {
      this.heightAnimation = new Animation(0.0F, 10.0F);
      this.visibilityAnimation = new Animation(0.0F, 5.0F);
      this.panel = var1;
   }

   private String formatTime(float var1) {
      int var2 = (int)(var1 / 60.0F);
      int var3 = (int)(var1 % 60.0F);
      return String.format("%02d:%02d", var2, var3);
   }

   private static final class CooldownAnimState {
      final Animation fadeAnimation = new Animation(0.0F, 5.0F);
      final Animation slideAnimation = new Animation(0.0F, 22.0F);
   }

   private record CooldownEntry(Item item, String name, String timeStr, int remainingTicks) {
   }
}
