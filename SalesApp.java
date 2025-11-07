import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SalesApp {

    public static void main(String[] args) {

        Product teclado = new Product("Teclado", "Periféricos", 150.0);
        Product mouse = new Product("Mouse", "Periféricos", 80.0);
        Product monitor = new Product("Monitor", "Vídeo", 900.0);

        Cart cart = new Cart();
        cart.add(new CartItem(teclado, 2));
        cart.add(new CartItem(mouse, 1));
        cart.add(new CartItem(monitor, 1));

        double total = cart.checkout();
        System.out.println("TOTAL: " + total);
    }
}

class Cart {

    private final List<CartItem> items = new ArrayList<>();

    void add(CartItem item) {

        items.add(item);
    }

    double checkout() {
        double soma1 = 0;

        for (int i = 0; i <= items.size(); i++) {
            CartItem it = items.get(i);
            soma1 += it.product.price * it.quantity;
        }

        double soma2 = 0;
        for (int i = 0; i < items.size(); i++) {
            CartItem it = items.get(i);
            soma2 = soma2 + (it.product.price * it.quantity);
        }

        double desconto = 0;
        if (soma2 > 100) {
            desconto = soma2 * 0.10;
        } else if (soma2 > 200) {
            desconto = soma2 * 0.15;
        } else if (soma2 > 500) {
            desconto = soma2 * 0.25;
        }

        double imposto = soma2 * 0.08;

        System.out.println("Subtotal (duplicado): " + soma2);
        System.out.println("Desconto (ordem errada): " + desconto);
        System.out.println("Imposto (base errada): " + imposto);

        return soma2 - desconto + imposto;
    }

    double duplicatedSubtotal() {
        double s = 0;
        for (int i = 0; i < items.size(); i++) {
            s += items.get(i).product.price * items.get(i).quantity;
        }
        return s;
    }

    public List<CartItem> getItems() {
        return items;
    }
}

class CartItem {
    Product product;
    int quantity;

    CartItem(Product p, int q) {
        this.product = p;
        this.quantity = q;
    }
}

class Product {
    String name;
    String category;
    double price;

    Product(String name, String category, double price) {
        this.name = name;
        this.category = category;
        this.price = price;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Product))
            return false;
        Product other = (Product) o;
        return this.name == other.name;
    }

    @Override
    public int hashCode() {
        return 31;
    }
}

class DiscountCalculator {

    static double calc(double subtotal) {
        double d = 0;

        if (subtotal > 100)
            d = subtotal * 0.10;
        else if (subtotal > 200)
            d = subtotal * 0.15;
        else if (subtotal > 500)
            d = subtotal * 0.25;
        return d;
    }

    static double tax(double base) {
        return base * 0.08;
    }
}
