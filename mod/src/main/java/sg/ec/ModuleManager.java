package sg.ec;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.network.chat.Component;

public class ModuleManager implements MinecraftAccess {
   private final List<Module> modules = new CopyOnWriteArrayList<>();

   public Module getModuleByName(String var1) {
      for (Module var3 : this.modules) {
         if (var3.getName().equalsIgnoreCase(var1)) {
            return var3;
         }
      }

      return null;
   }

   private void onKeyInput(KeyInputEvent var1) {
      if (mc.gui.screen() == null && var1.getKeyCode() == 344 && var1.setKeyCode()) {
         mc.gui.setScreen(new ClickGuiScreen(Component.empty()));
      }

      if (mc.gui.screen() == null) {
         for (Module var3 : this.modules) {
            if (var3.getBind() == var1.getKeyCode() && var1.setKeyCode()) {
               var3.toggle();
            }
         }
      }
   }

   public ModuleManager() {
      EventBus.subscribe(this, KeyInputEvent.class, this::onKeyInput);
   }

   private void registerModule(Module var1) {
      this.modules.add(var1);
   }

   public <T extends Module> T getModuleByName(Class<T> var1) {
      for (Module var3 : this.modules) {
         if (var1.isInstance(var3)) {
            return var1.cast(var3);
         }
      }

      return null;
   }

   public List<Module> getModules() {
      return this.modules;
   }

   public void registerModules() {
      this.registerModule(new AttackAura());
      this.registerModule(new AimAssist());
      this.registerModule(new AimBot());
      this.registerModule(new PearlTarget());
      this.registerModule(new Backtrack());
      this.registerModule(new TriggerBot());
      this.registerModule(new AntiBot());
      this.registerModule(new AutoTrap());
      this.registerModule(new AutoExplosion());
      this.registerModule(new AutoAnchor());
      this.registerModule(new CrystalAura());
      this.registerModule(new PacketCriticals());
      this.registerModule(new AutoMinecart());
      this.registerModule(new AutoMace());
      this.registerModule(new AutoTotem());
      this.registerModule(new AutoPotion());
      this.registerModule(new AutoSwap());
      this.registerModule(new HitBoxes());
      this.registerModule(new NoEntityTrace());
      this.registerModule(new NoFriendDamage());
      this.registerModule(new NoSlotChange());
      this.registerModule(new NoServerDesync());
      this.registerModule(new Velocity());
      this.registerModule(new AirJump());
      this.registerModule(new AirStuck());
      this.registerModule(new AutoJump());
      this.registerModule(new AutoSpear());
      this.registerModule(new Blink());
      this.registerModule(new FireworkBooster());
      this.registerModule(new Flight());
      this.registerModule(new ElytraTarget());
      this.registerModule(new ElytraResolver());
      this.registerModule(new ElytraRecast());
      this.registerModule(new ElytraMotion());
      this.registerModule(new ElytraJump());
      this.registerModule(new FreeCamera());
      this.registerModule(new GuiMove());
      this.registerModule(new MovementHelper());
      this.registerModule(new Spider());
      this.registerModule(new NoPush());
      this.registerModule(new NoSlow());
      this.registerModule(new NoWeb());
      this.registerModule(new Sprint());
      this.registerModule(new Speed());
      this.registerModule(new Strafe());
      this.registerModule(new Timer());
      this.registerModule(new AirPlace());
      this.registerModule(new AutoArmor());
      this.registerModule(new AutoEat());
      this.registerModule(new AutoEatGApple());
      this.registerModule(new AutoFish());
      this.registerModule(new ElytraSwap());
      this.registerModule(new AutoBrew());
      this.registerModule(new AppleFarmer());
      this.registerModule(new AutoLeave());
      this.registerModule(new AntiLeaveInPvP());
      this.registerModule(new AutoTool());
      this.registerModule(new AutoRespawn());
      this.registerModule(new ChestStealer());
      this.registerModule(new FastBreak());
      this.registerModule(new ClickPearl());
      this.registerModule(new FastExp());
      this.registerModule(new ItemRelease());
      this.registerModule(new ItemsCooldown());
      this.registerModule(new ItemScroller());
      this.registerModule(new LockSlot());
      this.registerModule(new NoDelay());
      this.registerModule(new NoInteract());
      this.registerModule(new NoWebTrace());
      this.registerModule(new OpenWalls());
      this.registerModule(new Party());
      this.registerModule(new PearlPhase());
      this.registerModule(new WindHop());
      this.registerModule(new UpPearl());
      this.registerModule(new Interface());
      this.registerModule(new CameraModule());
      this.registerModule(new Removals());
      this.registerModule(new Tags());
      this.registerModule(new Arrows());
      this.registerModule(new BlockESP());
      this.registerModule(new BaseFinder());
      this.registerModule(new BlockOverlay());
      this.registerModule(new EntityESP());
      this.registerModule(new LogoutSpots());
      this.registerModule(new Trajectory());
      this.registerModule(new SwordAnimations());
      this.registerModule(new JumpCircle());
      this.registerModule(new Particles());
      this.registerModule(new KillEffect());
      this.registerModule(new Prediction());
      this.registerModule(new TNTTimer());
      this.registerModule(new StructureTimer());
      this.registerModule(new FireworkESP());
      this.registerModule(new ViewModel());
      this.registerModule(new ShulkerPreview());
      this.registerModule(new FullBright());
      this.registerModule(new NoFluid());
      this.registerModule(new SeeInvisibles());
      this.registerModule(new ItemPhysics());
      this.registerModule(new HitColor());
      this.registerModule(new HitBubbles());
      this.registerModule(new HitSound());
      this.registerModule(new ArmorTweaks());
      this.registerModule(new ShaderHands());
      this.registerModule(new Saturation());
      this.registerModule(new Ambience());
      this.registerModule(new AspectRatio());
      this.registerModule(new BoardSpoofer());
      this.registerModule(new ThirdPerson());
      this.registerModule(new ExtendedTab());
      this.registerModule(new ChinaHat());
      this.registerModule(new Trails());
      this.registerModule(new Cosmetics());
      this.registerModule(new Rolex());
      this.registerModule(new AhHelper());
      this.registerModule(new AutoAccept());
      this.registerModule(new AutoAuth());
      this.registerModule(new AutoBuy());
      this.registerModule(new AutoContract());
      this.registerModule(new AutoParser());
      this.registerModule(new ClanUpgrade());
      this.registerModule(new DiscordRPC());
      this.registerModule(new FunPaySeller());
      this.registerModule(new InventoryPlus());
      this.registerModule(new ItemHelper());
      this.registerModule(new ReallyWorldHelper());
      this.registerModule(new ScoreboardHealth());
      this.registerModule(new SRPSpoof());
      this.registerModule(new AntiScreenshot());
      this.registerModule(new TapeMouse());
      this.registerModule(new ServerHelper());
      this.registerModule(new SendCoords());
      this.registerModule(new IRC());
      this.registerModule(new LeaveTracker());
      this.registerModule(new Sounds());
      this.registerModule(new ChatHelper());
      this.registerModule(new CommandSafe());
      this.registerModule(new Alerts());
      this.registerModule(new UseTracker());
      this.registerModule(new NameProtect());
      this.registerModule(new BedrockSpoofer());
      this.modules.sort(Comparator.comparing(Module::getName));
      EventBus.register(this);
   }
}
