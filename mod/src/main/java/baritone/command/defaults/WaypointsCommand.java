package baritone.command.defaults;

import baritone.Baritone;
import baritone.api.IBaritone;
import baritone.api.cache.IWaypoint;
import baritone.api.cache.IWorldData;
import baritone.api.cache.Waypoint;
import baritone.api.command.Command;
import baritone.api.command.IBaritoneChatControl;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.datatypes.ForWaypoints;
import baritone.api.command.datatypes.RelativeBlockPos;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandInvalidStateException;
import baritone.api.command.exception.CommandInvalidTypeException;
import baritone.api.command.helpers.Paginator;
import baritone.api.command.helpers.TabCompleteHelper;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.utils.BetterBlockPos;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.ClickEvent.SuggestCommand;
import net.minecraft.network.chat.HoverEvent.ShowText;

public class WaypointsCommand extends Command {
   private Map<IWorldData, List<IWaypoint>> deletedWaypoints = new HashMap<>();

   @Override
   public void execute(String var1, IArgConsumer var2) throws CommandException {
      WaypointsCommand.Action var3 = var2.hasAny() ? WaypointsCommand.Action.getByName(var2.getString()) : WaypointsCommand.Action.LIST;
      if (var3 == null) {
         throw new CommandInvalidTypeException(var2.consumed(), "an action");
      }

      BiFunction<IWaypoint, WaypointsCommand.Action, Component> var4 = (var1x, var2x) -> {
         MutableComponent var3x = Component.literal("");
         MutableComponent var4x = Component.literal(var1x.getTag().name() + " ");
         var4x.setStyle(var4x.getStyle().withColor(ChatFormatting.GRAY));
         String var5x = var1x.getName();
         MutableComponent var6x = Component.literal(!var5x.isEmpty() ? var5x : "<empty>");
         var6x.setStyle(var6x.getStyle().withColor(!var5x.isEmpty() ? ChatFormatting.GRAY : ChatFormatting.DARK_GRAY));
         MutableComponent var7x = Component.literal(" @ " + new Date(var1x.getCreationTimestamp()));
         var7x.setStyle(var7x.getStyle().withColor(ChatFormatting.DARK_GRAY));
         var3x.append(var4x);
         var3x.append(var6x);
         var3x.append(var7x);
         var3x.setStyle(
            var3x.getStyle()
               .withHoverEvent(new ShowText(Component.literal("Click to select")))
               .withClickEvent(
                  new RunCommand(
                     String.format(
                        "%s%s %s %s @ %d",
                        IBaritoneChatControl.FORCE_COMMAND_PREFIX,
                        var1,
                        var2x.names[0],
                        var1x.getTag().getName(),
                        var1x.getCreationTimestamp()
                     )
                  )
               )
         );
         return var3x;
      };
      Function<IWaypoint, Component> var5 = var2x -> var4.apply(var2x, var3 == WaypointsCommand.Action.LIST ? WaypointsCommand.Action.INFO : var3);
      if (var3 == WaypointsCommand.Action.LIST) {
         IWaypoint.Tag var6 = var2.hasAny() ? IWaypoint.Tag.getByName(var2.peekString()) : null;
         if (var6 != null) {
            var2.get();
         }

         IWaypoint[] var7_2 = var6 != null ? ForWaypoints.getWaypointsByTag(this.baritone, var6) : ForWaypoints.getWaypoints(this.baritone);
         if (var7_2.length <= 0) {
            var2.requireMax(0);
            throw new CommandInvalidStateException(var6 != null ? "No waypoints found by that tag" : "No waypoints found");
         }

         var2.requireMax(1);
         Paginator.paginate(
            var2,
            var7_2,
            () -> this.logDirect(var6 != null ? String.format("All waypoints by tag %s:", var6.name()) : "All waypoints:"),
            var5,
            String.format("%s%s %s%s", IBaritoneChatControl.FORCE_COMMAND_PREFIX, var1, var3.names[0], var6 != null ? " " + var6.getName() : "")
         );
      } else if (var3 == WaypointsCommand.Action.SAVE) {
         IWaypoint.Tag var6 = var2.hasAny() ? IWaypoint.Tag.getByName(var2.peekString()) : null;
         if (var6 == null) {
            var6 = IWaypoint.Tag.USER;
         } else {
            var2.get();
         }

         String var7_3 = !var2.hasExactlyOne() && !var2.hasExactly(4) ? "" : var2.getString();
         BetterBlockPos var8_5 = var2.hasAny() ? var2.getDatatypePost(RelativeBlockPos.INSTANCE, this.ctx.playerFeet()) : this.ctx.playerFeet();
         var2.requireMax(0);
         IWaypoint var9_2 = new Waypoint(var7_3, var6, var8_5);
         ForWaypoints.waypoints(this.baritone).addWaypoint(var9_2);
         MutableComponent var10 = Component.literal("Waypoint added: ");
         var10.setStyle(var10.getStyle().withColor(ChatFormatting.GRAY));
         var10.append(var4.apply(var9_2, WaypointsCommand.Action.INFO));
         this.logDirect(var10);
      } else if (var3 == WaypointsCommand.Action.CLEAR) {
         var2.requireMax(1);
         String var6_2 = var2.getString();
         IWaypoint.Tag var7_4 = IWaypoint.Tag.getByName(var6_2);
         if (var7_4 == null) {
            throw new CommandInvalidStateException("Invalid tag, \"" + var6_2 + "\"");
         }

         IWaypoint[] var8_4 = ForWaypoints.getWaypointsByTag(this.baritone, var7_4);

         for (IWaypoint var12 : var8_4) {
            ForWaypoints.waypoints(this.baritone).removeWaypoint(var12);
         }

         this.deletedWaypoints.computeIfAbsent(this.baritone.getWorldProvider().getCurrentWorld(), var0 -> new ArrayList<>()).addAll(Arrays.asList(var8_4));
         MutableComponent var9_3 = Component.literal(String.format("Cleared %d waypoints, click to restore them", var8_4.length));
         var9_3.setStyle(
            var9_3.getStyle()
               .withClickEvent(
                  new RunCommand(
                     String.format(
                        "%s%s restore @ %s",
                        IBaritoneChatControl.FORCE_COMMAND_PREFIX,
                        var1,
                        Stream.of(var8_4).map(var0 -> Long.toString(var0.getCreationTimestamp())).collect(Collectors.joining(" "))
                     )
                  )
               )
         );
         this.logDirect(var9_3);
      } else if (var3 == WaypointsCommand.Action.RESTORE) {
         List<IWaypoint> var6_3 = new ArrayList<>();
         List<IWaypoint> var7 = this.deletedWaypoints.getOrDefault(this.baritone.getWorldProvider().getCurrentWorld(), Collections.emptyList());
         if (!var2.peekString().equals("@")) {
            var2.requireExactly(1);
            int var8_6 = var7.size();
            int var9 = Math.min(var8_6, var2.getAs(Integer.class));
            var6_3 = new ArrayList<>(var7.subList(var8_6 - var9, var8_6));
         } else {
            var2.get();

            while (var2.hasAny()) {
               long var8_3 = var2.getAs(Long.class);

               for (IWaypoint var11 : var7) {
                  if (var11.getCreationTimestamp() == var8_3) {
                     var6_3.add(var11);
                     break;
                  }
               }
            }
         }

         var6_3.forEach(ForWaypoints.waypoints(this.baritone)::addWaypoint);
         var7.removeIf(var6_3::contains);
         this.logDirect(String.format("Restored %d waypoints", var6_3.size()));
      } else {
         IWaypoint[] var6_4 = var2.getDatatypeFor(ForWaypoints.INSTANCE);
         IWaypoint var7_5 = null;
         if (var2.hasAny() && var2.peekString().equals("@")) {
            var2.requireExactly(2);
            var2.get();
            long var8_3 = var2.getAs(Long.class);

            for (IWaypoint var13 : var6_4) {
               if (var13.getCreationTimestamp() == var8_3) {
                  var7_5 = var13;
                  break;
               }
            }

            if (var7_5 == null) {
               throw new CommandInvalidStateException("Timestamp was specified but no waypoint was found");
            }
         } else {
            switch (var6_4.length) {
               case 0:
                  throw new CommandInvalidStateException("No waypoints found");
               case 1:
                  var7_5 = var6_4[0];
            }
         }

         if (var7_5 == null) {
            var2.requireMax(1);
            Paginator.paginate(
               var2,
               var6_4,
               () -> this.logDirect("Multiple waypoints were found:"),
               var5,
               String.format("%s%s %s %s", IBaritoneChatControl.FORCE_COMMAND_PREFIX, var1, var3.names[0], var2.consumedString())
            );
         } else if (var3 == WaypointsCommand.Action.INFO) {
            this.logDirect(var5.apply(var7_5));
            this.logDirect(String.format("Position: %s", var7_5.getLocation()));
            MutableComponent var8_2 = Component.literal("Click to delete this waypoint");
            var8_2.setStyle(
               var8_2.getStyle()
                  .withClickEvent(
                     new RunCommand(
                        String.format(
                           "%s%s delete %s @ %d", IBaritoneChatControl.FORCE_COMMAND_PREFIX, var1, var7_5.getTag().getName(), var7_5.getCreationTimestamp()
                        )
                     )
                  )
            );
            MutableComponent var9_3 = Component.literal("Click to set goal to this waypoint");
            var9_3.setStyle(
               var9_3.getStyle()
                  .withClickEvent(
                     new RunCommand(
                        String.format(
                           "%s%s goal %s @ %d", IBaritoneChatControl.FORCE_COMMAND_PREFIX, var1, var7_5.getTag().getName(), var7_5.getCreationTimestamp()
                        )
                     )
                  )
            );
            MutableComponent var10 = Component.literal("Click to show a command to recreate this waypoint");
            var10.setStyle(
               var10.getStyle()
                  .withClickEvent(
                     new SuggestCommand(
                        String.format(
                           "%s%s save %s %s %s %s %s",
                           Baritone.settings().prefix.value,
                           var1,
                           var7_5.getTag().getName(),
                           var7_5.getName(),
                           var7_5.getLocation().x,
                           var7_5.getLocation().y,
                           var7_5.getLocation().z
                        )
                     )
                  )
            );
            MutableComponent var11_2 = Component.literal("Click to return to the waypoints list");
            var11_2.setStyle(var11_2.getStyle().withClickEvent(new RunCommand(String.format("%s%s list", IBaritoneChatControl.FORCE_COMMAND_PREFIX, var1))));
            this.logDirect(var8_2);
            this.logDirect(var9_3);
            this.logDirect(var10);
            this.logDirect(var11_2);
         } else if (var3 == WaypointsCommand.Action.DELETE) {
            ForWaypoints.waypoints(this.baritone).removeWaypoint(var7_5);
            this.deletedWaypoints.computeIfAbsent(this.baritone.getWorldProvider().getCurrentWorld(), var0 -> new ArrayList<>()).add(var7_5);
            MutableComponent var8_2 = Component.literal("That waypoint has successfully been deleted, click to restore it");
            var8_2.setStyle(
               var8_2.getStyle()
                  .withClickEvent(
                     new RunCommand(String.format("%s%s restore @ %s", IBaritoneChatControl.FORCE_COMMAND_PREFIX, var1, var7_5.getCreationTimestamp()))
                  )
            );
            this.logDirect(var8_2);
         } else if (var3 == WaypointsCommand.Action.GOAL) {
            Goal var8 = new GoalBlock(var7_5.getLocation());
            this.baritone.getCustomGoalProcess().setGoal(var8);
            this.logDirect(String.format("Goal: %s", var8));
         } else if (var3 == WaypointsCommand.Action.GOTO) {
            Goal var8 = new GoalBlock(var7_5.getLocation());
            this.baritone.getCustomGoalProcess().setGoalAndPath(var8);
            this.logDirect(String.format("Going to: %s", var8));
         }
      }
   }

