package baritone.api.process;

@SuppressWarnings({"unchecked", "rawtypes"})
public interface ICustomGoalProcess {
    public baritone.api.pathing.goals.Goal getGoal();
    public void setGoalAndPath(baritone.api.pathing.goals.Goal p0);
}
