---
title: "Goblin Tunneler"
sidebar_position: 6
---

**Goblin Tunnelers** are the miners of the [Goblins](goblins.md) tribe. If a player stays in one place for too long, a tunneler digs a ladder-lined shaft and tunnel straight to them.

## Spawning

Goblin Tunnelers do not spawn naturally currently. One lives in the Bore room (the diggers' camp) of each [Goblin Warren](../../structures/goblin-warren.md), together with 1-2 [Goblin Broods](goblin-brood.md).

## Drops

Goblin Tunnelers use the same `entities/goblin` loot table as the [Goblin Brood](goblin-brood.md), and can drop their Stone Pickaxe.

## Behavior

Goblin Tunnelers have *20*⁽¹⁾ health, deal *3*⁽¹⁾ damage and carry a Stone Pickaxe. Their follow range is 64 blocks.

### Digging

When a tunneler's target player stands still on the same block for 3 seconds, the tunneler plans a route toward them and starts digging:

* It digs down or up through a shaft and places ladders so it, and the goblins behind it, can climb.
* It then digs a horizontal tunnel to the player's position.
* Each block takes *30*⁽¹⁾ ticks per point of block hardness to break. Unbreakable blocks (such as bedrock) stop it.
* It starts with 2 torches and places one after 17 blocks and another after 34 blocks.

A tunneler digs at most 100 blocks and only ever digs one tunnel. Once a route is planned it finishes it, even if the player moves away. Hitting a tunneler makes it fight back instead of starting a new tunnel.

The config can limit tunnelers to blocks below a given harvest level and set per-block break times⁽¹⁾.

### Goblin Commanding

*Main page: [Goblin Commanding](../../mechanics/goblin-commanding.md)*

Goblin Tunnelers can be swayed with a [Goblin Totem](../../unique-loot/goblin-totem.md) like other common goblins.

## History

| Version | Changes |
| :--- | :--- |
| **1.1.0** | Added Goblin Tunnelers. |

## Related Pages

* [Goblins](goblins.md)
* [Goblin Sapper](goblin-sapper.md)
* [Goblin Warren](../../structures/goblin-warren.md)

1. ↑ Features and stats are configurable.
