package net.ddaw999.CreatePressureGauges.item;

import net.ddaw999.CreatePressureGauges.CreatePressureGauges;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    //BLOCKS is a DeferredRegister.Blocks
    public static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(CreatePressureGauges.MODID);

    public static final DeferredItem<Item> GAUGE = ITEMS.register("gauge",
            () -> new PressureGaugeItem(new Item.Properties()));

    public static void register(IEventBus eventBus){
        ITEMS.register(eventBus);
    }

}
