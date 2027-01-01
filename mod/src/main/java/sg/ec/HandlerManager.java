package sg.ec;

import java.util.ArrayList;
import java.util.List;

public class HandlerManager {
   private final BundleManager bundleManager;
   private final AuctionBuyBot auctionBuyBot;
   private final CollectorLayoutBot collectorLayoutBot;
   private final TpsTracker tpsTracker;
   private final ServerKitManager serverKitManager;
   private final RotationHandler rotationHandler;
   private final ExpRepairBot expRepairBot;
   private final ElytraAutoPilot elytraAutoPilot;
   private final NeuroTrainer neuroTrainer = new NeuroTrainer();
   private final ItemWheelConfig itemWheelConfig;
   private final FunPayExchange funPayExchange;
   private final List<Object> registeredHandlers = new ArrayList<>();
   private final BlockBreakUtil blockBreakUtil;
   private final AttackCooldownTracker attackCooldownTracker;
   private final RotationManager rotationManager;

   public RotationHandler getRotationHandler() {
      return this.rotationHandler;
   }

   public FunPayExchange getFunPayExchange() {
      return this.funPayExchange;
   }

   public CollectorLayoutBot getCollectorLayoutBot() {
      return this.collectorLayoutBot;
   }

   public BlockBreakUtil getBlockBreakUtil() {
      return this.blockBreakUtil;
   }

   public ServerKitManager getServerKitManager() {
      return this.serverKitManager;
   }

   public TpsTracker getTpsTracker() {
      return this.tpsTracker;
   }

   public AuctionBuyBot getAuctionBuyBot() {
      return this.auctionBuyBot;
   }

   public BundleManager getBundleManager() {
      return this.bundleManager;
   }

   public List<Object> getRegisteredHandlers() {
      return this.registeredHandlers;
   }

   public AttackCooldownTracker getAttackCooldownTracker() {
      return this.attackCooldownTracker;
   }

   public HandlerManager() {
      this.itemWheelConfig = new ItemWheelConfig();
      this.serverKitManager = new ServerKitManager();
      this.elytraAutoPilot = new ElytraAutoPilot();
      this.funPayExchange = new FunPayExchange();
      this.expRepairBot = new ExpRepairBot();
      this.auctionBuyBot = new AuctionBuyBot();
      this.collectorLayoutBot = new CollectorLayoutBot();
      this.bundleManager = new BundleManager();
      this.rotationManager = new RotationManager();
      this.rotationHandler = new RotationHandler();
      this.blockBreakUtil = new BlockBreakUtil();
      this.tpsTracker = new TpsTracker();
      this.attackCooldownTracker = new AttackCooldownTracker();
   }

   public void registerAllHandlers() {
      this.register(
         this.elytraAutoPilot,
         this.funPayExchange,
         this.expRepairBot,
         this.auctionBuyBot,
         this.collectorLayoutBot,
         new CosmeticRenderer(),
         new GpsJoinNotifier(),
         new AnarchyModeHelper(),
         this.rotationHandler,
         this.rotationManager,
         this.blockBreakUtil,
         new NotificationManager(),
         new NeuroStatusOverlay(this.neuroTrainer),
         new MacroHandler(),
         new EntityCache(),
         new TargetEspRenderer(),
         new StaffListManager(),
         new InputLockManager(),
         this.itemWheelConfig,
         this.serverKitManager,
         new GpsArrowRenderer(),
         this.bundleManager,
         new TeleportCommand(),
         this.tpsTracker,
         this.attackCooldownTracker
      );
   }

   public ElytraAutoPilot getElytraAutoPilot() {
      return this.elytraAutoPilot;
   }

   public NeuroTrainer getNeuroTrainer() {
      return this.neuroTrainer;
   }

   public RotationManager getRotationManager() {
      return this.rotationManager;
   }

   public ExpRepairBot getExpRepairBot() {
      return this.expRepairBot;
   }

   public ItemWheelConfig getItemWheelConfig() {
      return this.itemWheelConfig;
   }

   private void register(Object... var1) {
      for (Object var5 : var1) {
         this.registeredHandlers.add(var5);
         EventBus.register(var5);
      }
   }
}