   @Override
   public String getShortDesc() {
      return "Manage waypoints";
   }

   @Override
   public Stream<String> tabComplete(String var1, IArgConsumer var2) throws CommandException {
      if (var2.hasAny()) {
         if (var2.hasExactlyOne()) {
            return new TabCompleteHelper().append(WaypointsCommand.Action.getAllNames()).sortAlphabetically().filterPrefix(var2.getString()).stream();
         }

         WaypointsCommand.Action var3 = WaypointsCommand.Action.getByName(var2.getString());
         if (var2.hasExactlyOne()) {
            if (var3 != WaypointsCommand.Action.LIST && var3 != WaypointsCommand.Action.SAVE && var3 != WaypointsCommand.Action.CLEAR) {
               if (var3 == WaypointsCommand.Action.RESTORE) {
                  return Stream.empty();
               }

               return var2.tabCompleteDatatype(ForWaypoints.INSTANCE);
            }

            return new TabCompleteHelper().append(IWaypoint.Tag.getAllNames()).sortAlphabetically().filterPrefix(var2.getString()).stream();
         }

         if (var2.has(3) && var3 == WaypointsCommand.Action.SAVE) {
            var2.get();
            var2.get();
            return var2.tabCompleteDatatype(RelativeBlockPos.INSTANCE);
         }
      }

      return Stream.empty();
   }

