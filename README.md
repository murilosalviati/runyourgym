# Champion Gym

You beat the league. Now run your own gym.

Champion Gym is a NeoForge mod for Cobblemon that works with
[Radical Cobblemon Trainers](https://modrinth.com/mod/rctmod): once you are a champion, place a
**Gym Board** in your gym, pick a badge, open the doors, and challengers will walk in to take it.

> Early version (1.0). See [Tested and untested](#tested-and-untested).

## Requirements

| Dependency | Version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.x |
| [Cobblemon](https://modrinth.com/mod/cobblemon) | 1.8 or newer |
| [Radical Cobblemon Trainers](https://modrinth.com/mod/rctmod) | 0.19 or newer |
| [RCT API](https://modrinth.com/mod/rctapi) | 0.16 or newer |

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

Badges 1 to 8 make you a gym leader. Choose **Champion** to be challenged as the champion, at level 100.

| Badge | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | Champion |
|---|---|---|---|---|---|---|---|---|---|
| Level | 15 | 25 | 35 | 45 | 55 | 65 | 75 | 85 | 100 |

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
  | 6 | 10% | 15% | 25% | 30% | 20% |
  | 7 | 5% | 10% | 20% | 35% | 30% |
  | 8 | | 5% | 15% | 35% | 45% |
  | Champion | | | 2% | 8% | 90% |

- They appear 40 to 64 blocks away, walk to the board, open doors, and cross deep water by boat.
- After the battle, or after waiting 5 minutes for you, they walk back and leave.
  The next one comes 30 to 120 seconds later.
- They are spawned by this mod, so trainer repel items do not keep them away.

**Your gym needs a way in.** If a challenger cannot reach the board, you are told so.

## Settings

*Mods → Champion Gym → Config*

- **Portuguese**: the mod is in English by default, whatever the game language. Turn this on for Portuguese.
- **Badge 1–8 levels** (1 to 99) and **Champion level** (1 to 100). No badge goes above the champion level.

The settings belong to the installation (`config/championgym-common.toml`), not to each player.

## Known limitations

- Designed and played in singleplayer. Multiplayer and dedicated servers are untested.
- Boats go in a straight line. An obstacle in the water or a tall shore can leave a challenger stuck;
  it gives up after a few minutes.
- No ladders, climbing or block breaking.
- A challenger in an unloaded chunk when the gym closes stays in the world, idle.
- With Legendary Monuments 8.2 installed, winning a trainer battle can crash the game because of that
  mod's `battle_victory` scripts. This is not specific to Champion Gym.

## Tested and untested

Tried in game: the board screen, challengers arriving and walking away, and the boat crossing.
Not yet tried in game: the challenger name, the language option and the configurable levels.

## Building

You need a Prism Launcher instance with NeoForge 1.21.1, Cobblemon, Kotlin for Forge, RCT and RCT API,
launched at least once.

```sh
MINECRAFT_DIR=/path/to/instance/minecraft sh build.sh
```

Libraries and the JDK are taken from `~/.local/share/PrismLauncher` or the Flatpak location; set
`PRISM_DIR` for another one. The script runs a small self-check and writes `build/championgym-1.0.jar`.
Copy it into the instance's `mods` folder.

## License

[MIT](LICENSE). Not affiliated with Cobblemon, Radical Cobblemon Trainers or their authors.
