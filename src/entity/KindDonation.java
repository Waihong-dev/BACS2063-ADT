package entity;

public class KindDonation extends Donation {

    private String itemType;
    private double quantity;

    public KindDonation() {
        super();
    }

    public KindDonation(String donationId, String donorId, String doneeId, String itemType, double quantity) {
        super(donationId, donorId, doneeId);
        this.itemType = itemType;
        this.quantity = quantity;
    }

    // Getters and Setters
    public String getItemType() {
        return itemType;
    }

    public void setItemType(String itemType) {
        this.itemType = itemType;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return super.toString() + '#' + itemType + '#' + quantity;
    }
}
