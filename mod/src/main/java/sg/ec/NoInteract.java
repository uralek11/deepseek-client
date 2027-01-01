package sg.ec;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class NoInteract extends Module {
   private static final String HOPPERS = "Воронки";
   private static final String CHESTS = "Сундуки";
   private static final String ANVILS = "Наковальни";
   private static final String TRAPDOORS = "Люки";
   private static final String FENCE_GATES = "Калитки";
   private static final String CRAFTING_TABLES = "Верстаки";
   private final BooleanGroupSetting objectGroups;
   private final BooleanSetting allBlocks;
   private static final String BUTTONS = "Кнопки";
   private static final String NO_INTERACT = "No Interact";
   private static final String STANDS = "Стойки";
   private static final String NOTE_BLOCKS = "Нотные блоки";
   private static final String DONT_PLACE_SPHERE = "Не ставить шар,сферу";
   private static final String DOORS = "Двери";
   private static final Map<Block, String> blockGroups = buildBlockGroups();
   private static final String ALL_BLOCKS = "Все блоки";
   private static final String LEVERS = "Рычаги";
   private static final String OBJECTS = "Обьекты";
   private static final String CANCEL_RIGHT_CLICK = "Отменяет ПКМ по сундукам, дверям и другим блокам из списка";
   private final BooleanSetting dontPlaceSphere;
   private static final String FURNACES = "Печки";
   private static final String DISPENSERS = "Раздатчики";

   private static Map<Block, String> buildBlockGroups() {
      Map<Block, String> var0 = new HashMap<>();
      registerGroup(
         var0,
         DOORS,
         Blocks.ACACIA_DOOR,
         Blocks.BIRCH_DOOR,
         Blocks.DARK_OAK_DOOR,
         Blocks.IRON_DOOR,
         Blocks.JUNGLE_DOOR,
         Blocks.OAK_DOOR,
         Blocks.SPRUCE_DOOR,
         Blocks.CRIMSON_DOOR,
         Blocks.WARPED_DOOR
      );
      registerGroup(var0, BUTTONS, Blocks.OAK_BUTTON, Blocks.STONE_BUTTON, Blocks.CRIMSON_BUTTON, Blocks.WARPED_BUTTON);
      registerGroup(var0, CHESTS, Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.ENDER_CHEST);
      registerGroup(var0, HOPPERS, Blocks.HOPPER);
      registerGroup(var0, DISPENSERS, Blocks.DISPENSER, Blocks.DROPPER);
      registerGroup(var0, NOTE_BLOCKS, Blocks.NOTE_BLOCK);
      registerGroup(var0, CRAFTING_TABLES, Blocks.CRAFTING_TABLE, Blocks.CARTOGRAPHY_TABLE, Blocks.SMITHING_TABLE, Blocks.LOOM);
      registerGroup(var0, TRAPDOORS, Blocks.OAK_TRAPDOOR, Blocks.IRON_TRAPDOOR);
      registerGroup(var0, FURNACES, Blocks.FURNACE, Blocks.BLAST_FURNACE, Blocks.SMOKER);
      registerGroup(
         var0,
         FENCE_GATES,
         Blocks.ACACIA_FENCE_GATE,
         Blocks.BIRCH_FENCE_GATE,
         Blocks.DARK_OAK_FENCE_GATE,
         Blocks.JUNGLE_FENCE_GATE,
         Blocks.OAK_FENCE_GATE,
         Blocks.SPRUCE_FENCE_GATE
      );
      registerGroup(var0, ANVILS, Blocks.ANVIL);
      registerGroup(var0, LEVERS, Blocks.LEVER);
      return var0;
   }

   public NoInteract() {
      super(NO_INTERACT, CANCEL_RIGHT_CLICK, Category.Player);
      this.dontPlaceSphere = new BooleanSetting(DONT_PLACE_SPHERE, false);
      this.allBlocks = new BooleanSetting(ALL_BLOCKS, false);
      this.objectGroups = new BooleanGroupSetting(
         OBJECTS,
         () -> !this.allBlocks.get(),
         new BooleanSetting(STANDS, true),
         new BooleanSetting(CHESTS, true),
         new BooleanSetting(DOORS, true),
         new BooleanSetting(BUTTONS, true),
         new BooleanSetting(HOPPERS, true),
         new BooleanSetting(DISPENSERS, true),
         new BooleanSetting(NOTE_BLOCKS, true),
         new BooleanSetting(CRAFTING_TABLES, true),
         new BooleanSetting(TRAPDOORS, true),
         new BooleanSetting(FURNACES, true),
         new BooleanSetting(FENCE_GATES, true),
         new BooleanSetting(ANVILS, true),
         new BooleanSetting(LEVERS, true)
      );
      EventBus.subscribe(this, BlockUseEvent.class, this::onBlockUse);
      this.addSettings(this.dontPlaceSphere, this.allBlocks, this.objectGroups);
   }

   private static void registerGroup(Map<Block, String> var0, String var1, Block... var2) {
      for (Block var6 : var2) {
         var0.put(var6, var1);
      }
   }

   private void onBlockUse(BlockUseEvent var1) {
      if (this.dontPlaceSphere.get() && var1.setHand() == InteractionHand.OFF_HAND && mc.player.getOffhandItem().getItem() == Items.PLAYER_HEAD) {
         var1.setCancelled(true);
      }

      if (this.allBlocks.get()) {
         var1.setCancelled(true);
      } else {
         Block var2 = var1.getLevel().getBlockState(var1.getHitResult().getBlockPos()).getBlock();
         String var3 = blockGroups.get(var2);
         if (var3 != null && this.objectGroups.enabledFor(var3)) {
            var1.setCancelled(true);
         }
      }
   }
}
