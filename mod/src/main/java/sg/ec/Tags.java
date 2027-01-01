package sg.ec;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector4f;

public class Tags extends Module {
   private static final String ECHIDNA_TALISMAN = "Талисман Ехидны";
   private static final String ECHIDNA = "echidna";
   private static final String INLINE = "В строке";
   private static final String TRITON_PATTERN = "тритон";
   private static final String OF_PLAYERS = "Игроков";
   private static final String OF_NAKED = "Голых";
   private static final String EDGE_TALISMAN = "Талисман Грани";
   private final BooleanSetting showPotions;
   private static final String OF_VILLAGERS = "Жителей";
   private static final String TRITONA = "tritona";
   private final Map<ItemStack, Tags.StackCacheEntry<ItemStack>> stackCache = new WeakHashMap<>();
   private static final String SELF = "Себя";
   private static final String PUNISHER_PATTERN = "карател";
   private static final String CRUSHER = "crusher";
   private static final String UNKNOWN = "unknown";
   private static final String GRINCH_TALISMAN = "Талисман Гринча";
   private static final String DISCORD = "discord";
   private static final String TALISMAN_PATTERN = "талисман";
   private static final String ARMOR_POSITION = "Позиция брони";
   private static final String SHOW_ARMOR = "Отображать броню";
   private static final String TRITON_TALISMAN = "Талисман Тритона";
   private static final String TYRANT_PATTERN = "тиран";
   private static final String DAEDALUS = "daedalus";
   private static final String SHOW_ENCHANTMENTS = "Отображать зачарования";
   private static final String DISCORD_PATTERN = "раздор";
   private static final String CRUSHER_TALISMAN = "Талисман Крушителя";
   private static final String EDGE_PATTERN = "грани";
   private static final String HARMONY_TALISMAN = "Талисман Гармонии";
   private static final String HARMONY_PATTERN = "гармони";
   private static final String TRITON = "triton";
   private final BooleanSetting showEnchantments;
   private static final String TYRANT = "tyrant";
   private static final String CRUSHER_PATTERN = "крушител";
   private static final String EHIDNA = "ehidna";
   private static final String GRINCH = "grinch";
   private static final String NAMETAGS = "Именные плашки над сущностями с бронёй, эффектами и информацией";
   private final Map<ItemStack, Tags.EnchantLabelEntry> enchantLabels;
   private final BooleanSetting showHeldItems;
   private static final String SEPARATOR_DOT_WIDE = "  ·  ";
   private static final String LEFT_LABEL = "Л: ";
   private static final String SYMBOL_DIAMOND_SPACE = "◆ ";
   private static final String DAEDALUS_PATTERN = "дедал";
   private static final String OF_MONSTERS = "Монстров";
   private static final String GRANI = "grani";
   private static final String ECHIDNA_PATTERN = "ехидн";
   private static final String DISCORD_TALISMAN = "Талисман Раздора";
   private static final String KRUSH = "krush";
   private static final String GRINCH_PATTERN = "гринч";
   private static final String SHOW_HELD_ITEMS = "Отображать предметы в руках";
   private static final String TAGS = "Tags";
   private static final String UNKNOWN_TALISMAN = "Неизвестный талисман";
   private final BooleanGroupSetting displayGroup;
   private static final String SHOW_POTIONS = "Отображать зелья";
   private static final String OF_ANIMALS = "Животных";
   private static final String DAEDALUS_TALISMAN = "Талисман Дедала";
   private static final String DISPLAY = "Отображать";
   private static final String DISTANCE_METERS = " · %.0fм";
   private static final String UNKNOWN_PATTERN = "неизвестн";
   private static final String PUNISHER = "punisher";
   private final ModeSetting armorPosition;
   private final Map<ItemStack, Tags.StackCacheEntry<Component>> stackComponentCache = new WeakHashMap<>();
   private static final String HARMONY = "harmony";
   private static final String ABOVE = "Сверху";
   private static final String FENIKS = "feniks";
   private static final String PHOENIX_TALISMAN = "Талисман Феникса";
   private static final String RIGHT_LABEL = "П: ";
   private static final String PHOENIX = "phoenix";
   private static final String PHOENIX_PATTERN = "феникс";
   private static final String FRIENDS = "Друзей";
   private static final String PREFIX_STAR_BRACKET = "[★] ";
   private static final String EDGE = "edge";
   private static final String DEDALA = "dedala";
   private static final String PUNISHER_TALISMAN = "Талисман Карателя";
   private static final String TOTEM_PATTERN = "тотем";
   private static final String TYRANT_TALISMAN = "Талисман Тирана";
   private final BooleanSetting showArmor;
   private static final String GARMONII = "garmonii";
   private static final String SHOW_VISUAL_NAME = "Отображать визуальное имя предмета";
   private static final String KARATEL = "karatel";
   private static final String ITEMS = "Предметы";
   private final BooleanSetting showVisualName;

