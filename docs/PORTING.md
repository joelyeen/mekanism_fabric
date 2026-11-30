# Porting notes

How the Fabric port of Mekanism is put together and how to work on it.

## Layout

| Path | What it is |
|---|---|
| `ported/java` | **Generated** Java source: upstream Mekanism (`api` and `main` modules) with NeoForge imports rewritten and a few literal patches applied. Committed so the project builds without Python. Do not edit by hand. |
| `src/main/java/io/github/joelyeen/mekanismfabric` | Hand written Fabric glue: the entrypoints, mixins, the client rendering glue and the **compat layer** (`compat/**`) that mimics the NeoForge APIs Mekanism uses (event buses, deferred registers, capabilities, transfer and transactions, data maps, fluid types, config specs, networking, ...). |
| `src/main/resources` | Converted upstream assets and data, plus the Fabric metadata, mixin config and access widener. |
| `tools/port.py` | Generates `ported/java` from an upstream checkout. |
| `tools/rewrites.json` | Import rewrite rules, literal `patches` (file / find / replace / why) and file `excludes` used by `port.py`. |
| `tools/overrides/java` | Whole files that replace the upstream version of a class. |
| `tools/sync-resources.sh`, `convert-*.py` | Copy and convert upstream resources (blockstates, item definitions, models, connected textures, data). |
| `tools/at/` | Notes about the access widener. |

## Regenerating the Java source

```
python3 -I tools/port.py --upstream /path/to/Mekanism/checkout --out ported/java
```

`/path/to/Mekanism/checkout` is the `mekanism` folder of upstream's `26.3` branch (the one containing `src/api` and `src/main`). A summary of the NeoForge classes that
are still imported is written to `build/port-report.md` (not committed). Always change `rewrites.json` or `tools/overrides`, then regenerate; never edit `ported/java`.

Resources are regenerated with `tools/sync-resources.sh <upstream checkout>`.

## Compat layer

`compat/**` is a small NeoForge-shaped API on top of Fabric:

- **Events**: `NeoForge.EVENT_BUS`, `@SubscribeEvent` and mod buses; `EventBridge` and friends forward Fabric callbacks into them.
- **Registration**: `DeferredRegister` / `DeferredHolder` register to vanilla registries on the shared mod bus (`CompatBootstrap`).
- **Capabilities**: block, item and entity capabilities and `BlockCapabilityCache` (the cache never caches: every query reads the current state).
- **Transfer**: transactions, resource handlers for items, fluids, energy and Mekanism chemicals.
- **Config**: `ModConfigSpec`, a TOML reader/writer (`ConfigManager`), config files under `config/Mekanism`.
- **Network**: payload registration and `PacketDistributor` on top of the Fabric networking API.
- **Client**: GUI, model and rendering glue (OBJ models, connected textures in `ctm/`, transmitter contents rendering, armor models).

Vanilla classes get the NeoForge extension methods through Loom `injected_interfaces` (declared in `fabric.mod.json`). Loom only injects them at **compile time**, so every
injected interface has a matching `*ExtensionsMixin` in `mixin/` that implements it at runtime. When you add an injected interface, add the mixin too.

## Addon mods (Mekanism Generators and others)

The base exposes three hooks:

- `mekanism_addon` (custom Fabric entrypoint key, a `Runnable`): `Mekanism.onInitialize` calls `Mekanism.runAddons("mekanism_addon")` after Mekanism has been constructed and before
  registration is fired, so the addon's registers join the single shared mod bus.
- `mekanism_addon_client` (same type): called before the client bootstrap.
- `"custom": {"mekanism:scan": true}` in an addon's `fabric.mod.json`: the addon is scanned for Mekanism's annotations (`@SyncableX`, `@ComputerMethod`, ...).

Fabric does not guarantee that an addon's regular `main` entrypoint runs after the base mod's, so an addon must not rely on that order.
Addon connected textures are registered with `CtmConnections.registerAddonGroups(...)` and a `ctm_specs.json` in the addon's own asset namespace.

The base mod must never list ids of addons (for example in item definitions): an unknown registry key makes the whole item definition fail to load.

## Diagnostics

`compat/Diag.java` writes rate limited `[mekanism-diag]` lines to the log. It is only active in a development environment or with `-Dmekanism.diag=true`.

## Known limits

- Isotopic Centrifuge does not yet convert uranium hexafluoride into fissile fuel.
- QIO frequencies and Robits are tied to the player UUID. A dev client that gets a new random name per launch loses ownership.
- Not implemented: recipe viewer integrations (JEI/EMI), holiday variants, QIO per-slot and lit models, `RenderArmEvent`, dedicated-server recipe sync,
  item entity fluid motion.
- About 30 NeoForge events are never posted by the compat layer.
