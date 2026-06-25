package airlink.tress;

public class FenwickTree {

    private int[] bit;
    private int n;

    public FenwickTree(int size) {
        n = size;
        bit = new int[n + 1];
    }

    public void update(int index, int value) {

        index++;

        while (index <= n) {
            bit[index] += value;
            index += index & (-index);
        }
    }

    public int prefixSum(int index) {

        index++;

        int sum = 0;

        while (index > 0) {
            sum += bit[index];
            index -= index & (-index);
        }

        return sum;
    }

    public int rangeSum(int left, int right) {

        if (left == 0)
            return prefixSum(right);

        return prefixSum(right) - prefixSum(left - 1);
    }
}