   private void renderStatusEffects(GuiGraphicsExtractor var1, LivingEntity var2, float var3, float var4, AnimatedFont var5) {
      Collection<MobEffectInstance> var6 = var2.getActiveEffects();
      if (!var6.isEmpty()) {
         List<Tags.EffectLabel> var7 = new ArrayList<>(var6.size());

         for (MobEffectInstance var9 : var6) {
            int var10_2 = var9.getDuration();
            if (var10_2 > 20) {
               Holder<MobEffect> var11 = var9.getEffect();
               String var12 = BuiltInRegistries.MOB_EFFECT.getKey((MobEffect)var11.value()).getPath();
               Integer var13 = StatusEffectHelper.getEffectColor(var12).getValue();
               int var14 = var13 != null ? 0xFF000000 | var13 : -1;
               String var15 = ((MobEffect)var11.value()).getDisplayName().getString();
               int var16 = var9.getAmplifier() + 1;
               StringBuilder var17 = new StringBuilder(var15);
               if (var16 > 1) {
                  var17.append(' ').append(RomanNumeralUtil.toRoman(var16));
               }

               var17.append(' ').append(StatusEffectHelper.formatDuration(var10_2));
               String var18 = var17.toString();
               var7.add(new Tags.EffectLabel(var18, var5.getStringWidth(var18), var14));
            }
         }

         if (var7.size() > 1) {
            var7.sort(Comparator.comparingDouble(var0 -> var0.width));
         }

         float var8 = var5.getLineHeight() + 2.0F;

         for (int var9_2 = 0; var9_2 < var7.size(); var9_2++) {
            Tags.EffectLabel var10 = var7.get(var9_2);
            var5.drawComponent(var1, var10.text, var3 - var10.width / 2.0F, var4 + var9_2 * var8, var10.color);
         }
      }
   }

   private void renderStatusEffects(
      GuiGraphicsExtractor var1,
      LivingEntity var2,
      AnimatedFont var3,
      Component var4,
      Component var5,
      float var6,
      float var7,
      boolean var8,
      float var9,
      int var10
   ) {
      ItemStack var11 = var8 ? var2.getOffhandItem() : ItemStack.EMPTY;
      ItemStack var12 = var8 ? var2.getMainHandItem() : ItemStack.EMPTY;
      ItemStack var13 = var8 ? var2.getItemBySlot(EquipmentSlot.HEAD) : ItemStack.EMPTY;
      ItemStack var14 = var8 ? var2.getItemBySlot(EquipmentSlot.CHEST) : ItemStack.EMPTY;
      ItemStack var15 = var8 ? var2.getItemBySlot(EquipmentSlot.LEGS) : ItemStack.EMPTY;
      ItemStack var16 = var8 ? var2.getItemBySlot(EquipmentSlot.FEET) : ItemStack.EMPTY;
      float var17 = 10.0F;
      float var18 = 1.0F;
      float var19 = 5.0F;
      float var20 = var3.drawString(var4);
      float var21 = var3.drawString(var5);
      float var22 = var20 + var19 + var21;
      boolean var23 = var8 && this.isValidItem(var11);
      int var24 = var8 ? this.renderStatusEffects(var12, var13, var14, var15, var16) : 0;
      float var25 = var22;
      if (var23) {
         var25 += var17 + var19;
      }

      if (var24 > 0) {
         var25 += var19 + var24 * var17 + (var24 - 1) * var18;
      }

      float var26 = Math.max(var3.getLineHeight(), var17);
      float var27 = var6 - var25 / 2.0F;
      float var28 = var7 + (var26 - var17) / 2.0F;
      float var29 = var7 + var26 / 2.0F;
      float var30 = var27 + (var23 ? var17 + var19 : 0.0F);
      float var31 = var7 + (var26 - var3.getLineHeight()) / 2.0F;
      float var32 = var30 + var20 + var19;
      this.resolveDisplayName(var6, var29, var27, var7, var25, var26, var9);
      this.renderStatusEffects(var6, var29, var32, var31, var21, var3.getLineHeight(), var9, var10);
      var1.pose().pushMatrix();
      var1.pose().translate(var6, var29);
      var1.pose().scale(var9, var9);
      var1.pose().translate(-var6, -var29);
      if (var23) {
         this.renderStatusEffects(var1, var11, var27, var28, var17);
         var27 += var17 + var19;
      }

      var3.drawComponent(var1, var4, var27, var31, -1);
      var3.drawComponent(var1, var5, var32, var31, -1);
      var27 += var22;
      if (var24 > 0) {
         var27 += var19;
         var27 = this.renderStatusEffects(var1, var12, var27, var28, var17, var18);
         var27 = this.renderStatusEffects(var1, var13, var27, var28, var17, var18);
         var27 = this.renderStatusEffects(var1, var14, var27, var28, var17, var18);
         var27 = this.renderStatusEffects(var1, var15, var27, var28, var17, var18);
         this.renderStatusEffects(var1, var16, var27, var28, var17, var18);
      }

      var1.pose().popMatrix();
   }

