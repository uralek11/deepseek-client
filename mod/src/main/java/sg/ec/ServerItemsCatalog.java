package sg.ec;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;

public final class ServerItemsCatalog {
   private static final String ORIGINAL_ITEM = "[★] Оригинальный предмет";
   private static final String PUBLICBUKKITVALUES = "PublicBukkitValues";
   private static final String SUN_HELMET = "Шлем солнца";
   private static final String CRITICAL_II = "Критический II";
   private static final String ADDS_TO_HEALTH = "К Вашему здоровью";
   private static final String EWOGICJ0AW1LC3RHBXAIIDOGMTC1MDI3ODYWODUYOCWKICAI = "ewogICJ0aW1lc3RhbXAiIDogMTc1MDI3ODYwODUyOCwKICAicHJvZmlsZUlkIiA6ICJkMTQ4NjFiM2UwZmM0Njk5OTFlMTcyNTllMzdiZjZhZCIsCiAgInByb2ZpbGVOYW1lIiA6ICJyYXhpdG9jbCIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS83NzFhOWE0OThiNGZhNWVjNDkzNjJmOWJjODhlZGE0ZjUyYjA0ZGU0OWQ3NWFhM2NhMzMyYTFmZWExYWEwZTU3IiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=";
   private static final String SPHERE_ICARUS = "[★] Сфера Икара";
   private static final String ENCHANTED_GOLDEN_APPLE_LABEL = "Зачарованное золотое яблоко";
   private static final String PROTECTIVE_SHELL = "Защитный панцирь";
   private static final String EWOGICJ0AW1LC3RHBXAIIDOGMTC1MDM0MZC3NDI1NSWKICAI = "ewogICJ0aW1lc3RhbXAiIDogMTc1MDM0Mzc3NDI1NSwKICAicHJvZmlsZUlkIiA6ICJhYWMxYjA2OWNkMjE0NWE2ODNlNzQxNzE4MDcxMGU4MiIsCiAgInByb2ZpbGVOYW1lIiA6ICJqdXNhbXUiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzE2YWRjNmJhZmNiNTdmZDcwN2RlZTdkZDZhNzM2ZmUxMjY3MTFkNTNhMWZkNmNlNzg5ZGE0MWIzYmUxM2YyYSIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9";
   private static final String SKELETON_30_LORE = "Скелет — 30.0%";
   private static final String ALL_EXCEPT_ACTIVATOR = "на всех, кроме активатора.";
   private static final String SNOWBALL_LABEL = "Ком снега";
   private static final String CROSSBOW_STINGER = "Арбалет stinger";
   private static final String HIT_APPLIES_BLINDNESS = "при попадании накладывает слепоту и";
   private static final String UNBREAKABLE_I = "Непробиваемый I";
   private static final String STERN_VERDICT = "Несёт строгий приговор,";
   private static final String ADDS_5_DAMAGE = "Добавляет 5 единиц урона";
   private static final String SPHERE_SATYR = "[★] Сфера Сатира";
   private static final String OXIDATION_II = "Окисление II";
   private static final String SLOWNESS_II = "Замедление II";
   private static final String ITEM_CRUSHER_HELMET = "xxx Шлем Крушителя xxx";
   private static final String MAGNET_I = "Магнит I";
   private static final String RADIUS = "Радиус:";
   private static final String STUN_II = "Оглушение II";
   private static final String FURY_TALISMAN = "Талисман Ярости";
   private static final String TRAP = "Трапка";
   private static final String CRUSHER_TALISMAN = "Талисман Крушителя";
   private static final String IGNITE = "Поджог";
   private static final String WHEN_IN_OFFHAND = "Когда во второй руке:";
   private static final String DAMAGE_III = "Урон III";
   private static final String CRUSHER_TRIDENT = "Трезубец Крушителя";
   private static final String TALISMAN_DARKNESS = "[★] Талисман Мрака";
   private static final String ARMOR_II = "Броня II";
   private static final String DAMAGE_II = "Урон II";
   private static final String WITCH_CHANCE = "Ведьма — 4.0%";
   private static final String USE_EVERY_8_HOURS = "можно использовать раз в 8 часов.";
   private static final String MINER_DREAM = "Мечта шахтера";
   private static final String EXPLOSIVE_THING = "Взрывная штучка";
   private static final String EPIC_TALISMAN = "Эпический талисман";
   private static final String WEB_I = "Паутина I";
   private static final String LAUNCH_FLYING_TNT = "запускает летящий динамит";
   private static final String LEGENDARY_SYMBOL = "Легендарный символ.";
   private static final String ASSASSIN_POTION = "[★] Зелье Ассасина";
   private static final String CAST = "Каст:";
   private static final String STINGER_SWORD = "Меч stinger";
   private static final String ATTRACTION_II = "Притяжение II";
   private static final String RESISTANCE_II = "Сопротивление II";
   private static final String ETERNITY_BOW = "Лук eternity";
   private static final String LEGENDARY_SPHERE = "Легендарная сфера";
   private static final String EWOGICJ0AW1LC3RHBXAIIDOGMTC1MDM0MZGZNDKZMCWKICAI = "ewogICJ0aW1lc3RhbXAiIDogMTc1MDM0MzgzNDkzMCwKICAicHJvZmlsZUlkIiA6ICI1MzUzNWIxN2M0ZDY0NWQ0YWUwY2U2ZjM4Zjk0NTFjYSIsCiAgInByb2ZpbGVOYW1lIiA6ICJVYml2aXMiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTQxMWFjMTczODFiOWZjZTliYWIzYzcyYWZkYjdmMTk4NTcwZGFmNDczMmJkODExZDMxYzIyN2Q4MGZhMzliMSIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9";
   private static final String FIREBALL = "[★] Огненный шар";
   private static final String SPEED_I = "Скорость I";
   private static final String TALISMAN_FURY = "[★] Талисман Ярости";
   private static final String HOLY_WATER = "Святая вода";
   private static final String TITAN_POEM_LINE = "Мощь Титанов крепка,";
   private static final String EXPERIENCED_III = "Опытный III";
   private static final String EWOGICJ0AW1LC3RHBXAIIDOGMTC1MDM0MZG2MTE4NYWKICAI = "ewogICJ0aW1lc3RhbXAiIDogMTc1MDM0Mzg2MTE4NywKICAicHJvZmlsZUlkIiA6ICJlZGUyYzdhMGFjNjM0MTNiYjA5ZDNmMGJlZTllYzhlYyIsCiAgInByb2ZpbGVOYW1lIiA6ICJ0aGVEZXZKYWRlIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzZlNGUyZjEwNDdmM2VjNmU5ZTQ1OTE4NDczOWUzM2I3YzFmYzYzYWQ4MjAyYmRhYjlmMDI0NTA4YWRkMjNlNWIiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==";
   private static final String REPAIR_AND_DURABILITY = "починку и прочность";
   private static final String GLOW = "Свечение";
   private static final String DRILL_II = "Бур II";
   private static final String SNOWBALL_FREEZE = "Снежок заморозка";
   private static final String TALISMAN_WHIRLWIND = "[★] Талисман Вихря";
   private static final String SYMBOL_CIRCLE = "●";
   private static final String ETERNITY_SWORD = "Меч eternity";
   private static final String ARES_POEM_LINE = "Дух Ареса пылает внутри,";
   private static final String INFINITY_LEGGINGS = "Штаны infinity";
   private static final String STRENGTH_II = "Сила II";
   private static final String FLASH_SPHERE = "Сфера флеша";
   private static final String STEAK = "Стейк";
   private static final String SATYR_SPHERE = "Сфера Сатира";
   private static final String CREEPER_2_LORE = "Крипер — 2.0%";
   private static final String PICKAXE_ETERNITY = "Кирка eternity";
   private static final String PLAYERS_CANNOT_USE = "игроки в нем не могут использовать";
   private static final String DRAGON_SKIN_ALT = "Драконий скин";
   private static final String RADIATION_POTION = "[★] Зелье Радиации";
   private static final String STINGER_BOW = "Лук stinger";
   private static final String ETERNITY_SHOVEL = "Лопата eternity";
   private static final String WITCH_7_LORE = "Ведьма — 7.0%";
   private static final String WHIRLWIND_TALISMAN = "Талисман Вихря";
   private static final String EXPOSED_DUST = "[★] Явная пыль";
   private static final String WITHER_III = "Иссушение III";
   private static final String ARMOR_I = "Броня I";
   private static final String NEAR_ACTIVATION_3_BLOCKS = "расстоянии 3 блоков от активации;";
   private static final String REMOVE_ALL_EFFECTS = "Снятие всех эффектов";
   private static final String EWOGICJ0AW1LC3RHBXAIIDOGMTC1MDI3ODU4MJQ5MSWKICAI = "ewogICJ0aW1lc3RhbXAiIDogMTc1MDI3ODU4MjQ5MSwKICAicHJvZmlsZUlkIiA6ICJhZWNkODIxZTQyYzE0ZDJlOThmNTA1OTg1MWI5OWMzNyIsCiAgInByb2ZpbGVOYW1lIiA6ICJSb2RyaVgyMDc1IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2M2ODAzZTZkNTY2N2EyZDYxMDYyOGJjM2IzMmY4NjNjZGE0OTVjNDY1NjE2ZGU2NTVjYjMyOTkzM2I2MWFmNzciLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==";
   private static final String DROPS_WITH_MOB_INSIDE = "он выпадет, сохранив моба внутри,";
   private static final String ETERNITY_HELMET = "Шлем eternity";
   private static final String GLOOM_TALISMAN = "Талисман Мрака";
   private static final String STINGER_AXE = "Топор stinger";
   private static final String DRAGON_SKIN = "[★] Драконий скин";
   private static final String SPEED_UP_TO_5_BLOCKS = "со скоростью до 5 блоков за секунду;";
   private static final String SPHERE_ARES = "[★] Сфера Ареса";
   private static final String BAKED_POTATO_LABEL = "Печёный картофель";
   private static final String TEN_TIMES_EXPLOSION_RADIUS = "имеет в 10 раз больший радиус взрыва.";
   private static final String BLOCKS_2_LORE = "2 блока";
   private static final String TRAP_LABEL = "[★] Трапка";
   private static final String BULLDOZER_II = "Бульдозер II";
   private static final String ERIS_SPHERE = "Сфера Эрида";
   private static final String INDESTRUCTIBLE_I = "Неразрушимость I";
   private static final String BLINDNESS = "Слепота";
   private static final String BRUTAL_PIGLIN_CHANCE = "Брутальный пиглин — 50.0%";
   private static final String AUTO_SMELT_I = "Автоплавка I";
   private static final String PICKAXE_STINGER = "Кирка stinger";
   private static final String BREAKS_BLOCK_ARRAY = "разрушает массив блоков";
   private static final String MYSTERIOUS_SPAWNER = "Загадочный спавнер";
   private static final String STUN_III = "Ступор III";
   private static final String HASTE_VI = "Спешка VI";
   private static final String COOKED_CHICKEN_LABEL = "Жареная курица";
   private static final String BREAKING_SPAWNER_WITH_PICKAXE = "сломав спавнер этой киркой,";
   private static final String COOKED_COD_LABEL = "Жареная треска";
   private static final String CAN_ENCHANT_ON = "возможно зачаровывать на";
   private static final String HORIZONTAL = "Горизонтальный:";
   private static final String UNBREAKABLE_II = "Непробиваемый II";
   private static final String REDUCES_SPEED_25_PERCENT = "снижает скорость на 25%";
   private static final String SATYR_POEM_LINE = "Шёпот Сатира звучит,";
   private static final String INDESTRUCTIBLE_CAGE = "Нерушимая клетка";
   private static final String CERBERUS_SPHERE = "Сфера цербера";
   private static final String STUN = "Стан";
   private static final String SPEED_II = "Скорость II";
   private static final String ANY_PRIVATE_BLOCK = "любой блок привата";
   private static final String DURABILITY_X = "Прочность X";
   private static final String TALISMAN_TYRANT = "[★] Талисман Тирана";
   private static final String WRATH_POTION = "Зелье Гнева";
   private static final String VERTICAL = "Вертикальный:";
   private static final String AUTO_SMELT_I_LABEL = "Авто-плавка I";
   private static final String SPECIAL_TNT_PYROTECHNICS = "особых динамитов и пиротехники.";
   private static final String AFTER_RIGHT_CLICK_HOLDING = "после нажатия ПКМ, держа предмет в руках;";
   private static final String LEGENDARY_TALISMAN = "Легендарный талисман";
   private static final String DROPS_AFTER_EXPLOSION = "после взрыва выпадает";
   private static final String DYNAMITE_B2 = "Динамит Б2";
   private static final String SPAWNER_75_PERCENT = "спавнер с мобом шансом в 75%";
   private static final String REGENERATION_III = "Регенерация III";
   private static final String ZOMBIE_18_LORE = "Зомби — 18.0%";
   private static final String BLAZE_17_LORE = "Блейз — 17.5%";
   private static final String PALADIN_POTION = "[★] Зелье Палладина";
   private static final String WRATH_OF_GODS = "Гнев богов";
   private static final String BESTIA_SPHERE = "Сфера Бестии";
   private static final String SHOCKWAVE = "Разрывная волна";
   private static final String PROFITABLE_FARM_SWORD = "Меч выгодный фарм";
   private static final String RELIABLE_STEALER = "Надёжный стиллер";
   private static final String HASTE_TOTEM = "Тотем спешки";
   private static final String DIONYSUS_TOTEM = "Тотем Диониса";
   private static final String GOD_AURA = "[★] Божья аура";
   private static final String FIRE_CHARGE_LABEL = "Огненный шар";
   private static final String BLAZE_CHANCE = "Блейз — 25.0%";
   private static final String CRUSHER_CROSSBOW = "Арбалет Крушителя";
   private static final String ASSASSIN_POTION_LABEL = "Зелье Ассасина";
   private static final String EXPLOSION_DAMAGE_RADIUS_3_LORE = "при взрыве наносит урон в радиусе 3 блоков";
   private static final String STINGER_CHESTPLATE = "Нагрудник stinger";
   private static final String AND_YOU_GET = "и получаете";
   private static final String EFFECTS_DEPEND_ON_HEALTH = "Эффекты зависят от здоровья:";
   private static final String OPEN_STORAGE = "Открыть хранилище";
   private static final String SPHERE_ERIS = "[★] Сфера Эрида";
   private static final String DISORIENTATION = "[★] Дезориентация";
   private static final String PUNISHER_TALISMAN = "Талисман Карателя";
   private static final String FAREWELL_HUM = "Прощальный гул";
   private static final String EFFECTS_FOR_ALLIES = "Эффекты для союзников:";
   private static final String BRUTAL_PIGLIN_33_LORE = "Брутальный пиглин — 33.0%";
   private static final String BASILISK_SCALE = "Чешуя Василиска";
   private static final String RESISTANCE_LABEL = "Сопротивление";
   private static final String CREEPER = "Крипер — 1.0%";
   private static final List<WantedItem> items = new ArrayList<>();
   private static boolean loaded = false;
   private static final String WORKS_IN_WATER = "работает в воде";
   private static final String BLAZE_20_LORE = "Блейз — 20.0%";
   private static final String DROPS_ON_MOB_KILL = "при убийстве мобов выпадает";
   private static final String ITEM_CRUSHER_TRIDENT = "xxx Трезубец Крушителя xxx";
   private static final String CHAOS_POEM_LINE = "Хаос искажает реальность,";
   private static final String POISON_III = "Яд III";
   private static final String RADIUS_12_BLOCKS = "в радиусе 12 блоков;";
   private static final String VAMPIRISM_II = "Вампиризм II";
   private static final String ICARUS_POEM_LINE = "Хранит волю Икара,";
   private static final String BEAST_WILD_POWER = "Звериная дикая мощь";
   private static final String CREATES_CRATER = "и создаёт воронку в земле.";
   private static final String ARES_SPHERE = "Сфера Ареса";
   private static final String BOOTS_ETERNITY = "Ботинки eternity";
   private static final String BREAKS_NETHERITE_PRIVATE_BLOCK = "разрушает блок незеритового привата;";
   private static final String DARKNESS_GATHERS = "Мрак сгущается рядом,";
   private static final String CREATES_CUBE_30X30X30 = "создает куб (30х30х30) на 15 секунд";
   private static final String TSKINS = "/tskins";
   private static final String DRILL_I = "Бур I";
   private static final String RADIUS_3_AND_CREATES = "в радиусе 3 блоков и создаёт";
   private static final String BREAKS_OBSIDIAN_WITH_EXPLOSION = "разрушает взрывом обсидиан и";
   private static final String SOUND_WAVE = "Звуковая волна";
   private static final String RADIUS_5_BLOCKS = "в радиусе 5 блоков.";
   private static final String EXPLOSIVE_POTION = "Заурядное взрывное зелье";
   private static final String CRUSHER_PICKAXE = "Кирка Крушителя";
   private static final String MAX_HEALTH_II = "Макс. здоровье II";
   private static final String SPHERE_HYDRA = "[★] Сфера Гидры";
   private static final String BLOCKS_5_LORE = "5 блоков";
   private static final String DESTROYER_II = "Разрушитель II";
   private static final String JAKE_GOLDEN_PICKAXE = "Золотая кирка Джейка";
   private static final String CHAOS_SPHERE = "Сфера Хаоса";
   private static final String BLOCK_EXPLOSION = "Взрыв блоков";
   private static final String TALISMAN_DISCORD = "[★] Талисман Раздора";
   private static final String NOT_WORKING_ON_CLAIMED = "не работает на заприваченных";
   private static final String ARES_TOTEM = "Тотем Ареса";
   private static final String ELYTRA_LABEL = "Элитры";
   private static final String SPEED_III = "Скорость III";
   private static final String ZEUS_POWER = "Сила Зевса";
   private static final String SLICE = "[★] Пласт";
   private static final String VISIBLE_DUST = "Явная пыль";
   private static final String TITAN_SPHERE = "Сфера Титана";
   private static final String SLOWNESS_I_EFFECT = "эффект Замедление I";
   private static final String MYSTERIOUS_SPAWN_EGG = "Загадочное яйцо призыва";
   private static final String EXPLOSION_RADIUS = "Радиус взрыва:";
   private static final String EXPLOSION_DAMAGE = "при взрыве наносит урон";
   private static final String WIND_CHARGE_LABEL = "Заряд ветра";
   private static final String BLOCKS_7_LORE = "7 блоков";
   private static final String LAYER = "Пласт";
   private static final String ITEM_CRUSHER_CROSSBOW = "xxx Арбалет Крушителя xxx";
   private static final String HYDRA_SPHERE = "Сфера Гидры";
   private static final String SCOUT_III = "Скаут III";
   private static final String FIRE_RESISTANCE_LABEL = "Огнестойкость";
   private static final String SPHERE_BESTIA = "[★] Сфера Бестии";
   private static final String LIGHT_FLASH = "Световая вспышка";
   private static final String UNIQUE_PRIVATE = "Уникальный приват";
   private static final String SKIN_IN_RETURN = "скин взамен";
   private static final String COOKED_RABBIT_LABEL = "Жареная крольчатина";
   private static final String POTION_OF_WRATH = "[★] Зелье Гнева";
   private static final String CRUSHER_CHESTPLATE = "Нагрудник Крушителя";
   private static final String ITEM_CRUSHER_MACE = "xxx Булава Крушителя xxx";
   private static final String INFINITY_HELMET = "Шлем infinity";
   private static final String EFFECTS_FOR_PLAYERS = "Эффекты для игроков:";
   private static final String SPHERE_TITAN = "[★] Сфера Титана";
   private static final String ENEMY_EFFECTS = "Эффекты для противников:";
   private static final String SPEED_POTION = "Зелье Скорости";
   private static final String ZOMBIE_17_LORE = "Зомби — 17.5%";
   private static final String COOKED_MUTTON_LABEL = "Жареная баранина";
   private static final String ETERNITY_AXE = "Топор eternity";
   private static final String SLEEPING_POTION = "[★] Снотворное";
   private static final String ITEM_CRUSHER_LEGGINGS = "xxx Поножи Крушителя xxx";
   private static final String STINGER_SHOVEL = "Лопата stinger";
   private static final String MAGNETISM_I = "Магнетизм I";
   private static final String NETHERITE_REGION_PROPERTIES = "имеет свойства незеритового региона;";
   private static final String ITEM_CRUSHER_BOOTS = "xxx Ботинки Крушителя xxx";
   private static final String STINGER_TALISMAN = "Талисман stinger";
   private static final String DETECTION_III = "Детекция III";
   private static final String WEAKNESS = "Слабость (00:05)";
   private static final String RIGHT_CLICK_EXPLODES = "при нажатии ПКМ вызывает взрыв;";
   private static final String UNBREAKABLE_WALL = "Нерушимая стена";
   private static final String ARMORED_ELYTRA = "Броневая элитра";
   private static final String COOKED_SALMON_LABEL = "Жареный лосось";
   private static final String KNOCKBACK = "Отбрасывание";
   private static final String SPHERE_CHAOS = "[★] Сфера Хаоса";
   private static final String C4_EXPLOSIVE = "с4 взрывчатка";
   private static final String TYRANT_TALISMAN = "Талисман Тирана";
   private static final String UNBREAKABLE_ELYTRA = "нерушимые элитры";
   private static final String HOLEY_PICKAXE = "ДыРяВая кИркА";
   private static final String ERIS_POEM_LINE = "Холод Эриды вечен,";
   private static final String ARES_ARMOR = "Доспехи Ареса";
   private static final String SPHERE_LOCKPICK = "Отмычка к Сферам";
   private static final String TALISMAN_DEMON = "[★] Талисман Демона";
   private static final String ETERNITY_SPHERE = "Сфера eternity";
   private static final String HOLY_WATER_LABEL = "[★] Святая вода";
   private static final String ENDER_PEARLS_CHORUS = "эндер-жемчуги и хорусы";
   private static final String NETHERITE_PICKAXE_LABEL = "незеритовая кирка";
   private static final String DYNAMITE = "Динамит";
   private static final String COOKED_PORKCHOP_LABEL = "Жареная свинина";
   private static final String DIVINE_AURA = "Божественная аура";
   private static final String EYJ0ZXH0DXJLCYI6EYJTS0LOIJP7INVYBCI6IMH0DHA6LY90 = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODFlOTY5ODQ1OGI3ODQxYzk2YWU0ZjI0ZWM4NGFlMDE3MjQxMDA2NDFjNTY0ZTJhN2IxODVmNDA2ZThlZDIzIn19fQ==";
   private static final String INFINITY_CHESTPLATE = "Нагрудник infinity";
   private static final String PURE_WILD_AGGRESSION = "Чистая, дикая агрессия.";
   private static final String BRUTAL_PIGLIN_25_LORE = "Брутальный пиглин — 25.0%";
   private static final String PICKAXE_WILL_BREAK = "после чего кирка сломается.";
   private static final String DAMAGE_V = "Урон V";
   private static final String SPECIAL_COMPASS = "Особый компас";
   private static final String BOOTS_INFINITY = "Ботинки infinity";
   private static final String KEEPS_PROPERTIES_ON_LAUNCH = "при запуске, сохраняет свойства";
   private static final String VUPSEN_DREAM = "Мечта вупсеня";
   private static final String TEN_BLOCKS = "10 блоков";
   private static final String USE_EVERY_30_SECONDS = "можно использовать раз в 30 секунд.";
   private static final String CANNOT_FIND_VIA_COMPASS = "невозможно найти через особый компас;";
   private static final String LEADS_TO_TREASURE = "ведёт к ближайшему или рандомному сокровищу,";
   private static final String SECONDS_60 = "60 секунд";
   private static final String FREEZE_SNOWBALL = "[★] Снежок заморозка";
   private static final String RICH_I = "Богач I";
   private static final String SLOWNESS_VI_10S = "медлительность VI на 10 секунд;";
   private static final String SPHERE_LOCKPICK_LABEL = "[★] Отмычка к Сферам";
   private static final String HEPHAESTUS_PICKAXE = "Кирка Гефеста";
   private static final String ELYTRA_OF_CRUSHER = "xxx Элитры Крушителя xxx";
   private static final String STRENGTH_LABEL = "Сила";
   private static final String CAN_KILL_UNARMORED_PLAYER = "может убить игрока без брони на";
   private static final String INFINITY_TALISMAN = "Талисман infinity";
   private static final String SECONDS_20 = "20 секунд";
   private static final String ITEM_CRUSHER_CHESTPLATE = "xxx Нагрудник Крушителя xxx";
   private static final String LOCKPICK_USAGE_HINT = "Этой отмычкой можно";
   private static final String DOUBLE_XP = "в 2 раза больше опыта";
   private static final String STINGER_HELMET = "Шлем stinger";
   private static final String BOX_AT_ACTIVATION = "коробку в месте активации.";
   private static final String CRUSHER_HELMET = "Шлем Крушителя";
   private static final String ICE_SPHERE = "Ледяная сфера";
   private static final String BASILISK_WING = "Крыло Василиска";
   private static final String DEMON_TALISMAN = "Талисман Демона";
   private static final String SATYR_TALISMAN = "Талисман Сатиры";
   private static final String DYNAMITE_V = "Динамит В";
   private static final String STINGER_SPHERE = "Сфера stinger";
   private static final String CROSSBOW_ETERNITY = "Арбалет eternity";
   private static final String SECONDS_15 = "15 секунд";
   private static final String GODS_AURA = "Божья аура";
   private static final String CRUSHER_SWORD = "Меч Крушителя";
   private static final String BOOTS_STINGER = "Ботинки stinger";
   private static final String EWOGICJ0AW1LC3RHBXAIIDOGMTC1MDI3ODUZMJE4MYWKICAI = "ewogICJ0aW1lc3RhbXAiIDogMTc1MDI3ODUzMjE4MywKICAicHJvZmlsZUlkIiA6ICI1OGZmZWI5NTMxNGQ0ODcwYTQwYjVjYjQyZDRlYTU5OCIsCiAgInByb2ZpbGVOYW1lIiA6ICJTa2luREJuZXQiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2UzYzExOGQ2OTZkOTEwZTU0ZGUwMmNhNGQ4MDc1NDNmOWIxOGMwMDhjOTgzOGQyZmY2OTM3NzYyMmZiMWQzMiIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9";
   private static final String STINGER_LEGGINGS = "Штаны stinger";
   private static final String ETERNITY_LEGGINGS = "Штаны eternity";
   private static final String PUSH_ALL_PLAYERS = "Отталкивает всех игроков";
   private static final String MAX_DURABILITY_LEVEL_4_LORE = "имеет максимальный 4 уровень прочности.";
   private static final String ITEM_CRUSHER_SWORD = "xxx Меч Крушителя xxx";
   private static final String SEAL_IGNITES_FURY = "Печать разжигает ярость,";
   private static final String EXPLOSIVE_TRAP = "Взрывная трапка";
   private static final String LEVITATION_III = "Левитация III";
   private static final String ACTIVATOR_TAKES_DAMAGE = "урон получает и сам активатор.";
   private static final String EXPLODES_OBSIDIAN = "взрывает блоки обсидиана.";
   private static final String TYRANT_SUPPRESSES_WEAK = "Тиран подавляет слабых.";
   private static final String THUNDERER = "Громовержец";
   private static final String TERRITORIES = "территориях.";
   private static final String GOLDEN_CARROT_LABEL = "Золотая морковь";
   private static final String WEAKNESS_SLOWNESS = "Слабость и медлительность";
   private static final String ARMOR_DURABILITY_DAMAGE = "Урон по прочности брони";
   private static final String DISORIENTATION_LABEL = "Дезориентация";
   private static final String ICARUS_SPHERE = "Сфера Икара";
   private static final String PICKAXE_OF_CRUSHER = "xxx Кирка Крушителя xxx";
   private static final String GOLDEN_APPLE_LABEL = "Золотое яблоко";
   private static final String HASTE_I = "Спешка I";
   private static final String DEEP_DARK_VITALITY = "Живучесть темных глубин";
   private static final String SEDATIVE = "Снотворное";
   private static final String ETERNITY_CHESTPLATE = "Нагрудник eternity";
   private static final String CRUSHER_BOOTS = "Ботинки Крушителя";
   private static final String DISCORD_TALISMAN = "Талисман Раздора";
   private static final String MINI_ZOMBIE = "Мини-зомби — 20.0%";
   private static final String DIAMOND_CHESTPLATE_PROPERTIES = "имеет свойства алмаз. нагрудника";
   private static final String RESISTANCE_III = "Сопротивление III";
   private static final String CRUSHER_LEGGINGS = "Поножи Крушителя";
   private static final String PALADIN_POTION_LABEL = "Зелье Палладина";
   private static final String ETERNITY_TALISMAN = "Талисман eternity";
   private static final String WHIRLWIND_LORE = "Вихрь не знает покоя,";
   private static final String SIZE_5X5_DEPTH_3 = "размерами 5х5 и 3 блока глубиной;";
   private static final String NOT_ON_ALL_AUTOMINES = "не работает на всех автошахтах.";
   private static final String DISCORD_CRAVES_CHAOS = "Раздор жаждет хаоса,";
   private static final String PINGER_I = "Пингер I";
   private static final String RADIATION_POTION_LABEL = "Зелье Радиации";
   private static final String FREEZE_TIMER = "Заморозка (00:01)";
   private static final String BOTTLE_OF_ENCHANTING = "Пузырёк опыта";
   private static final String TNT_CANNON = "ТНТ-пушка";
   private static final String HASTE_II = "Спешка II";
   private static final String ADDS_6_HEARTS = "Добавляет 6 сердец";
   private static final String EXPLODES_ALL_BLOCKS = "взрывает практически все блоки";
   private static final String EWOGICJ0AW1LC3RHBXAIIDOGMTC1MDI3ODY0MTKWMCWKICAI = "ewogICJ0aW1lc3RhbXAiIDogMTc1MDI3ODY0MTkwMCwKICAicHJvZmlsZUlkIiA6ICIxNzRjZmRiNGEzY2I0M2I1YmZjZGU0MjRjM2JiMmM2ZSIsCiAgInByb2ZpbGVOYW1lIiA6ICJtYXJhZWwxOCIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9lN2E3YWU3Y2RjZjYxNmU4YjdhNDIyMWE2MjFiMjQzNTc1M2M2MGVkNmEyNThlYTA2MGRhZTMwMDJmZmU5ZTI4IiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=";
   private static final String MACE_OF_CRUSHER = "Булава Крушителя";

