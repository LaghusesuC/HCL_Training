
import java.util.ArrayList;
import java.util.List;

public class MemoryLab {

    // Experiment 1: Stack depth
    static long stackCalls = 0;

    static void recurse() {
        stackCalls++;
        recurse();
    }

    // Experiment 2: Heap exhaustion
    static void heapTest() {
        List<byte[]> memory = new ArrayList<>();
        long allocated = 0;

        try {
            while (true) {
                byte[] block = new byte[1024 * 1024];
                memory.add(block);
                allocated += block.length;
            }
        } catch (OutOfMemoryError e) {
            System.out.println("Allocated before OOME: "
                    + allocated / (1024 * 1024) + " MiB");
            throw e;
        }
    }

    // Experiment 3: String performance
    static void stringTest(int n) {
        long start = System.nanoTime();

        String result = "";
        for (int i = 0; i < n; i++) {
            result += i;
        }

        long plusTime = System.nanoTime() - start;

        start = System.nanoTime();

        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < n; i++) {
            builder.append(i);
        }

        String result2 = builder.toString();
        long builderTime = System.nanoTime() - start;

        System.out.printf("String +=: %.3f ms%n",
                plusTime / 1_000_000.0);
        System.out.printf("StringBuilder: %.3f ms%n",
                builderTime / 1_000_000.0);

        System.out.println("Results equal: "
                + result.equals(result2));
    }

    // Experiment 4: Generate GC activity
    static void gcTest() {
        for (int i = 0; i < 100; i++) {
            byte[] data = new byte[1024 * 1024];
        }

        System.gc();
        System.out.println("GC test completed");
    }

    // Experiment 5: Integer cache
    static void integerTest() {
        Integer a = 100;
        Integer b = 100;

        Integer x = 1000;
        Integer y = 1000;

        System.out.println("100:  " + (a == b));
        System.out.println("1000: " + (x == y));

        System.out.println("1000 equals: " + x.equals(y));
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Choose: stack, heap, string, gc, integer");
            return;
        }

        switch (args[0]) {
            case "stack":
                recurse();
                break;
            case "heap":
                heapTest();
                break;
            case "string":
                stringTest(args.length > 1
                        ? Integer.parseInt(args[1])
                        : 20000);
                break;
            case "gc":
                gcTest();
                break;
            case "integer":
                integerTest();
                break;
            default:
                System.out.println("Unknown experiment");
        }
    }
}
