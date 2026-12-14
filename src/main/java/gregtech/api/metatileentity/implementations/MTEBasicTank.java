package gregtech.api.metatileentity.implementations;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;

import com.gtnewhorizons.modularui.api.NumberFormatMUI;
import com.gtnewhorizons.modularui.api.screen.ModularWindow;
import com.gtnewhorizons.modularui.api.screen.UIBuildContext;
import com.gtnewhorizons.modularui.common.fluid.FluidStackTank;
import com.gtnewhorizons.modularui.common.widget.DrawableWidget;
import com.gtnewhorizons.modularui.common.widget.FluidSlotWidget;
import com.gtnewhorizons.modularui.common.widget.SlotWidget;
import com.gtnewhorizons.modularui.common.widget.TextWidget;

import gregtech.api.gui.modularui.GTUITextures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.modularui.IAddUIWidgets;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.util.GTUtility;

/**
 * NEVER INCLUDE THIS FILE IN YOUR MOD!!!
 * <p>
 * This is the main construct for my generic Tanks. Filling and emptying behavior have to be implemented manually
 */
public abstract class MTEBasicTank extends MTETieredMachineBlock implements IAddUIWidgets {

    /**
     * Maximum number of fluid slots of a machine. The GUI lays them out in a single row of at most 3 columns.
     */
    public static final int MAX_FLUID_SLOTS = 3;
    /**
     * Distance between two neighbouring fluid slot cells in the GUI.
     */
    public static final int FLUID_SLOT_STEP = 18;

    public FluidStack mFluid;
    // Due to class initializing order, getCapacity might not work properly at this time.
    // So we pass supplier instead of current value here.
    protected final FluidStackTank fluidTank = new FluidStackTank(
        () -> mFluid,
        fluidStack -> mFluid = fluidStack,
        this::getRealCapacity);

    /**
     * Number of fluid slots of this machine. 1 keeps the legacy behaviour of a single input and a single output tank.
     */
    protected int mFluidSlotCount = 1;

    /**
     * Input tanks of the slots 1..n-1. Slot 0 is kept in {@link #mFluid} for backwards compatibility.
     */
    protected final FluidStack[] mExtraFillableStacks = new FluidStack[MAX_FLUID_SLOTS];

    /**
     * Output tanks of the slots 1..n-1. Slot 0 is kept in the field returned by {@link #getDrainableStack()}.
     */
    protected final FluidStack[] mExtraDrainableStacks = new FluidStack[MAX_FLUID_SLOTS];

    /**
     * @param aInvSlotCount should be 3
     */
    public MTEBasicTank(int aID, String aName, String aNameRegional, int aTier, int aInvSlotCount, String aDescription,
        ITexture... aTextures) {
        super(aID, aName, aNameRegional, aTier, aInvSlotCount, aDescription, aTextures);
    }

    public MTEBasicTank(int aID, String aName, String aNameRegional, int aTier, int aInvSlotCount,
        String[] aDescription, ITexture... aTextures) {
        super(aID, aName, aNameRegional, aTier, aInvSlotCount, aDescription, aTextures);
    }

    public MTEBasicTank(String aName, int aTier, int aInvSlotCount, String aDescription, ITexture[][][] aTextures) {
        super(aName, aTier, aInvSlotCount, aDescription, aTextures);
    }

    public MTEBasicTank(String aName, int aTier, int aInvSlotCount, String[] aDescription, ITexture[][][] aTextures) {
        super(aName, aTier, aInvSlotCount, aDescription, aTextures);
    }

    @Override
    public boolean isSimpleMachine() {
        return false;
    }

    @Override
    public boolean isValidSlot(int aIndex) {
        return aIndex != getStackDisplaySlot();
    }

    @Override
    public void saveNBTData(NBTTagCompound aNBT) {
        if (mFluid != null) aNBT.setTag("mFluid", mFluid.writeToNBT(new NBTTagCompound()));
        for (int i = 1; i < mFluidSlotCount; i++) {
            FluidStack tStack = mExtraFillableStacks[i - 1];
            if (tStack != null) aNBT.setTag("mFluid" + i, tStack.writeToNBT(new NBTTagCompound()));
        }
    }

    @Override
    public void loadNBTData(NBTTagCompound aNBT) {
        mFluid = FluidStack.loadFluidStackFromNBT(aNBT.getCompoundTag("mFluid"));
        for (int i = 1; i < mFluidSlotCount; i++)
            mExtraFillableStacks[i - 1] = FluidStack.loadFluidStackFromNBT(aNBT.getCompoundTag("mFluid" + i));
    }

    public abstract boolean doesFillContainers();

    public abstract boolean doesEmptyContainers();

