package net.liukrast.multipart.testmod;

import net.liukrast.multipart.example.ExampleFacingMultipartBlock;
import net.liukrast.multipart.example.ExampleMultipartBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Dev-only mod that registers the example blocks, to try the library with runClient. Never published.
 */
@SuppressWarnings("deprecation")
@Mod(MultipartTestMod.MOD_ID)
public class MultipartTestMod {
    public static final String MOD_ID = "multipart_api_testmod";

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

    public static final RegistryObject<Block> EXAMPLE = BLOCKS.register("example",
            () -> new ExampleMultipartBlock(AbstractBlock.Properties.of(Material.STONE).strength(1.5f).noOcclusion()));
    public static final RegistryObject<Block> EXAMPLE_FACING = BLOCKS.register("example_facing",
            () -> new ExampleFacingMultipartBlock(AbstractBlock.Properties.of(Material.STONE).strength(1.5f).noOcclusion()));

    static {
        ITEMS.register("example", () -> new BlockItem(EXAMPLE.get(), new Item.Properties().tab(ItemGroup.TAB_BUILDING_BLOCKS)));
        ITEMS.register("example_facing", () -> new BlockItem(EXAMPLE_FACING.get(), new Item.Properties().tab(ItemGroup.TAB_BUILDING_BLOCKS)));
    }

    public MultipartTestMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
    }
}
