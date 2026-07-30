# Melib

Shared library for the Better with Utilities Suite family of mods on [Better than Adventure](https://betterthanadventure.net/). It holds the plumbing every one of those mods was duplicating.

Melib must be installed alongside any mod that depends on it.

## What's in it

| Class                                | Purpose                                                                                                                                                                                                                                                                                                                          |
|--------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `melib.util.Feedback`                | Command feedback in base game text formatting: `success`, `error`, `destructive`, `successSilent`, `message`. Colours and plays a note per type, wraps `%s` args in gray brackets, and works for both a server player and a singleplayer client player. `Feedback.colored(value, color)` renders one argument in its own colour. |
| `melib.util.TextColors`              | Colour name → section code map, `getCodeOrHex`, `breakDownHex`.                                                                                                                                                                                                                                                                  |
| `melib.util.Teleport`                | `teleport(x, y, z, player)` and a cross-dimension variant, both singleplayer-safe.                                                                                                                                                                                                                                               |
| `melib.util.Profiles`                | `getProfileFromUsername` and a cached `getNameFromUUID` via the Mojang API.                                                                                                                                                                                                                                                      |
| `melib.config.JsonFile<T>`           | One JSON file holding one value, written with defaults on first read.                                                                                                                                                                                                                                                            |
| `melib.config.FileStore<K, T>`       | A directory of JSON files, one per entry, cached in memory. `FileStore.byUuid` for per-player files, `FileStore.byName` for named entries.                                                                                                                                                                                       |
| `melib.command.ArgumentTypeUsername` | Brigadier argument type suggesting online usernames.                                                                                                                                                                                                                                                                             |
| `melib.MelibCommands`                | Command registration hook, so mods don't each mixin into `CommandManager`.                                                                                                                                                                                                                                                       |
| `melib.MelibServer`                  | `onStarted` and `onTick` hooks, so mods don't each mixin into `MinecraftServer`.                                                                                                                                                                                                                                                 |

## Using it

```kotlin
repositories {
    mavenLocal()
}
dependencies {
    implementation("melonmojito:melib:1.0.0+8.0.1")
}
```

and in `fabric.mod.json`:

```json
"depends": { "melib": ">=1.0.0" }
```

Registering commands and lifecycle callbacks:

```java
MelibCommands.onServerRegister(() -> CommandManager.registerCommand(new CommandFoo()));
MelibServer.onStarted(MyMod::afterServerStart);
MelibServer.onTick(MyManager::tick);
```

Both are safe to call at any point: a callback registered after the corresponding event has already fired runs immediately, so load order can't silently drop it.

## Building

```
./gradlew build
```

To make it resolvable to the other mods locally:

```
./gradlew publishToMavenLocal
```
