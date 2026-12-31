# Effortless Building Expanded 7.2.0

**Config options now take effect.** All files of every Minecraft version and loader are now 7.2.0.

## Changes

- **Editing the config works.** The default preset `balanced` overrode every option it governs (survival reach and block
  limits, survival replace, breaking costs and pacing), so editing them did nothing. The default of `Preset.preset` is now
  `custom`, where each option counts and whose defaults are the balanced values.
- **New options.** `BuildingUpgrades.maxBlocksTier1` to `maxBlocksTier4` and `maxBlocksOmega` (common config) set how many
  blocks each Sophisticated Backpacks Building Upgrade allows. `Validation.maxModifiers` (server config) limits the number
  of modifiers. The defaults behave as before.
- **Edits while the server runs** of the server config now reach the connected players on Forge, and on NeoForge 1.20.4,
  1.21.1 and 1.21.4 (NeoForge 1.21.5 and newer already did this).
- **Broken config files.** On Forge a config file that is not valid TOML no longer stops the game: it is renamed to `.bak`
  and a new one with the defaults is written.
- **Fabric:** edits of the common config are read at the next server or world start, like those of the server config.

## Good to know

- **Your old config files are migrated once.** The preset `balanced` becomes `custom`, values still at an old default move
  to the current default, and values you had edited by hand are kept and **now count**, so check them if you changed
  something that seemed to do nothing. `casual` and other presets stay as they are.
- Jar names: `effortlessbuildingexpanded-<loader>-<minecraft>-7.2.0.jar`.
- Wiki: https://effortlessbuilding-expanded.pages.dev

Full changelog: https://github.com/navrelis/EffortlessBuildingSophisticated/blob/main/CHANGELOG.md
