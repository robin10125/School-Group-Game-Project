1. Class GameState
Description: Represents the entire current state of the game.


Store:


- [ ] Current Location
- [ ] Player Inventory
- [ ] Collection of all Locations
- [ ] turnsTaken
- [ ] turnLimit
- [ ] finished (boolean)
- [ ] won (boolean)
- [ ] endMessage



Implement:


- [ ] setCurrentLocation(Location)
- [ ] incrementTurn() (update turn count + check turn limit)
- [ ] finishGame(boolean won, String message)
- [ ] Getters for all fields



2. Class CommandResult
Description: Encapsulates the outcome of a command for the UI.


Store:


- [ ] message
- [ ] stateChanged
- [ ] gameFinished
- [ ] (optional) success, won


Implement:


- [ ] Constructors for success/error
- [ ] Getters for all fields



3. Class GameEngine
Description: Core logic controller for the game.


Store:


- [ ] GameState state
- [ ] List of UseRule
- [ ] List of GetRule



Implement command methods:


- [ ] go(...)
- [ ] pickUp(...)
- [ ] drop(...)
- [ ] inventory()
- [ ] examine(...)
- [ ] use(...)
- [ ] talk(...)
- [ ] give(...)



4. Class WorldFactory
Description: Builds the full game world before the game begins.


Build:


- [ ] All Locations
- [ ] All GameObjects
- [ ] All Characters
- [ ] All Connections
- [ ] All UseRule and GetRule objects



Link:


- [ ] Connections to correct destination Locations


Return:


- [ ] Fully initialized GameState
- [ ] Start location
- [ ] Starting inventory
- [ ] Turn limit
- [ ] Rule lists for GameEngine



5. Class Location
Description: Represents a single room or area.


Store:


- [ ] Name
- [ ] Description
- [ ] List of objects
- [ ] List of connections
- [ ] Flags (start or ending location)



Implement:


- [ ] Get object by name
- [ ] Add/remove objects
- [ ] Get connections



6. Class GameObject
Description: Represents an item.


Store:


- [ ] Name
- [ ] Description
- [ ] Attributes
- [ ] Pickable flag
- [ ] Contained objects (optional)



Implement:


- [ ] hasAttribute(String)
- [ ] isPickable()



7. Class Character
Description: Represents an NPC.


Store:


- [ ] Dialogue lines
- [ ] Wanted item selectors
- [ ] Rewards



Implement:


- [ ] talk() (return next dialogue line)
- [ ] Helpers for checking wanted items



8. Class Connection
Description: Represents a path from one location to another.


Store:


- [ ] Label
- [ ] Destination location name



Implement:


- [ ] Getter for destination name


9. Class Inventory
Description: Represents the player’s carried items.


Store:


- [ ] List of GameObject items


Implement:


- [ ] Add item
- [ ] Remove item
- [ ] Check if item exists
- [ ] Retrieve item by name
- [ ] List items for display



10. Selector Hierarchy
Class Selector
Abstract base for matching items


- [ ] Must define matches(GameObject obj)
- [ ] Class NameSelector
- [ ] Store target name
- [ ] Implement matches based on object name
- [ ] Class AttributeSelector
- [ ] Store attribute string
- [ ] Implement matches based on attributes



11. Class UseRule
Description: Describes what happens when items are used.


Store:


- [ ] One or two selectors
- [ ] Output message
- [ ] Items consumed
- [ ] Items produced or revealed



Implement:


- [ ] matches(GameObject a, GameObject b)
- [ ] Method describing effects to apply



12. Class GetRule
Description: Describes what happens when an item is given to a character.


Store:


- [ ] Item selector
- [ ] Character name
- [ ] Message
- [ ] Rewards



Implement:


- [ ] matches(Character c, GameObject item)
- [ ] Method describing effects


13. Class MainWindow
Description: Main UI container.


Store:


- [ ] LocationView
- [ ] InventoryView
- [ ] CommandPanel
- [ ] MessagePanel
- [ ] TurnCounterView



Implement:


- [ ] refresh(GameState)
- [ ] displayMessage(String)
- [ ] Getters for subviews
- [ ] setInputEnabled(boolean)



14. Class LocationView
Description: Shows the current location.


Display:


- [ ] Name
- [ ] Description
- [ ] Objects
- [ ] Exits



Implement:


- [ ] update(GameState)
- [ ] getSelectedObject()
- [ ] getSelectedConnection()



15. Class InventoryView
Description: Shows inventory.


- [ ] Display item list


Implement:


- [ ] update(GameState)
- [ ] getSelectedItem()



16. Class CommandPanel
Description: Handles user input for commands.



- [ ] Text field + execute button
- [ ] getCommandText(), clearCommandText()


17. Class MessagePanel
Description: Displays narration.


- [ ] displayMessage(String)



18. Class TurnCounterView
Description: Displays turn information.


- [ ] Show turnsTaken and turnLimit


- [ ] Implement updateTurns(int taken, int limit)


19. Class GameController
Description: Connects UI to GameEngine.


- [ ] Store GameEngine and MainWindow


Initialize:


- [ ] Load game
- [ ] Show UI
- [ ] Refresh views
- [ ] Display starting message



For each command:


- [ ] Read selections from views
- [ ] Call the appropriate GameEngine method
- [ ] Process CommandResult
- [ ] Refresh UI if state changed
- [ ] Disable input if game has ended


20. Game Data / World File
Description: Actual adventure content.


Create:


- [ ] At least 10 locations
- [ ] At least 10 objects
- [ ] At least 3 characters
- [ ] All use rules and give rules
- [ ] Start location

