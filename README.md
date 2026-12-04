# TripKick

A Minecraft Java Edition 26.1 multiplayer mod for player trip and kick interactions.

## Core gameplay

- Hold **K** (default keybind) to extend a leg.
- A player entering the active trip zone from the front is tripped.
- A kick from behind launches the target forward and triggers the same ragdoll state.
- Ragdoll recovery requires one uninterrupted second without a blocking collision; each collision resets the timer.
- Ragdoll can coexist with elytra flight.
- Hotbar switching and inventory access remain available while ragdolled.
- Taking damage while the inventory is open closes it.
- Ragdoll fall damage is tracked separately and suppressed while elytra flight is active.

## Development

The initial target is Minecraft Java Edition 26.1. The repository will separate shared gameplay logic from platform adapters. Loader and server compatibility will be declared only after the corresponding builds and multiplayer tests pass.

See [docs/ROADMAP.md](docs/ROADMAP.md) and [docs/PROTOCOL.md](docs/PROTOCOL.md).
