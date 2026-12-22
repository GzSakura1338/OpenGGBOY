package baritone.api;

@SuppressWarnings({"unchecked", "rawtypes"})
public interface IBaritone {
    public baritone.api.process.ICustomGoalProcess getCustomGoalProcess();
    public baritone.api.process.IElytraProcess getElytraProcess();
    public baritone.api.process.IFollowProcess getFollowProcess();
    public baritone.api.utils.IInputOverrideHandler getInputOverrideHandler();
    public baritone.api.behavior.ILookBehavior getLookBehavior();
    public baritone.api.process.IMineProcess getMineProcess();
    public baritone.api.behavior.IPathingBehavior getPathingBehavior();
    public baritone.api.pathing.calc.IPathingControlManager getPathingControlManager();
}
