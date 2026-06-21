/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package entity;

import adt.ArrayList;
import adt.DoublyLinkedList;
import java.util.Date;
import java.util.Iterator;
import java.util.Objects;

/**
 *
 * @author howen
 */
public class Volunteer {
    private String volunteerID;
    private String volunteerName;
    private String volunteerAge;
    private String volunteerType;
    private String volunteerContact;
    private Date date;
    private ArrayList<Event> joinedEvents;


    public Volunteer(String volunteerID, String volunteerName, String volunteerAge, String volunteerType, String volunteerContact) {
        this.volunteerID = volunteerID;
        this.volunteerName = volunteerName;
        this.volunteerAge = volunteerAge;
        this.volunteerType = volunteerType;
        this.volunteerContact = volunteerContact;
        this.date = new Date();
    }
    
    public Volunteer(String volunteerName, String volunteerAge, String volunteerType, String volunteerContact) {
        this.volunteerName = volunteerName;
        this.volunteerAge = volunteerAge;
        this.volunteerType = volunteerType;
        this.volunteerContact = volunteerContact;
        this.date = new Date();
    }

    public Volunteer() {
    }

    // Getters and Setters
    public String getVolunteerID() {
        return volunteerID;
    }

    public void setVolunteerID(String volunteerID) {
        this.volunteerID = volunteerID;
    }

    public String getVolunteerName() {
        return volunteerName;
    }

    public void setVolunteerName(String volunteerName) {
        this.volunteerName = volunteerName;
    }

    public String getVolunteerAge() {
        return volunteerAge;
    }

    public void setVolunteerAge(String volunteerAge) {
        this.volunteerAge = volunteerAge;
    }

    public String getVolunteerType() {
        return volunteerType;
    }

    public void setVolunteerType(String volunteerType) {
        this.volunteerType = volunteerType;
    }

    public String getVolunteerContact() {
        return volunteerContact;
    }

    public void setVolunteerContact(String volunteerContact) {
        this.volunteerContact = volunteerContact;
    }
    
        public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
    public ArrayList<Event> getJoinedEvents() {
        return joinedEvents;
    }

    public void setJoinedEvents(ArrayList<Event> joinedEvents) {
        this.joinedEvents = joinedEvents;
    }

    @Override
    public String toString() {
        return  volunteerID + '#'
                + volunteerName + '#'
                + volunteerAge + '#'
                + volunteerType + '#'
                + volunteerContact + "#"
                + date ;
    }

    public void setName(String newName) {
        if (newName == null || newName.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty.");
        }
    }
    
    public Iterator<Volunteer> iterator() {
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
        final Volunteer other = (Volunteer) obj;
        return Objects.equals(this.volunteerID, other.volunteerID);
    }
    
    
    
}