    public abstract boolean canTankBeFilled();

    public abstract boolean canTankBeEmptied();

    public abstract boolean displaysItemStack();

    /**
     * @return If fluid amount is shown on FluidDisplayItem
     */
    public abstract boolean displaysStackSize();

    /**
     * @return amount of fluid slots shared by the input and the output side
     */
    public int getFluidSlotCount() {
        return mFluidSlotCount;
    }

    /**
     * Sets the amount of fluid slots. Has to be called from the constructor, before any NBT is loaded.
     */
    public void setFluidSlotCount(int aCount) {
        int tCount = Math.min(Math.max(aCount, 0), MAX_FLUID_SLOTS);
        // tCount == 0 means no extra slots at all, so the cleanup must start at 0, not at -1
        for (int i = Math.max(tCount - 1, 0); i < MAX_FLUID_SLOTS; i++) {
            mExtraFillableStacks[i] = null;
            mExtraDrainableStacks[i] = null;
        }
        mFluidSlotCount = tCount;
    }

    public boolean hasFluidSlots() {
        return mFluidSlotCount > 0;
    }

    public int getInputSlot() {
        return 0;
    }

    public int getOutputSlot() {
        return 1;
    }

    public int getStackDisplaySlot() {
        return 2;
    }

    public boolean isFluidInputAllowed(FluidStack aFluid) {
        return true;
    }

    public boolean isFluidChangingAllowed() {
        return true;
    }

    public FluidStack getFillableStack() {
        return mFluid;
    }

    public FluidStack setFillableStack(FluidStack aFluid) {
        mFluid = aFluid;
        return mFluid;
    }

    /**
     * If you override this and change the field returned, be sure to override {@link #isDrainableStackSeparate()} as
     * well!
     */
    public FluidStack getDrainableStack() {
        return mFluid;
    }

    public FluidStack setDrainableStack(FluidStack aFluid) {
        mFluid = aFluid;
        return mFluid;
    }

    public boolean isDrainableStackSeparate() {
        return false;
    }

    public FluidStack getFillableStack(int aIndex) {
        if (aIndex <= 0) return getFillableStack();
        if (aIndex >= mFluidSlotCount) return null;
        return mExtraFillableStacks[aIndex - 1];
    }

    public FluidStack setFillableStack(int aIndex, FluidStack aFluid) {
        if (aIndex <= 0) return setFillableStack(aFluid);
        if (aIndex >= mFluidSlotCount) return null;
        mExtraFillableStacks[aIndex - 1] = aFluid;
        markDirtyIfPossible();
        return aFluid;
    }

    /**
     * Only slot 0 can be aliased with the input tank through {@link #isDrainableStackSeparate()}; the extra output
     * slots always live in their own array, so they stay usable even if a subclass keeps the default flag.
     */
    public FluidStack getDrainableStack(int aIndex) {
        if (aIndex <= 0) return getDrainableStack();
        if (aIndex >= mFluidSlotCount) return null;
        return mExtraDrainableStacks[aIndex - 1];
    }

    public FluidStack setDrainableStack(int aIndex, FluidStack aFluid) {
        if (aIndex <= 0) return setDrainableStack(aFluid);
        if (aIndex >= mFluidSlotCount) return null;
        mExtraDrainableStacks[aIndex - 1] = aFluid;
        markDirtyIfPossible();
        return aFluid;
    }

    /**
     * @return every input slot, holes included, indexed by slot number
     */
    public FluidStack[] getAllFillableStacks() {
        FluidStack[] tResult = new FluidStack[mFluidSlotCount];
        for (int i = 0; i < tResult.length; i++) tResult[i] = getFillableStack(i);
        return tResult;
    }

    /**
     * @return every output slot, holes included, indexed by slot number
     */
    public FluidStack[] getAllDrainableStacks() {
        FluidStack[] tResult = new FluidStack[mFluidSlotCount];
        for (int i = 0; i < tResult.length; i++) tResult[i] = getDrainableStack(i);
        return tResult;
    }

    /** @return true if any input slot holds a non empty fluid */
    public boolean hasFillableFluid() {
        for (int i = 0; i < mFluidSlotCount; i++) {
            FluidStack tStack = getFillableStack(i);
            if (tStack != null && tStack.amount > 0) return true;
        }
        return false;
    }

    /** @return true if any output slot holds a non empty fluid */
    public boolean hasDrainableFluid() {
        for (int i = 0; i < mFluidSlotCount; i++) {
            FluidStack tStack = getDrainableStack(i);
            if (tStack != null && tStack.amount > 0) return true;
        }
        return false;
    }

