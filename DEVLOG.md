# Fletching+ Development Log

## 2026-11-25–2026-12-26
### Initial Development

- Designed the original mod concept and interface layouts.
- Implemented interactive fletching tables, arrow assembly,
  potion tipping, and mundane cleansing.
- Implemented eight arrow enchantments.
- Added grindstone disenchantment and stack handling.
- Validated functionality in singleplayer and on a dedicated server.
- Finalized the initial 1.0.0 development baseline.

Development involved AI-assisted code troubleshooting.
Gameplay design, balancing decisions, interface specifications,
and in-game validation were directed by JüliMari.

Git version tracking began after the initial development and testing.

## 2026-12-26
### Balancing Feedback

Community feedback identified a potential Infinity interaction
and opportunities to improve enchantment and tipping balance.
Further changes will be tracked individually through Git commits.

### Mod Removal and Reinstallation Testing

Tested the removal and reinstallation of Fletching+ in a copied
Minecraft world using the compiled mod JAR.

#### Results
- Minecraft correctly displayed a missing content warning.
- The world loaded successfully after confirming the warning.
- Fletching+ enchantments were removed from existing arrows.
- Arrow items and stack quantities were preserved.
- Potion effects, including dual effects, were retained.
- The fletching table reverted to vanilla behavior.
- Reinstalling Fletching+ restored its functionality.

All tests passed. No code changes were necessary.

Players should back up their worlds before uninstalling Fletching+,
as removed enchantments are not restored upon reinstallation.

### JEI Compatibility Testing

Tested Fletching+ alongside Just Enough Items (JEI)
on Minecraft 26.3 with Fabric.

- Successful game launch without crashes.
- No GUI overlap or interaction conflicts.
- Assembly, tipping, and enchanting functions work normally.
- Tooltips and shift-clicking behave as intended.
- Vanilla arrow recipe remains unchanged.

All tests passed. No code changes were necessary.
Dedicated JEI recipe integration is not currently implemented.

### Archers (RPG Series) Compatibility Testing

Tested Fletching+ alongside Archers (RPG Series)
on Minecraft 26.3 with Fabric.

- Custom bows and crossbows function with Fletching+ arrows.
- All eight arrow enchantments function as intended.
- Potion tipping and dual effects remain functional.
- Auto-Fire Hook works with enchanted arrows.
- Infinity exploit prevention works with bows and crossbows.
- Reclamation works during continuous firing.
- Barrage ability tested successfully.
- No crashes or ammunition duplication observed.

All tests passed. No compatibility patches were necessary.