package entity;

public class CashDonation extends Donation {

    private double amount;
    private String itemType;

    public CashDonation() {
        super();
    }

    public CashDonation(String donationId, String donorId, String doneeId, String itemType, double amount) {
        super(donationId, donorId, doneeId);
        this.amount = amount;
        this.itemType = itemType;
    }
  

    // Getters and Setters
    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getItemType() {
        return itemType;
    }

    public void setItemType(String itemType) {
        this.itemType = itemType;
    }

    @Override
    public String toString() {
        return super.toString() + '#' + itemType + '#' + amount;
    }
}