   private void drawPaddedLabel(GuiGraphicsExtractor var1, AnimatedFont var2, Component var3, float var4, float var5, int var6) {
      float var7 = var2.drawString(var3);
      float var8 = var2.getLineHeight();
      float var9 = var4 - var7 / 2.0F;
      RoundedRectShader.drawBlurRectUniformDefault(var9 - 3.0F, var5 - 2.0F, var7 + 6.0F, var8 + 4.0F, 3.0F, var6);
      var2.drawComponent(var1, var3, var9, var5, -1);
   }

   private Component resolveDisplayName(ItemStack var1) {
      if (EntityTargetHelper.isWellmineServer()) {
         return RuneHelper.getDisplayName(var1);
      } else {
         Component var2 = this.resolveTalismanName(var1);
         if (var2 != null) {
            return var2;
         } else {
            return this.showVisualName.get() ? var1.getHoverName() : var1.getItem().getDefaultInstance().getHoverName();
         }
      }
   }

   private int resolveDisplayName(float var1, float var2) {
      float var3 = Math.clamp(var1 / Math.max(1.0F, var2), 0.0F, 1.0F);
      if (var3 > 0.6F) {
         return ColorUtil.rgb(85, 255, 85);
      } else {
         return var3 > 0.3F ? ColorUtil.rgb(255, 220, 70) : ColorUtil.rgb(255, 85, 85);
      }
   }

   public BooleanGroupSetting getDisplayGroup() {
      return this.displayGroup;
   }

   private void drawPaddedLabel(GuiGraphicsExtractor var1, LivingEntity var2, float var3, float var4, float var5) {
      ItemStack var6 = var2.getOffhandItem();
      ItemStack var7 = var2.getItemBySlot(EquipmentSlot.HEAD);
      ItemStack var8 = var2.getItemBySlot(EquipmentSlot.CHEST);
      ItemStack var9 = var2.getItemBySlot(EquipmentSlot.LEGS);
      ItemStack var10 = var2.getItemBySlot(EquipmentSlot.FEET);
      ItemStack var11 = var2.getMainHandItem();
      int var12 = this.renderStatusEffects(var6, var7, var8, var9, var10, var11);
      if (var12 != 0) {
         float var13 = 10.0F;
         float var14 = 2.0F;
         float var15 = var12 * var13 + (var12 - 1) * var14;
         float var16 = var3 - var15 / 2.0F;
         float var17 = var4 + var13 / 2.0F;
         var1.pose().pushMatrix();
         var1.pose().translate(var3, var17);
         var1.pose().scale(var5, var5);
         var1.pose().translate(-var3, -var17);
         var16 = this.renderStatusEffects(var1, var6, var16, var4, var13, var14);
         var16 = this.renderStatusEffects(var1, var7, var16, var4, var13, var14);
         var16 = this.renderStatusEffects(var1, var8, var16, var4, var13, var14);
         var16 = this.renderStatusEffects(var1, var9, var16, var4, var13, var14);
         var16 = this.renderStatusEffects(var1, var10, var16, var4, var13, var14);
         this.renderStatusEffects(var1, var11, var16, var4, var13, var14);
         var1.pose().popMatrix();
      }
   }

   private boolean isValidItem(ItemStack var1) {
      return var1 != null && !var1.isEmpty() && var1.getItem() != Items.AIR;
   }

   private int renderStatusEffects(ItemStack var1, ItemStack var2, ItemStack var3, ItemStack var4, ItemStack var5) {
      int var6 = 0;
      if (this.isValidItem(var1)) {
         var6++;
      }

      if (this.isValidItem(var2)) {
         var6++;
      }

      if (this.isValidItem(var3)) {
         var6++;
      }

      if (this.isValidItem(var4)) {
         var6++;
      }

      if (this.isValidItem(var5)) {
         var6++;
      }

      return var6;
   }

