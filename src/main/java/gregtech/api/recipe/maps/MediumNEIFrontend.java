package gregtech.api.recipe.maps;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.gtnewhorizons.modularui.api.math.Pos2d;
import com.gtnewhorizons.modularui.api.math.Size;
import com.gtnewhorizons.modularui.api.screen.ModularWindow;
import com.gtnewhorizons.modularui.common.widget.DrawableWidget;

import gregtech.api.recipe.BasicUIPropertiesBuilder;
import gregtech.api.recipe.NEIRecipePropertiesBuilder;
import gregtech.api.recipe.RecipeMapFrontend;
import gregtech.api.util.MethodsReturnNonnullByDefault;
import gregtech.common.gui.modularui.UIHelper;
import ru.justagod.cutter.invoke.Invoke;

/**
 * NEI-фронтенд для рецептов среднего размера.
 * Предметы: до 3 слотов в ряд, максимум 3 ряда.
 * Жидкости: 3 слота в один ряд (3 входа / 3 выхода).
 * Между предметами и жидкостями добавлен отступ в 1 ряд (18 пикселей),
 * как в стандартном RecipeMap.
 * Логотип GT расположен по центру между жидкостными входами и выходами.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class MediumNEIFrontend extends RecipeMapFrontend {

    private static final int ITEM_X_DIR_MAX_COUNT = 3;
    private static final int FLUID_X_DIR_MAX_COUNT = 3;
    private static final int Y_ORIGIN = 8;
    /** Отступ между предметами и жидкостями в стандартном RecipeMap (один ряд). */
    private static final int GAP_ITEM_TO_FLUID = 18;
    /** X логотипа GT: по центру между жидкостными входами и выходами. */
    private static final int LOGO_X = 80;

    private final int itemRowCount;
    private final int fluidRowCount;

    public MediumNEIFrontend(BasicUIPropertiesBuilder uiPropertiesBuilder,
                             NEIRecipePropertiesBuilder neiPropertiesBuilder) {
        super(uiPropertiesBuilder, neiPropertiesBuilder);
        this.itemRowCount = getItemRowCount();
        this.fluidRowCount = getFluidRowCount();

        // Высота фона: верхний отступ + предметы + отступ + жидкости + нижний отступ
        Invoke.client(
            () -> neiProperties.recipeBackgroundSize = new Size(
                170,
                Y_ORIGIN + itemRowCount * 18 + GAP_ITEM_TO_FLUID + fluidRowCount * 18 + 2));
    }

    @Override
    public List<Pos2d> getItemInputPositions(int itemInputCount) {
        return UIHelper.getGridPositions(itemInputCount, 16, Y_ORIGIN, ITEM_X_DIR_MAX_COUNT);
    }

    @Override
    public List<Pos2d> getItemOutputPositions(int itemOutputCount) {
        return UIHelper.getGridPositions(itemOutputCount, 106, Y_ORIGIN, ITEM_X_DIR_MAX_COUNT);
    }

    @Override
    public List<Pos2d> getFluidInputPositions(int fluidInputCount) {
        return UIHelper.getGridPositions(fluidInputCount, 16, getFluidY(), FLUID_X_DIR_MAX_COUNT);
    }

    @Override
    public List<Pos2d> getFluidOutputPositions(int fluidOutputCount) {
        return UIHelper.getGridPositions(fluidOutputCount, 106, getFluidY(), FLUID_X_DIR_MAX_COUNT);
    }

    /**
     * Логотип ставится по центру жидкостного ряда. Позиция из {@code uiProperties.logoPos} для этого фронтенда не
     * используется: её читает только {@link RecipeMapFrontend#addGregTechLogo}, а GUI самой машины размещает логотип
     * сам, поэтому вычислять здесь ничего нельзя.
     */
    @Override
    public void addGregTechLogo(ModularWindow.Builder builder, Pos2d windowOffset) {
        builder.widget(
            new DrawableWidget().setDrawable(uiProperties.logo)
                .setSize(uiProperties.logoSize)
                .setPos(new Pos2d(LOGO_X, getFluidY()).add(windowOffset)));
    }

    private int getFluidY() {
        return Y_ORIGIN + itemRowCount * 18 + GAP_ITEM_TO_FLUID;
    }

    private int getItemRowCount() {
        return (Math.max(uiProperties.maxItemInputs, uiProperties.maxItemOutputs) - 1) / ITEM_X_DIR_MAX_COUNT + 1;
    }

    private int getFluidRowCount() {
        return (Math.max(uiProperties.maxFluidInputs, uiProperties.maxFluidOutputs) - 1) / FLUID_X_DIR_MAX_COUNT + 1;
    }
}
