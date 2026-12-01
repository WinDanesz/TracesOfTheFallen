---
title: "Goblin Engineer"
sidebar_position: 7
sidebar_image: "https://github.com/user-attachments/assets/ff5386e8-3678-4fb2-8323-cb171d7f699a"
---

**Goblin Engineers** are the demolition specialists of the [Goblins](goblins.md) tribe and among its most dangerous members. They carry unlit [Wrought Bombs](../../blocks/wrought-bomb.md) to breach walls, throw [Fetid Daggers](../../equipment/fetid-dagger.md), fight with a Stone Sword, and can be temporarily allied using a [Goblin Totem](../../unique-loot/goblin-totem.md).

## Spawning

Goblin Engineers do not spawn naturally. One lives in the *Works* room of each [Goblin Warren](../../structures/goblin-warren.md), together with 1–2 [Goblin Sappers](goblin-sapper.md).

## Drops

When killed, Goblin Engineers drop common goblin items (from `entities/goblin`) and have a chance to drop their equipped Stone Sword and remaining [Fetid Daggers](../../equipment/fetid-dagger.md). If killed while carrying an unlit [Wrought Bomb](../../blocks/wrought-bomb.md), the bomb drops as an item.

<details>
<summary>Click to view full generic goblin loot table</summary>

<br>

Rolls **1–2** times per kill. Each level of **Looting** adds **0–1** extra item per roll.

| Item | Quantity | Weight | Notes |
| :--- | :--- | :--- | :--- |
| Stick | 0–3 | 25 | |
| Feather | 0–2 | 20 | |
| Iron Nugget | 1–4 | 18 | |
| Raw Chicken | 1–2 | 15 | |
| Raw Rabbit | 0–2 | 12 | |
| Leather | 0–2 | 12 | |
| Fermented Spider Eye | 0–1 | 8 | |
| Flint and Steel | 1 | 5 | 25%–75% durability |
| Rabbit Hide | 0–1 | 3 | |

</details>

## Behavior

Goblin Engineers have *20*⁽¹⁾ health and deal *3*⁽¹⁾ damage. They spawn carrying an unlit [Wrought Bomb](../../blocks/wrought-bomb.md) on their backs, with a Stone Sword in their mainhand and *4* [Fetid Daggers](../../equipment/fetid-dagger.md) in their offhand (hidden while carrying a bomb). While carrying a bomb, their follow range expands to *45*⁽¹⁾ blocks (reverting to *32* blocks once it is gone).

* **Wall Breaching:** When its target player cannot easily be reached on foot, the engineer looks for a wall to blow open. It either walks to a nearby unarmed [Goblin Brood](goblin-brood.md), hands it the bomb and points at the wall, lighting the fuse after 3 seconds while the brood plants it, or plants and ignites the bomb itself and retreats. An engineer stops breaching once it is at half health.
* **Dropping & Ranged Attacks:** If a target within *8* blocks becomes directly reachable on foot, the engineer sets its bomb down unlit. Once it no longer carries a bomb, it throws its Fetid Daggers at visible targets between *3* and *16* blocks away every *1.5–2.5* seconds, each poisoning on hit, before engaging in melee with its Stone Sword.
* **Low-Health Escape:** Below 30% health, the engineer drops its bomb or seeks out an unlit Wrought Bomb nearby, ignites its fuse as a parting trap, and flees.

Like other goblins, they climb ladders, ride [Minecrawlers](../minecrawler.md), and flee from lit Wrought Bombs. They do not pick up loose items off the ground, and can be temporarily allied using a [Goblin Totem](../../unique-loot/goblin-totem.md) (see [Goblin Commanding](../../mechanics/goblin-commanding.md)).

## Lore

<details>
<summary>Click to expand Goblin Engineer Lore</summary>

<br>

*Note: While this lore applies to Traces of the Fallen, it is based primarily on Rebirth of the Night's (RotN) lore.*

> <span style="font-family: Georgia, 'Times New Roman', serif;"><em>Goblin Engineers are clever craftspeople and demolitionists who maintain the tribe's unstable explosives and breach fortified defenses. Often rising from well-fed jorgoblins whose sharper senses and intellect suit delicate bomb work, they direct younger broods on the battlefield while keeping volatile charges ready for emergencies.</em></span>

</details>

## History

| Version | Changes |
| :--- | :--- |
| **1.1.0** | Added Goblin Engineers. |

## Related Pages

* [Goblins](goblins.md)
* [Wrought Bomb](../../blocks/wrought-bomb.md)
* [Fetid Dagger](../../equipment/fetid-dagger.md)
* [Goblin Brood](goblin-brood.md)
* [Goblin Warren](../../structures/goblin-warren.md)

1. ↑ Features and stats are configurable.
