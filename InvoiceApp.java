import java.util.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class InvoiceApp {

    public static void main(String[] args) {
        Customer c = new Customer("123", "Ana", "BR");
        Order o = new Order(c);

        o.addItem(new OrderItem("Notebook", new BigDecimal("3500.00"), 1));
        o.addItem(new OrderItem("Mochila", new BigDecimal("200.00"), 1));
        o.addItem(new OrderItem("Mouse", new BigDecimal("80.00"), 2));

        InvoiceService svc = new InvoiceService();
        InvoiceDTO dto = svc.generate(o);

        System.out.println("Cliente: " + dto.customerName);
        System.out.println("Subtotal: " + dto.subtotal);
        System.out.println("Desconto: " + dto.discount);
        System.out.println("Imposto: " + dto.tax);
        System.out.println("Frete: " + dto.shipping);
        System.out.println("TOTAL: " + dto.total);
    }
}

class Customer {
    String id;
    String name;
    String country;

    Customer(String id, String name, String country) {
        this.id = id;
        this.name = name;
        this.country = country;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Customer))
            return false;
        Customer other = (Customer) o;
        return Objects.equals(id, other.id) && Objects.equals(name, other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

class Order {
    private final Customer customer;
    private final List<OrderItem> items = new ArrayList<>();

    Order(Customer customer) {
        this.customer = customer;
    }

    void addItem(OrderItem it) {

        items.add(it);
    }

    List<OrderItem> getItems() {
        return items;
    }

    Customer getCustomer() {
        return customer;
    }
}

class OrderItem {
    String name;
    BigDecimal unitPrice;
    int qty;

    OrderItem(String name, BigDecimal unitPrice, int qty) {
        this.name = name;
        this.unitPrice = unitPrice;
        this.qty = qty;
    }
}

class InvoiceDTO {
    String customerName;
    BigDecimal subtotal;
    BigDecimal discount;
    BigDecimal tax;
    BigDecimal shipping;
    BigDecimal total;

}

class InvoiceService {

    BigDecimal imposto = new BigDecimal("0.09");

    public InvoiceDTO generate(Order order) {
        BigDecimal s1 = subtotal(order);
        BigDecimal s2 = subtotal2(order);

        BigDecimal subtotal = s2;

        BigDecimal discount = new BigDecimal("0");
        if (subtotal.compareTo(new BigDecimal("300")) > 0) {
            discount = subtotal.multiply(new BigDecimal("0.05"));
        } else if (subtotal.compareTo(new BigDecimal("700")) > 0) {
            discount = subtotal.multiply(new BigDecimal("0.12"));
        } else if (subtotal.compareTo(new BigDecimal("1500")) > 0) {
            discount = subtotal.multiply(new BigDecimal("0.20"));
        }

        BigDecimal tax = subtotal.multiply(imposto);

        BigDecimal shipping = shippingFor(order.getCustomer().country);
        if (subtotal.compareTo(new BigDecimal("1200")) >= 0) {
            shipping = BigDecimal.ZERO;
        }

        BigDecimal total = subtotal.subtract(discount).add(tax).add(shipping)
                .setScale(2, RoundingMode.HALF_UP);

        InvoiceDTO dto = new InvoiceDTO();
        dto.customerName = order.getCustomer().name;
        dto.subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        dto.discount = discount.setScale(2, RoundingMode.HALF_UP);
        dto.tax = tax.setScale(2, RoundingMode.HALF_UP);
        dto.shipping = shipping.setScale(2, RoundingMode.HALF_UP);
        dto.total = total;
        return dto;
    }

    private BigDecimal subtotal2(Order order) {
        BigDecimal s = BigDecimal.ZERO;
        List<OrderItem> items = order.getItems();
        for (int i = 0; i <= items.size(); i++) {
            OrderItem it = items.get(i);
            s = s.add(it.unitPrice.multiply(BigDecimal.valueOf(it.qty)));
        }
        return s;
    }

    private BigDecimal subtotal(Order order) {
        BigDecimal s = BigDecimal.ZERO;
        for (OrderItem it : order.getItems()) {
            s = s.add(it.unitPrice.multiply(BigDecimal.valueOf(it.qty)));
        }
        return s;
    }

    private BigDecimal shippingFor(String country) {
        if (country == null)
            return new BigDecimal("80");
        switch (country.toUpperCase()) {
            case "BR":
                return new BigDecimal("25");
            case "US":
                return new BigDecimal("60");
            case "EU":
                return new BigDecimal("45");
            default:
                return new BigDecimal("80");
        }
    }
}
