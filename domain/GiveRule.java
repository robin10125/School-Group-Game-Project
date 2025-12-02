package domain;

import java.util.HashMap;
import java.util.Map;

/**
 * File: GiveRule.java
 * Description: Encodes the rule for giving an object to a character and receiving rewards in return.
 * Authors: 
 * Robin Hylands 
 * 
 */
 /**
 * GiveRule implements a rule that is satisfied when a specific character is offered an object that matches the offered selector.
 */
public class GiveRule {

    private String characterName;
    private Selector offeredSelector;
    private String narration;
    private boolean endGame;
    private Map<GameObject, Integer> rewards = new HashMap<>(); // Map of reward objects to quantities

    /**
     * Constructs a new get rule.
     *
     * @param characterName   the name of the character the rule applies to
     * @param offeredSelector selector describing the offered object
     * @param narration       narration to display when the rule fires
     * @param rewards         map of reward objects to quantities granted to the player
     */
    public GiveRule(
    		String characterName, 
    		Selector offeredSelector,
            String narration, 
            boolean endGame, 
            Map<GameObject, Integer> rewards
            ) {
        this.characterName = characterName;
        this.offeredSelector = offeredSelector;
        this.narration = narration;
        this.endGame = endGame;
        if (rewards != null) {
            this.rewards.putAll(rewards);
        }
    }

    /**
     * Returns the name of the character this rule applies to.
     *
     * @return the character name
     */
    public String getCharacterName() {
        return characterName;
    }

    /**
     * Returns the selector that matches the offered object.
     *
     * @return the offered object selector
     */
    public Selector getOfferedSelector() {
        return offeredSelector;
    }

    /**
     * Returns the narration associated with this rule.
     *
     * @return the narration string
     */
    public String getNarration() {
        return narration;
    }
    
    /**
     * Returns whether give rule ends the game.
     *
     * @return true if game ends, otherwise false
     */
    public boolean endsGame() {
        return endGame;
    }


    /**
     * Returns the map of reward objects to quantities granted when this rule fires.
     *
     * @return a map of reward objects to quantities
     */
    public Map<GameObject, Integer> getRewards() {
        return new HashMap<>(rewards);
    }

    /**
     * Checks whether this rule applies to the given character.
     *
     * @param c the character being offered an object
     * @return {@code true} if the rule is defined for this character
     */
    public boolean appliesTo(Character c) {
        return c != null && characterName != null && characterName.equalsIgnoreCase(c.getName());
    }

    /**
     * Determines whether this rule matches the offered object.
     *
     * @param offered the object being offered
     * @return {@code true} if the offered object satisfies the selector
     */
    public boolean matches(GameObject offered) {
        return offeredSelector.matches(offered);
    }

    /**
     * Determines whether this rule matches the given character and item.
     *
     * @param c the character being offered an object
     * @param item the object being offered
     * @return {@code true} if the rule applies to the character and the item matches
     */
    public boolean matches(Character c, GameObject item) {
        return appliesTo(c) && matches(item);
    }
}
