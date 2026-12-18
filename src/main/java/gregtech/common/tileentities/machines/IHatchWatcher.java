package gregtech.common.tileentities.machines;

/**
 * Implemented by multiblock controllers that want to be notified when a hatch's contents change,
 * instead of polling every tick.
 * <p>
 * Ported from GTNewHorizons/GT5-Unofficial#6893, extended with {@link RecipeCheckReason} by #7185.
 */
public interface IHatchWatcher {

    /**
     * Asks the controller to run a recipe check, giving the reason so the controller can decide whether
     * to throttle it. Safe to call from any thread that may mutate hatch contents; the controller collapses
     * repeated calls into a single check.
     */
    void scheduleRecipeCheck(RecipeCheckReason reason);

    /**
     * Convenience for callers that have nothing to throttle: equivalents to
     * {@code scheduleRecipeCheck(RecipeCheckReason.IMMEDIATE)}.
     */
    default void scheduleRecipeCheckImmediate() {
        scheduleRecipeCheck(RecipeCheckReason.IMMEDIATE);
    }

    /**
     * Convenience for callers whose change may repeat every tick.
     */
    default void scheduleRecipeCheckThrottled() {
        scheduleRecipeCheck(RecipeCheckReason.THROTTLED);
    }
}
