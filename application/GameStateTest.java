package application;

import domain.Location;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the GameState class.
 * These tests verify construction, turn counting, game finishing,
 * and location unlocking behaviour.
 * Author: Sahilpreet Chhina
 */
public class GameStateTest {

    /**
     * Creates a simple Location object to use as a starting point in tests.
     */
    private Location makeStartLocation() {
        return new Location("Start", "Starting area", "start.png", true, false);
    }

    /**
     * Verifies that the GameState constructor correctly initializes
     * fields such as starting location, turn limit, and finished flag.
     */
    @Test
    void constructorInitializesFieldsCorrectly() {
        Location start = makeStartLocation();
        int turnLimit = 10;

        GameState state = new GameState(
                start,
                new ArrayList<>(),     // no starting items
                turnLimit,
                "Welcome!",
                List.of(start)         // list of all locations
        );

        assertEquals("Start", state.getCurrentLocationName());
        assertSame(start, state.getCurrentLocation());
        assertEquals(turnLimit, state.getTurnLimit());
        assertEquals(0, state.getTurnsTaken());
        assertFalse(state.isFinished());
    }

    /**
     * Tests turn counting logic and verifies that exceeding the turn limit
     * automatically ends the game in a loss.
     */
    @Test
    void incrementTurnsAndTurnLimitFinishTheGame() {
        Location start = makeStartLocation();
        int turnLimit = 2;

        GameState state = new GameState(
                start,
                new ArrayList<>(),
                turnLimit,
                "Welcome!",
                List.of(start)
        );

        state.incrementTurns();
        assertEquals(1, state.getTurnsTaken());
        assertFalse(state.hasTurnLimitReached());
        assertFalse(state.isFinished());

        state.incrementTurns();
        assertEquals(2, state.getTurnsTaken());
        assertFalse(state.hasTurnLimitReached());
        assertFalse(state.isFinished());

        // Third turn exceeds the turn limit
        state.incrementTurns();
        assertEquals(3, state.getTurnsTaken());
        assertTrue(state.hasTurnLimitReached());
        assertTrue(state.isFinished());
        assertFalse(state.isWon());
        assertTrue(state.getFinishMessage().contains("GAME OVER"));
    }

    /**
     * Ensures the finish() method correctly sets the game
     * to a finished and winning state with a custom message.
     */
    @Test
    void finishSetsFinishedAndWonFlags() {
        Location start = makeStartLocation();

        GameState state = new GameState(
                start,
                new ArrayList<>(),
                0,
                "Welcome!",
                List.of(start)
        );

        state.finish(true, "You win!");

        assertTrue(state.isFinished());
        assertTrue(state.isWon());
        assertEquals("You win!", state.getFinishMessage());
    }

    /**
     * Verifies that unlockLocation() correctly marks a location
     * as unlocked and stores this state internally.
     */
    @Test
    void unlockLocationMarksItAsUnlocked() {
        Location start = makeStartLocation();
        Location secret = new Location(
                "Secret Room", "Hidden area", "secret.png",
                false, false
        );

        GameState state = new GameState(
                start,
                new ArrayList<>(),
                0,
                "Welcome!",
                Arrays.asList(start, secret)
        );

        assertFalse(state.isLocationUnlocked("Secret Room"));

        state.unlockLocation("Secret Room");

        assertTrue(state.isLocationUnlocked("Secret Room"));
        assertTrue(state.getLocationsUnlocked().contains("Secret Room"));
    }
}
