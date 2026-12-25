# WorthGUI

Opens a paged 54-slot chest GUI listing the prices from EssentialsX's `plugins/Essentials/worth.yml`.

Layout: slots 0-44 = items, 45 = Previous Page, 47 = Search, 49 = Close, 51 = Clear Search (only while searching), 53 = Next Page.

Search: click the paper, type a word in chat (e.g. `oak`, `blue wool`, `fire resistance`); type `cancel` to abort (30 s timeout).
Bedrock players (Floodgate) get a pop-up form instead of typing in chat.

## Commands
- `/worth` - open the menu
- `/worth <item>` - price of one item (e.g. `/worth acacia_boat`, `/worth buriedtreasuremap`)
- `/worth hand` - price of the item you hold (with stack total)
- `/worth search [term]` - search the list (same as the Search button; without a term it asks you to type one in chat)
- `/worth reload` - reload config + worth.yml (permission `worthgui.reload`, default op)

Permission `worthgui.use` (default: everyone).

## Config (plugins/WorthGUI/config.yml)
    title: "Item Worth"
    currency-symbol: "$"

worth.yml is re-read automatically when it changes. Entries that could not be matched to an
item are listed in `plugins/WorthGUI/skipped.txt`.

## Build (JDK 25 + Gradle)
    gradle build
Jar: `build/libs/WorthGUI-1.1.0.jar` -> upload to the server's `plugins/` folder and restart (no /reload).

If `paper-api` fails to resolve, check the current coordinates on docs.papermc.io and edit
the `compileOnly` line in `build.gradle.kts`.

## EssentialsX /worth conflict
The plugin loads before Essentials and also intercepts `/worth` from players before the server
dispatches it, so the GUI opens even if EssentialsX registered the command. Tab-completion for
`/worth` may still come from Essentials; to make this plugin own the command completely, add
`worth` to `disabled-commands` in `plugins/Essentials/config.yml`.