   private void drawPaddedLabel(float var1, float var2, float var3, float var4, int var5) {
      RoundedRectShader.drawBlurRectUniformDefault(var1, var2, var3, var4, 0.0F, var5);
   }

   private Component resolveTalismanName(ItemStack var1) {
      Tags.StackCacheEntry<Component> var2 = this.stackComponentCache.get(var1);
      if (var2 != null && var2.matches(var1)) {
         return var2.value();
      }

      this.stackComponentCache.remove(var1);
      String var3 = var1.getHoverName().getString();
      String var4 = var3.toLowerCase(Locale.ROOT);
      int var5 = var4.indexOf(TALISMAN_PATTERN);
      if (var5 >= 0) {
         Component var6 = this.renderStatusEffects(var3.substring(var5).trim());
         this.stackComponentCache.put(var1, new Tags.StackCacheEntry<>(var1.copy(), var6));
         return var6;
      }

      if (var1.getItem() != Items.TOTEM_OF_UNDYING && !var4.contains(TOTEM_PATTERN)) {
         return null;
      }

      int var6_2 = this.getDisplayGroup(var1);

      String var7 = switch (var6_2) {
         case 1 -> HARMONY_TALISMAN;
         case 2 -> DAEDALUS_TALISMAN;
         case 3 -> TRITON_TALISMAN;
         case 4 -> DISCORD_TALISMAN;
         case 5 -> ECHIDNA_TALISMAN;
         case 6 -> CRUSHER_TALISMAN;
         case 7 -> PUNISHER_TALISMAN;
         case 8 -> TYRANT_TALISMAN;
         case 9 -> EDGE_TALISMAN;
         case 10 -> PHOENIX_TALISMAN;
         case 11 -> GRINCH_TALISMAN;
         case 12 -> UNKNOWN_TALISMAN;
         default -> null;
      };
      if (var7 == null) {
         return null;
      }

      Component var8 = this.renderStatusEffects(var7);
      this.stackComponentCache.put(var1, new Tags.StackCacheEntry<>(var1.copy(), var8));
      return var8;
   }

   private float resolveDisplayName(LivingEntity var1) {
      if (mc.player == null) {
         return 1.0F;
      }

      float var2 = (float)Math.sqrt(mc.player.distanceToSqr(var1));
      float var3 = Math.clamp((var2 - 10.0F) / 70.0F, 0.0F, 1.0F);
      return 1.0F - var3 * 0.18F;
   }

   private Component renderStatusEffects(String var1) {
      return Component.empty()
         .append(Component.literal(PREFIX_STAR_BRACKET).withStyle(ChatFormatting.RED))
         .append(Component.literal(var1).withStyle(ChatFormatting.GOLD));
   }

   private void resolveDisplayName(float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      float var8 = 3.0F;
      float var9 = 2.0F;
      float var10 = var1 + (var3 - var8 - var1) * var7;
      float var11 = var2 + (var4 - var9 - var2) * var7;
      RoundedRectShader.drawBlurRectUniformDefault(
         var10, var11, (var5 + var8 * 2.0F) * var7, (var6 + var9 * 2.0F) * var7, Math.max(1.5F, 3.0F * var7), ColorUtil.rgb(14, 20, 30, 175)
      );
   }

   public void renderStatusEffects(GuiGraphicsExtractor var1, String var2, float var3, float var4, double var5, boolean var7, boolean var8) {
      if (Boolean.TRUE.equals(this.displayGroup.enabledFor(OF_PLAYERS))) {
         AnimatedFont var9 = FontManager.semiboldFont[14];
         MutableComponent var10 = Component.literal(var8 ? SYMBOL_DIAMOND_SPACE : "")
            .withStyle(ChatFormatting.GOLD)
            .append(Component.literal(var2).withStyle(ChatFormatting.WHITE))
            .append(Component.literal(String.format(Locale.ROOT, DISTANCE_METERS, var5)).withStyle(ChatFormatting.GRAY));
         if (var7) {
            var10.append(Component.literal(" [P]").withStyle(ChatFormatting.GOLD));
         }

         float var11 = var4 - var9.getLineHeight() / 2.0F;
         this.resolveDisplayName(var1, var9, var10, var3, var11, ColorUtil.rgb(0, 0, 0, 120));
      }
   }

