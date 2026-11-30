# Porting workflow

Upstream Mekanism (NeoForge, 26.3 branch) is **not** copied into this repo by hand. Instead:

1. `tools/port.py` copies upstream sources into `build/ported/java` and rewrites NeoForge imports to the
   compat layer (`io.github.joelyeen.mekanismfabric.compat.*`), as listed in `tools/rewrites.json`.
2. `docs/gap-report.md` lists every NeoForge class still imported, ranked. That list is the work queue for the
   compat layer: implement the top entries, add them to `tools/rewrites.json`, re-run, repeat.
3. When enough of the compat layer exists, add `build/ported/java` as a source set in `build.gradle` and start
   fixing compile errors module by module.

```
python tools/port.py --upstream /path/to/Mekanism          # writes build/ported/java + docs/gap-report.md
python tools/port.py --upstream /path/to/Mekanism --report-only
```

Upstream layout expected: `src/api/java` (the `mekanism.api` package) and `src/main/java` (`mekanism.common`, and
`mekanism.client` once ported). Use `--src <dir>` (repeatable) for any other source root.

## Compat layer status

| Area | Status |
|---|---|
| Event bus (`IEventBus`, `@SubscribeEvent`, priorities, `NeoForge.EVENT_BUS`) | written, not yet compiled |
| Registration (`DeferredRegister`, `DeferredHolder`, `RegisterEvent`, registration order) | written, not yet compiled |
| Transactions (`Transaction`, `TransactionContext`, `SnapshotJournal`, `RootCommitJournal`) | done, covered by `tools/TransactionSmokeTest.java` (27 checks passing) |
| Generic transfer core (`Resource`, `RegisteredResource`, `ResourceStack`, `ResourceHandler`, `ResourceHandlerUtil`, `TransferPreconditions`) | done; all but `RegisteredResource` covered by `tools/TransferSmokeTest.java` (26 checks passing) |
| `EnergyHandler`, `EnergyHandlerUtil` | done |
| `ItemResource`, `FluidResource` | written against the real 26.3 signatures from `api-dump.txt`; not yet compiled |
| Capabilities (`BlockCapability`, `ItemCapability`, `EntityCapability`, providers, `RegisterCapabilitiesEvent`, `BlockCapabilityCache`) | written, not yet compiled. Queries work; caches do not cache; automatic invalidation on block change is not wired yet |
| Injected `Level`/`BlockEntity`/`Entity` methods (`getCapability`, `invalidateCapabilities`) | written via Loom injected interfaces plus mixins, not yet tested in game |
| `ItemAccess` (stack, handler index, player slot/hand/cursor, infinite) and `compat.capabilities.Capabilities` (`Energy`/`Fluid`/`Item` x `BLOCK`/`ITEM`/`ENTITY`) | written, not yet compiled. `forStack` edits the stack in place; partial exchanges only work on whole stacks there |
| `FluidStack`, `FluidStackTemplate`, `FluidInstance`, `FluidType`, `FluidTypes`, `SoundActions`, plus `Fluid.getFluidType()` via injected interface | written, not yet compiled. Fluids without a registered type get a default one; `BaseFlowingFluid`, the fluid type registry and render properties are not done |
| `PlayerInventoryWrapper`, `LivingEntityEquipmentWrapper`, `ItemUtil`, `Lazy`, `TriPredicate`, `TranslatableEnum`, `ValueIOSerializable` | written, not yet compiled. `PlayerInventoryWrapper.drop` does not record the thrower |
| Networking: `IPayloadContext`, `IPayloadHandler`, `PayloadRegistrar`, `RegisterPayloadHandlersEvent`, `PacketDistributor`, `ClientPacketDistributor`, `ServerLifecycleHooks` (on Fabric networking API; client receivers attach from `MekanismClient` via `ClientPayloads.registerAll()`) | written, not yet compiled. Not done: configuration tasks (`RegisterConfigurationTasksEvent`), `ConnectionType` in `RegistryFriendlyByteBuf`, instanced payload codecs |
| Config: `ModConfigSpec` (builder, typed values), `ModConfig`, `ModConfigEvent`, `ModContainer`, `FMLPaths`, own TOML reader/writer (`ConfigManager`) | written, not yet compiled; the TOML part is tested by `tools/TomlSmokeTest.java` (compile it together with `Toml.java`). Non-server configs load on registration; server configs load from the world's `serverconfig` folder |
| Environment and events: `FMLEnvironment`, `EffectiveSide`, `ModList`, `Dist`, server/level/player tick events, server started/stopping/stopped, `EventBridge` (Fabric callbacks to `NeoForge.EVENT_BUS`; player ticks via `PlayerTickMixin`), `@EventBusSubscriber` + `AutoSubscribers` (explicit class list instead of scanning) | written, not yet compiled. Client side level ticks are not bridged yet |
| `ItemAbility`, `ItemAbilities`, `Tags`, plus `Item.canPerformAction(ItemInstance, ItemAbility)` and `ItemStack.canPerformAction(ItemAbility)` via injected interfaces | written, not yet compiled. `BlockItemTagId.create(block, item)` is assumed from upstream usage |
| Component `Supplier` overloads (`get`, `getOrDefault`, `has`, `set`, `remove`, builders, `Item.Properties.component`) and `Holder.keyOrNull()` via injected interfaces; `ItemResource`/`FluidResource` convenience methods; `DeferredHolder.create`, `DeferredRegister.create(Registry, ns)`, `ModConfig.Type.SYNCED`, `ModConfigSpec.define(name, default, validator)` | written from the first `compilePortedJava` log, not yet compiled |
| `DeferredHolder` is now a real vanilla `Holder` (delegates to the registry's holder once registered; `Holder.Kind.REFERENCE` assumed) | written, not yet compiled |
| Client sources (`mekanism.client`, 445 files) are now part of `ported/java`; the JEI/EMI zips are not ported yet (they need the JEI/EMI jars) | the client code uses many NeoForge client APIs (models, render phases, key mappings, item decorations) that are still missing |
| `FluidUtil`, `BucketResourceHandler`, `ItemStacksResourceHandler`, `ResourceHandlerSlot`, `ItemAttributeModifierEvent`, `CommonHooks`/`EventHooks`, data maps | next (wait for the real error list from `compilePortedJava`) |

Build layout: the project no longer uses split environment source sets; client and common code share `src/main`.
| Capabilities, networking payloads, fluids, config, data maps | queued |

`DeferredHolder` does not implement vanilla `Holder` yet; call sites that need one will surface at first compile.

## Testing the pure-Java parts

The transaction layer has no Minecraft dependency, so it can be tested without launching the game:

```
B=src/main/java/io/github/joelyeen/mekanismfabric/compat/transfer
mkdir -p /tmp/txout
javac -d /tmp/txout $B/ResourceHandler.java $B/ResourceHandlerUtil.java $B/TransferPreconditions.java \
  $B/resource/Resource.java $B/resource/ResourceStack.java $B/transaction/*.java \
  tools/TransactionSmokeTest.java tools/TransferSmokeTest.java
java -cp /tmp/txout TransactionSmokeTest
java -cp /tmp/txout TransferSmokeTest
```

Semantics assumed where upstream docs were not available: a `null` transaction passed to a `ResourceHandlerUtil`
helper means "open a root transaction and commit it". Verify against NeoForge's behaviour when porting callers.


## Compiling the ported code

`ported/java` holds the current output of `tools/port.py` (regenerate it with `--out ported/java`). It is a separate Gradle source set that
`./gradlew build` does not compile. To see the real error list:

    ./gradlew compilePortedJava --continue > ported-errors.txt 2>&1

and send `ported-errors.txt`. `tools/summarize-errors.py ported-errors.txt` groups the errors by missing symbol, which is the work queue once
the NeoForge import gap is closed.

## Batch: registries / attachments
- Added `RegistryBuilder` (vanilla `MappedRegistry` added to `BuiltInRegistries.REGISTRY` on `create()`; sync flag recorded only), `NewRegistryEvent`, `NewDatapackRegistryEvent` (registrations recorded, not yet wired into Fabric dynamic registries), `NeoForgeRegistries`, `AttachmentType` (description only; storage on level/chunk/entity not wired yet).
- Still needs exact Fabric signatures: re-run `./tools/dump-api.sh` and send `api-dump.txt` (now includes DynamicRegistries, attachment API, ItemGroupEvents, CreativeModeTab$Output).

## Batch: Fabric hookups (registries, attachments, creative tabs)
- `NewDatapackRegistryEvent` forwards to `DynamicRegistries.registerSynced/register`.
- `AttachmentType.bind(id)` creates the Fabric attachment after registration; `IAttachmentHolder` (injected into Level, BlockEntity, Entity, ChunkAccess) provides `getData/setData/hasData/getExistingDataOrNull/removeData` via `AttachmentTarget`. Not yet mapped: network sync, the "only serialize if" predicate, self-serializing (`serializable(...)`) types.
- `BuildCreativeModeTabContentsEvent` is posted by `CreativeModeTabMixin` (tail of `buildContents`); Fabric's item-group module is not usable in 26.3 (intermediary-named jar).

## Batch: permissions, data maps
- `compat.permission.*`: `PermissionAPI` resolves nodes via their default resolvers (no external permission handler yet).
- `compat.datamaps.*`: types, builders, merger/remover interfaces, `DataMapStore`, `RegisterDataMapTypesEvent`, `DataMapsUpdatedEvent`; `holder.getData(type)` and `registry.getDataMap(type)` are injected. **The `data_maps/*.json` loader is not written yet**, so all lookups are empty until it exists (needs a reload listener hook, see next batch).
- `@EventBusSubscriber.value()` exists but is not enforced (AutoSubscribers uses a class list).

## Batch: small events
- Added `@Mod`, `CanIgnoreReturnValue`, `FMLCommonSetupEvent` (work runs immediately), `TagsUpdatedEvent` (not posted yet), `RegisterSpawnPlacementsEvent` (vanilla `SpawnPlacements.register`), `EntityAttributeCreationEvent` (collects into `PENDING`; Fabric hookup pending).
- Now bridged: commands (`CommandRegistrationCallback`), tags (`CommonLifecycleEvents.TAGS_LOADED`), entity attributes (`FabricDefaultAttributeRegistry`); own `FakePlayer`. Still open: data map loader (use `ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener`), `PENDING` removed.

## Batch: crafting ingredients
- `compat.crafting`: `SizedIngredient` (wraps vanilla `Ingredient`), `FluidIngredient` family (simple/compound/data-component), `SizedFluidIngredient`. Codecs only cover simple + compound fluid ingredients. Custom *item* ingredients (`DataComponentIngredient`, `CompoundIngredient`, `getCustomIngredient()`) and slot displays are not done; dump list now includes Fabric `CustomIngredient`, `SlotDisplay`, `FlowingFluid` (for `BaseFlowingFluid`).

## Batch: fluids / reload listeners
- `BaseFlowingFluid` (water-like defaults, `Properties` builder), `AddServerReloadListenersEvent` -> Fabric `ResourceLoader`.
- Still needed: LevelEvent.Load/Unload bridge, OnDatapackSyncEvent, ItemAttributeModifierEvent, data map JSON loader, custom item ingredients (Fabric `CustomIngredient`).

## Batch: item ingredients, level events
- `CompoundIngredient`, `DifferenceIngredient`, `DataComponentIngredient` are Fabric `CustomIngredient`s (registered in `CompatBootstrap`); `IIngredientExtension` injects `isSimple()`/`getValues()` into `Ingredient`. Their JSON type ids are `neoforge:*` but Fabric reads the type from a `fabric:type` field, so datapack JSON needs conversion later.
- `LevelEvent.Load/Unload` bridged from `ServerLevelEvents` (server levels only).

## Experiment: DeferredHolder implements Holder
- `src/main/resources/mekanism.accesswidener` declares `extendable class net/minecraft/core/Holder` (wired via `loom.accessWidenerPath` and `fabric.mod.json`) so `DeferredHolder` can implement vanilla's sealed `Holder` again. If `./gradlew build` still reports "not allowed to extend sealed class", the access widener does not lift `sealed` and the fallback is source patching of ~135 call sites (`.holder()`), see ported-errors analysis.

## Batch: injected overridable methods (compile only)
- New injected interfaces: `IBlockEntityExtension` (onLoad, onChunkUnloaded, handleUpdateTag, onDataPacket), `ISlotExtension`, `IMenuProviderExtension`, `IBlockEntityRendererExtension<T>`; `IItemExtension` gained enchantment/powder-snow/destroy hooks.
- **These make the ported overrides compile but nothing calls them yet.** Mixins still to write: BlockEntity load/unload and update-tag sync, Item enchantment queries, Item destroyed/block-break-reset, Slot max stack size, BlockEntityRenderer render bounds, MenuProvider open hooks.

## Batch: cancellable events, living/player events

- `ICancellableEvent` (state kept in `Event`; `SimpleEventBus` skips cancelled events unless `@SubscribeEvent(receiveCanceled = true)`).
- New events in `compat.events`: `EntityEvent`, `LivingEvent` (+`LivingJumpEvent`), `LivingDeathEvent`, `LivingFallEvent`, `LivingIncomingDamageEvent`,
  `EntityInvulnerabilityCheckEvent`, `EntityJoinLevelEvent`, `EntityTeleportEvent`, `PlayerEvent` (`BreakSpeed`, `PlayerLoggedIn/Out`, `PlayerRespawn`,
  `PlayerChangedDimension`, `StartTracking`, `ItemCraftedEvent`), `PlayerInteractEvent.RightClickBlock`, `ChunkEvent` (`Load`/`Unload`), `BreakBlockEvent`.
  `DamageContainer` lives in `compat.common.damagesource`; `ILivingEntityExtension.onDamageTaken` is injected into `LivingEntity` (used by `EntityRobit`).
- Sources of each event:
  - Fabric callbacks (`EventBridge`): login/logout (`ServerPlayConnectionEvents`), start tracking (`EntityTrackingEvents`), chunk load/unload (`ServerChunkEvents`).
  - Mixins: `LivingEntityEventsMixin` (hurtServer, getDamageAfterArmorAbsorb, getDamageAfterMagicAbsorb, actuallyHurt, die, causeFallDamage, jumpFromGround, isInvulnerableTo),
    `EntityInvulnerabilityMixin`, `PlayerBreakSpeedMixin` + `BlockStateDestroyProgressMixin` (position for `BreakSpeed`), `ServerPlayerEventsMixin` (respawn and dimension change, detected from `tick`),
    `ServerPlayerGameModeEventsMixin` (`BreakBlockEvent`, `RightClickBlock`), `PersistentEntitySectionManagerMixin` (`EntityJoinLevelEvent`).
- I did **not** use `fabric-events-interaction-v0` (`UseBlockCallback`, `PlayerBlockBreakEvents`): the jar in the Gradle cache is an old intermediary-named copy.
- Known gaps:
  - Only the ARMOR reduction can be modified through `DamageContainer`; `ENCHANTMENTS`, `MOB_EFFECTS` and `ABSORPTION` are tracked but not hooked.
  - `LivingIncomingDamageEvent.setAmount` is applied by calling `hurtServer` again with the new amount; same trick for `LivingFallEvent`.
  - Client side: `EntityJoinLevelEvent` (flamethrower sound), client-side `RightClickBlock` prediction.
  - `PlayerRespawnEvent.isEndConquered` is always false.
  - Mixin targets that are `protected` or only matched by name are runtime-checked only; `tools/dump-api.sh` now uses `javap -protected` so they can be verified.
- Still to do from this area: `CommonHooks` (`fireBlockBreak`, `onDamageBlock` + `LivingShieldBlockEvent`, `setCraftingPlayer`, `tryDispenseShearsHarvestBlock`), `BlockDropsEvent`, `EventHooks`.

## Batch: common-side NeoForge utilities

- Codecs: `NeoForgeExtraCodecs` (`withAlternative`, `aliasedFieldOf`, `optionalFieldAlwaysWrite`), `NeoForgeStreamCodecs` (`lazy`, `enumCodec`).
- `IContainerFactory` (extends `MenuType.MenuSupplier`). **Runtime caveat:** vanilla's open-menu packet carries no extra data, so the buffer is `null` on the client; menus that read the buffer
  (tile/entity/item containers) need an extended screen handler before they can open.
- `ICondition` (+ `IContext`), with `NeoForgeRegistries.CONDITION_SERIALIZERS`; `Keys.CONDITION_CODECS` is now typed. Conditions are not evaluated by any loader yet.
- `BlockRelocability`; `IBlockExtension` (injected into `Block`) and `IBlockStateExtension` (injected into `BlockStateBase`) provide `getRelocability`.
- `OrHolderSet`, `AnyHolderSet` (serialize as plain lists), `ComparableVersion` stand-in, `BlockSnapshot` (state only, no block entity data).
- `CommonHooks` (`fireBlockBreak`, `onDamageBlock`, crafting player; `tryDispenseShearsHarvestBlock` always false), `EventHooks` (all stubs returning "not cancelled"), `LivingShieldBlockEvent`.
- `ItemAttributeModifierEvent` + `ItemStackAttributeMixin` (hooks `ItemStack.get` for `ATTRIBUTE_MODIFIERS`, guarded against re-entry).
- `NeoForgeMod`: registers `neoforge:swim_speed`, `creative_flight`, `gliding_flight` attributes (no behaviour yet), water/lava fluid types, and milk fluids. `BaseFlowingFluid.Source/Flowing` added.
- `tools/port.py` now supports literal source patches (`"patches"` in `rewrites.json`); first use removes the NeoForge-only `Level.restoringBlockSnapshots` writes in `EntityFlame`.

## Extension-defaults batch

- `IBlockExtension` / `IBlockStateExtension`: NeoForge block methods (`getCloneItemStack`, `getExplosionResistance`, `getLightEmission`, `getExpDrop`, `onDestroyedByPlayer`, `isFlammable`, `onCaughtFire`, `onNeighborChange`, `getWeakChanges`, `getToolModifiedState`, `rotate`, ...) as defaults so overrides compile and state calls forward to the block.
- New injections: `FluidState.getFluidType()`, `Entity` (`onRemovedFromLevel`, `onAddedToLevel`, `isFakePlayer`), `TooltipFlag.hasShiftDown()` (set `ITooltipFlagExtension.SHIFT_DOWN[0]` on the client), `Item.TooltipContext.level()` (always null for now).
- `IItemExtension` / `IItemStackExtension`: `onItemUseFirst`, `clientInventoryTick`, `onGlideDamage`, `doesSneakBypassUse`, `isPiglinCurrency`, `canEquip`, `isNotReplaceableByPickAction`, `isComponentsPatchEmpty`.
- New classes: `IShearable`, `IEntityWithComplexSpawn`, `PartEntity`, `StackCopySlot`; `FluidType` gained `canSwim`, `isVaporizedOnPlacement`, `onVaporize`, 3-arg `getTemperature`.
- Known gaps: none of these defaults are called by the game yet (no mixins), `PartEntity` is a stub, spawn data is not sent, `TooltipContext.level()` is null.

## Common-classes batch (chunk tickets, drops, fluid util, scan data)

- `TicketController`/`TicketHelper`/`TicketSet`/`LoadingValidationCallback`/`RegisterTicketControllersEvent`: `forceChunk` uses vanilla `setChunkForced`. Gaps: forced chunks are shared between owners, the validation callback never runs, `RegisterTicketControllersEvent` is never fired, `ChunkTicketLevelUpdatedEvent` is never posted (chunk-watch command and transmitter network chunk-load updates stay quiet until a mixin on the chunk ticket manager is written).
- `BlockDropsEvent`: only Mekanism's own `WorldUtils.getDrops` posts it.
- `FluidUtil`: `tryPlaceFluid`/`tryPickupFluid` work for plain fluid blocks (no waterlogging or vaporization); `interactWithFluidHandler` returns false (bucket-on-tank is not implemented).
- `ItemStacksResourceHandler`: simple transactional list handler.
- `ModFileScanData`/`AnnotationData`/`ModAnnotation`/`IModFileInfo`: Mekanism's annotation scanner works by reading this mod's own class files with ASM at `ModList.getAllScanData()` (only `Lmekanism/` annotations are kept). The result is not cached on disk.
- `IModBusEvent` is a marker only. `StackCopySlot` rewrite rule now points at `net.neoforged.neoforge.world.inventory`.

## Stubs and access-widener batch

- New compat classes: `ModelData`/`ModelProperty` (+ `getModelData`/`requestModelDataUpdate` defaults on block entities; nothing renders them yet), `NeoForgeLootContextParams.QUERIED_STACK`, `UsernameCache` (filled on join, not persisted), `RecipeMatcher`, `InterModComms` (drops messages), `InterModEnqueueEvent`, `FMLClientSetupEvent`, `ModLoader`, `DatagenModLoader` (always false), `ArtifactVersion` + `ModContainer.getModInfo()`, `EntityTickEvent`, `OnDatapackSyncEvent`, `RegisterCauldronInteractionEvent`, `BucketResourceHandler`.
- Injected: `DataComponentPatch.keySet()`/`getPatch(type)`, `Registry.getKeyOrNull(value)`.
- Config: `ModConfigSpec.Builder` constructor is public; `ModConfig.Type.LOCAL` added (handled like SERVER, never synced).
- `mekanism.accesswidener`: `Player.closeContainer`, `Block.popExperience`, `Entity.isInvulnerableToBase` made accessible.
- Patch: `PacketUtils` no longer passes `ConnectionType.NEOFORGE` to the vanilla buffer.
- Not hooked up yet (types exist, nothing fires them): `EntityTickEvent` (so non-player radiation does not tick), `OnDatapackSyncEvent` (so the incomplete-recipe scan never runs), `RegisterCauldronInteractionEvent`, `InterModEnqueueEvent`, `FMLClientSetupEvent`.
- `tools/dump-api.sh` now starts with the vanilla classes the next fixes need, and also dumps private members (`javap -p`) of classes where Mekanism touches private fields, so access-widener lines can be written exactly.

## Extension batch 2 and access wideners

- New injections: `Level.holder(key)` / `getDescription()`, `HolderLookup.Provider.holder` / `holderOrThrow`, `BlocksAttacks.hurtBlockingItem` (6-arg), `BucketPickup.getPickupSound(state)`, `EntityType.getTags()`, `ValueInput.readChild`, `ValueOutput.putChild`, `DataComponentPatch.keySet/getPatch`; block-state `getCloneItemStack(pos, level, includeData, player)` and `getSoundType(level, pos, entity)`; `Item.getCreatorModId`.
- Events: `LevelTickEvent.hasTime()` (always true), `ItemAttributeModifierEvent.replaceModifier`. `FluidType.getSound(player, level, pos, action)`, `FluidResource.of(FluidStack | FluidStackTemplate)`.
- Patches (`tools/rewrites.json`): tag `create(Identifier)` calls, `Item.TooltipContext.of(level, player)`, `ItemStackTemplate` constructors.
- `mekanism.accesswidener` now also covers `Biome.getTemperature`, `MobEffectInstance.hiddenEffect/tickDownDuration/setDetailsFrom`, `SimpleParticleType.<init>`, `BucketItem.content`, `BlockBehaviour.Properties.lightEmission`, `BlockStateBase.destroySpeed`, `ServerGamePacketListenerImpl.aboveGroundTickCount`, `Entity.playStepSound`.
- Still missing and best done from NeoForge's own access transformers: `FeaturePlacer` fields, `ChunkMap.playerMap`, `ChunkGenerator.featuresPerStep`, `ShapedRecipe.pattern`, `LivingEntity.effectsDirty` and many more. Put Mekanism's and NeoForge's `accesstransformer.cfg` in `tools/at/`; `dump-api.sh` then dumps every class they name (`javap -p`) so I can convert them exactly.

## Runtime interface injection (important)

Loom's `loom:injected_interfaces` only makes the interfaces visible at **compile time**. At runtime the vanilla classes do not implement them, so every call to an injected default method would fail with `NoSuchMethodError`. Every injected target now has a matching `*ExtensionsMixin` in `mixin/` that adds the interface(s) to the class (interface targets use an interface mixin that extends the injected interface). When adding a new injected interface, add its mixin and list it in `mekanism.mixins.json`. `BlockEntityRenderer` (client) is still missing.
- `Slot.setBackground(icon)` is implemented in `SlotExtensionsMixin` (overrides `getNoItemIcon`).
- `RecipeAccess.recipeMap()` injected (reads `RecipeManager.recipes`, widened).
- Access widener lines added from the private-member dump: `FeaturePlacer` fields, `ChunkMap.playerMap`, `ChunkGenerator.featuresPerStep`, `ShapedRecipe.pattern/result`, `LivingEntity.effectsDirty/refreshDirtyAttributes`, `TrialSpawnerStateData.TAG_SPAWN_DATA`, `ServerExplosion` private methods and `fire`, `ChestBlockEntity.playSound`, `RecipeManager.recipes`, `Identifier.validNamespaceChar`.
- Patches: SPS lightning is `setVisualOnly(true)`; `Meltdown` calls `hurtEntities()` without the list.
- Known: `Meltdown` still uses `Level.DEFAULT_EXPLOSION_BLOCK_PARTICLES` and the old packet constructor; `IBlastingItem` calls `AABB.getDirection` with NeoForge's signature; `ResizableOreFeature` overrides methods that are final in `AbstractOreFeature`; `SingleItemRecipe.commonInfo` needs widening.

## Batch: hidden errors, tooltip appenders, config tasks, slots

- **Reading the compile log.** javac wraps long lines at 120 columns, and that can cut a file name in half. About 70 common-side errors were hidden this way: the real count was 146, not 75. The helper script now rejoins wrapped paths before counting.
- **Tooltip appenders.** `RegisterTooltipAppendersEvent` and `TooltipAppender` exist now. `TooltipAppenders` stores them in anchor order (`before X` goes ahead of X's entry, `before all` first) and `ItemStackTooltipMixin` runs them at the head (`BEFORE*`) and tail (`AFTER*`) of `ItemStack.addDetailsToTooltip`. The event is posted from `CompatBootstrap` after registration.
- **Configuration tasks.** `RegisterConfigurationTasksEvent` is posted from `ConfigurationTaskBridge` (Fabric `ServerConfigurationConnectionEvents.CONFIGURE`). `ICustomConfigurationTask` extends vanilla `ConfigurationTask`; `SyncAllSecurityData` uses `new Type(ID)`, so the vanilla `ConfigurationTask$Type` constructor needs checking in the next dump.
- **Default components.** `ModifyDefaultComponentsEvent` is posted from Fabric's `DefaultItemComponentEvents.MODIFY`; `modify(item, (components, registries, item) -> ...)`. The `registries` argument is currently `null`.
- **Datagen.** `mekanism/api/datagen/` is no longer ported (`exclude` in `tools/rewrites.json`). `GatherDataRegistryEntriesEvent` is a stub that ignores its bootstraps, so the generated data (ore features, biome modifiers, robit skins, damage types) has to be shipped as resources. Not done yet. `BiomeModifier`, `StructureModifier` and `AddFeaturesBiomeModifier` are marker types only. Ore generation needs Fabric `BiomeModifications` with the placed feature keys.
- **Registries.** `NeoForgeRegistries.FLUID_TYPES` and `ENTITY_DATA_SERIALIZERS` are real registries now. After registration `CompatBootstrap` hands every data serializer to vanilla `EntityDataSerializers`. `RegistryBuilder` records `defaultKey` and `onBake`, and `DatapackRegistryOptions` keeps them per datapack registry. **Nothing calls `onBake` yet**, so the empty chemical holder is not updated (`EmptyChemicalResource.updateEmptyHolder`). That has to be hooked to the loaded datapack registry.
- **Slots.** `StackCopySlot` now hands out a copy and writes it back from `setChanged` only when the copy changed (so a stale copy never overwrites automation changes). `getStackCopy/setStackCopy` are protected, `remove` is overridable, and `clearCachedReturnStack()` exists. `Slot.isSameInventory` is injected (`ISlotExtension`) but vanilla menu code does not call it.
- **Saved data.** `new SavedDataType<>(id, ctor, codec)` is patched to `SavedDataTypes.create`, which supplies `DataFixTypes.SAVED_DATA_COMMAND_STORAGE` (vanilla has no way to say "no data fixer").
- **Ingredients.** `Ingredient#isCustom` becomes `IngredientHelper.isCustom` (Fabric `getCustomIngredient() != null`); `getValues()` becomes the widened `Ingredient.values`; `HolderSet#isImmediatelyResolvable` becomes `HolderSetHelper`.
- **Fluid displays.** `FluidStackSlotDisplay`, `FluidStackContentsFactory`, `ForFluidStacks` and the `neoforge:fluid_stack` slot display type exist in `compat/fluids/display`. `FluidStack` now implements `DataComponentHolder`.
- **Fluid types.** `FluidType.setItemMovement` and `move` exist but nothing calls them (Fabric has no fluid physics), so Mekanism fluids do not slow entities yet. `Entity.getFluidHeight(FluidType)` returns 0.
- **Other.** `ItemStack.getCapability(ItemCapability[, context])`, `Entity.isInRain` widened, `Holder.key()`, `IShearable.spawnShearedDrop`, `PlayerInventoryWrapper.placeItemBackInInventory`, `ItemResource.matches(ItemStackTemplate)` / `is(ItemLike)`, `NeoForgeStreamCodecs.enumCodec` is generic in the buffer type, `ModList.getModContainerById` returns the compat container, `EntityTeleportEvent.targetLevel` is protected, `syncData(attachment)` is a no-op.
- **Approximations to revisit.** `WorldUtils` uses `BiomeHelper.downfall` (precipitation yes/no) because `Biome$ClimateSettings` is not in the dump; the hydrostatic repulsor only boosts in water; the Mekanism creative tab loses its label colour; `LAVA_SLOW_FLOW_SCALE` is a literal.
- **Access wideners added from compile messages (descriptors guessed from the message, Loom will say if one is wrong):** `Ingredient.values`, `Level.DEFAULT_EXPLOSION_BLOCK_PARTICLES`, `Player.playStepSound`, `CommandSourceStack.source`, `AABB.getDirection`, `AbstractFurnaceBlockEntity.createExperience`, `ShearsDispenseItemBehavior.tryShearBeehive`, `MapColor.MATERIAL_COLORS`, `ItemEntity.setFluidMovement`, `LivingEntity.jumpOutOfFluid`, `AbstractOreFeature.shouldSkipAirCheck`, and `extendable` for `AbstractOreFeature.size/discardChanceOnAirExposure`.
- **Still open from this batch:** `WrappedSmelterRecipe` (`SingleItemRecipe.commonInfo` / `result()`), `ModuleFarmingUnit` (`DataMapHooks.getAllTransformers` and vanilla `BlockTransformer`), `ClientPlayerNetworkEvent` is a stub that is never posted, JEI/EMI helper interfaces. The dump list now includes `SingleItemRecipe`, `Recipe$CommonInfo`, `Biome$ClimateSettings`, `BlockTransformer`(+`BlockTransformData`, `BlockTransformers`), `Level`, `ConfigurationTask`(+`Type`), `ServerConfigurationPacketListenerImpl`, `BlockEntityType`, `AABB`, `CommandSourceStack`, `Entity`, `ItemEntity`, `CreativeModeTab`, `AbstractFurnaceBlockEntity`, `ShearsDispenseItemBehavior`, `MapColor`, `DispensibleContainerItem` and `Player`.

## Batch: last common-side errors

- Only 15 common-side errors were left after the previous batch; this batch targets all of them.
- JEI/EMI: `IIngredientType`, `IIngredientHelper` and `EmiStack` are empty stand-ins in `compat/integration`, so Mekanism's integration API compiles without those mods. No JEI/EMI support yet.
- `SyncAllSecurityData`: task type id is a string; `finishCurrentTask` (private in vanilla) is widened and called through `ConfigurationTaskBridge.finishCurrentTask`.
- `ModuleFarmingUnit`: block transformers are vanilla data (`BlockTransformer.transforms()`), so `DataMapHooks` is gone.
- `WrappedSmelterRecipe`: widened `SingleItemRecipe.commonInfo` and `result()`.
- `ModuleEnumConfig`: explicit type arguments on `enumCodec`.
- The client side (about 700 errors) is next.

## Client port: plan

State after the last build: the common side has **no** compile errors apart from one JEI stand-in (fixed: `IIngredientHelper.getIngredientType()`). The remaining ~695 errors are all in `mekanism/client` (151 files). They fall into groups:

1. **NeoForge client events and registration** (`ClientRegistration`, `ClientRegistrationUtil`, `MekanismClient`): about 40 `Register*Event` types. Each maps to a vanilla or Fabric call (menu screens, key mappings, particle providers, tint sources, HUD layers, item decorations, entity renderers and layers, client tick, sound events).
2. **Custom models** (`TransmitterBlockStateModel`, `QIODriveArrayBlockStateModel`, `QIORedstoneAdapterModel`, `EnergyCube*`, `BaseModelCache`, OBJ geometry, `RenderPhaseKeys`, standalone models): these use NeoForge's model loader API. Plan: first replace them with vanilla JSON models so the game renders something, then rebuild the dynamic parts on Fabric's `ModelLoadingPlugin`.
3. **Recipe book / virtual recipe book** (`VirtualRecipeBookComponent`, `MekanismOverlayRecipeButton`, ...): needs access wideners for the private members already listed in the dump.
4. **Screens and widgets** (`GuiMekanism`, `VirtualSlotContainerScreen`, `GuiElement`, ...): `GuiGraphicsExtractor` and `AbstractContainerScreen` private members.
5. **Armour and render state** (`MekaSuitArmor`, `ClientRegistration` render-state modifiers): `HumanoidRenderState` overrides.
6. The common code references 58 files worth of client classes (mostly `RecipeViewerRecipeType`), so the client sources have to compile before the ported sources can join the real build.

`tools/dump-api.sh` now also dumps the vanilla client classes and Fabric client APIs these need. The next batch is written from that dump rather than from guesses.

Compiler note: "Some input files use or override a deprecated API" comes from vanilla or Fabric APIs marked deprecated; it is harmless. `-Xlint:deprecation` lists them.


## Client port: batch 1

The compat layer for NeoForge's client API lives in `compat/client/` (same sub-packages as `net.neoforged.neoforge.client`; one catch-all rule in `rewrites.json` sends every `net.neoforged.neoforge.client.*` import there, so a class that does not exist yet shows up as a compile error in the next log).

Wired to Fabric:
- `RegisterKeyMappingsEvent` -> `KeyMappingHelper.registerKeyMapping`. `KeyMapping` gets `IKeyMappingExtension` (conflict context, modifier, `getKey()`) by interface injection plus `KeyMappingExtensionsMixin` (client mixin list). `MekKeyBinding` extends `ConflictKeyMapping`.
- `EntityRenderersEvent.RegisterRenderers` -> `EntityRendererRegistry` / `BlockEntityRendererRegistry`.
- `ClientTickEvent.Pre/Post` -> `ClientTickEvents`.
- `RegisterColorHandlersEvent.BlockTintSources` -> `Minecraft.getBlockColors().register(...)` once the client has started.
- `BlockEntityRendererExtensionsMixin` (the missing runtime half of `IBlockEntityRendererExtension`).

Collected but not applied yet (they compile, nothing happens at runtime): menu screens, HUD layers (needs `HudElementRegistry`), particle providers, item decorations, item tint sources, layer definitions, add-layers, special/item/select/conditional item models, block state models, fluid models, feature renderers, particle groups, picture-in-picture, render pipelines, recipe book categories, render state modifiers, texture atlases, client reload listeners, client extensions (stored in `IClientItemExtensions.of`, block and fluid maps), and the events that need render hooks (`ViewportEvent`, `InputEvent`, `RenderArmEvent`, `RenderGuiLayerEvent`, `SubmitCustomGeometryEvent`, `ExtractBlockOutlineRenderStateEvent`, `PlaySoundEvent`, `RecipesReceivedEvent`, `TextureAtlasStitchedEvent`).

Known gaps found while writing it: vanilla `BlockOutlineRenderState` has no `customRenderers()`, vanilla has no public `MenuScreens.register`, and NeoForge's custom model types (`model.*`, `model.standalone.*`, `model.obj.*`, `UnbakedElementsHelper`) are not written. These come from the next log. `tools/dump-api.sh` now also dumps `HudElement`, `MenuScreens` (private view), `FluidModel`, `ItemTintSources`, `SpecialModelRenderers`, `InputConstants` and a few more.


## Client port: batch 2

- `mekanism.accesswidener`: lines for the private recipe book, container screen, `EditBox`, `Hud`, `HumanoidArmorLayer`, `BlockModelRenderState`, `GuiGraphicsExtractor` members and the three private overlay button classes. They were generated from the dump by `tools/awgen.py` (edit its `want` table, run it on `api-dump.txt`, append the output).
- Now wired: menu screens (`MenuScreens.register`, widened), HUD layers (`HudElementRegistry`, layer ids mapped in `VanillaGuiLayers.fabricId`), `ClientPlayerNetworkEvent.LoggingIn/LoggingOut` (from `ClientPlayConnectionEvents`).
- `RenderPhaseKey<T>` is generic; `submitSpecial(...)` is injected into `OrderedSubmitNodeCollector` as a no-op, so bolts, lasers and custom outlines are invisible for now (they need a real render hook).
- `FluidTintSources.constant` returns a vanilla `BlockTintSource`; `MekanismRenderer` reads `FluidModel.tintSource()`.
- Open: the virtual recipe book (NeoForge made `createTabButton`, `getXOrigin`, `updateTabs`, `tryPlaceRecipe` overridable; vanilla 26.3 keeps them private, so this needs mixins), custom models, render state data (`getRenderData/setRenderData`), `Hud.leftHeight/rightHeight`, `peekScissorStack`, `submitGuiElementRenderState`, `GuiGraphicsExtractor.setTooltipForNextFrame` overloads, `renderables` on screens.

## Client port: batch 3 (partial)

- AW: `extendable` for the private `AbstractContainerScreen` methods Mekanism overrides (`getHoveredSlot`, `isHovering`, `extractSlotHighlightBack/Front`, `slotClicked`), `accessible` for `recalculateQuickCraftRemaining`, `checkHotbarMouseClicked`, `Screen.renderables`, `GuiGraphicsExtractor.itemCount/blitTiledSprite/scissorStack/guiRenderState`.
- Tab/arrow navigation is private inside `ContainerEventHandler` in 26.3, so `GuiMekanism` now overrides the public `nextFocusPath` instead (patch).
- `IGuiWrapper`'s bounds getters are implemented directly in `GuiMekanism` (an injected interface would clash with `IGuiWrapper`'s abstract methods).
- `HudHeights` replaces `Hud.leftHeight/rightHeight`; it is reset each frame by a first-in-line HUD element.
- `FluidStack.getTooltipLines` added; `TooltipContext.of(level, player)` -> `of(level)`; `renderSlotContents` override dropped; `getSlotIndex` -> `getContainerSlot`.
- Dump script now also covers `GuiRenderState`, `ScissorStack`, `GuiElementRenderState`, sprite/atlas classes, particles, render states and `BakedQuad`, needed for the next batch (`peekScissorStack`, `submitGuiElementRenderState`, sprite pixel reads, particle ctors, render data).
- Still open: custom models (~130 errors), virtual recipe book (plan: stub as a disabled feature via `isRecipeBookDisabled`), render-state data, particles, render pipelines, outlines.

## Client port: batch 4

- Injected interfaces (all with runtime mixins in the `client` list): `IGuiGraphicsExtractorExtension` (`peekScissorStack`, `submitGuiElementRenderState`, `submitPictureInPictureRenderState`, item-stack tooltip overloads), `IEntityRenderStateExtension` (render data map; `overrideModelPartVisibility` is recorded only, not applied to models yet), `IBlockStateModelExtension` (`hasMaterialFlag`, always false for now; `BakedQuadFlags.TRANSLUCENT` stands in for `BakedQuad.FLAG_TRANSLUCENT`).
- AW additions: subtitle/sound engine internals, `LivingEntityRenderer.layers/addLayer`, `EntityRenderDispatcher.itemModelResolver`, `AbstractWidget.tooltip`, AnvilScreen sprites/text, `LiquidBlock.fluid`, private `FlameParticle`/`BubbleParticle` constructors.
- `tools/port.py` now copies `tools/overrides/java/**` over the generated tree. First use: the recipe book. Vanilla 26.3's recipe book internals are private and Mekanism's version relied on NeoForge patches, so `VirtualRecipeBookComponent`, `MekanismRecipeBookComponent`, `VirtualCraftingRecipeBookComponent` are inert stand-ins with the same public surface, and the three button classes are excluded. The recipe book therefore never shows. TODO: real implementation.
- `HudHeights`, `FluidStack.getTooltipLines`, `RecipeDisplayResultTooltipExtractor.TooltipLines`, `LaserParticle.getPos`, `GuiElement.labelTextColor` added or patched in; `BlockOutlineRenderState` no longer carries custom renderers, so custom outlines are no-ops.
- Not done: sprite pixel read for the element holder colour (falls back to the default), `ChestRenderer.getCustomSprite` (personal chest sprite), custom models (below).
- Remaining client work is mostly the model system (`CustomUnbakedBlockStateModel`, `DynamicBlockStateModel`, `StandaloneModelKey`, `UnbakedElementsHelper`, model data, `getBlockModelResolver`, `submitMultiLayerBlockModel`), which needs a design on top of Fabric's model loading API.

## Client port: batch 5

- Fixed: `extractSlotHighlightBack` double AW (accessible+extendable made it public), `TerrainParticle` constructor with position, ArmorStand part names as literals, `Hud.subtitleOverlay`/`SoundManager.soundEngine`/`SubtitleOverlay$Subtitle` AW, `PlaySoundEvent.getName`, `getDataMap` on `HolderLookup.RegistryLookup` (injected `IRegistryLookupExtension` + mixin), `GuiMekanism.getHoveredSlot()`, enchantment lookup via `DataComponents.ENCHANTMENTS`, OIT pipeline names as strings (guess; confirm with the new `OitPipelineSet` dump), recipe-book stub now implements `GuiEventListener`.
- Remaining ~140 client errors are all the custom model layer. Vanilla 26.3's `BlockStateModel.collectParts` has no level/pos and standalone/OBJ/part-visibility loading is NeoForge-only, so this needs a real design on Fabric's model loading API (`ModelLoadingPlugin`, `ModelModifier`, FRAPI). The dump script now covers the vanilla model classes and Fabric's model loading API for that.

## Client port: batch 6 (model layer, compile-first)

Fabric 0.167's model loading API (`CustomUnbakedBlockStateModel`, `WrapperBlockStateModel`, FRAPI `emitQuads` with `BlockAndTintGetter`/pos) is the intended end state for dynamic block state models; vanilla 26.3 itself has no level/pos in `BlockStateModel.collectParts`, no standalone model bakes, no OBJ loader and no part visibility. To get the client compiling, the NeoForge-only model layer is stubbed, **not** ported:

- Compat types: `StandaloneModelKey`, `UnbakedStandaloneModel`, `SimpleUnbakedStandaloneModel` (these do work if someone bakes them), `ComposedModelState`, `NeoForgeModelProperties`, `ObjGeometry` (marker, nothing implements it), richer `ModelEvent` (events are still never posted). `IBlockStateModelExtension` also gained a position-aware `collectParts` that defaults to vanilla's.
- Excluded from the port (no runtime effect yet): `TransmitterBlockStateModel`, `QIORedstoneAdapterModel`, `QIODriveArrayBlockStateModel`, `HolidayBasedModelSelector`, `EnergyCubeModel`, the `energycube/` loader package, `QIODriveArrayItemModel`, `ComponentItemModel`. Their registrations in `ClientRegistration` are patched out (TODO markers) and the energy cube item falls back to the default model.
- Inert stand-ins in `tools/overrides`: `TransmitterContentsManager` (no contents rendered) and `RobitSkinManager` (robit has no model).
- `BaseModelCache`/`MekanismModelCache` keep their API but nothing ever bakes into them (OBJ/JSON helper models stay empty), so the Meka-Suit, free runners, alarm bulb, energy core etc. render nothing until the model events are wired.
- Part visibility is ignored when baking; `FoilableBlockModelRenderState` submits with its render type instead of `submitMultiLayerBlockModel`.
- AW: `EntityRenderDispatcher.blockModelResolver` (replaces `Minecraft.getBlockModelResolver`) and `ModelBakery.resolvedModels`.

### Round 7
- `FluidIngredient.display()` (composite of `FluidStackSlotDisplay`) and `PlayerInventoryWrapper.of(Inventory)` added; these were the last 2 `compilePortedJava` errors reported.

### Round 8: wired into the real build
- `ported/java` is now also a `main` source dir, so `./gradlew build` compiles the whole mod (the separate `ported` set stays for error reports).
- `tools/sync-resources.sh <upstream checkout>` copies upstream assets (`src/main/resources/assets/mekanism`) and generated data (`src/datagen/generated/mekanism`) into `src/main/resources`. Already run once; `META-INF` (NeoForge toml/AT/enum extensions) is intentionally not copied.
- The Fabric entrypoint constructs `mekanism.common.Mekanism(ModContainer, CompatBootstrap.MOD_BUS)` before `fireRegistration()`.
- Expect first-launch problems in: `neoforge:`-typed JSON (638 files reference `neoforge:`; custom model loaders, conditions, data maps), mixin application, registration order. Run `./gradlew runClient` and send `run/logs/latest.log`.

### Round 9: first launch
- `EntityInvulnerabilityMixin` targeted a non-existent `Entity.isInvulnerableTo`; now targets `isInvulnerableToBase(DamageSource)`.
- `ItemStackAttributeMixin`: `ItemStack` has no declared `get`, so the mixin now adds `get`/`getOrDefault` overrides instead of injecting. Mixin targets were checked against `api-dump.txt` (all other `@Inject` method names exist with matching signatures; `PersistentEntitySectionManager.addEntity` is private and not in the dump, so it is unverified).

### Round 10
- `META-INF/services/*` from upstream copied (MekanismAPI loads `IBlockSecurityUtils` etc. via `ServiceLoader`; first launch failed with "No valid ServiceImpl").

### Round 11
- Fabric registry-sync initialises block state caches during `Registry.register`, so block shape code runs before later registries (items) are filled. `BlockTransmitter.getShape` no longer touches `MekanismItems.CONFIGURATOR` unless an entity is present (patch in `rewrites.json`). Expect similar early-access crashes in other blocks; fix each the same way.

### Round 12
- Registration order: non-vanilla registries (Mekanism's own) now fire first, then fluid types, sounds, data component types, mob effects, attributes, fluids, blocks, items, then the rest (`CompatBootstrap.FIRST`). `ItemRobit` failed because `mekanism:robit_name` (data component) wasn't registered when items were constructed.

### Round 13
- Registration reaches Mekanism's recipe types. NeoForge's `enumextensions.json` (27 `RecipeBookType.MEKANISM_*` constants, the only enum extensions upstream uses) has no Fabric equivalent; `MekanismRecipeType` now uses `RecipeBookType.CRAFTING` as a placeholder (recipe book is inert anyway). A real implementation needs a mixin that appends enum constants.

### Round 14
- All registries now fire. Entity data serializers go through `FabricEntityDataRegistry.register(id, serializer)` (Fabric blocks `EntityDataSerializers.registerSerializer`).

### Round 15
- `AddServerReloadListenersEvent` is now posted after `FMLCommonSetupEvent` (Mekanism creates its recipe cache manager in common setup).

### Round 16: it runs
- `./gradlew runClient` reaches the title screen and exits cleanly (Mekanism initialises, all registries fire).
- Remaining client-resource errors in `latest.log`: unknown item model types (`mekanism:fluid_tank`, `energy_cube`, `color_component`, `component_item`, `qio_drive_item`, `robit`, `config_card`, `crafting_formula`, `client_radiation`, `color_modulation_unit`, `neoforge:fluid_container`) and unknown blockstate types (`mekanism:energy_cube_sided`, `mekanism:special/qio_redstone_adapter`). These need registering into vanilla's item-model and blockstate-definition id mappers (needs private access; the dump script now lists those classes).

## Round 17: recipe registry load failures (world creation hang)
- Compat `FluidIngredient.CODEC` now also accepts NeoForge shorthand (`"#minecraft:water"`, `"mekanism:brine"`, id lists).
- New `tools/convert-data.py` (run by `tools/sync-resources.sh`, already applied to `src/main/resources/data`) rewrites `neoforge:or` / `neoforge:intersection` / `neoforge:difference` ingredients to Fabric's `fabric:any` / `fabric:all` / `fabric:difference` (524 files).
- Round 17 fix-up: `HolderSetCodec` lives in `net.minecraft.core.registries.codec`, not `net.minecraft.core`.

## Round 18: world loads; client model types
- Result of round 17: game launches, world creates, blocks place. Remaining log errors were only unknown client model types.
- New `compat/client/ModelTypeRegistry` (reflective `put` into vanilla's private `LateBoundIdMapper`s) fed by `RegisterItemModelsEvent`, `RegisterSpecialModelRendererEvent`, `RegisterColorHandlersEvent.ItemTintSources`, `RegisterSelectItemModelPropertyEvent`, `RegisterConditionalItemModelPropertyEvent`, all posted from `ClientBootstrap.init` (before the first resource reload; tint sources used to be posted too late at CLIENT_STARTED). Select/conditional mapper class names are guessed (`…item.properties.select.SelectItemModelProperties`, `…conditional.ConditionalItemModelProperties`); a miss logs a warning. `dump-api.sh` PRIVATE list now includes them plus `ExtraCodecs$LateBoundIdMapper` so the next dump can confirm.
- New `tools/convert-assets.py` (run by `sync-resources.sh`, applied to the tree): placeholders until real model code exists — energy cube/QIO adapter/QIO drive/holiday/transmitter blockstate variants become plain model variants (transmitters therefore render only one fixed model for now); `neoforge:fluid_container` buckets become plain `item/bucket`; `component_item`/`qio_drive_item` become `minecraft:model`.

## Round 19: client side was never wired
- Log showed the same "Unknown element id" errors: `ClientRegistration`, `MekanismClient` and the other `Dist.CLIENT` `@EventBusSubscriber` classes were never subscribed (and `mekanism.client.MekanismClient` never constructed), so every client event (screens, models, tints, renderers) had no listeners. `AutoSubscribers.registerClient()` (called first in `ClientBootstrap.init`) now registers them, and `AutoSubscribers` registers every class on both the game bus and `MOD_BUS` (each bus only dispatches the events posted to it). Expect new client-side crashes now that this code actually runs.
- New `tools/convert-models.py` (run by `sync-resources.sh`, applied to the tree): `neoforge:composite` models are flattened to one vanilla model (children's elements, texture keys prefixed `cN_`), the energy cube loader model becomes its `frame` elements, and transmitter `neoforge:obj` models become a plain centre cube (cables visible but with no connection arms until a real model layer exists). Still loader-based and untouched: `transmitter_contents`, `meka_tool_*`, `mekasuit*`.
- Fluid rendering (`RegisterFluidModelsEvent` → vanilla `FluidStateModelSet`) is still not wired; `dump-api.sh` now dumps `FluidStateModelSet`, `FluidModel$Unbaked`, `FluidTintSources` to implement it next.

## Round 20
- Crash: `MekanismRenderPipelines.<clinit>` — `OitPipelineSet.builder(name, …)` appends `name` to a `minecraft:` path, so `mekanism:pipeline/...` is an invalid identifier. Patched to plain names (`mekanism_armor_translucent_glint`, `mekanism_sps`) in `rewrites.json`.

## Round 21
- Round 20 result: client starts, item model errors gone. New failure: `No model for layer mekanism:flame#main` (black screen) because `RegisterLayerDefinitions.registerLayerDefinition` only queued a never-run Runnable. It now registers via Fabric's `EntityModelLayerRegistry.registerModelLayer(layer, supplier::get)` (assumes the provider returns `LayerDefinition`).
- Round 21 fix-up: `EntityModelLayerRegistry` no longer exists in Fabric rendering-v1 27.3.2 (the dump script was reading a stale 5.1.0 jar). Layers are now registered reflectively if any Fabric registry class is found, and always served by `EntityModelSetMixin` (`bakeLayer` HEAD inject, `require = 0`) from the compat `LayerDefinitions` map. `dump-api.sh` now also lists classes of the Fabric rendering/model-loading jars (`=== JARCLASSES`).

## Round 22: GUI crash and modded fluid textures
- Round 21 result: world loads, most item models fine. Opening the Basic Energy Cube GUI crashed the client (`Null packet buffer` in `MekanismContainerType.getTileFromBuf`): vanilla's open screen packet has no extra data, which NeoForge adds. New `MenuDataPayload` (S2C, `mekanism:menu_data`) carries `MenuProvider.writeClientSideData` bytes keyed by container id; `ServerPlayerOpenMenuMixin` wraps the provider passed to `ServerPlayer.openMenu(MenuProvider)` and sends it from `createMenu` (i.e. just before vanilla sends the open screen packet); `IContainerFactory.create(id, inv)` takes the pending data. Registered in `Mekanism.onInitialize` / `ClientPayloads.registerAll`.
- Modded fluids missing texture in fluid tanks: `MekanismRenderer` asks vanilla's `FluidStateModelSet`, which we don't extend. New `compat/client/FluidTextureFallback` is filled by `ClientRegistrationUtil.registerFluidModels` (patch) and consulted first by `MekanismRenderer.getFluidTexture`/`getColorARGB` (patches). Real fluid-model registration (placed fluids in the world) still needs `FluidStateModelSet` from the next `dump-api.sh`.
- Round 22 fix-up: `MenuDataPayload` was missing the `type()` override required by `CustomPacketPayload`.

## Round 23
- Fluid textures: `RegisterFluidModelsEvent` was never posted, so `FluidTextureFallback` stayed empty. It is now posted from `ClientBootstrap.init`.
- Placeholders: `module`/`upgrade` item models use fixed textures (`module_base`, `upgrade/speed`); `meka_tool_*` (OBJ) use a flat handheld `atomic_disassembler` texture; the robit item uses a flat `robit_particle` model (`models/item/robit_placeholder.json`). All applied by `convert-models.py`/`convert-assets.py` and recorded here as TODOs.
- Round 23b: `module`/`upgrade` items now use a vanilla `minecraft:select` on the `mekanism:module_type` / `mekanism:upgrade_type` component with one generated model per texture (`convert-assets.py: component_items`), instead of one fixed texture. Needs checking in game that the vanilla `minecraft:component` select property accepts the holder values.
- Robit "not placeable": upstream `ItemRobit.useOn` only spawns a robit when used on an inactive Chargepad (not a bug).

## Round 24
- Module item: `generic_unit` is only a texture, now the select fallback (it broke the whole model before).
- Upgrade/module stacks get per-type `ITEM_NAME` (patches in `UpgradeUtils.getPatch`, `ModuleHelper.getPatch`).
- `MouseScrollMixin` posts `InputEvent.MouseScrollingEvent` (shift+scroll mode change).
- Robit: only placeable by right-clicking an inactive Chargepad (upstream behaviour); not otherwise changed.

## Round 25
- `FMLClientSetupEvent` is now posted at CLIENT_STARTED (it registers `ClientTickHandler`, `RenderTickHandler` etc. — shift+scroll mode change and every tick/render handler were silently missing before).
- Robit entity: `RenderRobit` override draws `RobitModel` (boxes generated from `models/robit/robit.json`, approximate uvs) instead of the empty `RobitSkinManager` stub.

## Round 26 (parallel work)
- Fluids: `FluidStateModelSetMixin` + `FluidModelFactory` (placed fluids, reflective/UNVERIFIED), tinted per-fluid buckets (`convert-assets.py`).
- Transmitters: vanilla multipart blockstates + 6 `ConnectionType` block properties (`BlockTransmitter.CONNECTION_PROPERTIES`, synced in `TileEntityTransmitter.sendUpdatePacket`); patches in rewrites.json.
- Robit: custom-geometry `RobitModel` with true per-face UVs, item icon model from robit.json.
- Meka tool 3D models, energy cube base frame+LEDs.
- `compat/client/effects/ClientEffects` posts the 5 never-posted client events (feature renderers, particle groups, item decorations, PiP, render-state modifiers); several hooks are guesses (require=0).
- `docs/event-audit.md`: ~30 events never posted; todo list.
- Not done: Mekasuit OBJ loader, QIO per-slot/lit models, holiday variants, atlas/pipeline/sound/client-recipe hooks (see audit).

## Round 27 (parallel work, api-dump verified)
- Standalone model loading (`StandaloneModelLoader`, `ModelManagerBakedMixin`, `ModelBakeryCaptureMixin`): energy cube core etc.
- OBJ armor: `ObjArmorModels`, `ArmorClientSupport`, overrides `MekaSuitArmor`/`ChestArmor`/`FreeRunnerArmor` (MekaSuit, free runners, jetpack, scuba).
- Event bridges: atlases, render pipelines (`ClientEventBridge`), sounds, client level/entity join, recipes received, fog, crosshair, ItemCrafted, EntityTick, chunk tickets, datapack sync.
- Effects now use Fabric registries (FeatureRendererRegistry, PictureInPictureRendererRegistry, ExtractItemDecorationsCallback, level extraction events).
- Fixes: `SnapshotJournal.updateSnapshots(null)`, upgrade names "X Upgrade", FluidModel layer enum.

## Transmitter contiguous texture (post Round 27)
- `convert-models.py` splits the transmitter centre cube into single-face models (`models/block/transmitter/centre/`) selected by `when` conditions mirroring `TransmitterModelData.getVisualStatus`: a face whose own connection is `none` shows the `side` texture (stripe along the run) when exactly one perpendicular opposite pair is connected (any non-none type), otherwise the end cap. Diversion transporter keeps the full cube (no contiguous join upstream).
- Arm side faces and contiguous cube faces sample the `side` texture by world position (`side_face()`), so the pattern is seamless across blocks; arm end faces stay capped (hidden between two transmitters, visible against acceptors).
- UNVERIFIED in game: uv `rotation` semantics for X/Z-axis faces, the OR-of-AND `when` form.
- Joint fix: arms now mirror the upstream OBJ groups exactly (face counts 4/20/20 per normal/pull/push arm): side walls only, no face at the centre joint, no cap at the open outer end (the old outer end face was drawn at every block boundary and showed as an opaque repeated pattern through the glass windows), and no faces between touching boxes - only the exposed rings (flat single-face elements) where the next box is narrower. Centre cube faces exist only towards `none` connections for every transmitter (diversion transporter included, it used to keep the whole cube).
- Render layer: no `render_type` in the models; vanilla derives the layer from the sprite alpha (translucent pixels -> translucent, 0/255 alpha -> cutout), the textures carry that alpha.

## Connected textures (post Round 27)
- Upstream gets connected casing textures from the Connected Textures Mod: `ctm` sections in the `textures/block/*.png.mcmeta` files (type CTM = 2x2 compact sheet in `textures/ctm`, or a 12x4 47-tile "full" sheet via `proxy`, plus `connect_to` block lists). Vanilla ignores them, so formed multiblocks showed the single unconnected texture. Applies to: dynamic tank/valve, induction casing/port and cells/providers, boiler casing/valve, SPS casing/port, thermal evaporation block/controller/valve, teleporter + frame, steel casing, structural glass, pressure disperser, superheating element. Fission/fusion/turbine casings have no CTM upstream.
- Port: `CtmConnections` (glue) adds six boolean properties `ctm_down/up/north/south/west/east` to those blocks (group = the `connect_to` lists, identified through `ITypeBlock.getType()`); maintained fence-style via patches in `BlockStateHelper` (fill/default/placement) and `BlockMekanism.updateShape`. No block entity sync needed.
- `tools/convert-ctm.py` (run last by `sync-resources.sh`, idempotent, rewrites those blockstates and wipes/regenerates `models/block/ctm/`): per block variant and each of the 64 masks a model whose faces use the right tile (full sheets, tile table `FULL_TILE`) or corner quarters of the compact sheet (both edges connected -> tile 0, only vertical -> tile 1, only horizontal -> tile 2, none -> the plain block texture quarter). These per-mask models only know the 4 edge neighbours (diagonals assumed connected, no obscured neighbour rule); since the dynamic model below they are the fallback / item / particle / `collectParts` model only. FULL_TILE was replaced by `FULL47` (47 tile table incl. notches; see below).
- Blocks placed without `getStateForPlacement` (`/setblock`, `/fill`, structures) used to keep stale connections for neighbours that were already there; `BlockMekanism.onPlace` now schedules a 1 tick `tick` that recomputes all six `ctm_*` properties (`CtmConnections.scheduleRefresh/refresh`). Blocks in old chunks are only fixed when placed again or a neighbour changes.
- Audit (all 2560 generated ctm models, 26 blockstates): every referenced texture exists in `textures/ctm` or `textures/block`, uv inside 0..16, each face fully covered; no missing-texture/model entries in the run logs.
- UNVERIFIED in game: compact sheet tile roles (derived from the sheet pixels), uv orientation of up/down faces, existing worlds keep unconnected states until a neighbour changes.


## Addon entrypoints (`mekanism_addon`, `mekanism_addon_client`, `mekanism:scan` custom key)

Mekanism Generators is a separate mod project (`mekanism_generators_fabric_26_3`); its notes moved there. The base exposes three hooks for addon mods:
- `mekanism_addon` (custom Fabric entrypoint key, type `Runnable`): `Mekanism.onInitialize` calls `Mekanism.runAddons("mekanism_addon")` after `new mekanism.common.Mekanism(...)` and before `CompatBootstrap.fireRegistration()`, so the addon's DeferredRegisters listen after Mekanism's own and register after them on the single shared mod bus.
- `mekanism_addon_client` (same type): `MekanismClient.onInitializeClient` calls `Mekanism.runAddons("mekanism_addon_client")` before `ClientBootstrap.init()`. Entrypoints run in mod load (dependency) order.
- `"custom": {"mekanism:scan": true}` in an addon's `fabric.mod.json`: `compat.fml.ModList.getAllScanData()` then also annotation-scans that mod (`@SyncableX`, `@ComputerMethod`, ...) besides `mekanism`.
Addons keep registering in their own namespace (`mekanismgenerators:*`); tags/data map files of the same path in several mods are merged by Fabric, so the base must not list ids of addons (strip script in the Generators project).

## Connected textures: diagonals and obscured neighbours (dynamic model)
- Reported: slight errors at the 90 degree corners of the thermal evaporation tower. Two causes: (1) the old 16 entry edge-only tile table was wrong for the outer corner tiles of the thermal evaporation sheets: the tiles chosen for "right+bottom", "bottom+left", "top+right", "top+left" connected (4/5/16/17) are the *notched* variants (little dark inside corner mark at the corner, tile (r,b,BR notch) etc.); the plain corner tiles are 13/15/37/39. The boiler casing sheet draws no mark in either, so it looked fine there. (2) diagonals / obscured neighbours were not looked at at all.
- `tools/convert-ctm.py`: `FULL47` is the complete 47 tile table keyed by (top, right, bottom, left, notch TL, TR, BR, BL), derived from the pixels of `thermal_evaporation_block*_full.png` (tile 47 duplicates 26, unused). It also writes `assets/mekanism/ctm_specs.json`: per block (blockstate name) and variant (props `active`/`facing`/`mode`) the weighted alternatives of the original model (same weights as the blockstate), their layers (full cube faces, texture descriptor plain / full sheet / compact sheet + base, `light_emission`, offset 0.02 for the controller LED), the face view geometry (origin and u/v axes in block coordinates, directions of the top/right/bottom/left neighbours - the same tables the generator uses for the uv, so tile orientation cannot disagree) and the 256 entry mask -> tile table.
- Glue `io.github.joelyeen.mekanismfabric.ctm.client` (client only, registered from `MekanismClient.onInitializeClient`, `CtmClient.init()`):
  - `CtmClient`: `ModelLoadingPlugin.register(ctx -> ctx.modifyBlockModelAfterBake().register(...))` (fabric-model-loading-api-v1 8.1.2, `ModelModifier.AfterBakeBlock`). For every state of a block with `CtmConnections.groupOf(block) >= 0` and a spec variant matching the state props, the baked per-mask model is wrapped in a `CtmBlockStateModel`. The spec json is read from the mod jar (`getResourceAsStream`), not from the resource manager. Any failure leaves the original (per-mask) model, logged once.
  - `CtmBaked`: pre bakes, once per variant and bake (`ModelBaker.compute(SharedOperationKey)`), with the vanilla `FaceBakery.bakeQuad(ModelBaker, from, to, CuboidFace, Material.Baked, Direction, BlockModelRotation.IDENTITY, null, null, emission)` (the same call the json element baker makes) a one quad `SimpleModelWrapper` per tile: full sheets 47 tiles per face; compact sheets 5 kinds for the whole face and for each corner quarter (none = base texture quarter, h only = tile (0,1), v only = tile (1,0), h+v+diagonal = tile (0,0), h+v without diagonal = tile (1,1), the notch tile of the 2x2 sheet); plain faces one quad. Sprites via `baker.materials().get(new Material(id), name)`.
  - `CtmBlockStateModel implements BlockStateModel`: `collectParts`/`particleMaterial` delegate to the per-mask model (items, particles, no world); `emitQuads(QuadEmitter, BlockAndTintGetter, BlockPos, BlockState, RandomSource, Predicate<Direction> cullTest)` picks the weighted alternative with the passed random, skips faces with `cullTest` true, reads the 3x3x3 neighbourhood once (26 `getBlockState` + `CtmConnections.sameGroup`, the single group predicate, so the `connect_to` lists are not duplicated), and per face computes the 8 flags: neighbour N (edge or diagonal in the face plane) is connected if `sameGroup(N)` and not `sameGroup(N + face normal)` (CTM's obscured neighbour rule: at an inside corner of a structure the seam is drawn). The parts are emitted through `BlockStateModelPart.emitQuads(emitter, cullTest)` (Fabric's own vanilla quad encoder, so cull faces, ambient occlusion, emissive light and render layers behave exactly as for json models).
- Remeshing: nothing extra. `LevelExtractor.setBlockDirty` (client, on every block state change received) marks the sections of the whole 3x3x3 block cube around the changed block dirty, and everything the model reads (face plane neighbours incl. diagonals and the block in front of them) lies in that cube; blocks inside the same section are rebuilt with the section. The `ctm_*` properties and their update/refresh logic stay (they select the fallback model and are harmless); they no longer decide the in-world textures.
- Not changed: the per-mask models (still generated, 2560 files), blockstates, `CtmConnections` property handling. Blocks without spec (none) keep the per-mask models.
- UNVERIFIED in game (no client here, javac checked against the real 26.3 / Fabric jars only): the whole dynamic model path (AfterBake hook invoked for these blocks, `Material`/`FaceBakery` calls, `emitQuads` used by the chunk mesher instead of `collectParts` with Indigo), the obscured neighbour rule (taken from memory of CTM's `isConnected`, it makes inside corners show a seam), that `ctm_specs.json` is found on the class path as `/assets/mekanism/ctm_specs.json`.

## Transmitter contents (cuboids)
- Root cause of invisible tube/cable/conductor contents: the inert `TransmitterContentsManager` always returned an empty list, so `RenderTransmitterBase.submit` drew nothing (the mechanical pipe only worked for its manually drawn normal arms and core; its push/pull arms were also missing).
- Fix: `TransmitterRenderState` gains `contentsTexture` (blocks-atlas id, e.g. `mekanism:mek_chemical/...`/`mek_liquid/...`) and `contentsConnections`; `RenderTransmitterBase.setContentsModel` and `RenderMechanicalPipe` fill them and `RenderTransmitterBase.submit` calls glue `compat/client/TransmitterContentsRenderer`, which reproduces `transmitter_contents.obj` (core +-0.16875 with faces only towards NONE sides, arms to the block edge) with `RenderResizableCuboid`. Tint alpha carries the network fill as upstream. A null connection entry draws nothing for that side (pipe).
- Not reproduced: the slightly wider PULL arm part of the OBJ and PUSH/PULL end details.

## Side configuration audit (GUI, configurator, capabilities)
- Chain (all checked statically against upstream): side button / eject / clear-all click -> `PacketSideData` / `PacketEjectConfiguration` / `PacketBatchConfiguration` (Fabric runs the receiver on the server thread, `PacketUtils.blockEntity` applies `IBlockSecurityUtils.canAccess`) -> `TileComponentConfig.sideChanged` -> `invalidateCapability` (tile caches + `CapabilityInvalidation.invalidate`, which calls the listener of every tracked `BlockCapabilityCache` at that position -> `AcceptorCache.RefreshListener` -> `markDirtyAcceptor` -> `NetworkAcceptorCache.commit` re-fetch) + `ConfigHolder` per side cache cleared by its config listener + `sendUpdatePacket` (client GUI state via `readFromUpdateTag`). Queries are never stale because our `BlockCapabilityCache` does not cache; the invalidation only matters for the transmitters' connection bits and ejectors.
- Configurator: upstream 26.3 does the work in `ItemConfigurator.useOn`, not `onItemUseFirst`. Sneak + config mode: vanilla skips the block (`doesSneakBypassUse` is false) and calls `useOn` (cycles the side); plain right click on a machine opens the GUI (block `useItemOn` returns TRY_WITH_EMPTY_HAND), same as upstream's code path. WRENCH mode + sneak is handled by `InteractionBridge` (block use forced).
- Fixes: `InteractionBridge` now calls `Item#onItemUseFirst` (was never called; only the cardboard box uses it); `CapabilityTileEntity.invalidateCapability*` also invalidates bounding block positions (a pipe next to the top half of a tall machine was never told that the side config changed).
- Diag keys (`Diag.event`: first 30 per key, then at most 1/s): `side-config-packet`, `side-config-change`, `side-config-invalidate`, `cap-invalidate`, `acceptor-invalidated`, `acceptor-refetch`, `configurator-rightclick`, `configurator-useOn`, `packet-block-entity-denied`.

## Fix: burn time lookup (`neoforge:queried_stack`) and fluid-log diagnostics

- `MekanismUtils.getLootContext` put `NeoForgeLootContextParams.QUERIED_STACK` into a `LootParams.Builder` created for vanilla `LootContextParamSets.CONTAINER_PROCESS`; NeoForge patches that vanilla
  set in place, Fabric cannot, so `create` threw `Parameters not allowed in this parameter set` (crash when a lava bucket was put into the Heat Generator / any `FuelInventorySlot`).
  `NeoForgeLootContextParams.CONTAINER_PROCESS` is now a copy of the vanilla set (required + allowed keys) plus the optional `QUERIED_STACK`; a `rewrites.json` patch swaps it into `getLootContext`.
  It is only used to build contexts in code (not registered). `getLootContext` is the only user of the key; all burn time callers (`getBurnTime`, `FuelInventorySlot`, Heat Generator) go through it.
  Burn times come from vanilla's `cooking_fuel` item component (`ResolvableInt` resolved through the `context_int_provider` registry), so no Fabric `FuelRegistry` / data map is involved.
- `[mekanism-diag] fluidlog-place` (BlockStateHelper) and `heatgen-boost` (generators, `TileEntityHeatGenerator.getBoost`) log placement fluid / `fluid_logged` result and the passive lava boost.
