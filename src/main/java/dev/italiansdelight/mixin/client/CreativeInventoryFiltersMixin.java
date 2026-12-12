package dev.italiansdelight.mixin.client;

import dev.italiansdelight.client.creative.CreativeCategory;
import dev.italiansdelight.client.creative.CreativeFilterPanel;
import dev.italiansdelight.common.item.group.ModItemGroups;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.Collection;

/** Only changes the visible menu on the Italian's Delight creative tab. */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeInventoryFiltersMixin
        extends AbstractContainerScreen<CreativeModeInventoryScreen.ItemPickerMenu> {

    @Shadow private static CreativeModeTab selectedTab;
    @Shadow private float scrollOffs;
    @Shadow private void refreshCurrentTabContents(Collection<ItemStack> displayList) {
        throw new AssertionError();
    }

    @Unique private CreativeFilterPanel italiansDelight$panel;
    @Unique private CreativeCategory italiansDelight$category = CreativeCategory.ALL;
    @Unique private int italiansDelight$offset;

    protected CreativeInventoryFiltersMixin(CreativeModeInventoryScreen.ItemPickerMenu menu,
                                             Inventory inventory, Component title,
                                             int imageWidth, int imageHeight) {
        super(menu, inventory, title, imageWidth, imageHeight);
    }

    @Unique
    private boolean italiansDelight$isOwnTab() {
        return selectedTab == ModItemGroups.ITALIANS_DELIGHT_GROUP;
    }

    @Inject(method = "init", at = @At("HEAD"))
    private void italiansDelight$beforeInit(CallbackInfo ci) {
        if (italiansDelight$panel != null) italiansDelight$offset = italiansDelight$panel.offset();
        italiansDelight$panel = null;
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void italiansDelight$initPanel(CallbackInfo ci) {
        if (Boolean.getBoolean("italiansdelight.disableCreativeFilters")
                || !CreativeFilterPanel.fits(leftPos, imageHeight)) {
            italiansDelight$category = CreativeCategory.ALL;
            if (italiansDelight$isOwnTab()) italiansDelight$refresh();
            return;
        }
        italiansDelight$panel = new CreativeFilterPanel(leftPos, topPos, imageHeight,
                italiansDelight$category, italiansDelight$offset,
                widget -> addRenderableWidget(widget), category -> {
                    italiansDelight$category = category;
                    italiansDelight$refresh();
                });
        italiansDelight$panel.setVisible(italiansDelight$isOwnTab());
        if (italiansDelight$isOwnTab() && italiansDelight$category != CreativeCategory.ALL)
            italiansDelight$refresh();
    }

    @Inject(method = "selectTab", at = @At("TAIL"))
    private void italiansDelight$afterSelect(CreativeModeTab tab, CallbackInfo ci) {
        if (italiansDelight$panel == null) return;
        italiansDelight$panel.setVisible(italiansDelight$isOwnTab());
        if (italiansDelight$isOwnTab() && italiansDelight$category != CreativeCategory.ALL)
            italiansDelight$refresh();
    }

    // Reapply selection when vanilla refreshes the tab; never filter an
    // already-filtered list or change the search index/canonical catalog.
    @ModifyVariable(method = "refreshCurrentTabContents", at = @At("HEAD"), argsOnly = true)
    private Collection<ItemStack> italiansDelight$filterRefresh(Collection<ItemStack> displayList) {
        if (italiansDelight$panel == null || !italiansDelight$isOwnTab()
                || italiansDelight$category == CreativeCategory.ALL) return displayList;
        return italiansDelight$category.filter(ModItemGroups.ITALIANS_DELIGHT_GROUP.getDisplayItems());
    }

    @Unique
    private void italiansDelight$refresh() {
        if (!italiansDelight$isOwnTab()) return;
        scrollOffs = 0.0F;
        refreshCurrentTabContents(ModItemGroups.ITALIANS_DELIGHT_GROUP.getDisplayItems());
        scrollOffs = 0.0F;
        menu.scrollTo(0.0F);
    }

    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void italiansDelight$scrollPanel(double mouseX, double mouseY, double scrollX,
                                            double scrollY, CallbackInfoReturnable<Boolean> cir) {
        if (italiansDelight$panel != null && italiansDelight$isOwnTab()
                && italiansDelight$panel.mouseScrolled(mouseX, mouseY, scrollY))
            cir.setReturnValue(true);
    }

    // The widgets lie outside the original container, but are not drop zones.
    @Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
    private void italiansDelight$insidePanel(double mouseX, double mouseY, int left, int top,
                                             CallbackInfoReturnable<Boolean> cir) {
        if (italiansDelight$panel != null && italiansDelight$isOwnTab()
                && italiansDelight$panel.contains(mouseX, mouseY)) cir.setReturnValue(false);
    }
}
