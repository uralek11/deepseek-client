package sg.ec;

import net.fabricmc.api.ModInitializer;

public class DeepSeekClient implements ModInitializer {
   private AutoAuthManager autoAuthManager;
   private ThemeManager themeManager;
   private HandlerManager handlerManager;
   private BlockESPManager blockESPManager;
   private PartyManager partyManager;
   private MacroManager macroManager;
   private CosmeticManager cosmeticManager;
   private static DeepSeekClient instance;
   private DraggingManager draggingManager;
   private CollectorManager collectorManager;
   private FriendManager friendManager;
   private static final String ADMIN = "Admin";
   private CommandManager commandManager;
   private ConfigManager configManager;
   private static final String SK3DGUARD = "Sk3dGuard";
   private StaffManager staffManager;
   private ModuleManager moduleManager;
   private DiscordRPCManager discordRPCManager;

   public StaffManager getStaffManager() {
      return this.staffManager;
   }

   public DiscordRPCManager getDiscordRPCManager() {
      return this.discordRPCManager;
   }

   public ConfigManager getConfigManager() {
      return this.configManager;
   }

   public BlockESPManager getBlockESPManager() {
      return this.blockESPManager;
   }

   public CommandManager getCommandManager() {
      return this.commandManager;
   }

   public PartyManager getPartyManager() {
      return this.partyManager;
   }

   public ThemeManager getThemeManager() {
      return this.themeManager;
   }

   private void applySavedTheme() {
      String var1 = this.configManager.getTheme();
      if (var1 != null) {
         int[] var2 = this.themeManager.getThemeColors(var1);
         if (var2 != null) {
            ThemeColor.getSetting(var2);
         }
      }
   }

   public DraggingManager getDraggingManager() {
      return this.draggingManager;
   }

   public AutoAuthManager getAutoAuthManager() {
      return this.autoAuthManager;
   }

   public void onInitialize() {
      instance = this;
      UserProfile.loadProfile();
      this.initialization();
      FontManager.initFonts();
      EventBus.register(this);
   }

   public static DeepSeekClient getInstance() {
      return instance;
   }

   private boolean isAuthorized() {
      String var1 = UserProfile.getProviderName();
      String var2 = UserProfile.getRole();
      return SK3DGUARD.equals(var1) && ADMIN.equals(var2);
   }

   public FriendManager getFriendManager() {
      return this.friendManager;
   }

   public CollectorManager getCollectorManager() {
      return this.collectorManager;
   }

   public ModuleManager getModuleManager() {
      return this.moduleManager;
   }

   public HandlerManager getHandlerManager() {
      return this.handlerManager;
   }

   private void initialization() {
      this.draggingManager = new DraggingManager();
      this.draggingManager.init();
      this.friendManager = new FriendManager();
      this.friendManager.init();
      this.collectorManager = new CollectorManager();
      this.collectorManager.init();
      this.macroManager = new MacroManager();
      this.macroManager.init();
      this.staffManager = new StaffManager();
      this.staffManager.init();
      this.blockESPManager = new BlockESPManager();
      this.blockESPManager.init();
      this.cosmeticManager = new CosmeticManager();
      this.cosmeticManager.init();
      this.partyManager = new PartyManager();
      this.discordRPCManager = DiscordRPCManager.getInstance();
      this.moduleManager = new ModuleManager();
      this.moduleManager.registerModules();
      this.handlerManager = new HandlerManager();
      this.handlerManager.registerAllHandlers();
      this.autoAuthManager = new AutoAuthManager();
      this.autoAuthManager.init();
      this.themeManager = new ThemeManager();
      this.themeManager.init();
      this.configManager = new ConfigManager();
      this.configManager.init();
      this.applySavedTheme();
      this.configManager.loadAutosave();
      DiscordRPC var1 = this.moduleManager.getModuleByName(DiscordRPC.class);
      this.discordRPCManager.setEnabled(var1 != null && var1.isEnabled());
      this.commandManager = new CommandManager();
   }

   public MacroManager getMacroManager() {
      return this.macroManager;
   }

   public CosmeticManager getCosmeticManager() {
      return this.cosmeticManager;
   }
}
