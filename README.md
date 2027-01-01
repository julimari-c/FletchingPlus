***
<p align="center">
  <img src="src/main/resources/assets/fletching/icon.png" alt="Fletching+ icon" width="180">
</p>

# Fletching+: Expanding Archery

## Introduction

Introducing Fletching+, a much-needed arrow expansion that moves past the vanilla fletching table that doesn't have a UI.

I'm JüliMari, a Minecraft player of 13+ years that would rather reserve close-range combat for last-resort measures. I created this mod to breathe new life into Minecraft's archery, introducing a more efficient crafting method, tipping procedure, and arrow enchanting. This is more of an expansion mod than it is an overhaul mod, which is appropriate for me (this is my first mod for anything written in Java!).

Crazy how my combat cowardice got me this far.

## Features

The mod grants a new UI accessible through the vanilla fletching table, showing diagrams and tooltips for ease of use.

### Assembly & Tipping

As a reward for graduating from the crafting table, the basic recipe for arrows yields 6 arrows instead of 4! It might not create a perfect stack of 64, but it does fit a perfect three-stacks of 192.

Tipping is a bit different. Depending on the potion type (regular, splash, lingering), you can tip more and more arrows at a time:

* **Regular potion:** up to 6 arrows at a time.
* **Splash potion:** up to 10 arrows at a time.
* **Lingering potion:** up to 15 arrows at a time.

The stronger the potion, the longer the effect on the arrow lasts! Just make sure to spare some **charcoal** for each tipping round since that acts as the arrowheads' "bonding agent." Already-tipped arrows can be cleaned using just a mundane potion. Up to 64 arrows can be cleansed at once.

### Enchantments

Flipping the UI reveals eight arrow enchantments. Choose carefully, since you can only enchant an arrow once!

Using lapis lazuli (just like with the enchanting table), you can enchant your arrows with

* **Piercing** (2 lapis/arrow): Can pierce up to three enemies at once.
* **Reinforced** (2 lapis/arrow): Increases arrow damage by 25%. Pairs well with a bow enchanted with Power!
* **Incendiary** (2 lapis/arrow): Sets entities on fire for five seconds. Skip the Flame bow enchantment for this one.
* **Weighted** (2 lapis/arrow): Increases knockback. Pairs well with Punch-enchanted bows!
* **Reclamation** (2 lapis/arrow): 35-50% chance of arrow Loyalty, no matter where it ends up.
* **Aerodynamic** (3 lapis/arrow): Gets rid of arrow drag and gravity, like firing a bullet.
* **Wealthy** (3 lapis/arrow): Increases experience points dropped by mobs by 50%.
* **Infused** (3 lapis/arrow): Unlocks another potion effect, distinct from any current effect (if applicable). **Does not work with Thick Potions or Potions of the Turtle Master.**

The amount of arrows that can be enchanted at once depends on the grand total of lapis required and the desired amount of arrows to be enchanted. Enchantment is only possible for players with an XP level of at least 30, and each time you enchant your arrows, there's a 25% chance of losing an XP level... so enchant carefully!

Grindstones can be used to remove enchantments from up to 64 arrows at a time with no loss or gain to the player. Potion tipping effects are retained.

## Installation

## Installation

As of January 1, 2027, Fletching+ supports Minecraft
26.3, 26.4, and 26.4.1 (yay!) but remains Fabric-only.

You can download the appropriate build from the
[Releases](https://github.com/julimari-c/FletchingPlus/releases) page!

| Minecraft Version | Fletching+ Version |
| --- | --- |
| 26.3 | 1.0.0 |
| 26.4 / 26.4.1 | 1.0.0+mc26.4 |

Both builds retain the same gameplay features.
Fabric Loader 0.20.1 or newer and Java 25 or newer
are required.

[Fabric API](https://modrinth.com/mod/fabric-api) is the
only dependency required to run this mod. Make sure to
install a version compatible with your Minecraft version.

Fletching+ supports singleplayer and dedicated Fabric
servers, and in multiplayer it must be installed on both
the server and every player's client.

See [DEVLOG.md](DEVLOG.md) for version-specific testing
details and compatibility limitations.

## Contributions

Please use Fletching+'s [Issues](https://github.com/julimari-c/FletchingPlus/issues) page.  When reporting a bug, please include:
- Minecraft, Fabric Loader, Fabric API and Fletching+ versions
- Other mods you have installed
- Steps to make the bug happen
- What you expected and what happened instead
- Your log or crash report (but please check it for personal information first!)

You can also use the Issues page to suggest an improvement or give feedback. I will do my best to take the time to read your ideas.

If you wish to contribute code of any kind, you can fork this repository to prepare and submit changes through a pull request. Forks can't be used to distribute builds or releases, and contributions are covered by Section 5 of the [LICENSE](LICENSE).

Also use the Issues page to ask me for permission for anything beyond what Fletching+'s license currently allows.

## Use of Artificial Intelligence

Fletching+ was made with AI assistance.

### Which model(s)?

GPT-6.2 Sol helped write and debug the Java code. It also helped revise the license and guide me toward certain decisions in that regard.

### What did JüliMari do?
I proofread the code, made necessary adjustments, and cleaned it up by hand. I also came up with the concept and features, designed the UI and icon, and made balance decisions.

For testing purposes, I reviewed the code and tested the mod in game, including on a multiplayer server and alongside 100+ other mods. I've also used community feedback.

I understand parts of the code and I'm still learning. Bug reports and suggestions are definitely welcome as I'm more of a MATLAB and C++ coder.

## License

Fletching+ is distributed under the Fletching+
Source-Available License 1.0. See [LICENSE](LICENSE)
for the terms governing use, modification, and distribution.

## Development

See [DEVLOG.md](DEVLOG.md) for development history.

## Quick Compatibility List

- **JEI:** Compatible.
- **Archers (RPG Series):** Compatible.
- **Bows Are Better:** Compatible with minor enchantment conflicts.
- **Arrow+:** Compatible; custom ammunition integration unsupported.
- **Archery Revamped:** Incompatible.

Feel free to check [DEVLOG.md](DEVLOG.md) if you would like to see how I conducted compatibility tests for each mod. Visit [Issues](https://github.com/julimari-c/FletchingPlus/issues) to request further testing or if you really want Fletching+ to be compatible with an incompatible mod!

*The following compatibility results are based on testing
conducted on Minecraft 26.3. These third-party mod
combinations have not yet been independently retested
on Minecraft 26.4 or 26.4.1.*