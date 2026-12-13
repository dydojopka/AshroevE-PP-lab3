public class tMain {

    static class Counter {
        int value = 0;

        public synchronized void increment() {
            value++;
        }
    }

    static class CounterTask implements Runnable {

        private Counter counter;

        public CounterTask(Counter counter) {
            this.counter = counter;
        }

        @Override
        public void run() {

            for (int i = 0; i < 1_000_000; i++) {
                counter.increment();
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {

        Counter counter = new Counter();

        CounterTask task = new CounterTask(counter);

        Thread thread1 = new Thread(task);
        Thread thread2 = new Thread(task);
        Thread thread3 = new Thread(task);
        Thread thread4 = new Thread(task);

        long startTime = System.nanoTime();

        thread1.start();
        thread2.start();
        thread3.start();
        thread4.start();

        thread1.join();
        thread2.join();
        thread3.join();
        thread4.join();

        long endTime = System.nanoTime();

        double time = (endTime - startTime) / 1_000_000.0;

        System.out.println("Ожидаемый результат: 4000000");
        System.out.println("Полученный результат: " + counter.value);
        System.out.printf("Время выполнения: %.2f мс%n", time);
    }
}