   private void renderStatusEffects(GuiGraphicsExtractor var1, ItemEntity var2, Vector4f var3, AnimatedFont var4) {
      ItemStack var5 = var2.getItem();
      if (this.isValidItem(var5)) {
         Component var6 = EntityTargetHelper.isWellmineServer()
            ? RuneHelper.getDisplayName(var5)
            : (this.showVisualName.get() ? var5.getHoverName() : var5.getItem().getDefaultInstance().getHoverName());
         int var7 = var5.getCount();
         MutableComponent var8 = Component.literal("").append(var6).withStyle(renderStatusEffects(var5.getRarity()));
         if (var7 > 1) {
            var8.append(Component.literal(" x" + var7));
         }

         float var9 = (var3.x + var3.z) / 2.0F;
         float var10 = var3.y - var4.getLineHeight() - 3.0F;
         this.resolveDisplayName(var1, var4, var8, var9, var10, ColorUtil.rgb(0, 0, 0, 120));
      }
   }

   private ItemStack applyDurabilityDamage(ItemStack var1) {
      Tags.StackCacheEntry<ItemStack> var2 = this.stackCache.get(var1);
      if (var2 != null && var2.matches(var1)) {
         return var2.value();
      }

      this.stackCache.remove(var1);
      Equippable var3 = (Equippable)var1.get(DataComponents.EQUIPPABLE);
      if (var3 != null && !var3.assetId().isEmpty() && var1.getMaxDamage() > 0) {
         String var4 = ((ResourceKey)var3.assetId().get()).identifier().getPath();
         int var5 = this.parseTrailingNumber(var4);
         if (var5 < 0) {
            return var1;
         }

         ItemStack var6 = var1.copy();
         var6.setDamageValue(var6.getMaxDamage() * (100 - var5) / 100);
         this.stackCache.put(var1, new Tags.StackCacheEntry<>(var1.copy(), var6));
         return var6;
      } else {
         return var1;
      }
   }

   public void renderNametags(HudRenderEvent var1) {
      if (mc.level != null) {
         GuiGraphicsExtractor var2 = var1.getGraphics();
         float var3 = var1.getDeltaTracker().getGameTimeDeltaPartialTick(false);
         AnimatedFont var4 = FontManager.semiboldFont[14];
         ProjectionHelper.ScreenProjector var5 = ProjectionHelper.createCurrentProjectionContext();
         if (var5 != null) {
            for (Entity var7 : mc.level.entitiesForRendering()) {
               if (var5.isEntityVisible(var7)) {
                  if (EntityTargetHelper.isMobTarget(var7, this.displayGroup) && var7 instanceof ItemEntity var8) {
                     Vector4f var9 = this.renderStatusEffects(var5, var8, var3);
                     if (var9 != null) {
                        this.renderStatusEffects(var2, var8, var9, var4);
                     }
                  } else if (var7 instanceof LivingEntity var8_2 && var8_2.isAlive() && EntityTargetHelper.isMonsterTarget((Entity)var8_2, this.displayGroup)) {
                     Vector4f var9 = this.renderStatusEffects(var5, var8_2, var3);
                     if (var9 != null) {
                        this.renderStatusEffects(var2, var8_2, var9, var4);
                     }
                  }
               }
            }
         }
      }
   }

   private Vector4f renderStatusEffects(ProjectionHelper.ScreenProjector var1, Entity var2, float var3) {
      Vec3 var4 = ProjectionHelper.createEntityBox(var2, var3);
      AABB var5 = ProjectionHelper.createEntityBox(var2, var4);
      Vector4f var6 = var1.getScreenBounds(var5);
      return !(var6.z <= var6.x) && !(var6.w <= var6.y) ? var6 : null;
   }

   private float renderStatusEffects(GuiGraphicsExtractor var1, LivingEntity var2, float var3, float var4, int var5) {
      ItemStack var6 = var2.getOffhandItem();
      ItemStack var7 = var2.getMainHandItem();
      if (!this.isValidItem(var6) && !this.isValidItem(var7)) {
         return var4;
      }

      AnimatedFont var8 = FontManager.semiboldFont[11];
      MutableComponent var9 = Component.literal("");
      if (this.isValidItem(var6)) {
         Component var10 = this.resolveDisplayName(var6);
         var9.append(Component.literal(LEFT_LABEL).withStyle(ChatFormatting.GRAY)).append(var10);
      }

      if (this.isValidItem(var7)) {
         if (this.isValidItem(var6)) {
            var9.append(Component.literal(SEPARATOR_DOT_WIDE).withStyle(ChatFormatting.DARK_GRAY));
         }

         Component var10 = this.resolveDisplayName(var7);
         var9.append(Component.literal(RIGHT_LABEL).withStyle(ChatFormatting.GRAY)).append(var10);
      }

      this.drawPaddedLabel(var1, var8, var9, var3, var4, var5);
      return var4 + var8.getLineHeight() + 5.0F;
   }

