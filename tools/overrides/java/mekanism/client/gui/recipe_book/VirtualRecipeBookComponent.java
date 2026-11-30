package mekanism.client.gui.recipe_book;

import java.util.Optional;
import java.util.function.Supplier;
import mekanism.client.recipe_viewer.interfaces.IRecipeViewerIngredientHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.recipebook.GhostSlots;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.PreeditEvent;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import org.jspecify.annotations.Nullable;

/**
 * Inert stand-in for Mekanism's virtual recipe book.
 * <p>
 * Upstream builds this on NeoForge's heavily patched {@code RecipeBookComponent}; vanilla 26.3's recipe book internals
 * are private and differ a lot, so this port keeps the public surface the GUIs use but never shows or does anything.
 * TODO: re-implement on top of vanilla's recipe book (or a self-contained widget) once the rest of the client works.
 */
public abstract class VirtualRecipeBookComponent<MENU extends RecipeBookMenu> implements IRecipeViewerIngredientHelper, GuiEventListener {

    protected final MENU menu;
    protected final Supplier<Font> fontSupplier;
    protected Minecraft minecraft;
    private boolean visible;
    protected int x;
    protected int y;

    public VirtualRecipeBookComponent(MENU menu, Supplier<Font> fontSupplier) {
        this.menu = menu;
        this.fontSupplier = fontSupplier;
        this.minecraft = Minecraft.getInstance();
    }

    public void init(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public void toggleVisibility() {
        setVisible(!isVisible());
    }

    public boolean isVisibleAccordingToBookData() {
        return false;
    }

    public void adoptPosition(int x, int y) {
        this.x = x;
        this.y = y;
        setVisible(true);
    }

    public void move(int changeX, int changeY) {
        x += changeX;
        y += changeY;
    }

    public void recipesUpdated() {
    }

    public void fillGhostRecipe(RecipeDisplay recipe) {
    }

    public void slotClicked(@Nullable Slot slot) {
    }

    protected void clearGhostValues() {
    }

    protected void fillGhostRecipe(GhostSlots ghostSlots, RecipeDisplay recipe, ContextMap context) {
    }

    protected void selectMatchingRecipes(RecipeCollection collection, StackedItemContents stackedContents) {
    }

    protected net.minecraft.network.chat.Component getRecipeFilterName() {
        return net.minecraft.network.chat.Component.empty();
    }

    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    }

    public void extractGhostRecipe(GuiGraphicsExtractor graphics, boolean isPrecisionSawmill) {
    }

    public void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY, @Nullable Slot hoveredSlot) {
    }

    public void tick() {
    }

    private boolean focused;

    @Override
    public void setFocused(boolean focused) {
        this.focused = focused;
    }

    @Override
    public boolean isFocused() {
        return focused;
    }

    @Override
    public ScreenRectangle getRectangle() {
        return new ScreenRectangle(x, y, 0, 0);
    }

    public boolean isMouseOverTab(double mouseX, double mouseY) {
        return false;
    }

    public NarratableEntry.NarrationPriority narrationPriority() {
        return NarratableEntry.NarrationPriority.NONE;
    }

    public void updateNarration(NarrationElementOutput output) {
    }

    public boolean keyPressed(KeyEvent event) {
        return false;
    }

    public boolean keyReleased(KeyEvent event) {
        return false;
    }

    public boolean charTyped(CharacterEvent event) {
        return false;
    }

    public boolean preeditUpdated(@Nullable PreeditEvent event) {
        return false;
    }

    @Override
    public Optional<?> getIngredient(double mouseX, double mouseY) {
        return Optional.empty();
    }

    @Override
    public Rect2i getIngredientBounds(double mouseX, double mouseY) {
        return new Rect2i(x, y, 0, 0);
    }
}
