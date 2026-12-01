---
title: "Goblin Sapper"
sidebar_position: 8
---

**Goblin Sappers** are the builders of the [Goblins](goblins.md) tribe. When a player is out of reach on foot, a sapper builds a walkable bridge of [Salvaged Scaffold](../../blocks/salvaged-scaffold.md) so other mobs can reach them.

## Spawning

Goblin Sappers do not spawn naturally. 1-2 of them live in the Works room of each [Goblin Warren](../../structures/goblin-warren.md), alongside a [Goblin Engineer](goblin-engineer.md).

## Drops

Goblin Sappers use the same `entities/goblin` loot table as the [Goblin Brood](goblin-brood.md), and can drop their Iron Pickaxe or Salvaged Scaffolds.

## Behavior

Goblin Sappers have *20*⁽¹⁾ health, deal *3*⁽¹⁾ damage and move slowly (`0.15` movement speed). They carry an Iron Pickaxe and a stack of 64 [Salvaged Scaffolds](../../blocks/salvaged-scaffold.md), and their follow range is 64 blocks.

### Building

A sapper starts building when its target player has stood still for 3 seconds and:

* there is no direct walking path to the player, and
* the sapper cannot walk any closer on the ground.

It then plans a path of scaffolds (up to 112 steps, with detours of up to 24 blocks) and places them one by one. Salvaged Scaffolds can be climbed like ladders, so they work as stairs and towers too. A sapper places at most 128 scaffolds in its life. Hitting a sapper makes it fight back instead of building.

### Goblin Commanding

*Main page: [Goblin Commanding](../../mechanics/goblin-commanding.md)*

Goblin Sappers can be swayed with a [Goblin Totem](../../unique-loot/goblin-totem.md) like other common goblins.

## History

| Version | Changes |
| :--- | :--- |
| **1.1.0** | Added Goblin Sappers. |

## Related Pages

* [Goblins](goblins.md)
* [Salvaged Scaffold](../../blocks/salvaged-scaffold.md)
* [Goblin Tunneler](goblin-tunneler.md)
* [Goblin Warren](../../structures/goblin-warren.md)

1. ↑ Features and stats are configurable.
