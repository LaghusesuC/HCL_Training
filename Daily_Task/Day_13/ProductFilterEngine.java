import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class ProductFilterEngine {

    public static void main(String[] args) {
        // Effectively-final variables captured by lambdas
        double maxPrice = 500.0;
        String targetCategory = "Electronics";

        // 4th kind of method reference: Constructor reference (ArrayList::new)
        Supplier<List<Product>> listSupplier = ArrayList::new;
        List<Product> products = listSupplier.get();
        products.addAll(List.of(
                new Product("P101", "Wireless Mouse", "Electronics", 29.99, true),
                new Product("P102", "Mechanical Keyboard", "Electronics", 120.00, true),
                new Product("P103", "4K Monitor", "Electronics", 650.00, true),
                new Product("P104", "USB-C Hub", "Electronics", 45.00, false),
                new Product("P105", "Office Chair", "Furniture", 240.00, true),
                new Product("P106", "Desk Lamp", "Home", 35.00, true)
        ));

        // 1. Composed Predicates (and / or / negate)
        // 3rd kind of method reference: Arbitrary instance method (Product::inStock)
        Predicate<Product> isInStock = Product::inStock;
        Predicate<Product> isUnderBudget = p -> p.price() <= maxPrice;
        Predicate<Product> isElectronics = p -> targetCategory.equalsIgnoreCase(p.category());
        Predicate<Product> isHome = p -> "Home".equalsIgnoreCase(p.category());

        Predicate<Product> affordableInStockElectronics = isInStock.and(isUnderBudget).and(isElectronics);
        Predicate<Product> outOfStockOrHome = isInStock.negate().or(isHome);

        // 2. Custom @FunctionalInterface
        DiscountRule tenPercentOff = price -> price * 0.90;

        // 3. Function chaining (andThen & compose)
        Function<Product, String> extractName = Product::name;             // 3rd kind: Product::name
        Function<String, String> toUpper = String::toUpperCase;          // 3rd kind: String::toUpperCase
        Function<String, String> addTag = name -> "[PROMO] " + name;
        Function<Product, String> formatPromoName = extractName.andThen(toUpper).andThen(addTag);

        Function<Double, Double> addTax = price -> price * 1.18;
        Function<Double, Double> roundTwoDecimals = val -> Math.round(val * 100.0) / 100.0;
        // compose runs tenPercentOff::apply first, then addTax, then roundTwoDecimals
        Function<Double, Double> finalPriceAfterDiscountAndTax =
                roundTwoDecimals.compose(addTax).compose(tenPercentOff::apply); // 2nd kind: bound instance ref

        // 4. Consumer (2nd kind: System.out::println) + Consumer.andThen
        Consumer<String> printer = System.out::println;
        Consumer<String> bulletPrinter = ((Consumer<String>) s -> System.out.print("-> "))
                .andThen(printer);
        Consumer<Product> printEligible = p -> {
            String title = formatPromoName.apply(p);
            double finalPrice = finalPriceAfterDiscountAndTax.apply(p.price());
            bulletPrinter.accept(String.format("%s | %s -> $%.2f (was $%.2f)",
                    p.id(), title, finalPrice, p.price()));
        };

        System.out.println("=== Eligible: In-Stock Electronics <= $500 ===");
        products.stream()
                .filter(affordableInStockElectronics)
                .forEach(printEligible);

        System.out.println("\n=== Out-of-Stock OR Home Products (negate + or) ===");
        products.stream()
                .filter(outOfStockOrHome)
                .map(Product::name)
                .forEach(printer);

        // 5. Supplier for defaults (1st kind: static method reference Product::defaultProduct)
        Supplier<Product> defaultSupplier = Product::defaultProduct;
        Product fallback = products.stream()
                .filter(p -> "Gaming".equalsIgnoreCase(p.category()))
                .findFirst()
                .orElseGet(defaultSupplier);

        System.out.println("\n=== Default Supplier Fallback (Category: Gaming) ===");
        printer.accept(fallback.toString());
    }
}
