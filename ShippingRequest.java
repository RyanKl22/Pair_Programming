import java.math.BigDecimal;
import java.util.Objects;

public class ShippingRequest {
    private final BigDecimal cartTotal; // total do carrinho
    private final double weightKg; // peso total
    private final String destination; // "BR", "US", "EU", etc.
    private final boolean loyaltyMember; // cliente fidelidade?

    public ShippingRequest(BigDecimal cartTotal, double weightKg, String destination, boolean loyaltyMember) {
        this.cartTotal = cartTotal;
        this.weightKg = weightKg;
        this.destination = destination;
        this.loyaltyMember = loyaltyMember;
    }

    public BigDecimal getCartTotal() {
        return cartTotal;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public String getDestination() {
        return destination;
    }

    public boolean isLoyaltyMember() {
        return loyaltyMember;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ShippingRequest))
            return false;
        ShippingRequest other = (ShippingRequest) o;
        return Objects.equals(cartTotal, other.cartTotal)
                && weightKg == other.weightKg
                && Objects.equals(destination, other.destination)
                && loyaltyMember == other.loyaltyMember;
    }

    @Override
    public int hashCode() {
        return Objects.hash(cartTotal, weightKg, destination, loyaltyMember);
    }
}
