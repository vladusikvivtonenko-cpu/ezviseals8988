# EzVisuals (Fabric 1.21.4)
GitHub -> Actions -> Build -> Artifacts -> ezvisuals-jar. Jar goes to .minecraft/mods with Fabric API.
Menu: Right Shift. Tab / Shift+Tab switch tabs inside the menu.

## Chat commands (typed in normal chat, never sent to the server)
  .cfg save <n>     save all settings as a config
  .cfg load <n>     load a config
  .cfg delete <n>   delete a config
  .cfg list            list configs          .cfg reset   reset everything to defaults
  .hud                 move HUD blocks (also: menu -> HUD -> Open editor)
  .add friend <nick>      add a friend         .delete friend <nick>   remove a friend
  .friends                list friends         (also: .friend add/del/list/clear, .add <nick>)
Configs are in .minecraft/config/ezvisuals/configs/<n>.json

## HUD
Every block is draggable: Watermark, Armor, Buffs (effects), Cooldowns (whole inventory) and the separate
Disorient (Дезка) / Trap (Трапка) timers. In the editor (`.hud`): drag with the mouse, snaps to the center lines;
hover a block and press C (center horizontally), M (middle of the screen), arrows (nudge, Shift = 5 px), R (reset).
Disorient / Trap timers: pick the item in menu -> HUD (defaults: Ender Eye / Netherite Ingot), optional READY state.
Timer seconds appear after ~1 s of the first use of an item (the full length is learned once), until then a percent is shown.
HUD blocks are drawn as glass cards (module "HUD Panels": opacity, accent line, glow border; turn it off for clean text).

## Friends (v1.3)
Menu -> Friends tab: add by nickname, click a nearby player, remove with the x. Same in chat: `.add friend nick`, `.delete friend nick`.
Friends are saved in config/ezvisuals/friends.json (shared by every config). Module "Friends": own color + [F] badge in name tags,
no hit effects on friends, optional "Block hitting friends". HUD -> "Friends HUD" shows friends near you (movable).

## Menu look
Menu -> Themes: 25 presets + **Custom** (16 quick colors, HEX code, hue / saturation / brightness, gradient shift, background tint and brightness).
Below it: **Menu fog** (soft moving clouds inside the window: intensity, count, speed, over/behind the content) with 20 colors + Rainbow + Custom hue.
World fog (Visuals -> Fog Blur): 16 colors + Rainbow + Theme blend + Custom RGB. Custom Worlds: 13 sky presets.
All of it is saved in the config (`.cfg save <n>`).

Your own files, in .minecraft/config/ezvisuals/ :

## 1.4.0
- **GPS** (HUD): `.gps set <x> <z>` / `.gps set <x> <y> <z>` (supports `~`), `.gps delete`, `.gps` shows the current point. World marker, beam, screen-edge arrow, top compass.
- **Trails** (Visuals): transparent angel / devil / angel+devil wings (third person) with a sparkle trail.
- **Target ESP**: new style **Verity** (smiling face circling the target).
- **Alt Manager**: button in the main menu and in Multiplayer (offline nicknames, saved in `config/ezvisuals/alts.json`).
- **Menu Background**: the Ezvisuals picture replaces the default panorama (module can be switched off).
