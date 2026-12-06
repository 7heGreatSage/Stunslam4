# ShieldMace Combo (Minecraft 1.21.11 Fabric)

A client-side Fabric mod for Minecraft 1.21.11 that automates the falling shield-break into mace-smash combo.

## How It Works
When all of the following conditions are met and you press **LMB (Attack)**:
1. You are falling from higher than **5.0 blocks** (`fallDistance > 5.0` and not on ground).
2. You are holding a **Sword**, **Axe**, or **Spear**.
3. Your crosshair is on a **Player** holding a **Shield** up (blocking).

The mod intercepts the attack and executes:
1. Swaps to your **Axe** (default keybind: **MB5** / Mouse Button 5) and breaks the shield instantly (`0 ms` default).
2. Swaps to your **Mace** (default keybind: **R**).
3. Waits **75 ms** (customizable `1–100 ms`).
4. Attacks with the **Mace**.

## Controls & Configuration
- Press **`K`** (default) or run **`/shieldmace`** in chat to open the in-game settings screen.
- All keybinds (**Axe Swap = MB5**, **Mace Swap = R**, **Open Config = K**, **Toggle Mod**) can be rebound in **Options -> Controls -> Key Binds -> ShieldMace Combo**.
- Settings are saved to `.minecraft/config/shieldmace.json`.

### Customizable Settings
- **Mod Enabled**: ON/OFF
- **Active Block Only**: Require target to actively block with shield (ON) or just hold a shield (OFF)
- **Trigger Weapons**: Toggle Sword, Axe, and Spear individually
- **Swap Mode**:
  - *Keybind + Hotbar Fallback* (default): Uses the hotbar slot bound to MB5 / R, or automatically finds the Axe / Mace in hotbar slots 1–9
  - *Keybind Only*: Strictly uses the hotbar slot matching your MB5 / R keybinds
  - *Hotbar Auto-Find*: Always searches hotbar slots 1–9
- **Min Fall Distance**: `1.0` – `20.0` blocks (default `5.0`)
- **Mace Attack Delay**: `1` – `100 ms` (default `75 ms`)
- **Axe Hit Delay**: `0` – `100 ms` (default `0 ms` instant)
- **Mace Swap Delay**: `0` – `100 ms` (default `0 ms` instant)
- **Return to Original Slot**: ON/OFF + `1` – `100 ms` delay

## Building the Mod
Requires **Java 21**.
1. Extract this archive and open a terminal in the project folder.
2. Build with Gradle 9.2+:
   ```bash
   gradle build
   ```
3. Copy `build/libs/shieldmace-combo-1.0.0.jar` and **Fabric API (`0.141.1+1.21.11`)** into your `.minecraft/mods/` folder.
