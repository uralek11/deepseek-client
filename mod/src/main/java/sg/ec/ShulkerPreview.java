package sg.ec;

import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;
import org.lwjgl.glfw.GLFW;

public class ShulkerPreview extends Module {
   private static final String TEXTURES_ICONS_SHULKER_VIEW_SHULKER_BOX_TOOLTIP = "textures/icons/shulker_view/shulker_box_tooltip.png";
   private static final int SLOT_OFFSET = 8;
   private static final String SHULKER_PREVIEW = "Shulker Preview";
   private static final String SHOW_IN_WORLD = "Отображать в мире";
   private static final String DEEPSEEK = "deepseek";
   private static final Identifier tooltipTexture = Identifier.fromNamespaceAndPath(DEEPSEEK, TEXTURES_ICONS_SHULKER_VIEW_SHULKER_BOX_TOOLTIP);
   private final BooleanSetting showInWorld;
   private static final String CONTAINS_27_ITEMS = "Содержит 27 предметов";
   private static final String SHULKER_PREVIEW_DESCRIPTION = "Показывает содержимое шалкера в подсказке и над блоком в мире";

   private void renderPreviewScaled(GuiGraphicsExtractor var1, ItemStack var2, int var3, int var4) {
      var1.nextStratum();
      var1.pose().pushMatrix();
      var1.pose().translate(var3, var4);
      var1.pose().scale(0.5F, 0.5F);
      var1.blit(RenderPipelines.GUI_TEXTURED, tooltipTexture, 0, 0, 0.0F, 0.0F, 176, 68, 176, 68, 256, 256, onTooltipEvent(var2));
      NonNullList<ItemStack> var5 = getContainerItems(var2);

      for (int var6 = 0; var6 < var5.size(); var6++) {
         ItemStack var7 = (ItemStack)var5.get(var6);
         if (!var7.isEmpty()) {
            int var8 = 8 + var6 % 9 * 18;
            int var9 = 8 + var6 / 9 * 18;
            var1.item(var7, var8, var9);
            var1.itemDecorations(mc.font, var7, var8, var9);
         }
      }

      var1.pose().popMatrix();
   }

   private void renderPreview(GuiGraphicsExtractor var1, ItemStack var2, int var3, int var4) {
      var1.nextStratum();
      var1.blit(RenderPipelines.GUI_TEXTURED, tooltipTexture, var3, var4, 0.0F, 0.0F, 176, 68, 176, 68, 256, 256, onTooltipEvent(var2));
      NonNullList<ItemStack> var5 = getContainerItems(var2);

      for (int var6 = 0; var6 < var5.size(); var6++) {
         ItemStack var7 = (ItemStack)var5.get(var6);
         if (!var7.isEmpty()) {
            int var8 = var3 + 8 + var6 % 9 * 18;
            int var9 = var4 + 8 + var6 / 9 * 18;
            var1.item(var7, var8, var9);
            var1.itemDecorations(mc.font, var7, var8, var9);
         }
      }
   }

   private void renderPreview(TooltipEvent var1) {
      var1.setCancelled(true);
      List<Component> var2 = List.of(var1.getStack().getHoverName(), Component.literal(CONTAINS_27_ITEMS).withStyle(ChatFormatting.GRAY));
      var1.getGraphics().setTooltipForNextFrame(mc.font, var2, Optional.empty(), var1.getMouseX(), var1.getMouseY());
   }

   public void renderInWorld(HudRenderEvent var1) {
      if (this.showInWorld.get() && mc.level != null && mc.player != null) {
         float var2 = var1.getDeltaTracker().getGameTimeDeltaPartialTick(false);
         GuiGraphicsExtractor var3 = var1.getGraphics();

         for (ItemEntity var5 : mc.level.getEntitiesOfClass(ItemEntity.class, mc.player.getBoundingBox().inflate(32.0))) {
            ItemStack var6 = var5.getItem();
            if (isShulkerBox(var6) && !renderPreviewScaled(var6)) {
               Vec3 var7 = ProjectionHelper.createEntityBox(var5, var2);
               Vector2f var8 = ProjectionHelper.createEntityBox(var7);
               if (var8 != null) {
                  int var9 = (int)(var8.x + 14.0F);
                  int var10 = (int)(var8.y - 20.0F);
                  this.renderPreviewScaled(var3, var6, var9, var10);
               }
            }
         }
      }
   }

   private static boolean isShiftDown() {
      long var0 = mc.getWindow().handle();
      return GLFW.glfwGetKey(var0, 340) == 1 || GLFW.glfwGetKey(var0, 344) == 1;
   }

   public ShulkerPreview() {
      super(SHULKER_PREVIEW, SHULKER_PREVIEW_DESCRIPTION, Category.Visuals);
      this.showInWorld = new BooleanSetting(SHOW_IN_WORLD, true);
      EventBus.subscribe(this, TooltipEvent.class, this::onTooltipEvent);
      EventBus.subscribe(this, HudRenderEvent.class, this::renderInWorld);
      this.addSettings(this.showInWorld);
   }

   public void onTooltipEvent(TooltipEvent var1) {
      if (isShulkerBox(var1.getStack())) {
         if (isShiftDown()) {
            var1.setCancelled(true);
            this.onTooltipEvent(var1.getGraphics(), var1.getStack(), var1.getMouseX(), var1.getMouseY());
         } else {
            this.renderPreview(var1);
         }
      }
   }

   private static boolean isShulkerBox(ItemStack var0) {
      return var0.getItem() instanceof BlockItem var1 && var1.getBlock() instanceof ShulkerBoxBlock;
   }

   private static boolean renderPreviewScaled(ItemStack var0) {
      ItemContainerContents var1 = (ItemContainerContents)var0.get(DataComponents.CONTAINER);
      if (var1 == null) {
         return true;
      }

      NonNullList<ItemStack> var2 = NonNullList.withSize(27, ItemStack.EMPTY);
      var1.copyInto(var2);

      for (ItemStack var4 : var2) {
         if (!var4.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   private void onTooltipEvent(GuiGraphicsExtractor var1, ItemStack var2, int var3, int var4) {
      int var5 = mc.getWindow().getGuiScaledWidth();
      int var6 = mc.getWindow().getGuiScaledHeight();
      int var7 = var3 + 12;
      int var8 = var4 + 12;
      if (var7 + 176 > var5) {
         var7 = var3 - 12 - 176;
      }

      if (var8 + 68 > var6) {
         var8 = var6 - 68 - 4;
      }

      if (var8 < 4) {
         var8 = 4;
      }

      if (var7 < 4) {
         var7 = 4;
      }

      this.renderPreview(var1, var2, var7, var8);
   }

   private static NonNullList<ItemStack> getContainerItems(ItemStack var0) {
      NonNullList<ItemStack> var1 = NonNullList.withSize(27, ItemStack.EMPTY);
      ItemContainerContents var2 = (ItemContainerContents)var0.get(DataComponents.CONTAINER);
      if (var2 != null) {
         var2.copyInto(var1);
      }

      return var1;
   }

   private static int onTooltipEvent(ItemStack var0) {
      if (var0.getItem() instanceof BlockItem var1 && var1.getBlock() instanceof ShulkerBoxBlock var2) {
         DyeColor var3 = var2.getColor();
         if (var3 != null) {
            return 0xFF000000 | var3.getTextureDiffuseColor();
         }
      }

      return 0xFF000000 | DyeColor.PURPLE.getTextureDiffuseColor();
   }
}
