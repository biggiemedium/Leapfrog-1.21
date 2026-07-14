# Leapfrog 1.21 — Architecture Review & Refactor Roadmap

> Scope: `src/main/java/dev/px/leapfrog` — a Fabric 1.21 client-side utility mod.
> Snapshot: **649 Java files**, ~84k LOC, **87 mixins**, **0 unit tests**, **0 annotation processors**.
> This document evaluates engineering practices, identifies where external libraries and a
> unifying build pattern can cut boilerplate, and gives a phased, low-risk roadmap.
> **No source code is changed by this document.** Implementation of any phase is a separate, green-lit follow-up.

---

## TL;DR

The code works, but it is held together by a **global static god-object** and a lot of **copy-paste**. Two things dominate:

1. **Coupling** — ~35 `public static` managers on `Leapfrog`, reached **1,053 times across 189 files**. There is no dependency injection; even mixins reach into mod internals. Init order is fragile and documented only in comments.
2. **Boilerplate** — ~**1,291** hand-written getters/setters, ~**780** positional `new *Setting(...)` calls, **118** hand-written `register(new X())` lines, **20** `printStackTrace()` calls.

**Recommended unifying "build pattern":**
- **Flagship (low risk):** a **fluent Builder DSL for Settings** — the single highest-surface, lowest-blast-radius win, and literally the "better build pattern across the project" being asked for.
- **Strategic (root cause):** a **`ServiceContext`** (lightweight registry/DI) + a single generic **`Registry<T>`** to retire the god-object and collapse the copy-paste managers.

