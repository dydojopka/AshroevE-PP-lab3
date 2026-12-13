public class Main {

    static class BankAccount {
        int balance = 1_000_000;

        public void deposit(int amount) {
            balance += amount;
        }

        public void withdraw(int amount) {
            balance -= amount;
        }
    }

    static class SynchronizedBankAccount extends BankAccount {

        @Override
        public synchronized void deposit(int amount) {
            balance += amount;
        }

        @Override
        public synchronized void withdraw(int amount) {
            balance -= amount;
        }
    }

    static class BankAccountTask implements Runnable {

        private BankAccount account;
        private int operations;
        private int depositAmount;
        private int withdrawAmount;

        public BankAccountTask(BankAccount account, int operations, int depositAmount, int withdrawAmount) {
            this.account = account;
            this.operations = operations;
            this.depositAmount = depositAmount;
            this.withdrawAmount = withdrawAmount;
        }

        @Override
        public void run() {

            for (int i = 0; i < operations; i++) {
                if (i % 2 == 0) {
                    account.deposit(depositAmount);
                } else {
                    account.withdraw(withdrawAmount);
                }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {

        int N = 3;
        int K = 3 + N % 4;
        int M = 100_000 + N * 5_000;
        int depositAmount = N + 10;
        int withdrawAmount = N + 5;

        System.out.println("Вариант: " + N);
        System.out.println("Количество потоков: " + K);
        System.out.println("Операций в одном потоке: " + M);

        System.out.println("\nБез synchronized:");
        for (int i = 1; i <= 3; i++) {
            System.out.println("\nЗапуск " + i + ":");
            BankAccount account = new BankAccount();
            runExperiment(account, K, M, depositAmount, withdrawAmount);
        }

        System.out.println("\nС synchronized:");
        for (int i = 1; i <= 3; i++) {
            System.out.println("\nЗапуск " + i + ":");
            BankAccount account = new SynchronizedBankAccount();
            runExperiment(account, K, M, depositAmount, withdrawAmount);
        }
    }

    private static void runExperiment(BankAccount account, int K, int M, int depositAmount, int withdrawAmount)
            throws InterruptedException {

        // Чётные индексы операций - пополнения, нечётные - снятия
        int expectedBalance = account.balance + K * ((M + 1) / 2 * depositAmount - M / 2 * withdrawAmount);

        BankAccountTask task = new BankAccountTask(account, M, depositAmount, withdrawAmount);

        Thread thread1 = new Thread(task);
        Thread thread2 = new Thread(task);
        Thread thread3 = new Thread(task);
        Thread thread4 = new Thread(task);
        Thread thread5 = new Thread(task);
        Thread thread6 = new Thread(task);

        long startTime = System.nanoTime();

        // Запуск потоков
        thread1.start();
        thread2.start();
        thread3.start();
        thread4.start();
        thread5.start();
        thread6.start();

        // Ожидание завершения потоков
        thread1.join();
        thread2.join();
        thread3.join();
        thread4.join();
        thread5.join();
        thread6.join();

        long endTime = System.nanoTime();

        double time = (endTime - startTime) / 1_000_000.0;

        System.out.println("Ожидаемый баланс: " + expectedBalance);
        System.out.println("Полученный баланс: " + account.balance);
        System.out.printf("Время: %.2f мс%n", time);
    }


}
