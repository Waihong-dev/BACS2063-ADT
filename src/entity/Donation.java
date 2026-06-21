package entity;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

public class Donation implements Serializable {

    private static final long serialVersionUID = 1L;

    private String donationId;
    private String donorId;
    private String doneeId;
    public Date donationDate;
   

    public Donation() {
        this.donationDate = new Date();
    }

    public Donation(String donationId){
        this.donationId = donationId;
    }
    
    public Donation(String donationId, String donorId, String doneeId) {
        this.donationId = donationId;
        this.donorId = donorId;
        this.doneeId = doneeId;
        this.donationDate = new Date();
    }

    // Getters and Setters
    public String getDonationId() {
        return donationId;
    }

    public void setDonationId(String donationId) {
        this.donationId = donationId;
    }

    public String getDonorId() {
        return donorId;
    }

    public void setDonorId(String donorId) {
        this.donorId = donorId;
    }

    public String getDoneeId() {
        return doneeId;
    }

    public void setDoneeId(String doneeId) {
        this.doneeId = doneeId;
    }

    public Date getDonationDate() {
        return donationDate;
    }

    public void setDonationDate(Date donationDate) {
        this.donationDate = donationDate;
    }

    @Override
    public String toString() {
        return donationId + '#' + donorId + '#' + doneeId + '#' + donationDate;
    }

    @Override
    public int hashCode() {
        int hash = 5;
        hash = 79 * hash + Objects.hashCode(this.donationId);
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
       
        final Donation other = (Donation) obj;
        return Objects.equals(this.donationId, other.donationId);
    }

    

    
    
    
}
