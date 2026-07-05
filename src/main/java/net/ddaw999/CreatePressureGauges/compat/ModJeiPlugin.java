package net.ddaw999.CreatePressureGauges.compat;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.ddaw999.CreatePressureGauges.CreatePressureGauges;
import net.ddaw999.CreatePressureGauges.item.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

@JeiPlugin
public class ModJeiPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_ID = ResourceLocation.fromNamespaceAndPath(CreatePressureGauges.MODID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_ID;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Component infoText = Component.literal(
                "This gauge measures fluid pressure in Create pipes. It reads pipe networks up to 15 blocks away from an active pump."
        );

        registration.addIngredientInfo(
                new ItemStack(ModItems.GAUGE.get()),
                VanillaTypes.ITEM_STACK,
                infoText
        );
    }
}