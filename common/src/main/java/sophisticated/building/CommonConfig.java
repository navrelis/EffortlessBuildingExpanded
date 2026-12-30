package sophisticated.building;

import sophisticated.building.config.ConfigType;
import sophisticated.building.config.ConfigValue;
import sophisticated.building.config.IConfigBuilder;
import sophisticated.building.config.NumberConfigValue;
import sophisticated.building.config.PresetValue;
import sophisticated.building.utilities.BalancePreset.Limit;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.platform.Services;
import sophisticated.building.utilities.SyncedValues;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CommonConfig {
    private static final IConfigBuilder builder = Services.CONFIG.createBuilder(ConfigType.COMMON);
    public static final Reach reach = new Reach(builder);
    public static final MaxBlocksPlacedAtOnce maxBlocksPlacedAtOnce = new MaxBlocksPlacedAtOnce(builder);
    public static final MaxBlocksPerAxis maxBlocksPerAxis = new MaxBlocksPerAxis(builder);
    public static final MaxMirrorRadius maxMirrorRadius = new MaxMirrorRadius(builder);
    public static final BuildingUpgrades buildingUpgrades = new BuildingUpgrades(builder);
    //Not an option: marks the files already migrated to the 7.0.0 defaults (ConfigMigration). A file without it is older.
    public static final ConfigValue<Integer> configVersion = defineConfigVersion(builder);
    // The loader's spec object (Fabric ConfigSpec, NeoForge ModConfigSpec), registered by the loader project.
    public static final Object spec = builder.build();

    private static ConfigValue<Integer> defineConfigVersion(IConfigBuilder builder) {
        builder.push("Version");
        ConfigValue<Integer> value = builder
                .comment("Internal: the config format version. Do not change.")
                .notSynced()
                .defineInRange("configVersion", 0, 0, 1000);
        builder.pop();
        return value;
    }

    // The limits the client uses to build sets, in the order the server sends them (CommonConfigSyncPacket)
    private static final List<ConfigValue<Integer>> SYNCED = Collections.unmodifiableList(Arrays.asList(
            reach.creative, reach.level0, reach.level1, reach.level2, reach.level3,
            maxBlocksPlacedAtOnce.creative, maxBlocksPlacedAtOnce.level0, maxBlocksPlacedAtOnce.level1, maxBlocksPlacedAtOnce.level2, maxBlocksPlacedAtOnce.level3,
            maxBlocksPerAxis.creative, maxBlocksPerAxis.level0, maxBlocksPerAxis.level1, maxBlocksPerAxis.level2, maxBlocksPerAxis.level3,
            maxMirrorRadius.creative, maxMirrorRadius.level0, maxMirrorRadius.level1, maxMirrorRadius.level2, maxMirrorRadius.level3,
            buildingUpgrades.tier1, buildingUpgrades.tier2, buildingUpgrades.tier3, buildingUpgrades.tier4, buildingUpgrades.omega));
    // Client: the server's values while connected (the common config is not synced by the loaders)
    public static final SyncedValues SERVER_VALUES = new SyncedValues();

    /** This side's values of the synced limits, in their order. */
    public static int[] syncedValues() {
        int[] values = new int[SYNCED.size()];
        for (int i = 0; i < values.length; i++) values[i] = SYNCED.get(i).get();
        return values;
    }

    /**
     * A limit of the power levels for this player: on the client the server's value while connected, else this side's
     * config (the server always uses its own).
     */
    public static int value(@Nullable Player player, ConfigValue<Integer> value) {
        boolean clientSide = player != null && player.level.isClientSide();
        return SERVER_VALUES.pick(clientSide, SYNCED.indexOf(value), value.get());
    }

    /** A synced value without a player, for tooltips: the server's while connected, else this side's. */
    public static int clientValue(ConfigValue<Integer> value) {
        return SERVER_VALUES.pick(true, SYNCED.indexOf(value), value.get());
    }

    /**
     * The limit of a power level: the active preset of the server config supplies it ({@link ServerConfig.Preset}), only
     * with the custom preset the option itself counts.
     */
    private static ConfigValue<Integer> limit(ConfigValue<Integer> option, Limit limit, int level) {
        return new PresetValue.Number<>((NumberConfigValue<Integer>) option, () -> ServerConfig.preset.current(), preset -> preset.limit(limit, level));
    }

    public static class Reach {
        public final ConfigValue<Integer> creative;
        public final ConfigValue<Integer> level0;
        public final ConfigValue<Integer> level1;
        public final ConfigValue<Integer> level2;
        public final ConfigValue<Integer> level3;

        /** Levels 0 to 3. */
        public List<ConfigValue<Integer>> levels() {
            return java.util.Arrays.asList(level0, level1, level2, level3);
        }

        public Reach(IConfigBuilder builder) {
            builder.comment("Levels 0-3 count only while Preset.preset of the server config is custom (the default).")
                    .push("Reach");

            creative = builder
                .comment("How far away the player can place and break blocks.")
                .defineInRange("reachCreative", 200, 0, 1000);

            level0 = limit(builder
                .comment("Maximum reach in survival without upgrades",
                    "Consume Reach Upgrades to permanently increase this.")
                .defineInRange("reachLevel0", 8, 0, 1000), Limit.REACH, 0);

            level1 = limit(builder
                .comment("With 1 Reach Upgrade used.")
                .defineInRange("reachLevel1", 16, 0, 1000), Limit.REACH, 1);

            level2 = limit(builder
                .comment("With 2 Reach Upgrades used.")
                .defineInRange("reachLevel2", 32, 0, 1000), Limit.REACH, 2);

            level3 = limit(builder
                .comment("With 3 Reach Upgrades used.")
                .defineInRange("reachLevel3", 48, 0, 1000), Limit.REACH, 3);

            builder.pop();
        }
    }

    public static class MaxBlocksPlacedAtOnce {
        public final ConfigValue<Integer> creative;
        public final ConfigValue<Integer> level0;
        public final ConfigValue<Integer> level1;
        public final ConfigValue<Integer> level2;
        public final ConfigValue<Integer> level3;

        /** Levels 0 to 3. */
        public List<ConfigValue<Integer>> levels() {
            return java.util.Arrays.asList(level0, level1, level2, level3);
        }

        public MaxBlocksPlacedAtOnce(IConfigBuilder builder) {
            builder.comment("Levels 0-3 count only while Preset.preset of the server config is custom (the default).")
                    .push("MaxBlocksPlacedAtOnce");

            creative = builder
                .comment("How many blocks can be placed in one click.")
                .defineInRange("maxBlocksPlacedAtOnceCreative", 100000, 0, 1000000);

            level0 = limit(builder
                .comment("In survival without upgrades",
                        "Consume Reach Upgrades to permanently increase this.",
                        "Set to 0 to disable Effortless Building Expanded until the player has increased their Building Power Level.")
                .defineInRange("maxBlocksPlacedAtOnceLevel0", 256, 0, 100000), Limit.BLOCKS, 0);

            level1 = limit(builder
                .comment("With 1 Reach Upgrade used.")
                .defineInRange("maxBlocksPlacedAtOnceLevel1", 512, 0, 100000), Limit.BLOCKS, 1);

            level2 = limit(builder
                .comment("With 2 Reach Upgrades used.")
                .defineInRange("maxBlocksPlacedAtOnceLevel2", 1024, 0, 100000), Limit.BLOCKS, 2);

            level3 = limit(builder
                .comment("With 3 Reach Upgrades used.")
                .defineInRange("maxBlocksPlacedAtOnceLevel3", 2048, 0, 100000), Limit.BLOCKS, 3);

            builder.pop();
        }
    }

    public static class MaxBlocksPerAxis {
        public final ConfigValue<Integer> creative;
        public final ConfigValue<Integer> level0;
        public final ConfigValue<Integer> level1;
        public final ConfigValue<Integer> level2;
        public final ConfigValue<Integer> level3;

        /** Levels 0 to 3. */
        public List<ConfigValue<Integer>> levels() {
            return java.util.Arrays.asList(level0, level1, level2, level3);
        }

        public MaxBlocksPerAxis(IConfigBuilder builder) {
            builder.comment("Levels 0-3 count only while Preset.preset of the server config is custom (the default).")
                    .push("MaxBlocksPerAxis");

            creative = builder
                .comment("How many blocks can be placed at once per axis when using build modes (e.g. walls).",
                        "Also affects the array modifier.")
                .defineInRange("maxBlocksPerAxisCreative", 100000, 0, 1000000);

            level0 = limit(builder
                .comment("In survival without upgrades",
                        "Consume Reach Upgrades to permanently increase this.")
                .defineInRange("maxBlocksPerAxisLevel0", 16, 0, 1000), Limit.AXIS, 0);

            level1 = limit(builder
                .comment("With 1 Reach Upgrade used.")
                .defineInRange("maxBlocksPerAxisLevel1", 32, 0, 1000), Limit.AXIS, 1);

            level2 = limit(builder
                .comment("With 2 Reach Upgrades used.")
                .defineInRange("maxBlocksPerAxisLevel2", 48, 0, 1000), Limit.AXIS, 2);

            level3 = limit(builder
                .comment("With 3 Reach Upgrades used.")
                .defineInRange("maxBlocksPerAxisLevel3", 64, 0, 1000), Limit.AXIS, 3);

            builder.pop();
        }
    }

    public static class MaxMirrorRadius {
        public final ConfigValue<Integer> creative;
        public final ConfigValue<Integer> level0;
        public final ConfigValue<Integer> level1;
        public final ConfigValue<Integer> level2;
        public final ConfigValue<Integer> level3;

        /** Levels 0 to 3. */
        public List<ConfigValue<Integer>> levels() {
            return java.util.Arrays.asList(level0, level1, level2, level3);
        }

        public MaxMirrorRadius(IConfigBuilder builder) {
            builder.comment("Levels 0-3 count only while Preset.preset of the server config is custom (the default).")
                    .push("MaxMirrorRadius");

            creative = builder
                .comment("The maximum (radial) mirror radius.")
                .defineInRange("maxMirrorRadiusCreative", 200, 0, 1000);

            level0 = limit(builder
                .comment("Maximum mirror radius in survival without upgrades",
                        "Consume Reach Upgrades to permanently increase this.")
                .defineInRange("maxMirrorRadiusLevel0", 32, 0, 1000), Limit.MIRROR, 0);

            level1 = limit(builder
                .comment("With 1 Reach Upgrade used.")
                .defineInRange("maxMirrorRadiusLevel1", 64, 0, 1000), Limit.MIRROR, 1);

            level2 = limit(builder
                .comment("With 2 Reach Upgrades used.")
                .defineInRange("maxMirrorRadiusLevel2", 96, 0, 1000), Limit.MIRROR, 2);

            level3 = limit(builder
                .comment("With 3 Reach Upgrades used.")
                .defineInRange("maxMirrorRadiusLevel3", 128, 0, 1000), Limit.MIRROR, 3);

            builder.pop();
        }
    }

    public static class BuildingUpgrades {
        public final ConfigValue<Integer> tier1;
        public final ConfigValue<Integer> tier2;
        public final ConfigValue<Integer> tier3;
        public final ConfigValue<Integer> tier4;
        public final ConfigValue<Integer> omega;

        public BuildingUpgrades(IConfigBuilder builder) {
            builder.comment("The Building Upgrade items of Sophisticated Backpacks: how many blocks a build may take out of the backpack",
                            "with each of them. 0 makes the tier do nothing. These always count, whatever Preset.preset is.")
                    .push("BuildingUpgrades");
            tier1 = builder.comment("Blocks with the tier 1 Building Upgrade.").defineInRange("maxBlocksTier1", 32, 0, 1000000);
            tier2 = builder.comment("Blocks with the tier 2 Building Upgrade.").defineInRange("maxBlocksTier2", 64, 0, 1000000);
            tier3 = builder.comment("Blocks with the tier 3 Building Upgrade.").defineInRange("maxBlocksTier3", 128, 0, 1000000);
            tier4 = builder.comment("Blocks with the tier 4 Building Upgrade.").defineInRange("maxBlocksTier4", 256, 0, 1000000);
            omega = builder.comment("Blocks with the Omega Building Upgrade (tier 5).").defineInRange("maxBlocksOmega", 2048, 0, 1000000);
            builder.pop();
        }

        /** The option of a tier, 1 to 5 (omega). */
        public ConfigValue<Integer> tier(int tier) {
            switch (tier) {
                case 1: return tier1;
                case 2: return tier2;
                case 3: return tier3;
                case 4: return tier4;
                default: return omega;
            }
        }
    }
}
