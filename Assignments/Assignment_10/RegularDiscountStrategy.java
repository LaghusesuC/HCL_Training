public class RegularDiscountStrategy implements DiscountStrategy {
    @Override
    public double apply(double amount) {
        return amount; // 0% discount
    }
}
