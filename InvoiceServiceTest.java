import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes de funcionamento para o desafio "InvoiceApp".
 * Validam o comportamento correto esperado após a refatoração.
 * Com o código atual (deliberadamente problemático), alguns testes falharão.
 */
public class InvoiceServiceTest {

    // ---------- Helpers ----------

    private Order baseOrderBR() {
        Customer c = new Customer("123", "Ana", "BR");
        Order o = new Order(c);
        o.addItem(new OrderItem("Notebook", new BigDecimal("3500.00"), 1));
        o.addItem(new OrderItem("Mochila", new BigDecimal("200.00"), 1));
        o.addItem(new OrderItem("Mouse", new BigDecimal("80.00"), 2));
        return o;
    }

    private BigDecimal scale2(BigDecimal v) {
        return v.setScale(2, RoundingMode.HALF_UP);
    }

    // ---------- Casos principais ----------

    @Test
    @DisplayName("Cenário principal (BR): total esperado deve ser 1553,26")
    void mainScenarioBR_TotalExpected() {
        Order o = baseOrderBR();
        InvoiceService svc = new InvoiceService();
        InvoiceDTO dto = svc.generate(o);

        assertEquals(new BigDecimal("1553.26"), dto.total,
                "Total final não bate com a regra de negócio esperada para BR.");
    }

    @Test
    @DisplayName("Imposto deve ser calculado sobre (subtotal - desconto)")
    void taxOnSubtotalMinusDiscount() {
        Order o = baseOrderBR();
        InvoiceService svc = new InvoiceService();
        InvoiceDTO dto = svc.generate(o);

        BigDecimal expectedTaxBase = dto.subtotal.subtract(dto.discount);
        BigDecimal expectedTax = scale2(expectedTaxBase.multiply(new BigDecimal("0.09")));
        assertEquals(expectedTax, dto.tax,
                "Imposto precisa incidir sobre (subtotal - desconto), não sobre subtotal bruto.");
    }

    @ParameterizedTest(name = "Descontos por faixa: subtotal={0} -> desconto={1}")
    @CsvSource({
            // Formato: subtotal, descontoEsperado
            "350, 17.50", // 5% (>300)
            "800, 96.00", // 12% (>700)
            "1600, 320.00" // 20% (>1500)
    })
    @DisplayName("Descontos por faixa (sempre a maior faixa aplicável)")
    void discountTiers(BigDecimal subtotal, BigDecimal expectedDiscount) {
        // Monta pedido sintético para atingir subtotais
        Customer c = new Customer("X", "Y", "BR");
        Order o = new Order(c);
        o.addItem(new OrderItem("Item", BigDecimal.ONE, subtotal.intValue())); // 1 * qty = subtotal aproximado
        // Ajuste fino para garantir o subtotal exato em moeda
        // (Como BigDecimal.ONE * qty dá valor inteiro, serve para estes casos)

        InvoiceService svc = new InvoiceService();
        InvoiceDTO dto = svc.generate(o);

        assertEquals(scale2(expectedDiscount), dto.discount,
                "Desconto de faixa não aplicado corretamente.");
    }

    @ParameterizedTest(name = "Frete base por país: {0} -> frete {1}")
    @CsvSource({
            "BR, 25.00",
            "US, 60.00",
            "EU, 45.00",
            "AR, 80.00",
            "'', 80.00"
    })
    @DisplayName("Frete base por país")
    void shippingBaseByCountry(String country, BigDecimal expectedShipping) {
        Customer c = new Customer("1", "Z", country == null || country.isBlank() ? null : country);
        Order o = new Order(c);
        o.addItem(new OrderItem("X", new BigDecimal("100.00"), 1)); // subtotal pequeno

        InvoiceService svc = new InvoiceService();
        InvoiceDTO dto = svc.generate(o);

        assertEquals(scale2(expectedShipping), dto.shipping, "Frete base incorreto para o país.");
    }

    @Test
    @DisplayName("Frete grátis BR/EU quando (subtotal - desconto) >= 1200; US quando >= 1500")
    void shippingFreeThresholds() {
        // BR: deve ser grátis (subtotal 1300, sem desconto -> base >= 1200)
        Order br = new Order(new Customer("1", "A", "BR"));
        br.addItem(new OrderItem("Y", new BigDecimal("1300.00"), 1));
        InvoiceDTO dtoBr = new InvoiceService().generate(br);
        assertEquals(new BigDecimal("0.00"), dtoBr.shipping, "BR deveria ter frete grátis.");

        // EU: idem
        Order eu = new Order(new Customer("2", "B", "EU"));
        eu.addItem(new OrderItem("Y", new BigDecimal("1250.00"), 1));
        InvoiceDTO dtoEu = new InvoiceService().generate(eu);
        assertEquals(new BigDecimal("0.00"), dtoEu.shipping, "EU deveria ter frete grátis.");

        // US: precisa de 1500
        Order us = new Order(new Customer("3", "C", "US"));
        us.addItem(new OrderItem("Y", new BigDecimal("1400.00"), 1)); // abaixo do limiar
        InvoiceDTO dtoUs = new InvoiceService().generate(us);
        assertNotEquals(new BigDecimal("0.00"), dtoUs.shipping, "US não deveria ser grátis abaixo de 1500.");

        us = new Order(new Customer("3", "C", "US"));
        us.addItem(new OrderItem("Y", new BigDecimal("1500.00"), 1)); // exatamente limiar
        dtoUs = new InvoiceService().generate(us);
        assertEquals(new BigDecimal("0.00"), dtoUs.shipping, "US deveria ser grátis a partir de 1500.");
    }

    @Test
    @DisplayName("Outros países nunca ativam frete grátis (mantém 80)")
    void othersNoFreeShipping() {
        Order other = new Order(new Customer("9", "Out", "AR"));
        other.addItem(new OrderItem("Z", new BigDecimal("5000.00"), 1));
        InvoiceDTO dto = new InvoiceService().generate(other);
        assertEquals(new BigDecimal("80.00"), dto.shipping, "Países fora de BR/US/EU não têm frete grátis.");
    }

    // ---------- Qualidade de design esperada após refatoração ----------

    @Test
    @DisplayName("Order não deve vazar lista interna (getItems imutável)")
    void orderItemsShouldBeUnmodifiable() {
        Order o = baseOrderBR();
        List<OrderItem> items = o.getItems();
        assertThrows(UnsupportedOperationException.class, () -> items.add(
                new OrderItem("Hack", new BigDecimal("1.00"), 1)),
                "getItems deve retornar lista imutável/cópia defensiva.");
    }

    @Test
    @DisplayName("Customer.equals/hashCode consistentes (mesmo id => equals true e hash igual)")
    void customerEqualsHashConsistent() {
        Customer a = new Customer("id-1", "Ana", "BR");
        Customer b = new Customer("id-1", "Ana Maria", "US");

        assertTrue(a.equals(b) && b.equals(a), "Customers com mesmo id deveriam ser iguais (simetria).");
        assertEquals(a.hashCode(), b.hashCode(), "hashCode deve ser consistente com equals.");
    }
}
