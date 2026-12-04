# TripKick

Minecraft Java Edition **26.1.2** multiplayer mod: a held-key trip/kick mechanic with a synchronized ragdoll state.

## Gameplay specification

- Hold **K** (default keybind) to extend a leg.
- A player crossing the active trip lane from the front is tripped and enters ragdoll.
- Ragdoll landing can cause damage.
- Recovery requires one uninterrupted second without a blocking collision; every blocking collision resets the timer.
- Ragdoll can coexist with elytra flight.
- Hotbar switching and inventory access remain available while ragdolled.
- Taking damage while the inventory is open closes it.
- A kick from behind launches the target forward and triggers the same ragdoll state.

## Platform targets

| Platform | Plan |
| --- | --- |
| Fabric 26.1.2 | Primary client + server mod |
| NeoForge 26.1.2 | Primary client + server mod |
| Forge | Investigate separate implementation; not promised yet |
| Paper / compatible forks | Investigate server plugin plus required client mod; not promised yet |

The Fabric and NeoForge builds share gameplay rules through Architectury. Paper cannot provide client-side articulated ragdoll visuals on its own, so any Paper support must use a companion client mod and an explicit network protocol.

## Architecture

- `common`: shared gameplay rules, state machine, configuration and protocol.
- `fabric`: Fabric entrypoints and client integration.
- `neoforge`: NeoForge entrypoints and client integration.
- Server-side hit detection, state transitions, impulses, collision timing and damage remain authoritative.

## Build requirements

- JDK 25
- Minecraft 26.1.2
- Architectury Loom / Architectury API toolchain pinned in Gradle files

Build all configured loaders:

```bash
./gradlew build
```

Run development clients:

```bash
./gradlew :fabric:runClient
./gradlew :neoforge:runClient
```

## Status

The repository now contains the shared gameplay rules, Fabric/NeoForge entrypoints, a configurable K keybind, client-to-server held-input synchronization, server-side trip/rear-kick detection, cooldowns and ragdoll-state replication. The actual articulated ragdoll renderer, full damage integration, inventory-close-on-damage behavior and loader runtime tests are still under development.

See [docs/ROADMAP.md](docs/ROADMAP.md), [docs/PROTOCOL.md](docs/PROTOCOL.md), and [docs/COMPATIBILITY.md](docs/COMPATIBILITY.md).
