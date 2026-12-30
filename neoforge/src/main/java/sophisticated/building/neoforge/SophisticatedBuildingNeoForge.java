package sophisticated.building.neoforge;

import net.minecraft.server.MinecraftServer;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import sophisticated.building.config.ServerConfigEditor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import sophisticated.building.ClientConfig;
import sophisticated.building.CommonConfig;
import sophisticated.building.LegacyIds;
import sophisticated.building.ServerConfig;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.item.AbstractRandomizerBagItem;
import sophisticated.building.neoforge.platform.NeoForgePlatformHelper;

@Mod(SophisticatedBuilding.MODID)
public class SophisticatedBuildingNeoForge {

    public SophisticatedBuildingNeoForge(IEventBus modEventBus, Dist dist) {
        // Fills the deferred registers, which must happen before they are registered to the mod bus.
        SophisticatedBuilding.init();

        modEventBus.addListener(SophisticatedBuildingNeoForge::registerCapabilities);
        modEventBus.addListener(NeoForgeNetworking::setupPackets);
        modEventBus.addListener(SophisticatedBuildingNeoForge::onConfigReload);

        NeoForgePlatformHelper.registerDeferredRegisters(modEventBus);
        NeoForgeAttachments.register(modEventBus);

        // Register config (NeoForge 20.4 has no generic config screen). Up to 5.2.0 the files were
        // sophisticatedbuilding-<type>.toml; the per-world serverconfig override is copied by ServerLifecycleHooksMixin
        LegacyIds.copyConfigs(FMLPaths.CONFIGDIR.get(), ".toml");
        LegacyIds.copyConfigs(FMLPaths.GAMEDIR.get().resolve("defaultconfigs"), ".toml");
        ModLoadingContext context = ModLoadingContext.get();
        context.registerConfig(ModConfig.Type.COMMON, (ModConfigSpec) CommonConfig.spec);
        context.registerConfig(ModConfig.Type.SERVER, (ModConfigSpec) ServerConfig.spec);
        if (dist.isClient()) {
            context.registerConfig(ModConfig.Type.CLIENT, (ModConfigSpec) ClientConfig.spec);
            SophisticatedBuildingNeoForgeClient.onConstructorClient(modEventBus);
        }
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // Item handler capability of the randomizer bags (also what the mod reads its bag inventories through)
        event.registerItem(Capabilities.ItemHandler.ITEM, (stack, ctx) -> {
            if (stack.getItem() instanceof AbstractRandomizerBagItem bagItem) {
                return new BagItemHandler(stack, bagItem.getInventorySize());
            }
            return null;
        }, SophisticatedBuilding.RANDOMIZER_BAG_ITEM.get(), SophisticatedBuilding.GOLDEN_RANDOMIZER_BAG_ITEM.get(),
                SophisticatedBuilding.DIAMOND_RANDOMIZER_BAG_ITEM.get(), SophisticatedBuilding.OMEGA_RANDOMIZER_BAG_ITEM.get());
    }

    /** A config file was edited while running: NeoForge has re-read it, the players still have the old values. */
    private static void onConfigReload(ModConfigEvent.Reloading event) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null && event.getConfig().getType() != ModConfig.Type.CLIENT) {
            server.execute(() -> ServerConfigEditor.onChanged(server));
        }
    }
}
