public class FestivalDiscountStrategy implements DiscountStrategy {
    @Override
    public double apply(double amount) {
        return amount * 0.85; // 15% discount
    }
}