   private void renderStatusEffects(GuiGraphicsExtractor var1, LivingEntity var2, Vector4f var3, AnimatedFont var4) {
      boolean var5 = var2 instanceof Player var6 && DeepSeekClient.getInstance().getFriendManager().isFriend(var6.getName().getString());
      Component var6_2 = var2 instanceof Player var7 && EntityTargetHelper.isWellmineServer() ? RankFormatter.findRank(var7) : var2.getDisplayName();
      Component var7_2 = var5 && var2 instanceof Player var8 ? ChatNameHighlighter.replaceNameInText(var6_2, var8.getName().getString()) : var6_2;
      ScoreboardHealth var8_2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(ScoreboardHealth.class);
      float var9 = var8_2 != null && var8_2.isEnabled() ? EntityTargetHelper.isPlayerTarget(var2) : var2.getHealth();
      int var10 = Math.max(0, Math.round(var9));
      String var11 = var10 + "HP";
      int var12 = this.resolveDisplayName(var9, var2.getMaxHealth());
      MutableComponent var13 = var5 ? Component.literal(var7_2.getString()).withStyle(ChatFormatting.GREEN) : Component.literal("").append(var7_2);
      Component var14 = Component.literal(var11).withColor(var12);
      if (var5) {
         var13.append(Component.literal(" F").withStyle(ChatFormatting.GREEN));
      }

      float var15 = (var3.x + var3.z) / 2.0F;
      float var16 = var3.y - Math.max(var4.getLineHeight(), 10.0F) - 3.0F;
      boolean var17 = this.showArmor.get() && this.armorPosition.isMode(INLINE);
      float var18 = this.resolveDisplayName(var2);
      this.renderStatusEffects(var1, var2, var4, var13, var14, var15, var16, var17, var18, var12);
      float var19 = Math.max(var4.getLineHeight(), 10.0F);
      float var20 = var16 + var19 / 2.0F + var19 * var18 / 2.0F + 4.0F;
      if (this.showArmor.get() && !var17) {
         this.drawPaddedLabel(var1, var2, var15, var16 - 14.0F, var18);
      }

      int var21 = ColorUtil.rgb(0, 0, 0, 120);
      if (this.showHeldItems.get()) {
         this.renderStatusEffects(var1, var2, var15, var20, var21);
      }

      if (this.showPotions.get()) {
         this.renderStatusEffects(var1, var2, var15, var3.w + 3.0F, FontManager.semiboldFont[11]);
      }
   }

   private int parseTrailingNumber(String var1) {
      int var2 = var1.lastIndexOf(95);
      if (var2 >= 0 && var2 != var1.length() - 1) {
         int var3 = 0;

         for (int var4 = var2 + 1; var4 < var1.length(); var4++) {
            char var5 = var1.charAt(var4);
            if (var5 < '0' || var5 > '9') {
               return -1;
            }

            var3 = var3 * 10 + var5 - 48;
            if (var3 > 100) {
               return -1;
            }
         }

         return var3;
      } else {
         return -1;
      }
   }

   private int classifyTalisman(String var1) {
      String var2 = var1.toLowerCase(Locale.ROOT);
      if (var2.contains(HARMONY) || var2.contains(GARMONII) || var2.contains(HARMONY_PATTERN)) {
         return 1;
      } else if (var2.contains(DAEDALUS) || var2.contains(DEDALA) || var2.contains(DAEDALUS_PATTERN)) {
         return 2;
      } else if (var2.contains(TRITON) || var2.contains(TRITONA) || var2.contains(TRITON_PATTERN)) {
         return 3;
      } else if (var2.contains(DISCORD) || var2.contains(DISCORD_PATTERN)) {
         return 4;
      } else if (var2.contains(ECHIDNA) || var2.contains(EHIDNA) || var2.contains(ECHIDNA_PATTERN)) {
         return 5;
      } else if (var2.contains(CRUSHER) || var2.contains(KRUSH) || var2.contains(CRUSHER_PATTERN)) {
         return 6;
      } else if (var2.contains(PUNISHER) || var2.contains(KARATEL) || var2.contains(PUNISHER_PATTERN)) {
         return 7;
      } else if (var2.contains(TYRANT) || var2.contains(TYRANT_PATTERN)) {
         return 8;
      } else if (var2.contains(EDGE) || var2.contains(GRANI) || var2.contains(EDGE_PATTERN)) {
         return 9;
      } else if (var2.contains(PHOENIX) || var2.contains(FENIKS) || var2.contains(PHOENIX_PATTERN)) {
         return 10;
      } else if (var2.contains(GRINCH) || var2.contains(GRINCH_PATTERN)) {
         return 11;
      } else {
         return !var2.contains(UNKNOWN) && !var2.contains(UNKNOWN_PATTERN) ? -1 : 12;
      }
   }

