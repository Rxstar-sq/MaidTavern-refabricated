# Maid Tavern (Fabric)

This is a **Fabric port** of [WinExp/MaidTavern](https://github.com/WinExp/MaidTavern), a Touhou Little Maid add-on that adds some interesting Kaleidoscope: Tavern compatibility features.

**Original (NeoForge):** <https://github.com/WinExp/MaidTavern>

## Features

- **Brewing task**: maids find barrels, add ingredients, wait for brewing, and bottle the results automatically
- **Grape task**: maids plant and harvest grapes
- **Brewing list GUI**: configure recipes, target brew quality, and bind specific barrels
- **Storage binding tool**: bind containers for ingredients / results / empty bottles
- **Expanded Storage support**: works with containers from Expanded Storage

## Dependencies

- Fabric API
- Touhou Little Maid (Fabric)
- Kaleidoscope: Tavern (Fabric)

## Configuration

`config/maidtavern.json`:

- `enable_drinking`: whether maids are allowed to drink the brewed drinks in their inventory (default: `false`)

## License

- Code: LGPL-3.0
- Assets: CC BY-NC-SA 4.0
