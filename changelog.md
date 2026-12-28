### Trash Cans 1.1.3.2
- Fixed automation sometimes adding empty stacks to the deleted items

### Trash Cans 1.1.3.1
- Fixed crash on startup with Mekanism 10.8

### Trash Cans 1.1.3
- Added item, fluid, and chemical tags `trashcans:blacklist` to prevent things from being voided
- Fixed NeoForge version requirement allowing versions the mod doesn't support
- Fixed simulated inserts from automation growing the newest deleted item, leading to item duplication
- Fixed the liquid trash can slot voiding radioactive chemicals when 'allowVoidingNuclearWaste' is disabled
- Fixed item filters checking item data for hoppers and pipes but not for players
- Fixed items in liquid and energy slots being lost when breaking a trash can
- Fixed taking deleted items giving stacks larger than the maximum stack size
- Fixed double-clicking in the trash can screen taking back deleted items
- Fixed server not enforcing the 'retrieveDeletedItems' config option
- Fixed modified clients being able to change trash can settings from anywhere
- Fixed error when taking a deleted item that another player had just taken
- Fixed items dragged or swapped into the trash slot not showing up in the deleted items
- Fixed adding more of the same item to liquid and energy trash can slots losing items
- Fixed fluid filters not showing fluids without a bucket
- Fixed fluids without a bucket not being draggable from JEI into fluid filters

## Update to Minecraft 26.4

### Trash Cans 1.1.2a
- Fixed missing texture for advancement backgrounds

### Trash Cans 1.1.2
- Fixed trash can screen item slot interaction sometimes decreasing wrong number of items

### Trash Cans 1.1.1a
- Fixed crash when saving deleted items

### Trash Cans 1.1.1
- Fixed crash due to `CustomSlot#isActive` being obfuscated
- Fixed crash when saving deleted items with stack size of greater than 99

## Update to Minecraft 26.3

### Trash Cans 1.1.0a
- Added icon and banner images for new NeoForge 26.2.0.50-beta mod list

### Trash Cans 1.1.0
- Added tab to retrieve up to the last 6 deleted items from the trash can screen
- Added config option to disable retrieving deleted items
- Improved item and fluid interaction with other mods
- Added Japanese translations (thanks to EndilCrafter!)
- Added Turkish translations (thanks to RuyaSavascisi!)
- Updated Russian translations (thanks to Sakebaev!)
- Fixed targets for dragging items for JEI being offset
- Fixed dragging from JEI not working for fluids

## Update to Minecraft 26.2

## Update to Minecraft 26.1

### Trash Cans 1.0.18
- Initial release of Trash Cans for Minecraft 1.21.11
