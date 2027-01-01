package sg.ec;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;

public class KeybindsElement implements HudElement {
   private final Animation widthAnimation = new Animation(0.0F, 10.0F);
   private final Animation heightAnimation = new Animation(0.0F, 10.0F);
   private final HudPanel panel;
   private final Map<Module, Animation[]> animations;
   private static final String KEYBINDS = "Keybinds";
   private final Animation visibilityAnimation = new Animation(0.0F, 5.0F);

   @Override
   public void render(HudRenderEvent var1) {
      GuiGraphicsExtractor var2 = var1.getGraphics();
      List<Module> var3 = new ArrayList<>();

      for (Module var5_2 : DeepSeekClient.getInstance().getModuleManager().getModules()) {
         if (var5_2.getBind() != -100) {
            Animation[] var6_2 = this.animations.get(var5_2);
            float var7 = var6_2 != null ? var6_2[0].getValue() : 0.0F;
            if (var5_2.isEnabled() || var7 > 0.01F) {
               var3.add(var5_2);
            }
         }
      }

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
         int var12 = 0;

         for (Module var14_2 : var3) {
            if (var14_2.isEnabled()) {
               var12++;
            }

            String var15 = var14_2.getName();
            String var16 = KeyName.getKeyLabel(var14_2.getBind());
            var11 = Math.max(var11, FontManager.semiboldFont[13].getStringWidth(var16) + FontManager.semiboldFont[13].getStringWidth(var15) + 14.0F);
         }

         boolean var13 = var5 && var4;
         this.widthAnimation.update(var13 ? 75.0F : var11);
         this.heightAnimation.update(4.0F + var12 * 11.0F);
         float var14 = this.widthAnimation.getValue();
         float var15_2 = var8 + this.heightAnimation.getValue();
         this.panel.setWidth(var14);
         this.panel.setHeight(var15_2);
         HudBackgroundRenderer.drawGradientBackground(var6, var7, var14, var15_2, var10, var9, var9, var9, var9);
         ScissorStack.push(var6, var7, var14, var15_2);
         float var16_2 = FontManager.guiIcons[16].getStringWidth("t");
         FontManager.semiboldFont[14].drawComponent(var2, KEYBINDS, var6 + 5.0F, var7 + 5.0F, HudBackgroundRenderer.getTextColorWithAlpha(var10));
         FontManager.guiIcons[18].drawComponent(var2, "t", var6 + var14 - var16_2 - 4.5F, var7 + 5.0F, HudBackgroundRenderer.getAccentColorWithAlpha(var10));
         int var17 = 0;

         for (int var18 = 0; var18 < var3.size(); var18++) {
            Module var19 = var3.get(var18);
            boolean var20 = var19.isEnabled();
            Animation[] var21 = this.animations.computeIfAbsent(var19, var0 -> new Animation[]{new Animation(0.0F, 5.0F), new Animation(0.0F, 22.0F)});
            float var22 = 18.0F - (var17 == 0 ? 0.0F : var17 * 10.0F) + var18 * 11.0F;
            if (var21[1].getValue() == 0.0F && var21[0].getValue() < 0.1F) {
               var21[1].snapTo(var22);
            } else {
               var21[1].update(var22);
            }

            var21[0].update(var19.isEnabled() ? 1.0F : 0.0F);
            float var23 = var21[0].getValue();
            if (var23 < 0.01F) {
               var21[1].snapTo(0.0F);
            }

            float var24 = var7 + var21[1].getValue() - 2.0F;
            String var25 = var19.getName();
            String var26 = KeyName.getKeyLabel(var19.getBind());
            float var27 = FontManager.semiboldFont[13].getStringWidth(var26);
            float var28 = FontManager.semiboldFont[13].getStringWidth(var25);
            FontManager.semiboldFont[13].drawComponent(var2, var25, var6 + 5.5F, var24 + 3.5F, HudBackgroundRenderer.getTextColorWithAlpha(var23));
            FontManager.semiboldFont[13]
               .drawComponent(var2, var26, var6 + var14 - var27 - 4.5F, var24 + 3.5F, HudBackgroundRenderer.getAccentColorWithAlpha(var23));
            if (!var20) {
               var17++;
            }
         }

         this.animations.keySet().removeIf(var1x -> !var3.contains(var1x));
         ScissorStack.pop();
      }
   }

   public KeybindsElement(HudPanel var1) {
      this.animations = new HashMap<>();
      this.panel = var1;
   }
}
