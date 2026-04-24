public class coordination {

    static class SharedResource {

        private int     value    = 0;
        private boolean bChanged = false;

        public synchronized void set(int newValue) {
            System.out.println("  [Producer] Setting value → " + newValue);
            this.value    = newValue;
            this.bChanged = true;
            notify();
            System.out.println("  [Producer] notify() sent");
        }

        public synchronized int get() {
            System.out.println("  [Consumer] Checking if value is ready...");
            while (!bChanged) {
                System.out.println("  [Consumer] Not ready — calling wait()");
                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.err.println("  [Consumer] Thread was interrupted!");
                }
            }
            bChanged = false;
            System.out.println("  [Consumer] Value is ready  →  " + value);
            return value;
        }
    }

    static class Producer implements Runnable {

        private final SharedResource resource;

        public Producer(SharedResource resource) {
            this.resource = resource;
        }

        @Override
        public void run() {
            try {
                System.out.println("[Producer] Working... (sleeping 2 seconds)");
                Thread.sleep(2000);
                resource.set(42);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    static class Consumer implements Runnable {

        private final SharedResource resource;

        public Consumer(SharedResource resource) {
            this.resource = resource;
        }

        @Override
        public void run() {
            int result = resource.get();
            System.out.println("[Consumer] Successfully received: " + result);
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=================================================");
        System.out.println("  Thread Coordination: wait() / notify() Demo");
        System.out.println("=================================================\n");

        SharedResource resource = new SharedResource();

        Thread producerThread = new Thread(new Producer(resource), "ProducerThread");
        Thread consumerThread = new Thread(new Consumer(resource), "ConsumerThread");

        consumerThread.start();
        producerThread.start();

        consumerThread.join();
        producerThread.join();

        System.out.println("\n=================================================");
        System.out.println("  Both threads finished — coordination successful!");
        System.out.println("=================================================");
    }
}