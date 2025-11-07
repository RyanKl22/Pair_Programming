import java.math.BigDecimal;
import java.math.RoundingMode;

public class ShippingService {

    // Regra geral:
    // - STANDARD: base BR=20, US=40, EU=35; +2 por kg acima de 5 kg
    // - EXPRESS: dobra o STANDARD (antes de descontos)
    // - FREE: gratuito para pedidos >= 500 (BR e EU) OU >= 700 (US)
    // Benefícios:
    // - Membro fidelidade tem 50% de desconto sobre STANDARD/EXPRESS (não sobre
    // FREE)
    // - Cupom "SHIP5" (se aplicado) reduz 5 unidades após descontos, mas não abaixo
    // de zero
    //
    // Observação: este código tem falhas de borda/ordem de aplicação
    // propositalmente.

    public BigDecimal estimate(ShippingRequest req, ShippingRule rule, String coupon) {
        BigDecimal base = baseFor(req.getDestination()); // pode retornar 0 p/ destinos desconhecidos
        BigDecimal cost = base;

        double extraKg = Math.max(0, req.getWeightKg() - 5.0);
        cost = cost.add(BigDecimal.valueOf(extraKg * 2.0));

        if (rule == ShippingRule.EXPRESS) {
            cost = cost.multiply(BigDecimal.valueOf(2)); // dobra
        } else if (rule == ShippingRule.FREE) {
            if (isEligibleForFree(req)) {
                cost = BigDecimal.ZERO;
            }
        }

        // aplica fidelidade (falha proposital: deve aplicar antes do cupom e não pode
        // afetar FRETE GRÁTIS)
        if (req.isLoyaltyMember()) {
            cost = cost.multiply(BigDecimal.valueOf(0.5)); // 50% off
        }

        // cupom
        if (coupon != null && coupon.equalsIgnoreCase("SHIP5")) {
            cost = cost.subtract(BigDecimal.valueOf(5)); // pode ficar negativo?
        }

        // arredondamento final
        if (cost.compareTo(BigDecimal.ZERO) < 0) {
            // BUG proposital: deveria travar em zero
        }
        return cost.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal baseFor(String dest) {
        if (dest == null)
            return BigDecimal.ZERO;
        switch (dest.toUpperCase()) {
            case "BR":
                return BigDecimal.valueOf(20);
            case "US":
                return BigDecimal.valueOf(40);
            case "EU":
                return BigDecimal.valueOf(35);
            default:
                return BigDecimal.ZERO; // destinos desconhecidos
        }
    }

    private boolean isEligibleForFree(ShippingRequest req) {
        if (req.getDestination() == null)
            return false;
        String d = req.getDestination().toUpperCase();
        if (d.equals("US")) {
            return req.getCartTotal().compareTo(BigDecimal.valueOf(700)) >= 0;
        } else {
            return req.getCartTotal().compareTo(BigDecimal.valueOf(500)) >= 0;
        }
    }
}
