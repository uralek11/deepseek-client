package baritone.api;

import baritone.api.behavior.ILookBehavior;
import baritone.api.behavior.IPathingBehavior;
import baritone.api.cache.IWorldProvider;
import baritone.api.command.manager.ICommandManager;
import baritone.api.event.listener.IEventBus;
import baritone.api.pathing.calc.IPathingControlManager;
import baritone.api.process.IBuilderProcess;
import baritone.api.process.ICustomGoalProcess;
import baritone.api.process.IElytraProcess;
import baritone.api.process.IExploreProcess;
import baritone.api.process.IFarmProcess;
import baritone.api.process.IFollowProcess;
import baritone.api.process.IGetToBlockProcess;
import baritone.api.process.IMineProcess;
import baritone.api.selection.ISelectionManager;
import baritone.api.utils.IInputOverrideHandler;
import baritone.api.utils.IPlayerContext;

public interface IBaritone {
   ILookBehavior getLookBehavior();

   IWorldProvider getWorldProvider();

   ICommandManager getCommandManager();

   IPlayerContext getPlayerContext();

   void openClick();

   IMineProcess getMineProcess();

   IElytraProcess getElytraProcess();

   IBuilderProcess getBuilderProcess();

   IFollowProcess getFollowProcess();

   IGetToBlockProcess getGetToBlockProcess();

   ISelectionManager getSelectionManager();

   ICustomGoalProcess getCustomGoalProcess();

   IExploreProcess getExploreProcess();

   IPathingBehavior getPathingBehavior();

   IInputOverrideHandler getInputOverrideHandler();

   IPathingControlManager getPathingControlManager();

   IFarmProcess getFarmProcess();

   IEventBus getGameEventHandler();
}
