# Blackjack Reader (Fabric, Minecraft 1.21.1)

Looks at the card maps in item frames near you, works out each card, and shows
your blackjack total in the top-left corner (aces count as 1 or 11 automatically).

## Get the .jar

**Option A: GitHub (no installs)**
1. Make a new repository on github.com and upload everything in this folder (including the `.github` folder).
2. Open the **Actions** tab and wait for "Build mod" to finish (about 3 minutes).
3. Open the finished run and download **blackjack-reader-jar** at the bottom.

**Option B: on your PC**
1. Install Java 21 (https://adoptium.net) and Gradle 8.10+ (or open the folder in IntelliJ IDEA).
2. Run `gradle build` in this folder.
3. The jar is in `build/libs/`.

## Install
1. Install Fabric Loader for 1.21.1 (https://fabricmc.net/use/installer/).
2. Put the jar **and** Fabric API (https://modrinth.com/mod/fabric-api, 1.21.1 version) in your `.minecraft/mods` folder.

## Use
- A small box shows the VIEWER and HOST totals. Press **B** (or type `/bj`) to open the menu, then **Move box** and drag it wherever you like.
- In the menu: turn the box on/off, move it to another corner, change the range, and teach cards by clicking a button while you look at a card.
- Stand in front of the blackjack board. The top-left shows two totals:
  **VIEWER** (the left two columns) and **HOST** (the right two columns).
- **First time only:** look at each picture map on top (VIEWER sign, HOST sign, the pickle)
  and type `/bj ignore`, so they don't count as cards. Do the same for a face-down card back if the game uses one.
- If the server names its card maps (like "King of Hearts"), cards are read straight away.
- If a card shows as **unknown**, look straight at it and type `/bj learn K`
  (or `3`-`10`, or `1/11` for the ace). It remembers that card's picture, so you only teach each card once.

| Command | What it does |
|---|---|
| `/bj learn <rank>` | Teach the card you're looking at |
| `/bj ignore` | The map you're looking at isn't a card (signs, pictures, card backs) |
| `/bj forget` | Un-teach / un-ignore the map you're looking at |
| `/bj what` | Tell you what the card you're looking at is |
| `/bj radius <blocks>` | How far away maps are counted (default 6) |
| `/bj hud` | Turn the display on/off |

If maps from another table nearby get counted, lower the radius, e.g. `/bj radius 4`.

Taught cards are saved in `.minecraft/config/blackjackreader.json`.