    protected void markDirtyIfPossible() {
        if (getBaseMetaTileEntity() != null) markDirty();
    }

    @Override
    public void onPreTick(IGregTechTileEntity aBaseMetaTileEntity, long aTick) {
        if (aBaseMetaTileEntity.isServerSide()) {
            if (isFluidChangingAllowed()) {
                for (int i = 0; i < mFluidSlotCount; i++) {
                    // a consumed fluid leaves a zero amount stack behind, which would keep the slot locked for any
                    // other fluid, since one slot may only hold one fluid type
                    FluidStack tStack = getFillableStack(i);
                    if (tStack != null && tStack.amount <= 0) setFillableStack(i, null);
                    FluidStack tOutput = getDrainableStack(i);
                    if (tOutput != null && tOutput.amount <= 0) setDrainableStack(i, null);
                }
            }

            final int inputSlot = getInputSlot();

            if (doesEmptyContainers()) {
                FluidStack tFluid = GTUtility.getFluidForFilledItem(mInventory[inputSlot], true);
                if (tFluid != null && isFluidInputAllowed(tFluid)) {
                    if (getFillableStack() == null) {
                        if (isFluidInputAllowed(tFluid) && tFluid.amount <= getCapacity()) {
                            if (aBaseMetaTileEntity.addStackToSlot(
                                getOutputSlot(),
                                GTUtility.getContainerForFilledItem(mInventory[inputSlot], true),
                                1)) {
                                setFillableStack(tFluid.copy());
                                this.onEmptyingContainerWhenEmpty();
                                aBaseMetaTileEntity.decrStackSize(inputSlot, 1);
                            }
                        }
                    } else {
                        if (tFluid.isFluidEqual(getFillableStack())
                            && ((long) tFluid.amount + getFillableStack().amount) <= (long) getCapacity()) {
                            if (aBaseMetaTileEntity.addStackToSlot(
                                getOutputSlot(),
                                GTUtility.getContainerForFilledItem(mInventory[inputSlot], true),
                                1)) {
                                getFillableStack().amount += tFluid.amount;
                                aBaseMetaTileEntity.decrStackSize(inputSlot, 1);
                            }
                        }
                    }
                }
            }

            if (doesFillContainers()) {
                ItemStack tOutput = GTUtility
                    .fillFluidContainer(getDrainableStack(), mInventory[inputSlot], false, true);
                if (tOutput != null && aBaseMetaTileEntity.addStackToSlot(getOutputSlot(), tOutput, 1)) {
                    FluidStack tFluid = GTUtility.getFluidForFilledItem(tOutput, true);
                    aBaseMetaTileEntity.decrStackSize(inputSlot, 1);
                    if (tFluid != null) getDrainableStack().amount -= tFluid.amount;
                    if (getDrainableStack().amount <= 0 && isFluidChangingAllowed()) setDrainableStack(null);
                }
            }
        }
    }

    @Override
    public FluidStack getFluid() {
        return getDrainableStack();
    }

    @Override
    public int getFluidAmount() {
        return getDrainableStack() != null ? getDrainableStack().amount : 0;
    }

    /**
     * A fluid type may occupy exactly one slot: if the machine already stores it, only that slot is topped up. When it
     * is new, it takes a single free slot and never spreads over the others, so a second slot can only ever accept a
     * different fluid.
     */
    @Override
    public int fill(FluidStack aFluid, boolean doFill) {
        if (aFluid == null || aFluid.getFluid()
            .getID() <= 0 || aFluid.amount <= 0 || !canTankBeFilled() || !isFluidInputAllowed(aFluid)) return 0;

        int tCapacity = getCapacity();
        if (tCapacity <= 0 || mFluidSlotCount <= 0) return 0;

        // the fluid is already stored: top up its slot only
        for (int i = 0; i < mFluidSlotCount; i++) {
            FluidStack tStack = getFillableStack(i);
            if (tStack == null || tStack.getFluid()
                .getID() <= 0 || !tStack.isFluidEqual(aFluid)) continue;
            int tSpace = tCapacity - tStack.amount;
            if (tSpace <= 0) return 0;
            int tMoved = Math.min(tSpace, aFluid.amount);
            if (doFill) {
                tStack.amount += tMoved;
                markDirtyIfPossible();
            }
            return tMoved;
        }

        // new fluid: take the first free slot, but exactly one
        for (int i = 0; i < mFluidSlotCount; i++) {
            FluidStack tStack = getFillableStack(i);
            if (tStack != null && tStack.getFluid()
                .getID() > 0) continue;
            int tMoved = Math.min(tCapacity, aFluid.amount);
            if (doFill) {
                FluidStack tNew = aFluid.copy();
                tNew.amount = tMoved;
                setFillableStack(i, tNew);
                markDirtyIfPossible();
            }
            return tMoved;
        }

        return 0;
    }

