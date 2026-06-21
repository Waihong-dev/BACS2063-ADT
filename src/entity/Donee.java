package entity;

import adt.ArrayList;
import java.io.Serializable;
import java.util.Date;
import java.util.Iterator;
import java.util.Objects;

public class Donee implements Iterable<Donee>, Serializable {

    private static final long serialVersionUID = 1L;

    private String doneeId;
    private String doneeName;
    private String doneeType;
    private String phoneNum;
    private String address;
    private Date date;

    private ArrayList<Donation> donations;

    public Donee() {
    }

    public Donee(String doneeId) {
        this.doneeId = doneeId;
    }

    public Donee(String doneeId, String doneeName, String doneeType, String phoneNum, String address) {
        this.doneeId = doneeId;
        this.doneeName = doneeName;
        this.doneeType = doneeType;
        this.phoneNum = phoneNum;
        this.address = address;
        this.date = new Date();
    }

    public Donee(String doneeName, String doneeType, String phoneNum, String address) {
        this.doneeName = doneeName;
        this.doneeType = doneeType;
        this.phoneNum = phoneNum;
        this.address = address;
        this.date = new Date();
    }

    
    public void addDonation(Donation donation) {
        this.donations.add(donation);
    }

    public String getDoneeId() {
        return doneeId;
    }

    public void setDoneeId(String doneeId) {
        this.doneeId = doneeId;
    }

    public String getDoneeName() {
        return doneeName;
    }

    public void setDoneeName(String doneeName) {
        this.doneeName = doneeName;
    }

    public String getDoneeType() {
        return doneeType;
    }

    public void setDoneeType(String doneeType) {
        this.doneeType = doneeType;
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

    public void setDonations(ArrayList<Donation> donations) {
        this.donations = donations;
    }

    @Override
    public String toString() {
        return doneeId + '#'
                + doneeName + '#'
                + doneeType + '#'
                + phoneNum + '#'
                + address + "#"
                + date;
    }

    @Override
    public Iterator<Donee> iterator() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public int hashCode() {
        int hash = 5;
        hash = 89 * hash + Objects.hashCode(this.doneeId);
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
        final Donee other = (Donee) obj;
        return Objects.equals(this.doneeId, other.doneeId);
    }

}
