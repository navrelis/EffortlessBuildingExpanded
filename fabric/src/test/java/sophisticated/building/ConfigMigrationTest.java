package sophisticated.building;

import org.junit.jupiter.api.Test;
import sophisticated.building.config.ConfigMigration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigMigrationTest {

    @Test
    void oldDefaultOfAnOldFileMovesToTheNewDefaultAndOtherValuesStay() {
        assertEquals(100000, ConfigMigration.migrated(10000, 10000, 100000, 0, 7));
        assertEquals(5000, ConfigMigration.migrated(5000, 10000, 100000, 0, 7));
        assertEquals(100000, ConfigMigration.migrated(1000, 1000, 100000, 6, 7));
    }

    @Test
    void aFileWrittenBefore7HasNoVersionAndReadsAsVersion0() {
        sophisticated.building.config.ConfigSpec.Builder builder = new sophisticated.building.config.ConfigSpec.Builder("test");
        builder.push("Version");
        sophisticated.building.config.ConfigValue<Integer> version = builder.defineInRange("configVersion", 0, 0, 1000);
        builder.pop();
        sophisticated.building.config.ConfigSpec spec = builder.build();

        spec.load("{\"Validation\": {\"maxBlocksPlacedAtOnce\": 10000}}");
        assertEquals(0, version.get());
        assertEquals(1000000, ConfigMigration.migrated(10000, 10000, 1000000, version.get(), 7));

        spec.load("{\"Version\": {\"configVersion\": 7}}");
        assertEquals(7, version.get());
        assertEquals(10000, ConfigMigration.migrated(10000, 10000, 1000000, version.get(), 7));
    }

    @Test
    void aFileOfThisVersionKeepsWhatTheAdminChose() {
        assertEquals(10000, ConfigMigration.migrated(10000, 10000, 100000, ConfigMigration.VERSION, 7));
        assertEquals(1000, ConfigMigration.migrated(1000, 1000, 100000, ConfigMigration.VERSION, 7));
    }

    @Test
    void onlyAChosenCustomPresetKeepsTheOldDefaults() {
        assertTrue(ConfigMigration.choseCustom(7, "custom"));
        assertFalse(ConfigMigration.choseCustom(7, "balanced"));
        // Before 7.0.0 the file had no preset; loading fills in the default
        assertFalse(ConfigMigration.choseCustom(0, "custom"));
        assertFalse(ConfigMigration.choseCustom(ConfigMigration.VERSION, "custom"));
    }
}
