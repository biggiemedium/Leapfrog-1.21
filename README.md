# Leapfrog Client 1.21

[![Java](https://img.shields.io/badge/Language-Java-orange.svg)](https://www.java.com/)
[![GLSL](https://img.shields.io/badge/Shaders-GLSL-blue.svg)](https://www.khronos.org/opengl/wiki/Core_Language_(GLSL))
[![Fabric](https://img.shields.io/badge/Mod%20Loader-Fabric-brightgreen.svg)](https://fabricmc.net/)

> Continuation of Leapfrog 1.8.9

## Overview

Leapfrog Client is a sophisticated modular client built with Java and GLSL, designed with a robust manager-based architecture for maximum flexibility and performance. The client is currently in version 1.0 under DEVELOPMENT release status.

## Tech Stack

### Core Technologies
- **Java**: Primary programming language
- **GLSL**: Shader language for graphical effects

### Dependencies
- **Fabric**: Mod loading framework
- **Guava**: Google core libraries for Java including EventBus
- **NanoVG**: Vector graphics library (NanoVGGL3)
- **JNA**: Java Native Access
- **Spotify API**: Music integration
- **Discord API**: Rich presence and social features
- **SLF4J**: Logging functionality

## Architecture

Leapfrog Client utilizes a comprehensive manager-based architecture where each component handles a specific functionality domain. The client's core `Leapfrog` class implements `ClientModInitializer` and serves as the entry point.

### Manager Components

| Manager | Description |
|---------|-------------|
| `ThreadManager` | Handles multi-threading operations with proper shutdown hooks |
| `ModuleManager` | Manages all client modules with toggle functionality |
| `ColorManager` | Controls color schemes and theming |
| `EventManager` | Event bus and handling system based on Guava EventBus |
| `SocialManager` | Social features and friend system |
| `DiscordManager` | Discord integration and RPC |
| `TargetManager` | Target acquisition and tracking |
| `CapeManager` | Custom cape rendering and management |
| `CommandManager` | Command processing and execution |
| `FontManager` | Font rendering and management |
| `ElementManager` | UI element control for HUD components |
| `PositionManager` | Position tracking and movement |
| `HoleManager` | Hole detection and management |
| `NanoVGManager` | NanoVG rendering interface with lifecycle management |
| `NotificationManager` | In-game notification system |
| `ConfigManager` | Configuration handling and persistence |
| `SpotifyManager` | Spotify integration services |
| `InventoryManager` | Inventory manipulation and tracking |
| `AntiCheatManager` | Anti-cheat bypass systems |
| `RotationManager` | Camera and player rotation handling |

## Core Systems

### Module System

Modules are implemented through a sophisticated annotation-based system. Each module:

- Extends the base `Module` class which implements `Comparable<Module>` and `MetaData`
- Is annotated with `@ModuleInterface` containing metadata
- Has built-in support for settings through the `SettingHolder` parent class
- Supports multiple setting types (BindSetting, BooleanSetting, ModeSetting, etc.)
- Features comprehensive event registration and lifecycle management

Example module structure:
```java
@ModuleInterface(
    name = "ExampleModule",
    description = "This is an example module",
    keyBind = Keyboard.KEY_R,
    toggled = false,
    type = Type.COMBAT
)
public class ExampleModule extends Module {
    // Module implementation
}
```
![2025-04-30_17 10 16](https://github.com/user-attachments/assets/f138c2bb-c7a8-4e1a-ac3f-5ff5d1e3775c)

![2025-04-30_17 10 41](https://github.com/user-attachments/assets/ec5fcfdd-372a-4c39-92bf-5f0d9f408858)

![2025-04-30_17 10 58](https://github.com/user-attachments/assets/e07c3037-3dc6-4b1f-8a75-e3678e028647)

![2025-04-30_17 11 08](https://github.com/user-attachments/assets/390074e1-18d8-4941-b880-494859531866)

