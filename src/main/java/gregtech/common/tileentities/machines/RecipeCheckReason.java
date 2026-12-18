package gregtech.common.tileentities.machines;

/**
 * Why a recipe check was requested. Ported from GTNewHorizons/GT5-Unofficial#7185.
 * <p>
 * The distinction exists so that high-frequency sources (ME restocking, power trickling in through an energy
 * hatch) can be suppressed while the machine is cooling down after a failed check, without also suppressing
 * user actions or structural changes, which should always act on the very next tick.
 */
public enum RecipeCheckReason {

    /**
     * New inputs, a drained output buffer, a config change, a player action or a finished structure rebuild.
     * Never throttled: acted on next tick.
     */
    IMMEDIATE(false),

    /**
     * A change that may repeat every tick for as long as the machine stands there, such as an ME input hatch
     * restocking from the network or a trickle of EU arriving. May be dropped while a post-failure cooldown
     * is in progress.
     */
    THROTTLED(true);

    /**
     * Whether {@code MTEMultiBlockBase} is allowed to defer a check requested for this reason.
     */
    public final boolean throttled;

    RecipeCheckReason(boolean throttled) {
        this.throttled = throttled;
    }
}