   private static void registerFood(Item var0, String var1) {
      findByName(
         new WantedItem(var0.getDefaultInstance(), var1, false)
            .withServerScope(WantedItem.WantedServerScope.BOTH)
            .withCategory(WantedItem.WantedItemCategory.FOOD)
      );
   }

   private static void populate() {
      findByName(new WantedItem(Items.PLAYER_HEAD.getDefaultInstance(), CERBERUS_SPHERE, false).addLore(DAMAGE_V, HASTE_I));
      findByName(new WantedItem(Items.PLAYER_HEAD.getDefaultInstance(), LEGENDARY_SPHERE, false).addLore(SPEED_II, DAMAGE_II));
      findByName(new WantedItem(Items.PLAYER_HEAD.getDefaultInstance(), LEGENDARY_SPHERE, false).addLore(DAMAGE_III));
      findByName(new WantedItem(Items.PLAYER_HEAD.getDefaultInstance(), STINGER_SPHERE, false).addLore(SPEED_I, ARMOR_II, DAMAGE_II));
      findByName(new WantedItem(Items.PLAYER_HEAD.getDefaultInstance(), FLASH_SPHERE, false).addLore(ARMOR_I, SPEED_III));
      findByName(new WantedItem(Items.PLAYER_HEAD.getDefaultInstance(), ETERNITY_SPHERE, false).addLore(SPEED_II, ARMOR_II, DAMAGE_II));
      findByName(
         new WantedItem(Items.SPLASH_POTION.getDefaultInstance(), SPEED_POTION, false)
            .withCategory(WantedItem.WantedItemCategory.POTIONS)
            .setItemName(EXPLOSIVE_POTION)
      );
      findByName(
         new WantedItem(Items.TOTEM_OF_UNDYING.getDefaultInstance(), INFINITY_TALISMAN, false).addLore(MAX_HEALTH_II, DAMAGE_II, SPEED_II, ARMOR_II)
      );
      findByName(new WantedItem(Items.TOTEM_OF_UNDYING.getDefaultInstance(), LEGENDARY_TALISMAN, false).addLore(ARMOR_II, DAMAGE_II));
      findByName(new WantedItem(Items.TOTEM_OF_UNDYING.getDefaultInstance(), EPIC_TALISMAN, false).addLore(DAMAGE_II));
      findByName(new WantedItem(Items.TOTEM_OF_UNDYING.getDefaultInstance(), LEGENDARY_TALISMAN, false).addLore(DAMAGE_III));
      findByName(new WantedItem(Items.TOTEM_OF_UNDYING.getDefaultInstance(), STINGER_TALISMAN, false).addLore(SPEED_I, ARMOR_II, DAMAGE_II));
      findByName(new WantedItem(Items.TOTEM_OF_UNDYING.getDefaultInstance(), ETERNITY_TALISMAN, false).addLore(SPEED_II, ARMOR_II, DAMAGE_II));
      findByName(new WantedItem(Items.TOTEM_OF_UNDYING.getDefaultInstance(), SATYR_TALISMAN, false).addLore(HASTE_II, DAMAGE_III));
      findByName(
         new WantedItem(Items.COMPASS.getDefaultInstance(), SPECIAL_COMPASS, false).addLore(LEADS_TO_TREASURE, AFTER_RIGHT_CLICK_HOLDING, USE_EVERY_8_HOURS)
      );
      findByName(
         new WantedItem(Items.TNT.getDefaultInstance(), DYNAMITE_B2, false).addLore(EXPLODES_ALL_BLOCKS, RADIUS_12_BLOCKS, NOT_WORKING_ON_CLAIMED, TERRITORIES)
      );
      findByName(new WantedItem(Items.TNT.getDefaultInstance(), DYNAMITE_V, false).setItemName(DYNAMITE).addLore(TEN_TIMES_EXPLOSION_RADIUS));
      findByName(new WantedItem(Items.TNT.getDefaultInstance(), C4_EXPLOSIVE, false).addLore(BREAKS_NETHERITE_PRIVATE_BLOCK, EXPLODES_OBSIDIAN));
      findByName(
         new WantedItem(Items.TNT.getDefaultInstance(), SHOCKWAVE, false).addLore(BREAKS_OBSIDIAN_WITH_EXPLOSION, ANY_PRIVATE_BLOCK, WORKS_IN_WATER)
      );
      findByName(new WantedItem(Items.TNT.getDefaultInstance(), RELIABLE_STEALER, false).addLore(DROPS_AFTER_EXPLOSION, SPAWNER_75_PERCENT));
      findByName(
         new WantedItem(Items.DISPENSER.getDefaultInstance(), TNT_CANNON, false)
            .addLore(LAUNCH_FLYING_TNT, SPEED_UP_TO_5_BLOCKS, KEEPS_PROPERTIES_ON_LAUNCH, SPECIAL_TNT_PYROTECHNICS)
      );
      findByName(new WantedItem(Items.NETHERITE_PICKAXE.getDefaultInstance(), MINER_DREAM, false).setItemName(NETHERITE_PICKAXE_LABEL).addLore(DURABILITY_X));
      findByName(
         new WantedItem(Items.NETHERITE_SWORD.getDefaultInstance(), PROFITABLE_FARM_SWORD, false)
            .withCategory(WantedItem.WantedItemCategory.WEAPON)
            .addLore(DROPS_ON_MOB_KILL, DOUBLE_XP)
      );
      findByName(new WantedItem(Items.TNT.getDefaultInstance(), SHOCKWAVE, false).addLore(BREAKS_OBSIDIAN_WITH_EXPLOSION, ANY_PRIVATE_BLOCK, WORKS_IN_WATER));
      findByName(
         new WantedItem(Items.GOLDEN_PICKAXE.getDefaultInstance(), JAKE_GOLDEN_PICKAXE, false)
            .addLore(BREAKING_SPAWNER_WITH_PICKAXE, DROPS_WITH_MOB_INSIDE, PICKAXE_WILL_BREAK)
      );
      findByName(
         new WantedItem(Items.CREEPER_SPAWN_EGG.getDefaultInstance(), MYSTERIOUS_SPAWN_EGG, false)
            .addLore(BRUTAL_PIGLIN_33_LORE, CREEPER_2_LORE, BLAZE_17_LORE, ZOMBIE_17_LORE, SKELETON_30_LORE)
      );
      findByName(
         new WantedItem(Items.WITCH_SPAWN_EGG.getDefaultInstance(), MYSTERIOUS_SPAWN_EGG, false)
            .addLore(BRUTAL_PIGLIN_25_LORE, WITCH_7_LORE, SKELETON_30_LORE, BLAZE_20_LORE, ZOMBIE_18_LORE)
      );
      findByName(
         new WantedItem(Items.SPAWNER.getDefaultInstance(), MYSTERIOUS_SPAWNER, false)
            .addLore(BRUTAL_PIGLIN_33_LORE, CREEPER_2_LORE, BLAZE_17_LORE, ZOMBIE_17_LORE, SKELETON_30_LORE)
      );
      findByName(
         new WantedItem(Items.SPAWNER.getDefaultInstance(), MYSTERIOUS_SPAWNER, false)
            .addLore(BRUTAL_PIGLIN_CHANCE, WITCH_CHANCE, MINI_ZOMBIE, CREEPER, BLAZE_CHANCE)
      );
      findByName(
         new WantedItem(Items.SPAWNER.getDefaultInstance(), MYSTERIOUS_SPAWNER, false)
            .addLore(BRUTAL_PIGLIN_25_LORE, WITCH_7_LORE, BLAZE_20_LORE, ZOMBIE_18_LORE, SKELETON_30_LORE)
      );
      findByName(
         new WantedItem(Items.GOLDEN_HELMET.getDefaultInstance(), SUN_HELMET, false)
            .withCategory(WantedItem.WantedItemCategory.ARMOR)
            .addLore(UNBREAKABLE_I)
            .setItemName()
            .addEnchantment(Enchantments.AQUA_AFFINITY, 1)
            .addEnchantment(Enchantments.BLAST_PROTECTION, 5)
            .addEnchantment(Enchantments.PROJECTILE_PROTECTION, 5)
            .addEnchantment(Enchantments.PROTECTION, 5)
            .addEnchantment(Enchantments.RESPIRATION, 3)
      );
      findByName(new WantedItem(Items.ELYTRA.getDefaultInstance(), UNBREAKABLE_ELYTRA, false).withCategory(WantedItem.WantedItemCategory.ARMOR).setItemName());
      findByName(
         new WantedItem(Items.ANCIENT_DEBRIS.getDefaultInstance(), UNIQUE_PRIVATE, false)
            .withCategory(WantedItem.WantedItemCategory.ITEMS)
            .addLore(NETHERITE_REGION_PROPERTIES, CANNOT_FIND_VIA_COMPASS, MAX_DURABILITY_LEVEL_4_LORE)
      );
      findByName(
         new WantedItem(Items.NETHERITE_PICKAXE.getDefaultInstance(), HOLEY_PICKAXE, false).addLore(BREAKS_BLOCK_ARRAY, SIZE_5X5_DEPTH_3, NOT_ON_ALL_AUTOMINES)
      );
      findByName(
         new WantedItem(Items.NETHERITE_SWORD.getDefaultInstance(), VUPSEN_DREAM, false).withCategory(WantedItem.WantedItemCategory.WEAPON).setItemName()
      );
      findByName(
         new WantedItem(Items.TRIDENT.getDefaultInstance(), THUNDERER, false)
            .withCategory(WantedItem.WantedItemCategory.WEAPON)
            .addEnchantment(Enchantments.IMPALING, 5)
            .addEnchantment(Enchantments.LOOTING, 5)
            .addEnchantment(Enchantments.LOYALTY, 3)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.UNBREAKING, 5)
      );
      findByName(
         new WantedItem(Items.ELYTRA.getDefaultInstance(), ARMORED_ELYTRA, false)
            .withCategory(WantedItem.WantedItemCategory.ARMOR)
            .addLore(DIAMOND_CHESTPLATE_PROPERTIES, CAN_ENCHANT_ON, REPAIR_AND_DURABILITY)
      );
      findByName(
         new WantedItem(Items.NETHERITE_AXE.getDefaultInstance(), ETERNITY_AXE, false)
            .withCategory(WantedItem.WantedItemCategory.WEAPON)
            .addLore(INDESTRUCTIBLE_I)
            .addEnchantment(Enchantments.EFFICIENCY, 7)
            .addEnchantment(Enchantments.FORTUNE, 5)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.UNBREAKING, 5)
      );
      findByName(
         new WantedItem(Items.BOW.getDefaultInstance(), ETERNITY_BOW, false)
            .withCategory(WantedItem.WantedItemCategory.WEAPON)
            .addLore(STUN_II)
            .addEnchantment(Enchantments.FLAME, 1)
            .addEnchantment(Enchantments.INFINITY, 1)
            .addEnchantment(Enchantments.POWER, 5)
            .addEnchantment(Enchantments.PUNCH, 2)
            .addEnchantment(Enchantments.UNBREAKING, 3)
      );
      findByName(
         new WantedItem(Items.CROSSBOW.getDefaultInstance(), CROSSBOW_ETERNITY, false)
            .withCategory(WantedItem.WantedItemCategory.WEAPON)
            .addLore(STUN_II)
            .addEnchantment(Enchantments.MULTISHOT, 1)
            .addEnchantment(Enchantments.PIERCING, 5)
            .addEnchantment(Enchantments.QUICK_CHARGE, 3)
            .addEnchantment(Enchantments.UNBREAKING, 3)
      );
      findByName(
         new WantedItem(Items.NETHERITE_PICKAXE.getDefaultInstance(), PICKAXE_ETERNITY, false)
            .addLore(INDESTRUCTIBLE_I, EXPERIENCED_III, DRILL_II, AUTO_SMELT_I, MAGNETISM_I)
            .addEnchantment(Enchantments.EFFICIENCY, 10)
            .addEnchantment(Enchantments.FORTUNE, 5)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.UNBREAKING, 5)
      );
      findByName(
         new WantedItem(Items.NETHERITE_SWORD.getDefaultInstance(), ETERNITY_SWORD, false)
            .withCategory(WantedItem.WantedItemCategory.WEAPON)
            .addLore(DESTROYER_II, RICH_I, CRITICAL_II)
            .addEnchantment(Enchantments.BANE_OF_ARTHROPODS, 7)
            .addEnchantment(Enchantments.FIRE_ASPECT, 2)
            .addEnchantment(Enchantments.LOOTING, 5)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.SHARPNESS, 7)
            .addEnchantment(Enchantments.SMITE, 7)
            .addEnchantment(Enchantments.SWEEPING_EDGE, 3)
            .addEnchantment(Enchantments.UNBREAKING, 5)
      );
      findByName(
         new WantedItem(Items.NETHERITE_SHOVEL.getDefaultInstance(), ETERNITY_SHOVEL, false)
            .addLore(DRILL_II)
            .addEnchantment(Enchantments.EFFICIENCY, 5)
            .addEnchantment(Enchantments.FORTUNE, 5)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.UNBREAKING, 5)
      );
      findByName(
         new WantedItem(Items.NETHERITE_HELMET.getDefaultInstance(), ETERNITY_HELMET, false)
            .withCategory(WantedItem.WantedItemCategory.ARMOR)
            .addLore(UNBREAKABLE_I)
            .addEnchantment(Enchantments.AQUA_AFFINITY, 1)
            .addEnchantment(Enchantments.BLAST_PROTECTION, 5)
            .addEnchantment(Enchantments.FIRE_PROTECTION, 5)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.PROJECTILE_PROTECTION, 5)
            .addEnchantment(Enchantments.PROTECTION, 5)
            .addEnchantment(Enchantments.RESPIRATION, 3)
            .addEnchantment(Enchantments.THORNS, 3)
            .addEnchantment(Enchantments.UNBREAKING, 5)
      );
      findByName(
         new WantedItem(Items.NETHERITE_CHESTPLATE.getDefaultInstance(), ETERNITY_CHESTPLATE, false)
            .withCategory(WantedItem.WantedItemCategory.ARMOR)
            .addLore(UNBREAKABLE_I)
            .addEnchantment(Enchantments.BLAST_PROTECTION, 5)
            .addEnchantment(Enchantments.FIRE_PROTECTION, 5)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.PROJECTILE_PROTECTION, 5)
            .addEnchantment(Enchantments.PROTECTION, 5)
            .addEnchantment(Enchantments.UNBREAKING, 5)
      );
      findByName(
         new WantedItem(Items.NETHERITE_LEGGINGS.getDefaultInstance(), ETERNITY_LEGGINGS, false)
            .withCategory(WantedItem.WantedItemCategory.ARMOR)
            .addLore(UNBREAKABLE_I)
            .addEnchantment(Enchantments.BLAST_PROTECTION, 5)
            .addEnchantment(Enchantments.FIRE_PROTECTION, 5)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.PROJECTILE_PROTECTION, 5)
            .addEnchantment(Enchantments.PROTECTION, 5)
            .addEnchantment(Enchantments.THORNS, 3)
            .addEnchantment(Enchantments.UNBREAKING, 5)
      );
      findByName(
         new WantedItem(Items.NETHERITE_BOOTS.getDefaultInstance(), BOOTS_ETERNITY, false)
            .withCategory(WantedItem.WantedItemCategory.ARMOR)
            .addLore(UNBREAKABLE_I)
            .addEnchantment(Enchantments.BLAST_PROTECTION, 5)
            .addEnchantment(Enchantments.DEPTH_STRIDER, 3)
            .addEnchantment(Enchantments.FEATHER_FALLING, 4)
            .addEnchantment(Enchantments.FIRE_PROTECTION, 5)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.PROJECTILE_PROTECTION, 5)
            .addEnchantment(Enchantments.PROTECTION, 5)
            .addEnchantment(Enchantments.SOUL_SPEED, 3)
            .addEnchantment(Enchantments.THORNS, 3)
            .addEnchantment(Enchantments.UNBREAKING, 5)
      );
      findByName(
         new WantedItem(Items.NETHERITE_HELMET.getDefaultInstance(), INFINITY_HELMET, false)
            .withCategory(WantedItem.WantedItemCategory.ARMOR)
            .addLore(UNBREAKABLE_II)
            .addEnchantment(Enchantments.AQUA_AFFINITY, 1)
            .addEnchantment(Enchantments.BLAST_PROTECTION, 5)
            .addEnchantment(Enchantments.FIRE_PROTECTION, 5)
            .addEnchantment(Enchantments.MENDING, 2)
            .addEnchantment(Enchantments.PROJECTILE_PROTECTION, 5)
            .addEnchantment(Enchantments.PROTECTION, 5)
            .addEnchantment(Enchantments.RESPIRATION, 3)
            .addEnchantment(Enchantments.UNBREAKING, 5)
      );
      findByName(
         new WantedItem(Items.NETHERITE_CHESTPLATE.getDefaultInstance(), INFINITY_CHESTPLATE, false)
            .withCategory(WantedItem.WantedItemCategory.ARMOR)
            .addLore(UNBREAKABLE_II)
            .addEnchantment(Enchantments.BLAST_PROTECTION, 5)
            .addEnchantment(Enchantments.FIRE_PROTECTION, 5)
            .addEnchantment(Enchantments.MENDING, 2)
            .addEnchantment(Enchantments.PROJECTILE_PROTECTION, 5)
            .addEnchantment(Enchantments.PROTECTION, 5)
            .addEnchantment(Enchantments.UNBREAKING, 5)
      );
      findByName(
         new WantedItem(Items.NETHERITE_LEGGINGS.getDefaultInstance(), INFINITY_LEGGINGS, false)
            .withCategory(WantedItem.WantedItemCategory.ARMOR)
            .addLore(UNBREAKABLE_II)
            .addEnchantment(Enchantments.BLAST_PROTECTION, 5)
            .addEnchantment(Enchantments.FIRE_PROTECTION, 5)
            .addEnchantment(Enchantments.MENDING, 2)
            .addEnchantment(Enchantments.PROJECTILE_PROTECTION, 5)
            .addEnchantment(Enchantments.PROTECTION, 5)
            .addEnchantment(Enchantments.UNBREAKING, 5)
      );
      findByName(
         new WantedItem(Items.NETHERITE_BOOTS.getDefaultInstance(), BOOTS_INFINITY, false)
            .withCategory(WantedItem.WantedItemCategory.ARMOR)
            .addLore(UNBREAKABLE_II)
            .addEnchantment(Enchantments.BLAST_PROTECTION, 5)
            .addEnchantment(Enchantments.DEPTH_STRIDER, 3)
            .addEnchantment(Enchantments.FEATHER_FALLING, 4)
            .addEnchantment(Enchantments.FIRE_PROTECTION, 5)
            .addEnchantment(Enchantments.MENDING, 2)
            .addEnchantment(Enchantments.PROJECTILE_PROTECTION, 5)
            .addEnchantment(Enchantments.PROTECTION, 5)
            .addEnchantment(Enchantments.SOUL_SPEED, 3)
            .addEnchantment(Enchantments.UNBREAKING, 5)
      );
      findByName(
         new WantedItem(Items.BOW.getDefaultInstance(), STINGER_BOW, false)
            .withCategory(WantedItem.WantedItemCategory.WEAPON)
            .addLore(STUN_II)
            .addEnchantment(Enchantments.FLAME, 1)
            .addEnchantment(Enchantments.INFINITY, 1)
            .addEnchantment(Enchantments.POWER, 4)
            .addEnchantment(Enchantments.PUNCH, 2)
            .addEnchantment(Enchantments.UNBREAKING, 3)
      );
      findByName(
         new WantedItem(Items.NETHERITE_SWORD.getDefaultInstance(), STINGER_SWORD, false)
            .withCategory(WantedItem.WantedItemCategory.WEAPON)
            .addLore(CRITICAL_II, RICH_I)
            .addEnchantment(Enchantments.BANE_OF_ARTHROPODS, 7)
            .addEnchantment(Enchantments.FIRE_ASPECT, 2)
            .addEnchantment(Enchantments.LOOTING, 5)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.SHARPNESS, 7)
            .addEnchantment(Enchantments.SMITE, 7)
            .addEnchantment(Enchantments.SWEEPING_EDGE, 3)
            .addEnchantment(Enchantments.UNBREAKING, 4)
      );
      findByName(
         new WantedItem(Items.NETHERITE_PICKAXE.getDefaultInstance(), PICKAXE_STINGER, false)
            .addLore(INDESTRUCTIBLE_I, AUTO_SMELT_I, EXPERIENCED_III, DRILL_I)
            .addEnchantment(Enchantments.EFFICIENCY, 8)
            .addEnchantment(Enchantments.FORTUNE, 4)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.UNBREAKING, 4)
      );
      findByName(
         new WantedItem(Items.NETHERITE_AXE.getDefaultInstance(), STINGER_AXE, false)
            .withCategory(WantedItem.WantedItemCategory.WEAPON)
            .addLore(INDESTRUCTIBLE_I)
            .addEnchantment(Enchantments.EFFICIENCY, 6)
            .addEnchantment(Enchantments.FORTUNE, 4)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.UNBREAKING, 4)
      );
      findByName(
         new WantedItem(Items.NETHERITE_SHOVEL.getDefaultInstance(), STINGER_SHOVEL, false)
            .addLore(DRILL_I)
            .addEnchantment(Enchantments.EFFICIENCY, 5)
            .addEnchantment(Enchantments.FORTUNE, 4)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.UNBREAKING, 4)
      );
      findByName(
         new WantedItem(Items.CROSSBOW.getDefaultInstance(), CROSSBOW_STINGER, false)
            .withCategory(WantedItem.WantedItemCategory.WEAPON)
            .addLore(STUN_II)
            .addEnchantment(Enchantments.MULTISHOT, 1)
            .addEnchantment(Enchantments.PIERCING, 4)
            .addEnchantment(Enchantments.QUICK_CHARGE, 3)
            .addEnchantment(Enchantments.UNBREAKING, 3)
      );
      findByName(
         new WantedItem(Items.NETHERITE_HELMET.getDefaultInstance(), STINGER_HELMET, false)
            .withCategory(WantedItem.WantedItemCategory.ARMOR)
            .addEnchantment(Enchantments.AQUA_AFFINITY, 1)
            .addEnchantment(Enchantments.BLAST_PROTECTION, 4)
            .addEnchantment(Enchantments.FIRE_PROTECTION, 4)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.PROJECTILE_PROTECTION, 4)
            .addEnchantment(Enchantments.PROTECTION, 4)
            .addEnchantment(Enchantments.RESPIRATION, 3)
            .addEnchantment(Enchantments.THORNS, 3)
            .addEnchantment(Enchantments.UNBREAKING, 4)
      );
      findByName(
         new WantedItem(Items.NETHERITE_CHESTPLATE.getDefaultInstance(), STINGER_CHESTPLATE, false)
            .withCategory(WantedItem.WantedItemCategory.ARMOR)
            .addLore(UNBREAKABLE_I)
            .addEnchantment(Enchantments.BLAST_PROTECTION, 4)
            .addEnchantment(Enchantments.FIRE_PROTECTION, 4)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.PROJECTILE_PROTECTION, 4)
            .addEnchantment(Enchantments.PROTECTION, 4)
            .addEnchantment(Enchantments.THORNS, 3)
            .addEnchantment(Enchantments.UNBREAKING, 4)
      );
      findByName(
         new WantedItem(Items.NETHERITE_LEGGINGS.getDefaultInstance(), STINGER_LEGGINGS, false)
            .withCategory(WantedItem.WantedItemCategory.ARMOR)
            .addLore(UNBREAKABLE_I)
            .addEnchantment(Enchantments.BLAST_PROTECTION, 4)
            .addEnchantment(Enchantments.FIRE_PROTECTION, 4)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.PROJECTILE_PROTECTION, 4)
            .addEnchantment(Enchantments.PROTECTION, 4)
            .addEnchantment(Enchantments.THORNS, 3)
            .addEnchantment(Enchantments.UNBREAKING, 4)
      );
      findByName(
         new WantedItem(Items.NETHERITE_BOOTS.getDefaultInstance(), BOOTS_STINGER, false)
            .withCategory(WantedItem.WantedItemCategory.ARMOR)
            .addEnchantment(Enchantments.BLAST_PROTECTION, 4)
            .addEnchantment(Enchantments.DEPTH_STRIDER, 3)
            .addEnchantment(Enchantments.FEATHER_FALLING, 4)
            .addEnchantment(Enchantments.FIRE_PROTECTION, 4)
            .addEnchantment(Enchantments.MENDING, 2)
            .addEnchantment(Enchantments.PROJECTILE_PROTECTION, 4)
            .addEnchantment(Enchantments.PROTECTION, 4)
            .addEnchantment(Enchantments.SOUL_SPEED, 3)
            .addEnchantment(Enchantments.THORNS, 3)
            .addEnchantment(Enchantments.UNBREAKING, 4)
      );
      findByName(new WantedItem(Items.EXPERIENCE_BOTTLE.getDefaultInstance(), BOTTLE_OF_ENCHANTING, false));
      findByName(new WantedItem(Items.POPPED_CHORUS_FRUIT.getDefaultInstance(), TRAP, false).addLore(EXPLOSION_DAMAGE, RADIUS_3_AND_CREATES, BOX_AT_ACTIVATION));
      findByName(new WantedItem(Items.PRISMARINE_SHARD.getDefaultInstance(), EXPLOSIVE_TRAP, false).addLore(EXPLOSION_DAMAGE_RADIUS_3_LORE, CREATES_CRATER));
      findByName(new WantedItem(Items.FIREWORK_STAR.getDefaultInstance(), FAREWELL_HUM, false).addLore(PUSH_ALL_PLAYERS, RADIUS_5_BLOCKS));
      findByName(
         new WantedItem(Items.FIRE_CHARGE.getDefaultInstance(), EXPLOSIVE_THING, false)
            .addLore(RIGHT_CLICK_EXPLODES, CAN_KILL_UNARMORED_PLAYER, NEAR_ACTIVATION_3_BLOCKS, ACTIVATOR_TAKES_DAMAGE)
      );
      findByName(
         new WantedItem(Items.NETHER_STAR.getDefaultInstance(), STUN, false)
            .addLore(CREATES_CUBE_30X30X30, PLAYERS_CANNOT_USE, ENDER_PEARLS_CHORUS, SLOWNESS_I_EFFECT, ALL_EXCEPT_ACTIVATOR)
      );
      findByName(new WantedItem(Items.SNOWBALL.getDefaultInstance(), SNOWBALL_LABEL, false).addLore(HIT_APPLIES_BLINDNESS, SLOWNESS_VI_10S, USE_EVERY_30_SECONDS));
      findByName(
         new WantedItem(Items.TOTEM_OF_UNDYING.getDefaultInstance(), HASTE_TOTEM, true)
            .addLore(WHEN_IN_OFFHAND, HASTE_VI)
            .addCustomDataKey(PUBLICBUKKITVALUES)
      );
      findByName(
         new WantedItem(Items.TOTEM_OF_UNDYING.getDefaultInstance(), DIONYSUS_TOTEM, true)
            .addLore(WHEN_IN_OFFHAND, ADDS_6_HEARTS, ADDS_TO_HEALTH)
            .addCustomDataKey(PUBLICBUKKITVALUES)
      );
      findByName(
         new WantedItem(Items.TOTEM_OF_UNDYING.getDefaultInstance(), ARES_TOTEM, true)
            .addLore(WHEN_IN_OFFHAND, ADDS_5_DAMAGE, REDUCES_SPEED_25_PERCENT)
            .addCustomDataKey(PUBLICBUKKITVALUES)
      );
      findByName(
         new WantedItem(Items.STICK.getDefaultInstance(), PROTECTIVE_SHELL, true)
            .addLore(WHEN_IN_OFFHAND, STRENGTH_LABEL, RESISTANCE_LABEL, EFFECTS_DEPEND_ON_HEALTH)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .addCustomModelData(25)
      );
      findByName(
         new WantedItem(Items.STICK.getDefaultInstance(), BASILISK_WING, true)
            .addLore(WHEN_IN_OFFHAND, LEVITATION_III, BLINDNESS)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .addCustomModelData(24)
      );
      findByName(
         new WantedItem(Items.STICK.getDefaultInstance(), ZEUS_POWER, true)
            .addLore(WHEN_IN_OFFHAND, SPEED_II, FIRE_RESISTANCE_LABEL, STRENGTH_II)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .addCustomModelData(23)
      );
      findByName(
         new WantedItem(Items.STICK.getDefaultInstance(), ARES_ARMOR, true)
            .addLore(WHEN_IN_OFFHAND, RESISTANCE_III, SLOWNESS_II)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .addCustomModelData(22)
      );
      findByName(
         new WantedItem(Items.STICK.getDefaultInstance(), BASILISK_SCALE, true)
            .addLore(WHEN_IN_OFFHAND, REGENERATION_III, RESISTANCE_II, SLOWNESS_II)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .addCustomModelData(21)
      );
      findByName(
         new WantedItem(Items.STICK.getDefaultInstance(), WRATH_OF_GODS, true)
            .addLore(WHEN_IN_OFFHAND, SPEED_II, FIRE_RESISTANCE_LABEL, RESISTANCE_II, STRENGTH_II)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .addCustomModelData(20)
      );
      findByName(
         new WantedItem(Items.STICK.getDefaultInstance(), HEPHAESTUS_PICKAXE, true)
            .addLore(WHEN_IN_OFFHAND, GLOW, HASTE_VI)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .addCustomModelData(19)
      );
      findByName(new WantedItem(Items.WIND_CHARGE.getDefaultInstance(), WIND_CHARGE_LABEL, false).withServerScope(WantedItem.WantedServerScope.BOTH));
      registerFood(Items.COOKED_BEEF, STEAK);
      registerFood(Items.COOKED_PORKCHOP, COOKED_PORKCHOP_LABEL);
      registerFood(Items.COOKED_CHICKEN, COOKED_CHICKEN_LABEL);
      registerFood(Items.COOKED_MUTTON, COOKED_MUTTON_LABEL);
      registerFood(Items.COOKED_RABBIT, COOKED_RABBIT_LABEL);
      registerFood(Items.COOKED_COD, COOKED_COD_LABEL);
      registerFood(Items.COOKED_SALMON, COOKED_SALMON_LABEL);
      registerFood(Items.BAKED_POTATO, BAKED_POTATO_LABEL);
      registerFood(Items.GOLDEN_CARROT, GOLDEN_CARROT_LABEL);
      registerFood(Items.GOLDEN_APPLE, GOLDEN_APPLE_LABEL);
      registerFood(Items.ENCHANTED_GOLDEN_APPLE, ENCHANTED_GOLDEN_APPLE_LABEL);
      findByName(
         new WantedItem(Items.SNOWBALL.getDefaultInstance(), FREEZE_SNOWBALL, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(SNOWBALL_FREEZE)
            .addLore(SYMBOL_CIRCLE, CAST, ICE_SPHERE, RADIUS, BLOCKS_7_LORE, ENEMY_EFFECTS, FREEZE_TIMER, WEAKNESS)
      );
      findByName(
         new WantedItem(Items.FIRE_CHARGE.getDefaultInstance(), FIREBALL, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(FIRE_CHARGE_LABEL)
            .addLore(
               CAST,
               FIRE_CHARGE_LABEL,
               EXPLOSION_RADIUS,
               BLOCKS_5_LORE,
               EFFECTS_FOR_PLAYERS,
               IGNITE,
               WEAKNESS_SLOWNESS,
               ARMOR_DURABILITY_DAMAGE,
               KNOCKBACK,
               BLOCK_EXPLOSION
            )
            .addCustomDataKey(PUBLICBUKKITVALUES)
      );
      findByName(
         new WantedItem(Items.ENDER_EYE.getDefaultInstance(), DISORIENTATION, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(DISORIENTATION_LABEL)
            .addLore(SYMBOL_CIRCLE, CAST, SOUND_WAVE, RADIUS, TEN_BLOCKS, ENEMY_EFFECTS, WITHER_III)
      );
      findByName(
         new WantedItem(Items.DRIED_KELP.getDefaultInstance(), SLICE, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(LAYER)
            .addLore(SYMBOL_CIRCLE, CAST, UNBREAKABLE_WALL, VERTICAL, SECONDS_20, HORIZONTAL, SECONDS_60)
      );
      findByName(
         new WantedItem(Items.SUGAR.getDefaultInstance(), EXPOSED_DUST, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(VISIBLE_DUST)
            .addLore(SYMBOL_CIRCLE, CAST, LIGHT_FLASH, RADIUS, TEN_BLOCKS, ENEMY_EFFECTS, GLOW)
      );
      findByName(
         new WantedItem(Items.NETHERITE_SCRAP.getDefaultInstance(), TRAP_LABEL, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(INDESTRUCTIBLE_CAGE)
            .addLore(SYMBOL_CIRCLE, CAST, INDESTRUCTIBLE_CAGE, SECONDS_15, TSKINS)
      );
      findByName(
         new WantedItem(Items.PHANTOM_MEMBRANE.getDefaultInstance(), GOD_AURA, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(GODS_AURA)
            .addLore(SYMBOL_CIRCLE, CAST, DIVINE_AURA, RADIUS, BLOCKS_2_LORE, EFFECTS_FOR_ALLIES, REMOVE_ALL_EFFECTS)
      );
      findByName(
         new WantedItem(Items.TOTEM_OF_UNDYING.getDefaultInstance(), CRUSHER_TALISMAN, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(CRUSHER_TALISMAN)
            .addLore(LEGENDARY_SYMBOL)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .addCustomModelData(6)
            .ignoreNameCheck()
      );
      findByName(
         new WantedItem(Items.TOTEM_OF_UNDYING.getDefaultInstance(), PUNISHER_TALISMAN, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(PUNISHER_TALISMAN)
            .addLore(STERN_VERDICT)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .addCustomModelData(7)
            .ignoreNameCheck()
      );
      findByName(
         new WantedItem(Items.TOTEM_OF_UNDYING.getDefaultInstance(), TALISMAN_WHIRLWIND, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(WHIRLWIND_TALISMAN)
            .addLore(WHIRLWIND_LORE)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .addCustomModelData(2)
            .ignoreNameCheck()
      );
      findByName(
         new WantedItem(Items.TOTEM_OF_UNDYING.getDefaultInstance(), TALISMAN_DEMON, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(DEMON_TALISMAN)
            .addLore(SEAL_IGNITES_FURY)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .addCustomModelData(3)
            .ignoreNameCheck()
      );
      findByName(
         new WantedItem(Items.TOTEM_OF_UNDYING.getDefaultInstance(), TALISMAN_DARKNESS, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(GLOOM_TALISMAN)
            .addLore(DARKNESS_GATHERS)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .addCustomModelData(1)
            .ignoreNameCheck()
      );
      findByName(
         new WantedItem(Items.TOTEM_OF_UNDYING.getDefaultInstance(), TALISMAN_DISCORD, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(DISCORD_TALISMAN)
            .addLore(DISCORD_CRAVES_CHAOS)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .addCustomModelData(4)
            .ignoreNameCheck()
      );
      findByName(
         new WantedItem(Items.TOTEM_OF_UNDYING.getDefaultInstance(), TALISMAN_TYRANT, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(TYRANT_TALISMAN)
            .addLore(TYRANT_SUPPRESSES_WEAK)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .addCustomModelData(8)
            .ignoreNameCheck()
      );
      findByName(
         new WantedItem(Items.TOTEM_OF_UNDYING.getDefaultInstance(), TALISMAN_FURY, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(FURY_TALISMAN)
            .addLore(PURE_WILD_AGGRESSION)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .addCustomModelData(5)
            .ignoreNameCheck()
      );
      findByName(
         new WantedItem(Items.PLAYER_HEAD.getDefaultInstance(), SPHERE_ARES, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(ARES_SPHERE)
            .addLore(ARES_POEM_LINE)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .ignoreNameCheck()
            .ignoreNameCheck(EWOGICJ0AW1LC3RHBXAIIDOGMTC1MDM0MZC3NDI1NSWKICAI)
      );
      findByName(
         new WantedItem(Items.PLAYER_HEAD.getDefaultInstance(), SPHERE_BESTIA, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(BESTIA_SPHERE)
            .addLore(BEAST_WILD_POWER)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .ignoreNameCheck()
            .ignoreNameCheck(EWOGICJ0AW1LC3RHBXAIIDOGMTC1MDM0MZGZNDKZMCWKICAI)
      );
      findByName(
         new WantedItem(Items.PLAYER_HEAD.getDefaultInstance(), SPHERE_HYDRA, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(HYDRA_SPHERE)
            .addLore(DEEP_DARK_VITALITY)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .ignoreNameCheck()
            .ignoreNameCheck(EWOGICJ0AW1LC3RHBXAIIDOGMTC1MDI3ODUZMJE4MYWKICAI)
      );
      findByName(
         new WantedItem(Items.PLAYER_HEAD.getDefaultInstance(), SPHERE_ICARUS, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(ICARUS_SPHERE)
            .addLore(ICARUS_POEM_LINE)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .ignoreNameCheck()
            .ignoreNameCheck(EWOGICJ0AW1LC3RHBXAIIDOGMTC1MDI3ODU4MJQ5MSWKICAI)
      );
      findByName(
         new WantedItem(Items.PLAYER_HEAD.getDefaultInstance(), SPHERE_SATYR, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(SATYR_SPHERE)
            .addLore(SATYR_POEM_LINE)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .ignoreNameCheck()
            .ignoreNameCheck(EWOGICJ0AW1LC3RHBXAIIDOGMTC1MDI3ODYWODUYOCWKICAI)
      );
      findByName(
         new WantedItem(Items.PLAYER_HEAD.getDefaultInstance(), SPHERE_TITAN, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(TITAN_SPHERE)
            .addLore(TITAN_POEM_LINE)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .ignoreNameCheck()
            .ignoreNameCheck(EYJ0ZXH0DXJLCYI6EYJTS0LOIJP7INVYBCI6IMH0DHA6LY90)
      );
      findByName(
         new WantedItem(Items.PLAYER_HEAD.getDefaultInstance(), SPHERE_CHAOS, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(CHAOS_SPHERE)
            .addLore(CHAOS_POEM_LINE)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .ignoreNameCheck()
            .ignoreNameCheck(EWOGICJ0AW1LC3RHBXAIIDOGMTC1MDI3ODY0MTKWMCWKICAI)
      );
      findByName(
         new WantedItem(Items.PLAYER_HEAD.getDefaultInstance(), SPHERE_ERIS, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(ERIS_SPHERE)
            .addLore(ERIS_POEM_LINE)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .ignoreNameCheck()
            .ignoreNameCheck(EWOGICJ0AW1LC3RHBXAIIDOGMTC1MDM0MZG2MTE4NYWKICAI)
      );
      findByName(
         new WantedItem(Items.NETHERITE_HELMET.getDefaultInstance(), ITEM_CRUSHER_HELMET, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .withCategory(WantedItem.WantedItemCategory.ARMOR)
            .setItemName(CRUSHER_HELMET)
            .addLore(ORIGINAL_ITEM)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .ignoreNameCheck()
            .addEnchantment(Enchantments.AQUA_AFFINITY, 1)
            .addEnchantment(Enchantments.BLAST_PROTECTION, 5)
            .addEnchantment(Enchantments.FIRE_PROTECTION, 5)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.PROJECTILE_PROTECTION, 5)
            .addEnchantment(Enchantments.PROTECTION, 5)
            .addEnchantment(Enchantments.RESPIRATION, 3)
            .addEnchantment(Enchantments.UNBREAKING, 5)
      );
      findByName(
         new WantedItem(Items.NETHERITE_CHESTPLATE.getDefaultInstance(), ITEM_CRUSHER_CHESTPLATE, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .withCategory(WantedItem.WantedItemCategory.ARMOR)
            .setItemName(CRUSHER_CHESTPLATE)
            .addLore(ORIGINAL_ITEM)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .ignoreNameCheck()
            .addEnchantment(Enchantments.BLAST_PROTECTION, 5)
            .addEnchantment(Enchantments.FIRE_PROTECTION, 5)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.PROJECTILE_PROTECTION, 5)
            .addEnchantment(Enchantments.PROTECTION, 5)
            .addEnchantment(Enchantments.UNBREAKING, 5)
      );
      findByName(
         new WantedItem(Items.NETHERITE_LEGGINGS.getDefaultInstance(), ITEM_CRUSHER_LEGGINGS, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .withCategory(WantedItem.WantedItemCategory.ARMOR)
            .setItemName(CRUSHER_LEGGINGS)
            .addLore(ORIGINAL_ITEM)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .ignoreNameCheck()
            .addEnchantment(Enchantments.BLAST_PROTECTION, 5)
            .addEnchantment(Enchantments.FIRE_PROTECTION, 5)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.PROJECTILE_PROTECTION, 5)
            .addEnchantment(Enchantments.PROTECTION, 5)
            .addEnchantment(Enchantments.UNBREAKING, 5)
      );
      findByName(
         new WantedItem(Items.NETHERITE_BOOTS.getDefaultInstance(), ITEM_CRUSHER_BOOTS, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .withCategory(WantedItem.WantedItemCategory.ARMOR)
            .setItemName(CRUSHER_BOOTS)
            .addLore(ORIGINAL_ITEM)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .ignoreNameCheck()
            .addEnchantment(Enchantments.BLAST_PROTECTION, 5)
            .addEnchantment(Enchantments.DEPTH_STRIDER, 3)
            .addEnchantment(Enchantments.FEATHER_FALLING, 4)
            .addEnchantment(Enchantments.FIRE_PROTECTION, 5)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.PROJECTILE_PROTECTION, 5)
            .addEnchantment(Enchantments.PROTECTION, 5)
            .addEnchantment(Enchantments.SOUL_SPEED, 3)
            .addEnchantment(Enchantments.UNBREAKING, 5)
      );
      findByName(
         new WantedItem(Items.NETHERITE_SWORD.getDefaultInstance(), ITEM_CRUSHER_SWORD, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .withCategory(WantedItem.WantedItemCategory.WEAPON)
            .setItemName(CRUSHER_SWORD)
            .addLore(ORIGINAL_ITEM, POISON_III, EXPERIENCED_III, VAMPIRISM_II, OXIDATION_II, DETECTION_III)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .ignoreNameCheck()
            .addEnchantment(Enchantments.BANE_OF_ARTHROPODS, 7)
            .addEnchantment(Enchantments.FIRE_ASPECT, 2)
            .addEnchantment(Enchantments.LOOTING, 5)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.SHARPNESS, 7)
            .addEnchantment(Enchantments.SMITE, 7)
            .addEnchantment(Enchantments.SWEEPING_EDGE, 3)
            .addEnchantment(Enchantments.UNBREAKING, 5)
      );
      findByName(
         new WantedItem(Items.CROSSBOW.getDefaultInstance(), ITEM_CRUSHER_CROSSBOW, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .withCategory(WantedItem.WantedItemCategory.WEAPON)
            .setItemName(CRUSHER_CROSSBOW)
            .addLore(ORIGINAL_ITEM)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .ignoreNameCheck()
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.MULTISHOT, 1)
            .addEnchantment(Enchantments.PIERCING, 5)
            .addEnchantment(Enchantments.QUICK_CHARGE, 3)
            .addEnchantment(Enchantments.UNBREAKING, 3)
      );
      findByName(
         new WantedItem(Items.TRIDENT.getDefaultInstance(), ITEM_CRUSHER_TRIDENT, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .withCategory(WantedItem.WantedItemCategory.WEAPON)
            .setItemName(CRUSHER_TRIDENT)
            .addLore(SCOUT_III, ORIGINAL_ITEM, POISON_III, EXPERIENCED_III, VAMPIRISM_II, OXIDATION_II, DETECTION_III, STUN_III, ATTRACTION_II)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .ignoreNameCheck()
            .addEnchantment(Enchantments.CHANNELING, 1)
            .addEnchantment(Enchantments.FIRE_ASPECT, 2)
            .addEnchantment(Enchantments.IMPALING, 5)
            .addEnchantment(Enchantments.LOYALTY, 3)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.SHARPNESS, 7)
            .addEnchantment(Enchantments.UNBREAKING, 5)
      );
      findByName(
         new WantedItem(Items.MACE.getDefaultInstance(), ITEM_CRUSHER_MACE, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .withCategory(WantedItem.WantedItemCategory.WEAPON)
            .setItemName(MACE_OF_CRUSHER)
            .addLore(ORIGINAL_ITEM)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .ignoreNameCheck()
      );
      findByName(
         new WantedItem(Items.NETHERITE_PICKAXE.getDefaultInstance(), PICKAXE_OF_CRUSHER, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(CRUSHER_PICKAXE)
            .addLore(ORIGINAL_ITEM, BULLDOZER_II, AUTO_SMELT_I_LABEL, EXPERIENCED_III, PINGER_I, MAGNET_I, WEB_I)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .ignoreNameCheck()
            .addEnchantment(Enchantments.EFFICIENCY, 10)
            .addEnchantment(Enchantments.FORTUNE, 5)
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.UNBREAKING, 5)
      );
      findByName(
         new WantedItem(Items.ELYTRA.getDefaultInstance(), ELYTRA_OF_CRUSHER, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .withCategory(WantedItem.WantedItemCategory.ARMOR)
            .setItemName(ELYTRA_LABEL)
            .addLore(ORIGINAL_ITEM)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .ignoreNameCheck()
            .addEnchantment(Enchantments.MENDING, 1)
            .addEnchantment(Enchantments.UNBREAKING, 5)
      );
      findByName(
         new WantedItem(Items.PAPER.getDefaultInstance(), DRAGON_SKIN, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(DRAGON_SKIN_ALT)
            .addLore(AND_YOU_GET, SKIN_IN_RETURN)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .ignoreNameCheck()
      );
      findByName(
         new WantedItem(Items.TRIPWIRE_HOOK.getDefaultInstance(), SPHERE_LOCKPICK_LABEL, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(SPHERE_LOCKPICK)
            .addLore(LOCKPICK_USAGE_HINT, OPEN_STORAGE)
            .addCustomDataKey(PUBLICBUKKITVALUES)
            .addCustomModelData(5)
            .ignoreNameCheck()
      );
      findByName(
         new WantedItem(Items.SPLASH_POTION.getDefaultInstance(), SLEEPING_POTION, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .withCategory(WantedItem.WantedItemCategory.POTIONS)
            .setItemName(SEDATIVE)
      );
      findByName(
         new WantedItem(Items.SPLASH_POTION.getDefaultInstance(), PALADIN_POTION, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .setItemName(PALADIN_POTION_LABEL)
            .withCategory(WantedItem.WantedItemCategory.POTIONS)
            .addPotionEffects(
               65535,
               new MobEffectInstance(MobEffects.RESISTANCE, 12000, 0),
               new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 12000, 0),
               new MobEffectInstance(MobEffects.HEALTH_BOOST, 1200, 2),
               new MobEffectInstance(MobEffects.INVISIBILITY, 18000, 0)
            )
      );
      findByName(
         new WantedItem(Items.SPLASH_POTION.getDefaultInstance(), ASSASSIN_POTION, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .withCategory(WantedItem.WantedItemCategory.POTIONS)
            .setItemName(ASSASSIN_POTION_LABEL)
            .addPotionEffects(
               3355443,
               new MobEffectInstance(MobEffects.STRENGTH, 1200, 3),
               new MobEffectInstance(MobEffects.SPEED, 6000, 2),
               new MobEffectInstance(MobEffects.HASTE, 1200, 0),
               new MobEffectInstance(MobEffects.INSTANT_DAMAGE, 1, 1)
            )
      );
      findByName(
         new WantedItem(Items.SPLASH_POTION.getDefaultInstance(), POTION_OF_WRATH, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .withCategory(WantedItem.WantedItemCategory.POTIONS)
            .setItemName(WRATH_POTION)
            .addPotionEffects(10040115, new MobEffectInstance(MobEffects.STRENGTH, 600, 4), new MobEffectInstance(MobEffects.SLOWNESS, 600, 3))
      );
      findByName(
         new WantedItem(Items.SPLASH_POTION.getDefaultInstance(), RADIATION_POTION, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .withCategory(WantedItem.WantedItemCategory.POTIONS)
            .setItemName(RADIATION_POTION_LABEL)
            .addPotionEffects(
               3329330,
               new MobEffectInstance(MobEffects.POISON, 1200, 1),
               new MobEffectInstance(MobEffects.WITHER, 1200, 1),
               new MobEffectInstance(MobEffects.SLOWNESS, 1800, 2),
               new MobEffectInstance(MobEffects.HUNGER, 1200, 4),
               new MobEffectInstance(MobEffects.GLOWING, 2400, 0)
            )
      );
      findByName(
         new WantedItem(Items.SPLASH_POTION.getDefaultInstance(), HOLY_WATER_LABEL, false)
            .withServerScope(WantedItem.WantedServerScope.FUNTIME)
            .withCategory(WantedItem.WantedItemCategory.POTIONS)
            .setItemName(HOLY_WATER)
            .addPotionEffects(
               16777215,
               new MobEffectInstance(MobEffects.REGENERATION, 900, 1),
               new MobEffectInstance(MobEffects.INVISIBILITY, 12000, 1),
               new MobEffectInstance(MobEffects.INSTANT_HEALTH, 1, 1)
            )
      );
   }

   private static synchronized boolean ensureLoaded() {
      if (loaded) {
         return true;
      }

      try {
         items.clear();
         populate();
         loaded = true;
      } catch (RuntimeException | LinkageError var0) {
         // Компоненты предметов ещё не привязаны (слишком ранний вызов) - попробуем позже
         items.clear();
      }

      return loaded;
   }

   public static boolean isReady() {
      return ensureLoaded();
   }

   public static WantedItem findByName(String var0) {
      if (var0 == null || !ensureLoaded()) {
         return null;
      }

      for (WantedItem var2 : items) {
         if (var2.getDisplayName().equalsIgnoreCase(var0)) {
            return var2;
         }
      }

      return null;
   }

   public static List<WantedItem> getByCategory(String var0) {
      if (!ensureLoaded()) {
         return Collections.emptyList();
      }

      if (var0 != null && !var0.isBlank()) {
         WantedItem.WantedServerScope var1 = registerFood(var0);
         List<WantedItem> var2 = new ArrayList<>();

         for (WantedItem var4 : items) {
            if (var4.getOrigin() == WantedItem.WantedServerScope.BOTH || var4.getOrigin() == var1) {
               var2.add(var4);
            }
         }

         return Collections.unmodifiableList(var2);
      } else {
         return getAllItems();
      }
   }

   private static WantedItem.WantedServerScope registerFood(String var0) {
      String var1 = var0.toUpperCase(Locale.ROOT);

      for (WantedItem.WantedServerScope var5 : WantedItem.WantedServerScope.values()) {
         if (var5.name().equals(var1)) {
            return var5;
         }
      }

      return WantedItem.WantedServerScope.HOLYWORLD;
   }

   public static List<WantedItem> getAllItems() {
      ensureLoaded();
      return Collections.unmodifiableList(items);
   }

   private static void findByName(WantedItem var0) {
      items.add(var0);
   }
}
