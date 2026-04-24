public class DynamicScalingAndHardwareAwareness {

    static class MathTask implements Runnable {

        private final int taskId;
        private final int j;

        public MathTask(int taskId, int j) {
            this.taskId = taskId;
            this.j      = j;
        }

        @Override
        public void run() {
            long result = 0;
            for (int i = 0; i < 10_000_000; i++) {
                result += (long) i * i * i + (long) i * j;
            }
            System.out.printf("  Thread %d finished  →  result = %,d%n", taskId, result);
        }
    }

    static long runBenchmark(int threadCount) throws InterruptedException {
        Thread[] threads = new Thread[threadCount];

        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(new MathTask(i + 1, i + 1));
        }

        long startTime = System.currentTimeMillis();

        for (Thread t : threads) {
            t.start();
        }

        for (Thread t : threads) {
            t.join();
        }

        return System.currentTimeMillis() - startTime;
    }

    public static void main(String[] args) throws InterruptedException {
        int coreCount = Runtime.getRuntime().availableProcessors();

        System.out.println("=================================================");
        System.out.println("  Logical processors on this machine: " + coreCount);
        System.out.println("=================================================");

        System.out.println("\n[1-thread run]");
        long time1 = runBenchmark(1);
        System.out.printf("  ✓ Time with  1 thread  : %,d ms%n", time1);

        System.out.printf("%n[%d-thread run]%n", coreCount);
        long timeN = runBenchmark(coreCount);
        System.out.printf("  ✓ Time with %d threads : %,d ms%n", coreCount, timeN);

        System.out.println("\n=================================================");
        System.out.printf("  Speedup  :  %.2fx faster with %d threads%n",
                (double) time1 / timeN, coreCount);
        System.out.println("=================================================");
    }
}