   private void resolveDisplayName(GuiGraphicsExtractor var1, AnimatedFont var2, Component var3, float var4, float var5, int var6) {
      float var7 = var2.drawString(var3);
      float var8 = var2.getLineHeight();
      float var9 = var4 - var7 / 2.0F;
      this.drawPaddedLabel(var9 - 2.0F, var5 - 2.0F, var7 + 4.0F, var8 + 4.0F, var6);
      var2.drawComponent(var1, var3, var9, var5, -1);
   }

   private void renderStatusEffects(GuiGraphicsExtractor var1, ItemStack var2, float var3, float var4, float var5) {
      float var6 = var5 / 16.0F;
      float var7 = GuiScaleHelper.getScaleRatio();
      var1.pose().pushMatrix();
      var1.pose().scale(var7, var7);
      var1.pose().translate(var3, var4);
      var1.pose().scale(var6, var6);
      var1.item(this.applyDurabilityDamage(var2), 0, 0);
      var1.pose().popMatrix();
      if (this.showEnchantments.get()) {
         AnimatedFont var8 = FontManager.semiboldFont[10];
         float var9 = var3 + var5 / 2.0F;
         float var10 = var4 - 10.0F;

         for (String var12 : this.getEnchantmentLabels(var2)) {
            var8.drawComponent(var1, var12, var9 - var8.getStringWidth(var12) / 2.0F, var10, -1);
            var10 -= 7.0F;
         }
      }
   }

   public Tags() {
      super(TAGS, NAMETAGS, Category.Visuals);
      this.enchantLabels = new WeakHashMap<>();
      this.displayGroup = new BooleanGroupSetting(
         DISPLAY,
         new BooleanSetting(OF_PLAYERS, true),
         new BooleanSetting(OF_MONSTERS, false),
         new BooleanSetting(FRIENDS, true),
         new BooleanSetting(OF_ANIMALS, false),
         new BooleanSetting(SELF, true),
         new BooleanSetting(OF_VILLAGERS, false),
         new BooleanSetting(OF_NAKED, true),
         new BooleanSetting(ITEMS, true)
      );
      this.showPotions = new BooleanSetting(SHOW_POTIONS, false);
      this.showArmor = new BooleanSetting(SHOW_ARMOR, true);
      this.armorPosition = new ModeSetting(ARMOR_POSITION, INLINE, this.showArmor::get, INLINE, ABOVE);
      this.showEnchantments = new BooleanSetting(SHOW_ENCHANTMENTS, false);
      this.showHeldItems = new BooleanSetting(SHOW_HELD_ITEMS, false);
      this.showVisualName = new BooleanSetting(SHOW_VISUAL_NAME, true, this.showHeldItems::get);
      EventBus.subscribe(this, NameTagEvent.class, this::renderStatusEffects);
      EventBus.subscribe(this, HudRenderEvent.class, this::renderNametags, 1);
      this.addSettings(this.displayGroup, this.showPotions, this.showArmor, this.armorPosition, this.showEnchantments, this.showHeldItems, this.showVisualName);
   }

   private int getDisplayGroup(ItemStack var1) {
      CustomModelData var2 = (CustomModelData)var1.get(DataComponents.CUSTOM_MODEL_DATA);
      if (var2 != null) {
         Float var3_2 = var2.getFloat(0);
         if (var3_2 != null) {
            int var4_2 = Math.round(var3_2);
            if (var4_2 >= 1 && var4_2 <= 12) {
               return var4_2;
            }
         }

         for (String var5_2 : var2.strings()) {
            int var6 = this.classifyTalisman(var5_2);
            if (var6 != -1) {
               return var6;
            }
         }
      }

      Identifier var3 = (Identifier)var1.get(DataComponents.ITEM_MODEL);
      if (var3 != null) {
         int var4_2 = this.classifyTalisman(var3.getPath());
         if (var4_2 != -1) {
            return var4_2;
         }
      }

      Equippable var4 = (Equippable)var1.get(DataComponents.EQUIPPABLE);
      if (var4 != null && var4.assetId().isPresent()) {
         String var5_2 = ((ResourceKey)var4.assetId().get()).identifier().getPath();
         int var6 = this.classifyTalisman(var5_2);
         if (var6 != -1) {
            return var6;
         }

         var6 = this.parseTrailingNumber(var5_2);
         if (var6 >= 1 && var6 <= 12) {
            return var6;
         }
      }

      CustomData var5 = (CustomData)var1.get(DataComponents.CUSTOM_DATA);
      if (var5 != null && !var5.isEmpty()) {
         int var6 = this.classifyTalisman(var5.toString());
         if (var6 != -1) {
            return var6;
         }
      }

      if (var1.getMaxDamage() > 0) {
         int var6 = 100 - Math.round(var1.getDamageValue() * 100.0F / var1.getMaxDamage());
         if (var6 >= 1 && var6 <= 12) {
            return var6;
         }
      }

      return -1;
   }