Two **latent bugs** were found along the way and should be fixed regardless of the roadmap (see [§6](#6-latent-bugs-fix-regardless)).

Every number below is reproducible — see [§8 Verification](#8-verification-reproduce-every-number).

---

## 1. Findings — quantified evidence

### 1.1 The global static god-object (root cause of "intertwined code")
`Leapfrog.java` declares ~35 `public static` mutable manager singletons (`Leapfrog.java:39-74`) and wires them by hand in `initClient()` (`Leapfrog.java:83-177`) as one long straight-line block of `X = new XManager(); LOGGER.info(...)`. The ordering is a **hidden dependency graph encoded as statement order**, admitted in comments:

```java
EVENT = new EventManager();      // comes after element & Color manager due to dropdownGUI   (Leapfrog.java:128)
ARMOR = new ArmorManager(INVENTORY);  // the ONLY constructor-injected dependency in the mod  (Leapfrog.java:170)
```

Measured coupling — **1,053 `Leapfrog.<STATIC>` reaches across 189 files**:

| Static | Refs | | Static | Refs |
|---|---|---|---|---|
| `Leapfrog.NANOVG` | 425 | | `Leapfrog.INVENTORY` | 43 |
| `Leapfrog.EVENT` / `EVENT_BUS` | 147 | | `Leapfrog.SOCIAL` | 33 |
| `Leapfrog.COLOR` | 57 | | `Leapfrog.ROTATION` | 28 |
| `Leapfrog.MODULE` | 44 | | `Leapfrog.ACCOUNT` | 25 |

Every module, util, GUI, and **mixin** pulls globals rather than receiving dependencies. This is the primary reason a single feature cannot be reasoned about — or tested — in isolation.

### 1.2 Constant-interface anti-pattern (`Util/Global.java`)
`Global` is an interface used purely to smuggle shared state into ~**62** classes via `implements Global` (through `SettingHolder implements Global`). This is the *Constant Interface Antipattern* (Effective Java, Item 22). Worse, it captures a field **once at class-init**:

```java
public interface Global {
    MinecraftClient mc = MinecraftClient.getInstance();
    ClientPlayerEntity playerSP = mc.player;   // Global.java:13 — captured once, permanently stale/null
    ...
}
```
`playerSP` is a `static final` snapshot taken before a world is ever joined → it is null (or stale) forever. See [§6](#6-latent-bugs-fix-regardless).

### 1.3 Inheritance abuse — managers *are* collections
**12 classes** extend a JDK collection; 8+ are managers, e.g. `ModuleManager extends ArrayList<Module>` (`ModuleManager.java:22`), `ElementManager extends ArrayList<Element>`, `SoundManager extends ArrayList<SoundEvent>`. The manager *is-a* list, so every caller can mutate it (`Leapfrog.MODULE.stream()`, `.add()`, `.clear()` are all public). Composition (`hold` a list) would encapsulate this.

### 1.4 Dead abstraction — `Manager<T>` interface
`Manager/Manager.java` declares `register/getByName/getByClass/isRegistered`, but `getByName`/`getByClass` **return `void`** and it is implemented only by two helper classes (`ManagedList`, `ManagedMap`) with **empty stub bodies**:

```java
@Override public void getByName(String name) { }      // ManagedList.java:34
@Override public void getByClass(Class clazz) { }      // ManagedList.java:38
@Override public boolean isRegistered() { return false; }
```
The real managers ignore it and each **re-implement `register()` + lookups 4×** (`ModuleManager`, `ElementManager`, `CommandManager`, `SoundManager` — same null-check → dup-check → `RELEASE.shouldLoad` gate → add → log). They also ship **redundant getter overloads** (a direct one and a `Supplier<>` one), e.g.:

```java
public <T extends Module> Module getModule(Class<T> clazz)           // ModuleManager.java:198
public <T extends Module> Module getModule(Supplier<Class<T>> clazz) // ModuleManager.java:211
public boolean isModuleToggled(Class module)                          // ModuleManager.java:223
public boolean isModuleToggled(Supplier<Class> module)                // ModuleManager.java:233
```
This roughly doubles the lookup boilerplate for no real benefit.

### 1.5 Hand-written registration (drift-prone)
**118** `register(new X())` call sites. 138 modules are enrolled by hand in `ModuleManager`'s constructor (`ModuleManager.java:24-126`), grouped by `// Combat`, `// Exploit` comments. Configs are listed **twice** — once in `ConfigManager`'s constructor (`ConfigManager.java:17-30`, 12 configs) and again in `ConfigFactory.registerDefaultConstructors()` (`ConfigFactory.java:18-26`, 9 configs) — so the two lists silently drift.

### 1.6 Settings boilerplate — the biggest single surface
~**780** `new *Setting(...)` constructions. Args are **positional and unlabeled**, with **six overloaded constructors** on the base (`Setting.java:21-55`) and self-registration via a constructor side-effect (`parent.getSettings().add(this)`):

```java
private final NumberSetting FOV = new NumberSetting("FOV Check", this, 180, 0, 180, 0);   // value? min? max? decimals?
private final NumberSetting armorScale =
    new NumberSetting("Armor Scale", this, 5.0f, 1.0f, 20.0f, 0, () -> !armorBreaker.getValue()); // CrystalAura.java
```
Which number is default vs min vs max vs decimal places is guesswork at the call site. This is the clearest Builder-pattern candidate in the codebase — and `ModeSetting` already hints at a fluent style (`.add(new SubMode("Closest")).setDefault("Closest")`), applied inconsistently.

### 1.7 Other practice gaps
- **~1,291** hand-written getter/setter/is methods → prime Lombok target.
- **20** `printStackTrace()` calls instead of using the existing SLF4J `LOGGER`.
- **0 unit tests.** The only `*Test*` files are a NanoVG demo and a `TestModule`. Pure code in `Util/Math/` is trivially testable and currently uncovered.
- **Duplicated render logic** — `HoleESP.renderHole` (`HoleESP.java:376`), `PortalESP.renderPortalBox` (`PortalESP.java:803`), `CityESP.renderCityBlock` (`CityESP.java:277`), and `StorageESP` (`StorageESP.java:110-116`) are the same `"Outline"/"Filled"/glow` box-draw switch copy-pasted.
- **Config** — every `*Config` hand-juggles a raw `JsonObject` (`Util/File/File.java`); `ModuleConfig` has **mirror-image `instanceof` ladders** for save (`ModuleConfig.java:68-125`) vs load (`ModuleConfig.java:189-282`) over the 8 setting subtypes, with errors silently swallowed.
- **Duplicated packet helpers** — `sendPacket`/`sendSequencedPacket` are copy-pasted verbatim between `Util/Network/PacketUtil.java` and `Module.java:212-223`.
- **Naming** — PascalCase packages (non-idiomatic), a class named `File` shadowing `java.io.File`, `TPSManager` logged as "TickManager".

### 1.8 What is already good (keep it)
- **Annotation-driven module metadata** — `@Module.ModuleInterface(name=…, type=…, keyBind=…)` (`Module.java:283-299`) is a clean, data-driven pattern. Extend it, don't replace it.
- **Guava `EventBus`** is a reasonable choice — do **not** add another event library.
- **Mixins are granular and safe** — 87 mixins, **0 `@Overwrite`**, mostly thin event emitters. Only the large ones (e.g. `MixinClientPlayerEntity`, 481 LOC) mix concerns.
- **`ConfigFactory`** already applies a Factory pattern — it just needs to derive its list instead of hardcoding it.

---

## 2. External-library recommendations

Each is justified with its cost. You indicated openness to well-chosen libraries.

| Library | Kills | How | Cost |
|---|---|---|---|
| **Lombok** | ~1,291 getters/setters, `LOGGER` decls, verbose ctors | `@Getter @Setter @Slf4j @Builder` | Annotation processor + IDE plugin; `compileOnly`+`annotationProcessor` in `build.gradle` |
| **Gson `@Expose` + `TypeAdapter`** (already have Gson) | `instanceof` ladders in `ModuleConfig`, per-config JSON juggling | Serialize POJOs / register per-setting adapters | **No new dependency**; migration effort only |
| **ClassGraph** *(or Fabric entrypoints)* | 118 hand-written `register(new X())` lines + list drift | Classpath-scan `@ModuleInterface` at startup | One small dep; startup scan cost (ms) |

**Keep / avoid adding:** Guava EventBus (keep). **Bump JNA 4.5.0 (2016) → 5.x** — the current pin is nine years old and predates modern JVM foreign-memory changes.

> A JUnit test dependency (Phase 0) is not "boilerplate reduction" but is a prerequisite for the rest — listed in the roadmap.

---

## 3. The unifying build pattern (core recommendation)

Two complementary patterns, sequenced from safest to most strategic.

### 3.1 Flagship — a fluent Builder DSL for Settings
Replace positional constructors with a self-documenting builder. Illustrative target:

```java
// BEFORE
private final NumberSetting fov =
    new NumberSetting("FOV Check", this, 180, 0, 180, 0);

// AFTER
private final NumberSetting fov = NumberSetting.of("FOV Check").in(this)
        .range(0, 180).def(180).decimals(0)
        .hideWhen(() -> !rotate.getValue())
        .build();
```
Why this first: highest surface area (~780 sites), **lowest blast radius** (the old constructors can stay `@Deprecated` during migration), and it directly delivers the "better build pattern across the entire project." It extends the fluent style `ModeSetting` already uses.

### 3.2 Strategic — `ServiceContext` + generic `Registry<T>`
- **`ServiceContext`** — a small registry (`context.get(NanoVGManager.class)` or constructor injection) passed into managers/modules, replacing the ~1,053 `Leapfrog.<STATIC>` reaches and the fragile init ordering with an explicit, ordered lifecycle. This is the actual untangling.
- **`Registry<T extends Named & Toggleable>`** — one generic registry (with real `getByName`/`getByClass` returning `T`) that collapses `ModuleManager`/`ElementManager`/`CommandManager`/`SoundManager` and their duplicated `register`/lookup/overload code. The `Named`/`Toggleable` interfaces already exist under `Util/Interfaces/`.

---

## 4. Prioritized, phased roadmap

Ordered so risk rises only after a safety net exists. Each phase is independently shippable.

| Phase | Goal | Risk | Effort | Key files |
|---|---|---|---|---|
| **0 — Safety net** | Add `src/test` + JUnit; cover `Util/Math` & settings save/load. **Fix the 2 latent bugs.** | Low | S | `build.gradle`, `ModuleManager.java`, `Global.java` |
| **1 — Quick wins** | Lombok for getters/setters/`@Slf4j`; replace 20 `printStackTrace`; bump JNA→5.x | Low | S–M | project-wide, `build.gradle` |
| **2 — Settings Builder DSL** | Fluent builders; migrate modules incrementally (old ctors `@Deprecated`) | Low–Med | M–L | `Setting/**`, `Module/Impl/**` |
| **3 — Generic `Registry<T>` + auto-discovery** | One registry; classpath-scan `@ModuleInterface`; de-dup config lists | Med | M | `Manager/**`, `ConfigFactory.java` |
| **4 — Config via Gson adapters** | Collapse `instanceof` ladders; POJO serialization | Med | M | `Util/File/**`, `ModuleConfig.java` |
| **5 — `ServiceContext` / DI** | Retire the god-object module-by-module | High | L | `Leapfrog.java`, then callers |
| **X — Cross-cutting** | Shared `BoxRenderer`/ESP base; de-dup packet helpers; consider feature-based packages | Med | M | `Module/Impl/Visual/*ESP.java`, `PacketUtil.java` |

**Effort key:** S ≈ hours, M ≈ 1–2 days, L ≈ multi-day / multi-PR.

Do **not** start Phase 5 before Phase 0 — refactoring 1,053 coupling sites without tests on a mod with zero coverage is how you ship silent regressions.

---

## 5. Coupling map (why order matters)

```
Fabric onInitializeClient() ──▶ KEYBINDING, SOUND
MixinMinecraftClient.<init> ──▶ Leapfrog.initClient() ──▶ ~30 managers in fixed order
                                        │
                                        ├── EVENT depends on ELEMENT + COLOR   (comment-only contract)
                                        ├── ARMOR depends on INVENTORY         (only explicit injection)
                                        └── NANOVG initialized from a 3rd site (GameRenderer mixin)

Every Module / UI / Util / mixin ──▶ Leapfrog.<STATIC> (1,053 reaches) ──▶ back to managers  (cycle)
```
The absence of an explicit lifecycle is why reordering two lines in `initClient()` can NPE.

---

## 6. Latent bugs (fix regardless)

1. **Infinite recursion — `ModuleManager.size()`** (`ModuleManager.java:253-255`):
   ```java
   @Override public int size() { return this.size(); }   // calls itself → StackOverflowError
   ```
   It overrides `ArrayList.size()` with a self-call. Any caller of `Leapfrog.MODULE.size()` will StackOverflow. Fix: delete the override (inherit `ArrayList.size()`), or `return super.size();`.

2. **Permanently-stale field — `Global.playerSP`** (`Global.java:13`):
   ```java
   ClientPlayerEntity playerSP = mc.player;   // static final snapshot at interface init → null forever
   ```
   Captured once before any world is joined. Fix: make it a method (`default ClientPlayerEntity player() { return mc.player; }`) and replace `playerSP` usages.

---

## 7. Effort vs impact (at a glance)

```
IMPACT
  high │  [5] ServiceContext/DI            [2] Settings Builder DSL
       │                                   [3] Registry<T> + discovery
       │  [4] Gson config
  med  │  [X] Shared ESP renderer          [1] Lombok / logging / JNA
       │                                   [0] Tests + bug fixes
  low  │
       └────────────────────────────────────────────────────────
          high effort                        low effort
```
Start bottom-right (Phase 0/1), move up-left as confidence and coverage grow.

---

## 8. Verification — reproduce every number

Run from the repo root. These are the exact commands behind the figures above.

```bash
SRC=src/main/java/dev/px/leapfrog

# Global-static coupling (1,053 sites across 189 files)
grep -rhoE "Leapfrog\.[A-Z][A-Z_]{2,}" --include=*.java $SRC | wc -l
grep -rlE  "Leapfrog\.[A-Z][A-Z_]{2,}" --include=*.java $SRC | wc -l
grep -rhoE "Leapfrog\.[A-Z][A-Z_]{2,}" --include=*.java $SRC | sort | uniq -c | sort -rn | head

# Settings constructions (~780) and hand-written registration (118)
grep -rhoE "new [A-Za-z]*Setting\("  --include=*.java $SRC | wc -l
grep -rhcE "register\(new "          --include=*.java $SRC | awk '{s+=$1} END{print s}'

# Boilerplate: getters/setters (~1,291), printStackTrace (20)
grep -rhcE "public .*(get|set|is)[A-Z][A-Za-z]*\(" --include=*.java $SRC | awk '{s+=$1} END{print s}'
grep -rhcE "printStackTrace\(\)"                    --include=*.java $SRC | awk '{s+=$1} END{print s}'

# Event fan-out (299 handlers / 143 files), inheritance abuse (12), Global (62)
grep -rhcE "@Subscribe" --include=*.java $SRC | awk '{s+=$1} END{print s}'
grep -rlE  "@Subscribe" --include=*.java $SRC | wc -l
grep -rlnE "extends (ArrayList|HashMap|LinkedList|CopyOnWriteArrayList)" --include=*.java $SRC | wc -l
grep -rlE  "implements .*Global" --include=*.java $SRC | wc -l

# Latent bugs — open these lines
sed -n '253,255p' $SRC/Manager/Client/ModuleManager.java
sed -n '11,14p'   $SRC/Util/Global.java
```

**For future implementation phases**, verify behavior end-to-end (not just compilation):
```bash
./gradlew build        # compile + mixin apply
./gradlew runClient    # launch the game and exercise the changed modules/GUI
```

---

*Prepared as an evaluation + roadmap. No production source was modified. Each roadmap phase is a separate, explicitly approved follow-up.*
