# Mekanism (Fabric Port)

An unofficial port of [Mekanism](https://github.com/mekanism/Mekanism) (26.3 branch) to the Fabric mod loader. Mekanism Generators is a separate mod project, see below.

- Minecraft: 26.3
- Java: 25
- Fabric Loader 0.20.1, Fabric API 0.167.0+26.3, Loom 1.19.4, Gradle 9.8.2
- Mod ID: `mekanism`
- Mekanism Generators is a separate mod project, `mekanism_generators_fabric_26_3` (mod id `mekanismgenerators`). It requires this jar in its `libs/` folder
  (copy `build/libs/mekanism-<version>.jar` there) and hooks into this mod through the `mekanism_addon` / `mekanism_addon_client` entrypoints (see `docs/PORTING.md`).

## Development

```
./gradlew build       # build the mod -> build/libs/mekanism-1.0.0.jar
./gradlew runClient   # launch a dev client
```

## How the port works

Most of the Java source under `ported/java` is generated from upstream by `tools/port.py` (import rewrites, literal patches in
`tools/rewrites.json`, hand written overrides in `tools/overrides/java`). The Fabric glue, including a compat layer that mimics the
NeoForge APIs Mekanism relies on (event buses, capabilities, transfer/transactions, data maps, fluid types, ...), lives in
`src/main/java/io/github/joelyeen/mekanismfabric`. Resources are converted from upstream by `tools/sync-resources.sh`.

Do not edit `ported/java` by hand. See `docs/PORTING.md` for the full workflow, the design decisions of every round,
and `docs/event-audit.md` for NeoForge events that are not posted yet.

Regenerate after changing patches/overrides:

```
python3 -I tools/port.py --upstream /path/to/Mekanism --out ported/java --report docs/gap-report.md
```

## Status

Playtested in the dev client: machines, GUIs, upgrades, energy cubes, tanks, buckets and fluids, MekaSuit/free runners/jetpack/scuba
armor models, Robit, flamethrower, laser, most transmitters (pipes, tubes, cables, transporters), multiblock connected textures,
Modification Station.

Mekanism Generators (heat, solar, wind, bio and gas burning generators, industrial turbine, fission and fusion reactors, MekaSuit solar helmet and geothermal leggings
modules) is in the separate Generators project. It builds and runs in the dev client; see its README for what is still unverified.

## Known issues / not done

- Isotopic Centrifuge does not convert UF6 into fissile fuel (recipe cache / chemical lookup, under investigation).
- QIO frequencies and Robits belong to a player UUID; dev clients that get a new random name per launch lose ownership.
- Not implemented: recipe viewer integrations (JEI/EMI), holiday variants, QIO per-slot and lit models, `RenderArmEvent`,
  dedicated-server recipe sync, item entity fluid motion.

## License and credits

This project is released under the MIT License (see `LICENSE`).
Mekanism is created by Aidan C. Brady and the Mekanism contributors. Code ported from
Mekanism remains under its original MIT license; see `NOTICE.md`.
