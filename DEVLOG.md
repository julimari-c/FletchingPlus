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

Tested Fletching+ alongside [Just Enough Items (JEI)](https://modrinth.com/mod/jei/version/Zebwcvua)
on Minecraft 26.3 with Fabric.

- Successful game launch without crashes.
- No GUI overlap or interaction conflicts.
- Assembly, tipping, and enchanting functions work normally.
- Tooltips and shift-clicking behave as intended.
- Vanilla arrow recipe remains unchanged.

All tests passed. No code changes were necessary.
Dedicated JEI recipe integration is not currently implemented.

### Archers (RPG Series) Compatibility Testing

Tested Fletching+ alongside [Archers (RPG Series)](https://modrinth.com/mod/archers?loader=fabric&version=26.3)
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

## 2026-12-27
### Bows Are Better Compatibility Testing

Tested Fletching+ alongside [Bows Are Better](https://modrinth.com/mod/bows-are-better?version=26.3&loader=fabric) on Minecraft 26.3
with Fabric, focusing on interactions between both mods'
enchantments, projectile mechanics, and ammunition consumption.

#### Successful Tests

- Volley III + Reclamation: Functions as intended.
  No ammunition duplication was observed.
- Homing II + Aerodynamic: Functions as intended. At very short
  distances, arrows may adjust their trajectory too late to hit
  the target. This may be expected behavior of Homing.
- Volley III + Infinity + Reinforced: Enchanted ammunition
  is consumed correctly.
- Infinity + Reclamation: Functions as intended.
- Unenchanted bow + Reclamation: Functions as intended.

#### Observed Compatibility Limitations

- Ricochet III + Reclamation:
  Reclamation occasionally activates after an apparent second
  bounce rather than the third. It is unclear whether this is
  caused by Ricochet's mechanics or closely spaced consecutive
  impacts. No ammunition duplication was observed.

- Frostbite II + Incendiary:
  The two enchantment effects are incompatible. This may be
  consistent with Frostbite's fire-extinguishing mechanics.

- Volley III + Infinity + Reclamation:
  Combining all three enchantments prevents Reclamation from
  activating. Reclamation works independently with either
  Volley III or Infinity. Ammunition is still consumed correctly.

#### Conclusion

Bows Are Better was found to be compatible with Fletching+,
with documented limitations involving specific enchantment
combinations.

No ammunition duplication or Infinity exploits were observed
during testing. The identified limitations may be investigated
in future development.

No code changes were made.

### Arrow+ Compatibility Testing

Tested Fletching+ alongside [Arrow+](https://modrinth.com/mod/arrow-plus?version=26.3&loader=fabric) on Minecraft 26.3 with
Fabric, focusing on custom ammunition, crafting recipes,
projectile behavior, and inventory interactions.

#### Successful Tests

- Arrow+ crafting recipes remain functional through the
  ordinary crafting table.
- Fletching+ assembly remains restricted to flint, sticks,
  and feathers, as intended.
- Arrow+ projectiles retain their intended properties.
- Fletching+ arrow enchantments remain functional.
- Shift-clicking unsupported ammunition does not cause
  item loss or duplication.

#### Compatibility Limitations

- Fletching+ does not support the assembly of modular
  Arrow+ ammunition through its fletching table.
- Custom Arrow+ ammunition is rejected by the Fletching+
  tipping and enchanting interfaces, preventing unintended
  item conversions or loss of custom properties.

#### Conclusion

Both mods coexist successfully without dedicated integration.
All compatibility tests passed, and no item loss or ammunition
duplication was observed.

Support for custom ammunition may be considered in future
development, if enough people want it!

No code changes were necessary.

### Archery Revamped Compatibility Testing

Tested Fletching+ alongside [Archery Revamped](https://modrinth.com/mod/archery-revamped/version/1.6.6) on Minecraft
26.3 with Fabric.

#### Observed Incompatibilities

- The Fletching+ interface takes precedence over the
  Archery Revamped fletching table interface.
- Reclamation does not activate.
- Incendiary does not activate.
- No item loss was observed.

Testing was discontinued after these incompatibilities
were identified. Remaining enchantments and mechanics
were not evaluated.

#### Conclusion

Fletching+ and Archery Revamped are incompatible in the
tested configuration due to overlapping functionality.

The underlying causes of the projectile enchantment
failures have not been confirmed. Dedicated compatibility
may be investigated in future development, once again, if enough people want it!

No code changes were made.

### Dedicated Server and Multiplayer Validation

**All tests passed.**

#### Testing Environment

- Minecraft Java Edition 26.3
- Dedicated Fabric server
- Heavily modded environment containing over 100 mods
- Two simultaneously connected players
- Host GPU: NVIDIA GeForce RTX 5060 Ti
- Host system memory: 32 GB RAM
- Identical Fletching+ builds installed on both clients and the server

#### Connectivity and Stability

- Both players successfully connected without mod-related errors.
- No crashes attributable to Fletching+ were observed throughout testing.

#### Multiplayer Inventory Management

- Both players successfully accessed the same physical fletching table simultaneously.
- Independent crafting inventories were maintained without interference between players.
- Switching between the assembly/tipping and enchantment interfaces preserved ingredients.
- Unused ingredients were safely returned upon closing the interface, disconnecting, or destruction of the fletching table.
- Standard clicking and shift-clicking functioned correctly.
- No item loss or duplication was observed.

#### Crafting and Enchantment Economy

- Arrow assembly, potion tipping capacities (6/10/15), charcoal consumption, glass bottle returns, and mundane cleansing functioned correctly.
- The level 30 experience requirement and revised per-arrow lapis costs were enforced.
- Randomized experience level deduction functioned as intended.
- Grindstone disenchanting preserved existing potion effects.

#### Combat and Projectile Mechanics

All eight arrow enchantments were successfully tested:

- Piercing
- Reinforced
- Incendiary
- Weighted
- Reclamation
- Aerodynamic
- Infused
- Wealthy

Additional validation confirmed that:

- Infused arrows successfully applied two distinct potion effects.
- Infinity did not prevent enchanted arrows from being consumed, while ordinary arrows retained vanilla Infinity behavior.
- Reclamation returned ammunition exclusively to the appropriate shooter without observed duplication.
- Enchanted arrows functioned in player-versus-player combat.

#### Data Persistence

- Tipped and enchanted arrows retained their properties after player disconnection and reconnection.
- Arrow properties persisted after a complete dedicated server shutdown and restart.

#### Conclusion

Fletching+ successfully completed dedicated server and multiplayer validation in the tested modded environment. No Fletching+-related crashes, item loss, duplication, or unexpected behavior were observed during this testing session.

Independent fletching table inventories will remain the intended behavior for version 1.0.0. Shared and persistent workstation inventories may be considered for a future update.

### Additional Combat Observations

During multiplayer combat demonstrations, poison-tipped arrows were found to be ineffective against several hostile mobs with inherent poison immunity, which is consistent with vanilla Minecraft and is not considered a defect in Fletching+.

Introducing a balanced method for enchanted arrows to bypass certain potion immunities may be considered in a future update to further reward the player, though vanilla poison immunity will remain unchanged for version 1.0.0.

## 2026-12-30–2027-01-01
### Minecraft 26.4 and 26.4.1 Compatibility

Ported Fletching+ to Minecraft 26.4.1 on a separate
development branch, with backward compatibility for
Minecraft 26.4.

The mod retains its original 1.0.0 version number, with
the Minecraft-specific build identifier +mc26.4.
No new gameplay features or balancing changes were introduced.

#### Technical Changes

- Updated the development target to Minecraft 26.4.1
  and Fabric API 0.170.1+26.4.1.
- Updated mod metadata to explicitly support Minecraft
  26.4 and 26.4.1.
- Adapted custom inventory slots to the new Slot.Section
  constructor requirement.
- Migrated the fletching table screen registration to
  Minecraft's new client registry system.
- Updated GUI rendering method signatures to accommodate
  changes to GuiGraphicsExtractor.
- Adapted widget visibility and hover detection to the
  updated client API.

#### GUI Interaction Regression

During testing, several enchantment selection buttons
and the Enchant button became unresponsive or responded
inconsistently after switching between interface pages.

Minecraft 26.4 introduced a new SlotWidget system,
requiring the slot widget configuration to be refreshed
when the active page changes.

Implemented page tracking and slot widget synchronization
through updateSlotWidgets(). Button interaction, inventory
management, and page transitions subsequently functioned
as intended.

No changes to the underlying enchantment mechanics were
necessary.

#### Regression Testing

Minecraft 26.4.1 was extensively tested through the
IntelliJ development environment.

- GUI rendering and interface navigation were verified.
- All eight arrow enchantments were successfully tested.
- An initial concern regarding Wealthy's experience
  reward was resolved through further testing.
- Grindstone disenchantment was verified.

The same compiled mod JAR was subsequently tested on
Minecraft 26.4 through the official Minecraft Launcher
and a separate dedicated Fabric server.

Targeted regression testing confirmed that Infused
functionality and grindstone disenchantment remained
functional in both environments.

#### Testing Limitations

- Dedicated server testing was conducted on Minecraft
  26.4, not independently on 26.4.1.
- Third-party mod compatibility tests documented in
  previous entries were conducted on Minecraft 26.3
  and have not been repeated for this release.

#### Conclusion

Fletching+ successfully supports Minecraft 26.4 and
26.4.1 using a single compiled JAR, while retaining
the original gameplay functionality of version 1.0.0.

The original Minecraft 26.3 release remains available
as a separate build.