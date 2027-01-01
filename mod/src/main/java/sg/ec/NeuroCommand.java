package sg.ec;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.commands.SharedSuggestionProvider;

public final class NeuroCommand extends Command implements MinecraftAccess {
   private static final String NEURO = "Neuro";
   private static final String NEURO_COMMAND_USAGE = ".neuro | record <имя> | stop | train <датасет> <модель> [эпохи] | select <модель> | list | status | cancel";
   private static final String MODEL = "model";
   private static final String CONST_RECORD = "record";
   private static final String STOP = "stop";
   private static final String SELECT = "select";
   private static final String EPOCHS = "epochs";
   private static final String NAME = "name";
   private static final String LIST = "list";
   private static final String DATASET = "dataset";
   private static final String STATUS = "status";
   private static final String HELP = "help";
   private static final String NEURO_COMMAND = "neuro";
   private static final String CANCEL = "cancel";
   private static final String TRAIN = "train";

   @Override
   public void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1) {
      var1.executes(var1x -> this.getAttackAura(() -> mc.schedule(() -> mc.gui.setScreen(new NeuroTrainerScreen(null, this.getAttackAura())))));
      var1.then(
         literal(CONST_RECORD)
            .then(
               argument(NAME, StringArgumentType.word())
                  .executes(var1x -> this.getAttackAura(() -> this.getAttackAura().startNeuroTraining(StringArgumentType.getString(var1x, NAME))))
            )
      );
      var1.then(literal(STOP).executes(var1x -> this.getAttackAura(() -> this.getNeuroTrainer().stopRecording())));
      var1.then(literal(CANCEL).executes(var1x -> this.getAttackAura(() -> this.getNeuroTrainer().cancelTraining())));
      var1.then(literal(STATUS).executes(var1x -> this.getAttackAura(() -> this.getNeuroTrainer().setStatusMessage(this.getNeuroTrainer().getStatusText()))));
      var1.then(literal(LIST).executes(var1x -> this.getAttackAura(() -> {
         this.getNeuroTrainer().setStatusMessage("Датасеты: " + String.join(", ", this.getNeuroTrainer().getNeuroPaths().getDatasetPath(false)));
         this.getNeuroTrainer().setStatusMessage("Модели: " + String.join(", ", this.getNeuroTrainer().getNeuroPaths().getDatasetPath(true)));
         this.getNeuroTrainer().setStatusMessage("Каталог: " + this.getNeuroTrainer().getNeuroPaths().getRootDir());
      })));
      var1.then(literal(SELECT).then(argument(MODEL, StringArgumentType.word()).suggests((var1x, var2x) -> {
         try {
            return SharedSuggestionProvider.suggest(this.getNeuroTrainer().getNeuroPaths().getDatasetPath(true), var2x);
         } catch (Exception var3) {
            return var2x.buildFuture();
         }
      }).executes(var1x -> this.getAttackAura(() -> {
         this.getNeuroTrainer().loadModel(StringArgumentType.getString(var1x, MODEL));
         this.getAttackAura().getRotation().setValue(NEURO);
      }))));
      RequiredArgumentBuilder<SharedSuggestionProvider, String> var2 = (RequiredArgumentBuilder<SharedSuggestionProvider, String>)argument(
            MODEL, StringArgumentType.word()
         )
         .executes(
            var1x -> this.getAttackAura(
               () -> this.getNeuroTrainer().startTraining(StringArgumentType.getString(var1x, DATASET), StringArgumentType.getString(var1x, MODEL), 200)
            )
         );
      var2.then(
         argument(EPOCHS, IntegerArgumentType.integer(10, 2000))
            .executes(
               var1x -> this.getAttackAura(
                  () -> this.getNeuroTrainer()
                     .startTraining(
                        StringArgumentType.getString(var1x, DATASET),
                        StringArgumentType.getString(var1x, MODEL),
                        IntegerArgumentType.getInteger(var1x, EPOCHS)
                     )
               )
            )
      );
      var1.then(literal(TRAIN).then(argument(DATASET, StringArgumentType.word()).then(var2)));
      var1.then(literal(HELP).executes(var1x -> this.getAttackAura(() -> this.getNeuroTrainer().setStatusMessage(NEURO_COMMAND_USAGE))));
   }

   private AttackAura getAttackAura() {
      return DeepSeekClient.getInstance().getModuleManager().getModuleByName(AttackAura.class);
   }

   private int getAttackAura(NeuroCommand.CommandAction var1) {
      try {
         var1.execute();
      } catch (Exception var2) {
         this.getNeuroTrainer().setStatusMessage(var2.getMessage());
      }

      return 1;
   }

   private NeuroTrainer getNeuroTrainer() {
      return this.getAttackAura().getNeuroTrainer();
   }

   public NeuroCommand() {
      super(NEURO_COMMAND);
   }

   @FunctionalInterface
   private interface CommandAction {
      void execute() throws Exception;
   }
}
