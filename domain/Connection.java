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
    		String label
    		){
        
    	super(name, description, null, true);
    	
        this.destinationName = destinationName;
        this.label = label;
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
    
}
