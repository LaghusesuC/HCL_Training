public record Product(String id, String name, String category, double price, boolean inStock) {

    public static Product defaultProduct() {
        return new Product("P000", "Default Item", "General", 0.0, false);
    }
}
