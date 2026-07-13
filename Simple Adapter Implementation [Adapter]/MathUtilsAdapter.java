public class MathUtilsAdapter implements IMathUtils {
    private final SimpleMathUtils simpleMathUtils;

    public MathUtilsAdapter(SimpleMathUtils simpleMathUtils) {
        this.simpleMathUtils = simpleMathUtils;
    }

    @Override
    public int total(int num1, int num2) {
        return simpleMathUtils.sum(num1, num2);
    }

    @Override
    public int multiply(int num1, int num2) {
        return simpleMathUtils.compute(num1, num2);
    }
}
