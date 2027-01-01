package sg.ec;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;

public class OnlineStaffElement implements HudElement {
   private static final String ONLINE = "Online";
   private final Animation visibilityAnimation;
   private final HudPanel panel;
   private final Map<String, OnlineStaffElement.StaffRowAnimation> rowAnimations;
   private static final String STAFF = "Staff";
   private final Animation heightAnimation;
   private final Animation widthAnimation = new Animation(0.0F, 10.0F);
   private static final String VANISH = "Vanish";

   private List<StaffEntry> getStaffEntries() {
      StaffListManager var1 = StaffListManager.getOnlinePlayerNames();
      if (var1 == null) {
         return new ArrayList<>();
      }

      List<StaffEntry> var2 = var1.getEntries();
      synchronized (var2) {
         return new ArrayList<>(var2);
      }
   }

   private float getTextWidth(Component var1) {
      return var1 != null && !var1.getString().isEmpty() ? FontManager.semiboldFont[13].drawString(var1) + 2.0F : 0.0F;
   }

   public OnlineStaffElement(HudPanel var1) {
      this.heightAnimation = new Animation(0.0F, 10.0F);
      this.visibilityAnimation = new Animation(0.0F, 5.0F);
      this.rowAnimations = new HashMap<>();
      this.panel = var1;
   }

   private String getStatusText(StaffEntry var1) {
      return var1.isVanished() ? VANISH : ONLINE;
   }

   @Override
   public void render(HudRenderEvent var1) {
      GuiGraphicsExtractor var2 = var1.getGraphics();
      List<StaffEntry> var3 = this.getStaffEntries();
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

         for (StaffEntry var13 : var3) {
            String var14 = this.getStatusText(var13);
            float var15 = this.getTextWidth(var13.getPrefix());
            float var16 = FontManager.semiboldFont[13].getStringWidth(var13.getName());
            float var17_2 = FontManager.semiboldFont[13].getStringWidth(var14);
            var11 = Math.max(var11, var15 + var16 + var17_2 + 18.0F);
         }

         boolean var12 = var5 && var4;
         this.widthAnimation.update(var12 ? 75.0F : var11);
         this.heightAnimation.update(4.0F + var3.size() * 11.0F);
         float var13_2 = this.widthAnimation.getValue();
         float var14_2 = var8 + this.heightAnimation.getValue();
         this.panel.setWidth(var13_2);
         this.panel.setHeight(var14_2);
         HudBackgroundRenderer.drawGradientBackground(var6, var7, var13_2, var14_2, var10, var9, var9, var9, var9);
         ScissorStack.push(var6, var7, var13_2, var14_2);
         float var15 = FontManager.guiIcons[16].getStringWidth("w");
         FontManager.semiboldFont[14].drawComponent(var2, STAFF, var6 + 5.0F, var7 + 5.0F, HudBackgroundRenderer.getTextColorWithAlpha(var10));
         FontManager.guiIcons[18].drawComponent(var2, "w", var6 + var13_2 - var15 - 4.5F, var7 + 5.0F, HudBackgroundRenderer.getAccentColorWithAlpha(var10));

         for (int var16_2 = 0; var16_2 < var3.size(); var16_2++) {
            StaffEntry var17 = var3.get(var16_2);
            OnlineStaffElement.StaffRowAnimation var18 = this.rowAnimations
               .computeIfAbsent(var17.getName().toLowerCase(), var0 -> new OnlineStaffElement.StaffRowAnimation());
            var18.alpha.update(1.0F);
            float var19 = var18.alpha.getValue();
            float var20 = var16_2 * 11.0F;
            if (var18.offsetY.getValue() == 0.0F && var19 < 0.1F) {
               var18.offsetY.snapTo(var20);
            } else {
               var18.offsetY.update(var20);
            }

            float var21 = var7 + var18.offsetY.getValue() + 18.0F;
            String var22 = this.getStatusText(var17);
            float var23 = FontManager.semiboldFont[13].getStringWidth(var22);
            int var24 = var17.isVanished() ? ColorUtil.applyAlphaFactor(-43691, var19) : HudBackgroundRenderer.getAccentColorWithAlpha(var19);
            float var25 = var6 + 5.5F;
            Component var26 = var17.getPrefix();
            if (var26 != null && !var26.getString().isEmpty()) {
               FontManager.semiboldFont[13].drawComponent(var2, var26, var25, var21 + 1.5F, HudBackgroundRenderer.getTextColorWithAlpha(var19));
               var25 += FontManager.semiboldFont[13].drawString(var26) + 2.0F;
            }

            FontManager.semiboldFont[13].drawComponent(var2, var17.getName(), var25, var21 + 1.5F, HudBackgroundRenderer.getTextColorWithAlpha(var19));
            FontManager.semiboldFont[13].drawComponent(var2, var22, var6 + var13_2 - var23 - 4.5F, var21 + 1.5F, var24);
         }

         this.rowAnimations.keySet().removeIf(var1x -> var3.stream().noneMatch(var1xx -> var1xx.getName().equalsIgnoreCase(var1x)));
         ScissorStack.pop();
      }
   }

   private static final class StaffRowAnimation {
      final Animation alpha = new Animation(0.0F, 5.0F);
      final Animation offsetY = new Animation(0.0F, 22.0F);
   }
}