    @Override
    public FluidStack drain(int maxDrain, boolean doDrain) {
        if (!canTankBeEmptied()) return null;
        for (int i = 0; i < mFluidSlotCount; i++) {
            FluidStack tDrained = drainSlot(i, maxDrain, doDrain);
            if (tDrained != null) return tDrained;
        }
        return null;
    }

    /**
     * Drains the given output slot only.
     */
    public FluidStack drainSlot(int aIndex, int maxDrain, boolean doDrain) {
        FluidStack tStack = getDrainableStack(aIndex);
        if (tStack == null) return null;

        if (tStack.amount <= 0) {
            if (isFluidChangingAllowed()) {
                setDrainableStack(aIndex, null);
                markDirtyIfPossible();
            }
            return null;
        }

        int tUsed = Math.min(maxDrain, tStack.amount);
        FluidStack tDrained = tStack.copy();
        tDrained.amount = tUsed;

        if (doDrain) {
            tStack.amount -= tUsed;
            if (tStack.amount <= 0 && isFluidChangingAllowed()) setDrainableStack(aIndex, null);
            markDirtyIfPossible();
        }

        return tDrained;
    }

    @Override
    public FluidTankInfo[] getTankInfo(ForgeDirection side) {
        if (getCapacity() <= 0 && !getBaseMetaTileEntity().hasSteamEngineUpgrade()) return new FluidTankInfo[] {};
        if (mFluidSlotCount <= 1) {
            if (isDrainableStackSeparate()) {
                return new FluidTankInfo[] { new FluidTankInfo(getFillableStack(), getCapacity()),
                    new FluidTankInfo(getDrainableStack(), getCapacity()) };
            }
            return new FluidTankInfo[] { new FluidTankInfo(this) };
        }
        FluidTankInfo[] tInfo = new FluidTankInfo[mFluidSlotCount * (isDrainableStackSeparate() ? 2 : 1)];
        for (int i = 0; i < mFluidSlotCount; i++) tInfo[i] = new FluidTankInfo(getFillableStack(i), getCapacity());
        if (isDrainableStackSeparate()) for (int i = 0; i < mFluidSlotCount; i++)
            tInfo[mFluidSlotCount + i] = new FluidTankInfo(getDrainableStack(i), getCapacity());
        return tInfo;
    }

    @Override
    public boolean allowPullStack(IGregTechTileEntity aBaseMetaTileEntity, int aIndex, ForgeDirection side,
        ItemStack aStack) {
        return aIndex == getOutputSlot();
    }

    @Override
    public boolean allowPutStack(IGregTechTileEntity aBaseMetaTileEntity, int aIndex, ForgeDirection side,
        ItemStack aStack) {
        return aIndex == getInputSlot();
    }

    protected void onEmptyingContainerWhenEmpty() {
        // Do nothing
    }

    protected static final NumberFormatMUI numberFormat = new NumberFormatMUI();

    @Override
    public void addUIWidgets(ModularWindow.Builder builder, UIBuildContext buildContext) {
        builder.widget(
            new DrawableWidget().setDrawable(GTUITextures.PICTURE_SCREEN_BLACK)
                .setPos(7, 16)
                .setSize(71, 45))
            .widget(
                new DrawableWidget().setDrawable(GTUITextures.PICTURE_GAUGE)
                    .setPos(79, 34)
                    .setSize(18, 18))
            .widget(
                new SlotWidget(inventoryHandler, getInputSlot())
                    .setBackground(getGUITextureSet().getItemSlot(), GTUITextures.OVERLAY_SLOT_IN)
                    .setPos(79, 16))
            .widget(
                new SlotWidget(inventoryHandler, getOutputSlot()).setAccess(true, false)
                    .setBackground(getGUITextureSet().getItemSlot(), GTUITextures.OVERLAY_SLOT_OUT)
                    .setPos(79, 52))
            .widget(
                createFluidSlot().setBackground(GTUITextures.TRANSPARENT)
                    .setPos(58, 41))
            .widget(
                new TextWidget("Liquid Amount").setDefaultColor(COLOR_TEXT_WHITE.get())
                    .setPos(10, 20))
            .widget(
                new TextWidget().setStringSupplier(() -> numberFormat.format(mFluid != null ? mFluid.amount : 0))
                    .setDefaultColor(COLOR_TEXT_WHITE.get())
                    .setPos(10, 30));
    }

    protected FluidSlotWidget createFluidSlot() {
        return new FluidSlotWidget(fluidTank);
    }
}
