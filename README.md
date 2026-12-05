# Vehicles Mod

A modular vehicles mod for Minecraft **NeoForge 1.21.1**.

## Features

- 🚗 **3 Vehicle Types**: Simple Car, Sedan, Truck
- ⛽ **Fuel System**: Gasoline, Diesel, Electric Charge
- 📦 **Vehicle Inventory**: Storage accessible while driving (Shift+Right-click)
- 🎮 **WASD Driving**: Acceleration, friction, braking, handbrake
- 🔐 **Ownership**: Vehicles remember their owner
- 🌐 **Network Sync**: Smooth multiplayer support
- 🎨 **Blockbench Models**: Customizable 3D models

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1.53+
- Java 21

## Building

```bash
# Setup (one time)
gradle wrapper --gradle-version 8.10

# Build
./gradlew build --no-daemon

# Run client
./gradlew runClient --no-daemon
```

Output JAR: `build/libs/vehiclesmod-1.0.0.jar`

## Installation

1. Install [NeoForge 1.21.1](https://neoforged.net/)
2. Place `vehiclesmod-1.0.0.jar` in `%appdata%/.minecraft/mods/`
3. Launch Minecraft with NeoForge profile

## Controls

| Key | Action |
|-----|--------|
| W / ↑ | Accelerate |
| S / ↓ | Reverse |
| A / ← | Turn left |
| D / → | Turn right |
| Shift | Brake |
| Space | Handbrake |
| H | Horn |
| L | Toggle lights |
| Shift + Right-click | Open inventory |
| Right-click (with fuel) | Refuel |

## Vehicle Types

| Vehicle | Speed | Fuel | Storage | Model |
|---------|-------|------|---------|-------|
| Simple Car | 4 m/s | 1000 | 27 slots | `car_simple` |
| Sedan | 6 m/s | 1500 | 36 slots | `car_sedan` |
| Truck | 4.5 m/s | 2000 | 54 slots | `car_truck` |

## Fuel Items

| Fuel | Value | Color |
|------|-------|-------|
| Gasoline | 500 | Gold |
| Diesel | 600 | Brown |
| Electric Charge | 1000 | Cyan |

## Customization

Models are in `src/main/resources/assets/vehiclesmod/models/entity/` as Blockbench JSON files. Edit them in [Blockbench](https://blockbench.net/) and replace the texture files in `textures/entity/`.

## License

MIT License - see LICENSE file for details.

## Credits

- NeoForge team
- Blockbench community
- Minecraft modding community