package domain;

/**
 * File: Connection.java
 * Description: Represents a labelled connection from one location to another, used for navigation in the game world.
 * Authors: 
 * Robin Hylands 
 * 
 */
 /**  
 * Connection implements a human-readable label, the name of the destination, and a cached reference to the destination location.
 */
public class Connection extends GameObject{
	
    private String destinationName;
    private Location destination;
    private boolean hidden;
    private boolean locked;
    private boolean mutable;
    private String label;

    /**
     * Constructs a new connection.
     *
     * @param name           	the name of the connection
     * @param destinationName 	the name of the destination location
     * @param description		the description of the connection
     */
    public Connection(
    		String name, 
    		String description,
    		String destinationName,  
    		String label,
    		boolean mutable,
    		boolean hidden,
    		boolean locked
    		){
        
    	super(name, description, null, true);
    	
        this.destinationName = destinationName;
        this.mutable = mutable;
        this.hidden = hidden;
        this.locked = locked;
        this.label = label;
    }
    /**
     * Check if connection destination is mutable
     * @return mutable true if mutable, false if not
     */
    public boolean isMutable() {
    	return mutable;
    }
    
    /**
     * Checks if the connection can be used
     * @return hidden whether connection is hidden
     */
    public boolean isHidden() {
        return hidden;
    }

    /**
     * Checks if the connection is locked
     * @return locked whether connection is locked
     */
    public boolean isLocked() {
        return locked;
    }
    /**
     * Returns the label of this connection.
     *
     * @return the connection label
     */
    public String getLabel() {
        return label;
    }
    
    /**
     * Returns the name of the destination location.
     *
     * @return the destination location name
     */
    public String getDestinationName() {
        return destinationName;
    }

    /**
     * Returns the destination location object.
     *
     * @return the {@link Location} this connection leads to, or {@code null} if not resolved
     */
    public Location getDestination() {
        return destination;
    }

    /**
     * Sets the destination location object after it has been resolved.
     *
     * @param destination the location this connection should lead to
     */
    public void setDestination(Location destination) {
        this.destination = destination;
    }
    
    /**
     * Sets the destination location object after it has been resolved.
     *
     * @param destination the location this connection should lead to
     */
    public void setLocked(boolean status) {
        this.locked = status;
    }
    
    /**
     * Sets the destination location object after it has been resolved.
     *
     * @param destination the location this connection should lead to
     */
    public void setHidden(boolean status) {
        this.hidden = status;
    }
}
