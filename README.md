# Rail Swap (Fabric 1.21.11, client-only)

Place a powered rail -> after a configurable delay your hotbar switches to a TNT minecart
(if one is in your hotbar). Keep holding right-click and you place the minecart normally.

- Only changes the selected hotbar slot (same as scrolling). No forged/custom packets, no auto-placing.
- Config: Mod Menu -> Rail Swap (on/off + delay in ticks, 20 ticks = 1 s). Saved to config/railswap.json.

Build:  ./gradlew build   (Windows: gradlew.bat build)   -> build/libs/railswap-1.0.0.jar
Dev run: ./gradlew runClient
