package dev.italiansdelight.integration.jei;

import dev.italiansdelight.common.registry.ModBlocks;
import dev.italiansdelight.common.registry.ModItems;
import java.util.List;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class SecondiJeiInfo {
    private SecondiJeiInfo() {}

    public static void register(IRecipeRegistration registration) {
        add(registration, new ItemStack(ModBlocks.POLLO_ALLA_CACCIATORA), new ItemStack(ModItems.POLLO_ALLA_CACCIATORA_SERVING), true);
        add(registration, new ItemStack(ModBlocks.POLLO_ALLA_DIAVOLA), new ItemStack(ModItems.POLLO_ALLA_DIAVOLA_SERVING), true);
        add(registration, new ItemStack(ModBlocks.FRITTATA_DI_PATATE), new ItemStack(ModItems.FRITTATA_DI_PATATE_SLICE), false);
        add(registration, new ItemStack(ModBlocks.FRITTATA_AL_FORMAGGIO), new ItemStack(ModItems.FRITTATA_AL_FORMAGGIO_SLICE), false);
        add(registration, new ItemStack(ModBlocks.FRITTATA_CON_PANCETTA), new ItemStack(ModItems.FRITTATA_CON_PANCETTA_SLICE), false);
        add(registration, new ItemStack(ModBlocks.LASAGNA), new ItemStack(ModItems.LASAGNA_SERVING), true);
        add(registration, new ItemStack(ModBlocks.PASTA_AL_FORNO), new ItemStack(ModItems.PASTA_AL_FORNO_SERVING), true);
        add(registration, new ItemStack(ModBlocks.SALSICCIA_FUNGHI_E_PATATE), new ItemStack(ModItems.SALSICCIA_FUNGHI_E_PATATE_SERVING), true);
        add(registration, new ItemStack(ModBlocks.TIRAMISU), new ItemStack(ModItems.TIRAMISU_SERVING), true);
        addBoard(registration, new ItemStack(ModBlocks.COLD_CUTS_BOARD));
        addBoard(registration, new ItemStack(ModBlocks.CHEESE_BOARD));
        addBoard(registration, new ItemStack(ModBlocks.MIXED_BOARD));
        addBoard(registration, new ItemStack(ModBlocks.CHRISTMAS_DESSERT_PLATTER));
    }

    private static void addBoard(IRecipeRegistration registration, ItemStack full) {
        registration.addItemStackInfo(List.of(full),
            Component.translatable("jei.italiansdelight.antipasti.board", full.getHoverName()));
    }

    private static void add(IRecipeRegistration registration, ItemStack full, ItemStack portion, boolean bowl) {
        registration.addItemStackInfo(List.of(full, portion),
            Component.translatable("jei.italiansdelight.secondi." + (bowl ? "feast" : "frittata"),
                full.getHoverName(), portion.getHoverName()));
    }
}