   public WaypointsCommand(IBaritone var1) {
      super(var1, "waypoints", "waypoint", "wp");
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "The waypoint command allows you to manage Baritone's waypoints.",
         "",
         "Waypoints can be used to mark positions for later. Waypoints are each given a tag and an optional name.",
         "",
         "Note that the info, delete, and goal commands let you specify a waypoint by tag. If there is more than one waypoint with a certain tag, then they will let you select which waypoint you mean.",
         "",
         "Missing arguments for the save command use the USER tag, creating an unnamed waypoint and your current position as defaults.",
         "",
         "Usage:",
         "> wp [l/list] - List all waypoints.",
         "> wp <l/list> <tag> - List all waypoints by tag.",
         "> wp <s/save> - Save an unnamed USER waypoint at your current position",
         "> wp <s/save> [tag] [name] [pos] - Save a waypoint with the specified tag, name and position.",
         "> wp <i/info/show> <tag/name> - Show info on a waypoint by tag or name.",
         "> wp <d/delete> <tag/name> - Delete a waypoint by tag or name.",
         "> wp <restore> <n> - Restore the last n deleted waypoints.",
         "> wp <c/clear> <tag> - Delete all waypoints with the specified tag.",
         "> wp <g/goal> <tag/name> - Set a goal to a waypoint by tag or name.",
         "> wp <goto> <tag/name> - Set a goal to a waypoint by tag or name and start pathing."
      );
   }

   private enum Action {
      LIST("list", "get", "l"),
      CLEAR("clear", "c"),
      SAVE("save", "s"),
      INFO("info", "show", "i"),
      DELETE("delete", "d"),
      RESTORE("restore"),
      GOAL("goal", "g"),
      GOTO("goto");

      private final String[] names;

      Action(String... var3) {
         this.names = var3;
      }

      public static WaypointsCommand.Action getByName(String var0) {
         for (WaypointsCommand.Action var4 : values()) {
            for (String var8 : var4.names) {
               if (var8.equalsIgnoreCase(var0)) {
                  return var4;
               }
            }
         }

         return null;
      }

      public static String[] getAllNames() {
         Set<String> var0 = new HashSet<>();

         for (WaypointsCommand.Action var4 : values()) {
            var0.addAll(Arrays.asList(var4.names));
         }

         return var0.toArray(new String[0]);
      }
   }
}
