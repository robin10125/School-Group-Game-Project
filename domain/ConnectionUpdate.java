package domain;

/**
 * File: ConnectionUpdate.java
 * Description: Helper class for updating connection parameters
 * Authors: 
 * Robin Hylands 
 * 
 */

/**
 * Represents a change to be applied to a connection (e.g., unlocking it).
 */
public class ConnectionUpdate {
    
    private String connectionLabel; // e.g., "North"
    private boolean locked;         // true = lock it, false = unlock it

    public ConnectionUpdate(String connectionLabel, boolean locked) {
        this.connectionLabel = connectionLabel;
        this.locked = locked;
    }

    public String getConnectionLabel() { return connectionLabel; }
    public boolean isLocked() { return locked; }
}