   private float renderStatusEffects(GuiGraphicsExtractor var1, ItemStack var2, float var3, float var4, float var5, float var6) {
      if (!this.isValidItem(var2)) {
         return var3;
      }

      this.renderStatusEffects(var1, var2, var3, var4, var5);
      return var3 + var5 + var6;
   }

   private int renderStatusEffects(ItemStack var1, ItemStack var2, ItemStack var3, ItemStack var4, ItemStack var5, ItemStack var6) {
      return this.renderStatusEffects(var1, var2, var3, var4, var5) + (this.isValidItem(var6) ? 1 : 0);
   }

   private List<String> getEnchantmentLabels(ItemStack var1) {
      ItemEnchantments var2 = (ItemEnchantments)var1.get(DataComponents.ENCHANTMENTS);
      if (var2 != null && !var2.isEmpty()) {
         Tags.EnchantLabelEntry var3 = this.enchantLabels.get(var1);
         if (var3 != null && var3.enchantments() == var2) {
            return var3.labels();
         }

         List<String> var4 = new ArrayList<>(var2.size());

         for (Entry<Holder<Enchantment>> var6 : var2.entrySet()) {
            Holder<Enchantment> var7 = (Holder<Enchantment>)var6.getKey();
            int var8 = var6.getIntValue();
            String var9 = ((Enchantment)var7.value()).description().getString();
            String var10 = var9.length() >= 2 ? var9.substring(0, 2) : var9;
            if (((Enchantment)var7.value()).getMaxLevel() == 1 && var8 == 1) {
               var4.add(var10);
            } else {
               var4.add(var10 + var8);
            }
         }

         List<String> var5 = List.copyOf(var4);
         this.enchantLabels.put(var1, new Tags.EnchantLabelEntry(var2, var5));
         return var5;
      } else {
         return List.of();
      }
   }

   public void renderStatusEffects(NameTagEvent var1) {
      Entity var2 = var1.getEntity();

      boolean var3 = switch (var1.getType()) {
         case NAME -> {
            if (!(var2 instanceof LivingEntity var5 && EntityTargetHelper.isMonsterTarget((Entity)var5, this.displayGroup))
               && !(var2 instanceof ItemEntity var4 && EntityTargetHelper.isMobTarget(var4, this.displayGroup))) {
               yield false;
            }

            yield true;
         }
         case SCORE -> {
            if (var2 instanceof Player var4_2 && EntityTargetHelper.isMonsterTarget(var4_2, this.displayGroup)) {
               yield true;
            }

            yield false;
         }
      };
      if (var3) {
         var1.setCancelled(true);
      }
   }

   private void renderStatusEffects(float var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8) {
      float var9 = 1.5F;
      float var10 = 1.0F;
      float var11 = var1 + (var3 - var9 - var1) * var7;
      float var12 = var2 + (var4 - var10 - var2) * var7;
      RoundedRectShader.drawBlurRectUniformDefault(
         var11, var12, (var5 + var9 * 2.0F) * var7, (var6 + var10 * 2.0F) * var7, Math.max(1.0F, 2.0F * var7), ColorUtil.withAlpha(var8, 55)
      );
   }

   private static ChatFormatting renderStatusEffects(Rarity var0) {
      return switch (var0) {
         case UNCOMMON -> ChatFormatting.YELLOW;
         case RARE -> ChatFormatting.AQUA;
         case EPIC -> ChatFormatting.LIGHT_PURPLE;
         default -> ChatFormatting.WHITE;
      };
   }

   private record EffectLabel(String text, float width, int color) {
   }

   private record EnchantLabelEntry(ItemEnchantments enchantments, List<String> labels) {
   }

   private record StackCacheEntry<T>(ItemStack snapshot, T value) {
      private boolean matches(ItemStack var1) {
         return ItemStack.matches(this.snapshot, var1);
      }
   }
}
