package sg.ec;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public class UseTracker extends Module {
   private static final String LOST = "потерял";
   private static final String POP_COLOR = "Цвет попа";
   private static final String CHAT_TOTEMS_CONSUMABLES_REPORT = "Сообщает в чат о тотемах и расходуемых предметах других игроков";
   private final BooleanSetting chamsOnPop;
   private static final List<UseTracker.TotemPopChamEntry> activePops = new ArrayList<>();
   private static final String TRACK_POPPED_TOTEMS = "Отслеживать снесенные тотемы";
   private static final String TRACK_EATING_DRINKING = "Отслеживать доедание/допивание";
   private final BooleanSetting trackPoppedTotems;
   private static final String CHAMS_ON_POP = "Чамс при попе";
   private static final String USED = "использовал";
   private final BooleanSetting trackEatingDrinking;
   private static final String TEXTURES_ITEM_TOTEM_OF_UNDYING_PNG = "textures/item/totem_of_undying.png";
   private final IntSetting popColor;
   private static final String SYMBOL_CIRCLE = "●";
   private static final String ENCHANTED = "зачарованный";
   private static final String USE_TRACKER = "Use Tracker";

   public void onTotemPop(TotemPopEvent var1) {
      if (var1.getEntity() instanceof Player var2 && this.trackPoppedTotems.get()) {
         ItemStack var3 = var2.getOffhandItem().getItem() == Items.TOTEM_OF_UNDYING
            ? var2.getOffhandItem()
            : (var2.getMainHandItem().getItem() == Items.TOTEM_OF_UNDYING ? var2.getMainHandItem() : new ItemStack(Items.TOTEM_OF_UNDYING));
         ItemEnchantments var4 = (ItemEnchantments)var3.get(DataComponents.ENCHANTMENTS);
         boolean var5 = var4 != null && !var4.isEmpty();
         MutableComponent var6 = (MutableComponent)var3.getHoverName();
         MutableComponent var7 = Component.literal("")
            .append(Component.literal(var2.getName().getString()).withStyle(ChatFormatting.WHITE))
            .append(Component.literal(" "))
            .append(Component.literal(LOST).withStyle(ChatFormatting.GRAY))
            .append(Component.literal(" "))
            .append(var6.copy())
            .append(Component.literal(" "))
            .append(Component.literal(ENCHANTED).withStyle(ChatFormatting.GRAY))
            .append(Component.literal(" "))
            .append(Component.literal(SYMBOL_CIRCLE).withStyle(var5 ? ChatFormatting.GREEN : ChatFormatting.RED));
         var7.setStyle(var7.getStyle().withHoverEvent(new ShowText(var6)));
         ChatUtil.sendPrefixedMessage(var7);
         NotificationManager.showRounded(TEXTURES_ITEM_TOTEM_OF_UNDYING_PNG, var7);
         if (this.chamsOnPop.get()) {
            EntityRenderState var8 = onEntityUseItem(var2);
            if (var8 != null) {
               activePops.add(new UseTracker.TotemPopChamEntry(var8, var2.getX(), var2.getY(), var2.getZ(), System.currentTimeMillis()));
            }
         }
      }
   }

   public void onEntityUseItem(EntityUseItemEvent var1) {
      if (this.trackEatingDrinking.get()) {
         if (var1.getEntity() instanceof Player var2) {
            ItemStack var3 = var1.getStack();
            MutableComponent var4 = (MutableComponent)var3.getHoverName();
            MutableComponent var5 = Component.literal("")
               .append(Component.literal(var2.getName().getString()).withStyle(ChatFormatting.WHITE))
               .append(Component.literal(" "))
               .append(Component.literal(USED).withStyle(ChatFormatting.GRAY))
               .append(Component.literal(" "))
               .append(var4);
            var5.setStyle(var5.getStyle().withHoverEvent(new ShowText(var4.copy())));
            ChatUtil.sendPrefixedMessage(var5);
         }
      }
   }

   public static List<GlowShader.GlowTarget> buildPopChams() {
      List<UseTracker.TotemPopChamEntry> var0 = collectActivePops();
      if (var0.isEmpty()) {
         return List.of();
      }

      long var1 = System.currentTimeMillis();
      List<GlowShader.GlowTarget> var3 = new ArrayList<>(var0.size());

      for (UseTracker.TotemPopChamEntry var5 : var0) {
         float var6 = Math.min(1.0F, (float)(var1 - var5.startTime) / 1500.0F);
         float var7 = (1.0F - var6) * (1.0F - var6);
         var3.add(new GlowShader.GlowTarget(var5.snapshot, var5.x, var5.y + 2.0 * var6, var5.z, var7));
      }

      return var3;
   }

   public UseTracker() {
      super(USE_TRACKER, CHAT_TOTEMS_CONSUMABLES_REPORT, Category.Miscellaneous);
      this.trackPoppedTotems = new BooleanSetting(TRACK_POPPED_TOTEMS, true);
      this.trackEatingDrinking = new BooleanSetting(TRACK_EATING_DRINKING, true);
      this.chamsOnPop = new BooleanSetting(CHAMS_ON_POP, false, this.trackPoppedTotems::get);
      this.popColor = new IntSetting(POP_COLOR, true, ColorUtil.rgb(255, 80, 80, 200), () -> this.trackPoppedTotems.get() && this.chamsOnPop.get());
      EventBus.subscribe(this, TotemPopEvent.class, this::onTotemPop);
      EventBus.subscribe(this, EntityUseItemEvent.class, this::onEntityUseItem);
      EventBus.subscribe(this, WorldRenderEvent.class, this::onWorldRender);
      this.addSettings(this.trackPoppedTotems, this.trackEatingDrinking, this.chamsOnPop, this.popColor);
   }

   @Override
   public void onDisable() {
      super.onDisable();
      activePops.clear();
   }

   private static EntityRenderState onEntityUseItem(Player var0) {
      Minecraft var1 = Minecraft.getInstance();
      EntityRenderer var2 = var1.getEntityRenderDispatcher().getRenderer(var0);
      if (var2 == null) {
         return null;
      }

      EntityRenderState var3 = var2.createRenderState();
      var2.extractRenderState(var0, var3, var1.getDeltaTracker().getGameTimeDeltaPartialTick(false));
      return var3;
   }

   public static List<UseTracker.TotemPopChamEntry> collectActivePops() {
      long var0 = System.currentTimeMillis();
      Iterator<UseTracker.TotemPopChamEntry> var2 = activePops.iterator();

      while (var2.hasNext()) {
         if (var0 - var2.next().startTime >= 1500L) {
            var2.remove();
         }
      }

      return activePops;
   }

   public void onWorldRender(WorldRenderEvent var1) {
      List<GlowShader.GlowTarget> var2 = buildPopChams();
      if (!var2.isEmpty()) {
         GlowShader var3 = GlowShader.INSTANCE;
         int var4 = this.popColor.get();
         int var5 = ColorUtil.parseHex(var4, 0.4F);

         for (GlowShader.GlowTarget var7 : var2) {
            if (!(var7.alpha() <= 0.01F)) {
               var3.getOrthoMatrix(List.of(var7));
               var3.prepareUniforms(var1.getModelViewMatrix());
               var3.renderSmokeGradient(var4, var5, var7.alpha(), 0.0F, 0.0F, 1.5F);
               var3.invalidateSmoke();
            }
         }
      }
   }

   public record TotemPopChamEntry(EntityRenderState snapshot, double x, double y, double z, long startTime) {
   }
}
