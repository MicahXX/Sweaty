All your PvP mods in one, rebuilt and improved, with one settings menu and live previews. Client-side only, servers don't need it. It doesn't aim, click or move for you.

## Features

| Feature | What it does |
|---|---|
| **Shield status** | Shields turn red when an axe disables them and go over yellow back to green, yours and everyone else's |
| **Fight recap** | Damage, hits, totems and health left after a fight, for you and your opponent * |
| **Totem pops** | How many totems a player popped, right in their name tag. Can also warn you when there's none in your hand * |
| **Damage numbers** | What you deal and take * |
| **Crosshair** | 16 shapes in any color and size, or **draw your own**. Changes color when your hit would reach |
| **Hitboxes** | Your own colors and line width with `F3 + B`, red when the target is in reach |
| **HUDs** | Armor, arrows, potions and any items you choose, drag them anywhere |
| **Effect timers** | Time and level right on the effect icons |
| **Food info** | Saturation, and what the food in your hand gives you |
| **Less clutter** | Smaller shield and totem, lower fire, fewer particles and explosions |

\* Off by default, turn it on under **Fights**.

## Presets

| Preset | What you get |
|---|---|
| **Popular** | The default |
| **Creator's choice** | Very low fire, small shield and totem, crosshair shows when your hit is charged |
| **Minimal** | No HUDs, small shield, dot crosshair |
| **Everything** | Every HUD, damage numbers and the fight recap |
| **Custom** | Your own, save as many as you want |

Choose what you play, like Sword, Crystal, Mace or UHC, and you only see the HUDs you need for it.

## Good to know

- Open the settings with the **SCL** button on the title and pause screens or through **Mod Menu**.
- If another mod already does something, Sweaty leaves it to that mod. You can change this under **Presets**.
- With [HQTiers](https://modrinth.com/mod/hqtiers), the fight recap also shows your opponent's tier.
- Other players' shields are timed from the break sound, 5 seconds like a normal axe hit.
- Some servers hide other players' health, so the damage you deal can't be shown there.

## For servers

Server owners can turn features off for their players with the [WalksyLibControl](https://modrinth.com/plugin/walksylibcontrol) plugin. Servers that already block other players' shields in Shield Statuses with it block them here too.

```
/wlcontrol disable sweaty other-player-shields
```

| Feature | Turns off |
|---|---|
| `other-player-shields` | Shield colors of other players |
| `reach-indicator` | Crosshair and hitbox color when your hit would reach |
| `hitboxes` | Better hitboxes, the normal `F3 + B` ones stay |
| `damage-numbers` | The damage you deal |
| `fight-recap` | The fight recap |
| `enemy-totem-pops` | Your opponent's totem pops |

Leave the feature out to turn off all six.

## Requirements

<a href="https://modrinth.com/mod/fabric-api"><img src="https://img.shields.io/badge/Fabric_API-242424?style=for-the-badge&logo=modrinth&logoColor=E5B95C" alt="Fabric API"></a>
<a href="https://github.com/MicahXX/SoloConfigLib"><img src="https://img.shields.io/badge/SCL-242424?style=for-the-badge&logo=github&logoColor=E5B95C" alt="SCL"></a>

NeoForge doesn't need Fabric API.

Optional: <a href="https://modrinth.com/mod/modmenu"><img src="https://img.shields.io/badge/Mod_Menu-242424?style=for-the-badge&logo=modrinth&logoColor=E5B95C" alt="Mod Menu"></a>

## Credits

Sweaty is written from scratch, but these mods had the ideas first. Check them out:

| Mod | By | Idea |
|---|---|---|
| [Shield Statuses](https://modrinth.com/mod/shield-statuses) | Walksy | Shield colors |
| [Status Effect Timer](https://modrinth.com/mod/statuseffecttimer) | magicus | Effect timers |
| [AppleSkin](https://modrinth.com/mod/appleskin) | squeek502 | Food info |
| [uku's Armor HUD](https://modrinth.com/mod/ukus-armor-hud) | uku, original by BerdinskiyBear | Armor in hotbar slots |
| [Dynamic Crosshair](https://modrinth.com/mod/dynamiccrosshair) | Crendgrim | Crosshair that reacts to your target |
| [Combat Hitboxes](https://modrinth.com/mod/combat-hitboxes) | sootysplash | Hitbox colors |

Developed by [micahcode](https://github.com/MicahXX). You are free to include this mod in any modpack.
