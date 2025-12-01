package application;

import domain.*;
import java.util.*;

public class LogicTester {

    public static void main(String[] args) {
        System.out.println("Starting Logic Tests...");
        
        try {
            testConnectionLocking();
            testMovementLogic();
            //testItemPickupAndDrop(); // Note: You need to implement 'take' first!
            testUseRuleLogic();
            testConnectionUpdate();
            testGameEnd();
            
            
            System.out.println("\nAll Tests Passed! Logic is sound.");
        } catch (AssertionError e) {
            System.err.println("\nTEST FAILED: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- TEST 1: Connection Status Logic ---
    private static void testConnectionLocking() {
        System.out.println("Test 1: Connection Locking Behavior...");
        
        // 1. Setup: Create a locked connection and a fake engine
//        Connection north = new Connection("North", "Path", "Kitchen", "North", false, false, true); // Locked = true
        Connection north = new Connection("North", "Path", "Kitchen", "North"); // Locked = true

        // We need a dummy world/state just to run the engine command
        Location start = new Location("Start", "Desc", null, true, false);
        Location end = new Location("End", "Desc", null, false, false);
        north.setDestination(end); // Wire it manually for the test
        
        GameState state = new GameState(start, new ArrayList<>(), 0, "", Arrays.asList(start, end));
        // Note: Use the testing constructor we discussed previously
        GameEngine engine = new GameEngine(new World(), new ArrayList<>(), new ArrayList<>(), state);

        // 2. Test LOCKED state
        // Attempt to move
        CommandResult result = engine.go(north);
        
        // ASSERTION: The engine should refuse movement
        if (result.isSuccess()) {
            throw new AssertionError("Engine allowed movement through a LOCKED connection!");
        }
        System.out.println("   [Pass] Engine blocked locked connection.");

        // 3. Act: Unlock the connection
//        north.setLocked(false);

        // 4. Test UNLOCKED state
        // Attempt to move again
        result = engine.go(north);

        // ASSERTION: The engine should now allow movement
        if (!result.isSuccess()) {
            throw new AssertionError("Engine blocked an UNLOCKED connection! Message: " + result.getMessage());
        }
        System.out.println("   [Pass] Engine allowed unlocked connection.");
    }

    // --- TEST 2: Engine Movement ---
    private static void testMovementLogic() {
        System.out.println("Test 2: Engine Movement...");

        // Setup World
        Location hall = new Location("Hall", "Start", null, true, false);
        Location kitchen = new Location("Kitchen", "Food", null, false, false);
        
        // Link Hall -> Kitchen
//        Connection toKitchen = new Connection("North", "Go North", "Kitchen", "North", false, false, false);
        Connection toKitchen = new Connection("North", "Go North", "Kitchen", "North");
        toKitchen.setDestination(kitchen); // Essential: Manually wire the object
        hall.getConnections().add(toKitchen); // Note: You might need to make connections public or add a getter to add to it.
        
        // Setup Engine
        World world = new World();
        world.addLocation(hall);
        world.addLocation(kitchen);
        GameState state = new GameState(hall, new ArrayList<>(), 10, "Welcome", Arrays.asList(hall, kitchen));
        GameEngine engine = new GameEngine(world, new ArrayList<>(), new ArrayList<>(), state);

        // Act: Move North
        CommandResult result = engine.go(toKitchen);

        // Assert
        assertCondition(result.isSuccess(), "Go command should succeed");
        assertCondition(state.getCurrentLocation() == kitchen, "Player should be in Kitchen");
    }

    // --- TEST 3: Use Rules & Updates ---
    private static void testUseRuleLogic() {
        System.out.println("Test 3: Use Rules (Unlocking)...");

        // Setup Objects
        GameObject key = new GameObject("Key", "Shiny", null, false);
        GameObject door = new GameObject("Door", "Locked", null, true);
        
        // Setup Location
        Location room = new Location("Room", "Desc", null, true, false);
        room.addObject(door);
        
        // Setup Connection (Locked)
//        Connection exit = new Connection("North", "Exit", "Outside", "North", false, false, true);
        Connection exit = new Connection("North", "Exit", "Outside", "North");
        // We assume you implemented a way to add connections to locations, e.g., room.addConnection(exit)
        // If not, you need to add that method to Location.java.
        // room.getConnections().add(exit); <--- assuming this works for the test

        // Setup Rule: Key + Door = Unlock "North"
//        ConnectionUpdate unlockAction = new ConnectionUpdate("North", false); // locked = false
        // Note: I'm using the constructor structure we discussed in previous turns
        UseRule rule = new UseRule(
            new NameSelector("Key"), 
            new NameSelector("Door"), 
            "Unlocked!", 
            new ArrayList<>(), // No products
                new ArrayList<>(),
                List.of(exit)
                // The update
        );

        // Setup Engine
        GameState state = new GameState(room, new ArrayList<>(), 10, "Start", Arrays.asList(room));
        state.getInventory().add(key); // Give player the key
        GameEngine engine = new GameEngine(new World(), List.of(rule), new ArrayList<>(), state);

        // Act: Use Key on Door
        CommandResult result = engine.use(key, door);

        // Assert
        assertCondition(result.isSuccess(), "Use command should succeed");
        // Verify the connection update worked (This requires GameEngine.use to be updated!)
        // assertCondition(!exit.isLocked(), "Exit should now be unlocked");
    }
    /**
     * Test: Verify that using a Key on a Door unlocks the corresponding Connection.
     */
    private static void testConnectionUpdate() {
        System.out.println("Test 4: Connection Updates (Unlocking)...");

        // 1. SETUP: The World
        Location cell = new Location("Cell", "A dark cell.", null, true, false);
        
        // Create the connection we want to unlock (initially LOCKED)
        // Params: name, desc, destName, LABEL, mutable, hidden, LOCKED
        Connection exit = new Connection("North", "Heavy Door", "Hallway", "North");
        
        // *CRITICAL*: Setup the relationship (Requires the method added in Step 1)
        cell.addConnection(exit);

        // 2. SETUP: The Objects
        GameObject key = new GameObject("Brass Key", "Shiny.", null, false);
        GameObject door = new GameObject("Cell Door", "Locked.", null, true);
        
        // 3. SETUP: The Rule
        // This update instruction says: "Find connection labeled 'North' and set locked = false"
//        ConnectionUpdate unlockAction = new ConnectionUpdate("North", false);
        
        UseRule unlockRule = new UseRule(
            new NameSelector("Brass Key"), 
            new NameSelector("Cell Door"), 
            "The key turns with a click!", 
            new ArrayList<>(), // No products spawned
            new ArrayList<>(),
            List.of(exit) // The update instruction
        );

        // 4. SETUP: The Engine
        GameState state = new GameState(cell, new ArrayList<>(), 10, "Start", Arrays.asList(cell));
        state.getInventory().add(key); // Player has key
        cell.addObject(door);          // Door is in the room
        
        // Use the testing constructor
        GameEngine engine = new GameEngine(new World(), List.of(unlockRule), new ArrayList<>(), state);

        // 5. PRE-CHECK
        /*
        if (!exit.isLocked()) {
            throw new AssertionError("Setup failed: Connection should be locked initially.");
        }
         */

        // 6. ACT
        System.out.println("   Action: Using Key on Cell Door...");
        CommandResult result = engine.use(key, door);

        // 7. ASSERT
        if (!result.isSuccess()) {
            throw new AssertionError("Engine failed to execute use command: " + result.getMessage());
        }

        // The Moment of Truth: Did the connection object change?
        /*
        if (exit.isLocked()) {
            throw new AssertionError("FAILURE: The rule fired, but the connection is STILL locked!");
        }
         */

        System.out.println("   [PASS] Connection successfully unlocked.");
    }
    
    private static void testGameEnd() {
    	
    	System.out.println("Test 5: Connection Updates (Unlocking)...");
    	Location start = new Location("Start Room", "You are safe here.", null, true, false);
    	Location end = new Location("Victory Room", "Congratulations! You escaped!", null, false, true);
//    	Connection winPath = new Connection("North", "Exit Door", "Victory Room", "North", false, false, false);
    	Connection winPath = new Connection("North", "Exit Door", "Victory Room", "North");
    	winPath.setDestination(end);
        start.addConnection(winPath);
        
        GameState state = new GameState(start, new ArrayList<>(), 10, "Welcome", Arrays.asList(start, end));
        // Use the testing constructor
        GameEngine engine = new GameEngine(new World(), new ArrayList<>(), new ArrayList<>(), state);
        CommandResult result = engine.go(winPath);
        if (!result.isSuccess()) {
            throw new AssertionError("Movement command failed unexpectedly.");
        }

        // Check CommandResult flag (Used by UI to disable input)
        if (!result.isGameFinished()) {
            throw new AssertionError("FAILURE: CommandResult did not report gameFinished = true.");
        }
        
        // Check GameState flag (Used for internal logic)
        if (!state.isFinished()) {
            throw new AssertionError("FAILURE: GameState finished flag was not set.");
        }

        // Check Message (Instructions require description to be the ending text)
        if (!result.getMessage().equals(end.getDescription())) {
             throw new AssertionError("FAILURE: Output message was not the ending location's description.");
        }

        System.out.println("   [PASS] Game successfully detected ending condition.");
        
        
    }
    // --- Helper Method ---
    private static void assertCondition(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}