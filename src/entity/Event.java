package entity;

import adt.ArrayList;
import java.io.Serializable;
import java.util.Iterator;
import java.util.Objects;

public class Event implements Iterable<Event>, Serializable{

    private String eventId;
    private String eventName;
    private String eventDate;  
    private String eventTime;
    private String location;
    private String description;
    private ArrayList<Volunteer> volunteers;  // List of volunteers assigned to the event

    public Event() {
    }
    
    public Event(String eventId) {
        this.eventId = eventId;
    }

    public Event(String eventId, String eventName, String eventDate, String eventTime, String location, String description) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.eventDate = eventDate;
        this.eventTime = eventTime;
        this.location = location;
        this.description = description;
    }

    // Getters and Setters
    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getEventDate() {
        return eventDate;
    }

    public void setEventDate(String eventDate) {
        this.eventDate = eventDate;
    }

    public String getEventTime() {
        return eventTime;
    }

    public void setEventTime(String eventTime) {
        this.eventTime = eventTime;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ArrayList<Volunteer> getVolunteers() {
        return volunteers;
    }

    public void setVolunteers(ArrayList<Volunteer> volunteers) {
        this.volunteers = volunteers;
    }

    @Override
    public String toString() {
        return eventId + '#'
                + eventName + '#'
                + eventDate + '#'
                + eventTime + '#'
                + location + "#"
                + description;
    }

    @Override
    public Iterator<Event> iterator() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public int hashCode() {
        int hash = 7;
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final Event other = (Event) obj;
        return Objects.equals(this.eventId, other.eventId);
    }
    
    
}
