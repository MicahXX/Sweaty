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
| **HUDs** | Armor, arrows, potions and any items you choose, drag them anywhere. A sound when your armor gets low |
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

Sweaty is not a fork. All of its code and pictures are made from scratch, and no code is copied from the mods below. They had the ideas first, and all of them are open source:

| Mod | By | License | What Sweaty does differently |
|---|---|---|---|
| [Shield Statuses](https://modrinth.com/mod/shield-statuses) | Walksy | MIT | Shields go from red over yellow back to green instead of only red, with color strength, banner shields and a countdown for your own |
| [Status Effect Timer](https://modrinth.com/mod/statuseffecttimer) | magicus | LGPL-3.0 | Time and level inside the icon, a warning color when an effect runs out, and works with NoRisk Client |
| [AppleSkin](https://modrinth.com/mod/appleskin) | squeek502 | Unlicense | Only a small part of it: saturation, and what the food in your hand gives |
| [uku's Armor HUD](https://modrinth.com/mod/ukus-armor-hud) | uku, original by BerdinskiyBear | MIT | Durability as amount, percent or bar, a pulsing warning, can be moved, plus HUDs for arrows, potions and items |
| [Dynamic Crosshair](https://modrinth.com/mod/dynamiccrosshair) | Crendgrim | LGPL-3.0 | 16 shapes, any color and size, draw your own, and a color and shape when your hit would reach |
| [Combat Hitboxes](https://modrinth.com/mod/combat-hitboxes) | sootysplash | Apache-2.0 | Own colors and line width, and red when the target is in reach |

The low armor sound is from [Durability Viewer](https://modrinth.com/mod/durabilityviewer) by Guntram Blohm (MIT), the same one uku's Armor HUD uses.

Not in any of them: presets, one settings menu for everything, the fight recap, totem pops in the name tag, damage numbers, smaller shield and totem, lower fire, and switches for servers.

Developed by [micahcode](https://github.com/MicahXX). You are free to include this mod in any modpack.
