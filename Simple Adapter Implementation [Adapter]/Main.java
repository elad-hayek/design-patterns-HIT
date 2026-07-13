public class Main {
    public static void main(String[] args) {
        SimpleMathUtils simpleMathUtils = new SimpleMathUtils();
        IMathUtils mathUtils = new MathUtilsAdapter(simpleMathUtils);

        int num1 = 6;
        int num2 = 4;

        System.out.println("Total: " + mathUtils.total(num1, num2));
        System.out.println("Product: " + mathUtils.multiply(num1, num2));
    }
}
