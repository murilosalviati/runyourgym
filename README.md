# Run Your Gym

You beat the league. Now run your own gym.

Run Your Gym is a NeoForge and Fabric mod for Cobblemon that works with
[Radical Cobblemon Trainers](https://modrinth.com/mod/rctmod): once you are a champion, place a
**Gym Board** in your gym, pick a badge, open the doors, and challengers will walk in to take it.

> Early version (1.0). See [Tested and untested](#tested-and-untested).

## Requirements

| Dependency | Version |
|---|---|
| Minecraft | 1.21.1 |
| Loader | NeoForge 21.1.x, or Fabric Loader with Fabric API and Fabric Language Kotlin |
| [Cobblemon](https://modrinth.com/mod/cobblemon) | 1.8 or newer |
| [Radical Cobblemon Trainers](https://modrinth.com/mod/rctmod) | 0.19 or newer |
| [RCT API](https://modrinth.com/mod/rctapi) | 0.16 or newer |
| [Forge Config API Port](https://modrinth.com/mod/forge-config-api-port) | Fabric only (RCT needs it too) |

## How to play

1. **Become champion** by completing any RCT series.
2. **Craft the Gym Board**: a champion's trophy, so it is not cheap.

   ```
   Gold block   Diamond block  Gold block
   Gold block   Trainer Card   Gold block
   Obsidian     Obsidian       Obsidian
   ```
3. **Place it** in your gym and right-click. The first champion to use a board owns it.
4. **Pick a badge**, then press *Open gym*. Badges are locked while the gym is open.
5. **Stay within 64 blocks.** When a challenger reaches the board you get a message; right-click them to battle.

The board keeps count of your defenses and losses.

## Badges and levels

| Badge | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 |
|---|---|---|---|---|---|---|---|---|
| Level | 15 | 25 | 35 | 45 | 55 | 65 | 75 | 85 |

Every Pokémon on both sides battles at the badge level, lower ones included. This happens on
battle copies: your real party keeps its levels. Bag items are not allowed.

## Challengers

- Teams come from RCT's regular single-battle trainers whose level is closest to your badge.
  Gym leaders and rivals are left out.
- Each one rolls an AI, shown as stars. The higher the badge, the better the odds of a strong one:

  | Stars | AI |
  |---|---|
  | ★ | random moves (Cobblemon) |
  | ★★ to ★★★★ | Cobblemon's Strong AI, skill 1, 3 and 5 |
  | ★★★★★ | RCT API's AI |

  | Badge | ★ | ★★ | ★★★ | ★★★★ | ★★★★★ |
  |---|---|---|---|---|---|
  | 1 | 70% | 30% | | | |
  | 2 | 55% | 30% | 15% | | |
  | 3 | 40% | 30% | 20% | 10% | |
  | 4 | 25% | 25% | 25% | 15% | 10% |
  | 5 | 15% | 20% | 30% | 20% | 15% |
  | 6 | | 20% | 30% | 30% | 20% |
  | 7 | | 10% | 25% | 35% | 30% |
  | 8 | | 5% | 15% | 35% | 45% |

- Each is called *Challenger* plus a random name, matching the trainer's gender (from its RCT class or
  name). A board does not repeat a name until all of that gender have come.
- After the battle they say something: 30 lines for winning and 30 for losing in each of three badge ranges
  (1–3, 4–6, 7–8).
- They appear 40 to 64 blocks away, walk to the board, open doors, and cross deep water by boat.
- After the battle, or after waiting 5 minutes for you, they walk back and leave.
  The next one comes 30 to 120 seconds later.
- They are spawned by this mod, so trainer repel items do not keep them away.

**Your gym needs a way in.** If a challenger cannot reach the board, you are told so.

## Settings

*Mods → Run Your Gym → Config* (on Fabric, install [Mod Menu](https://modrinth.com/mod/modmenu) to get the button)

- **Portuguese**: the mod is in English by default, whatever the game language. Turn this on for Portuguese.
- **Badge 1–8 levels**: any value from 1 to 100.

The settings belong to the installation (`config/runyourgym-common.toml`), not to each player.

## Known limitations

- Designed and played in singleplayer. Multiplayer and dedicated servers are untested.
- Boats go in a straight line. An obstacle in the water or a tall shore can leave a challenger stuck;
  it gives up after a few minutes.
- No ladders, climbing or block breaking.
- A challenger in an unloaded chunk when the gym closes stays in the world, idle.
- With Legendary Monuments 8.2 installed, winning a trainer battle can crash the game because of that
  mod's `battle_victory` scripts. This is not specific to Run Your Gym.

## Tested and untested

Tried in game on NeoForge: the board screen, challengers arriving and walking away, and the boat crossing.
The Fabric build loads on a Fabric server but has not been played yet.
Not yet tried in game: the challenger name, the language option and the configurable levels.

## Building

Shared code is in `common/`; `neoforge/` and `fabric/` hold what is specific to each loader.

**NeoForge** needs a Prism Launcher instance with NeoForge 1.21.1, Cobblemon, Kotlin for Forge, RCT and
RCT API, launched at least once:

```sh
MINECRAFT_DIR=/path/to/instance/minecraft sh build.sh
```

Libraries and the JDK are taken from `~/.local/share/PrismLauncher` or the Flatpak location; set
`PRISM_DIR` for another one. The output is `build/runyourgym-1.0.jar`.

**Fabric** needs only a JDK 21 (dependencies are downloaded):

```sh
cd fabric && ./gradlew build
```

The output is `fabric/build/libs/runyourgym-fabric-1.0.jar`. `./gradlew runServer` does not work: part
of Cobblemon's Kotlin metadata is not remapped in the development environment. Test with the built jar.

## License

[MIT](LICENSE). Not affiliated with Cobblemon, Radical Cobblemon Trainers or their authors.
