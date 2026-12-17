### Trash Cans 1.1.3
- Added item, fluid, and chemical tags `trashcans:blacklist` to prevent things from being voided
- Fixed the liquid trash can slot voiding radioactive chemicals when 'allowVoidingNuclearWaste' is disabled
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
- Fixed items with multiple tanks not working with fluid filters
- Fixed liquid and energy trash cans constantly sending updates to players

### Trash Cans 1.1.2
- Fixed trash can screen item slot interaction sometimes decreasing wrong number of items

### Trash Cans 1.1.1
- Fixed crash due to `CustomSlot#isActive` being obfuscated
- Fixed crash when saving deleted items with stack size of greater than 99

### Trash Cans 1.1.0
- Added tab to retrieve up to the last 6 deleted items from the trash can screen
- Added config option to disable retrieving deleted items
- Improved item and fluid interaction with other mods
- Added Japanese translations (thanks to EndilCrafter!)
- Added Turkish translations (thanks to RuyaSavascisi!)
- Updated Russian translations (thanks to Sakebaev!)
- Fixed targets for dragging items for JEI being offset
- Fixed dragging from JEI not working for fluids

### Trash Cans 1.0.18c
- Fixed crash when breaking a trash can block which uses an enchanted item in its filter

### Trash Cans 1.0.18b
- Fixed trash cans not connecting to Mekanism gas pipes

### Trash Cans 1.0.18a
- Account for breaking changes in Mekanism

### Trash Cans 1.0.18
- Initial release of Trash Cans for Minecraft 1.21
