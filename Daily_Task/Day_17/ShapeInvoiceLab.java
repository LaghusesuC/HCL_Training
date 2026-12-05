package Daily_Task.Day_17;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ShapeInvoiceLab {

    // Sealed interface + Records with compact constructor validation
    sealed interface Shape permits Circle, Rectangle, Triangle {}

    record Circle(double radius) implements Shape {
        Circle {
            if (radius <= 0) throw new IllegalArgumentException("Radius must be > 0");
        }
    }

    record Rectangle(double width, double height) implements Shape {
        Rectangle {
            if (width <= 0 || height <= 0) throw new IllegalArgumentException("Dimensions must be > 0");
        }
    }

    record Triangle(double base, double height) implements Shape {
        Triangle {
            if (base <= 0 || height <= 0) throw new IllegalArgumentException("Base and height must be > 0");
        }
    }

    public static void main(String[] args) {
        // 1. Sealed Shape + Records + Pattern Matching (instanceof) + var
        var shapes = List.of(
                new Circle(5.0),
                new Rectangle(4.0, 6.0),
                new Triangle(3.0, 8.0)
        );

        System.out.println("=== 1. Sealed Shapes & Pattern Matching ===");
        for (Shape s : shapes) {
            System.out.printf("%-30s -> Area: %.2f%n", s, calculateArea(s));
        }

        // 2. Immutable Collections (List.of, Set.of, Map.of)
        System.out.println("\n=== 2. Immutable Collections ===");
        var tags = Set.of("JAVA17", "MODERN", "INVOICE");
        var rates = Map.of("DESIGN", 1200.0, "DEV", 2500.0);
        System.out.println("Tags: " + tags + " | Rates: " + rates);

        try {
            shapes.add(new Circle(2.0));
        } catch (UnsupportedOperationException e) {
            System.out.println("List.of() mutation blocked: UnsupportedOperationException");
        }

        // 3. New String methods: strip, isBlank, lines, repeat
        System.out.println("\n=== 3. Modern String Methods ===");
        String rawName = "   Aarav Sharma   ";
        String cleanName = rawName.strip();
        String blankInput = "   \t  ";
        System.out.println("Cleaned name : '" + cleanName + "'");
        System.out.println("Is blank?    : " + blankInput.isBlank());
        System.out.println("Line count   : " + "Line1\nLine2\nLine3".lines().count());

        // 4. Switch expression + Text-block Invoice Email Template
        String tier = switch (shapes.size()) {
            case 1, 2 -> "STANDARD";
            case 3 -> "PRO";
            default -> "ENTERPRISE";
        };

        String divider = "-".repeat(42);
        String invoiceEmail = """
                %s
                INVOICE CONFIRMATION (%s TIER)
                %s
                Hello %s,
                Thank you for your order.
                Items processed : %d
                Total Amount    : $%.2f
                %s
                """.formatted(
                divider,
                tier,
                divider,
                cleanName,
                rates.size(),
                rates.get("DESIGN") + rates.get("DEV"),
                divider
        );

        System.out.println("\n=== 4. Text-Block Invoice Email ===");
        System.out.print(invoiceEmail);
    }

    private static double calculateArea(Shape shape) {
        if (shape instanceof Circle c) {
            return Math.PI * c.radius() * c.radius();
        } else if (shape instanceof Rectangle r) {
            return r.width() * r.height();
        } else if (shape instanceof Triangle t) {
            return 0.5 * t.base() * t.height();
        }
        throw new IllegalStateException("Unexpected shape: " + shape);
    }
}
