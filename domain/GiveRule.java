package domain;

import java.util.HashMap;
import java.util.Map;

/**
 * File: GiveRule.java
 * Description: Encodes the rule for giving an object to a character and receiving rewards in return.
 * Authors: 
 * Robin Hylands 
 * Hassan Dakhil
 */
 /**
 * GiveRule implements a rule that is satisfied when a specific character is offered an object that matches the offered selector.
 */
public class GiveRule {

    private final String characterName;
    private final Selector offeredSelector;
    private final String narration;
    private final boolean endGame;
    private final Map<GameObject, Integer> rewards = new HashMap<>(); // Map of reward objects to quantities
    private boolean used = false; // Track if this rule has been used (prevents repeated rewards)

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
        return !used && appliesTo(c) && matches(item);
    }

    /**
     * Checks if this rule is a "talk rule" that fires when talking to the character
     * without giving an item (i.e., when item is null).
     * 
     * @param c the character being talked to
     * @return {@code true} if this rule should fire on talk (when item is null)
     */
    public boolean isTalkRule(Character c) {
        if (!appliesTo(c) || used) {
            return false;
        }
        // A talk rule is one where the selector matches null (no item given)
        // Check if selector is an AttributeSelector with "__ANY__" (special marker for null)
        if (offeredSelector instanceof AttributeSelector attrSel) {
            System.out.println("It is an attribute.");
            return "__ANY__".equals(attrSel.getAttribute());
        }
        // Or if it's a NameSelector with empty string (also used as null marker)
        if (offeredSelector instanceof NameSelector nameSel) {
            System.out.println("Yes! but " + (nameSel.getName() == null ? "Yes null" : nameSel.getName().isEmpty() + " <---"));
            return nameSel.getName() == null || nameSel.getName().isEmpty();
        }
        return false;
    }

    /**
     * Marks this rule as used, preventing it from firing again.
     */
    public void markAsUsed() {
        this.used = true;
    }

    /**
     * Checks if this rule has been used.
     * 
     * @return {@code true} if the rule has been used, {@code false} otherwise
     */
    public boolean isUsed() {
        return used;
    }
}
