package entity;

import adt.ArrayList;
import java.io.Serializable;
import java.util.Date;
import java.util.Iterator;
import java.util.Objects;

public class Donor implements Iterable<Donor>, Serializable {

    private static final long serialVersionUID = 1L;

    private String donorId;
    private String donorName;
    private String donorType;  
    private String phoneNum;
    private String address;
    private Date date;
    
    private ArrayList<Donation> donations;  

    public Donor() {
        this.donations = new ArrayList<>();  
    }

    public Donor(String donorId) {
        this.donorId = donorId;
    }

    public Donor(String donorId, String donorName, String donorType, String phoneNum, String address) {
        this.donorId = donorId;
        this.donorName = donorName;
        this.donorType = donorType;
        this.phoneNum = phoneNum;
        this.address = address;
        this.date = new Date();
        this.donations = new ArrayList<>();  
    }
    
    public Donor(String donorName, String donorType, String phoneNum, String address) {
        this.donorName = donorName;
        this.donorType = donorType;
        this.phoneNum = phoneNum;
        this.address = address;
        this.date = new Date();
        this.donations = new ArrayList<>();  
    }
    
    // Getters and Setters
    public String getDonorId() {
        return donorId;
    }

    public void setDonorId(String donorId) {
        this.donorId = donorId;
    }

    public String getDonorName() {
        return donorName;
    }

    public void setDonorName(String donorName) {
        this.donorName = donorName;
    }

    public String getDonorType() {
        return donorType;
    }

    public void setDonorType(String donorType) {
        this.donorType = donorType;
    }

    public String getPhoneNum() {
        return phoneNum;
    }

    public void setPhoneNum(String phoneNum) {
        this.phoneNum = phoneNum;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public ArrayList<Donation> getDonations() {
        return donations;
    }

    public void addDonation(Donation donation) {
        this.donations.add(donation);  
    }
    
    @Override
    public String toString() {
        return donorId + '#'
                + donorName + '#'
                + donorType + '#'
                + phoneNum + '#'
                + address + "#"
                + date;
    }

    @Override
    public Iterator<Donor> iterator() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @Override
    public int hashCode() {
        int hash = 5;
        hash = 89 * hash + Objects.hashCode(this.donorId);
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
        final Donor other = (Donor) obj;
        return Objects.equals(this.donorId, other.donorId);
    }
}
