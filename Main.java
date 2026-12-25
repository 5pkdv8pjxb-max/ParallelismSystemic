import java.util.Random;

class SumThread extends Thread {
    private final int[] numbers;
    private final int from;
    private final int to;
    private int sum;

    SumThread(int[] numbers, int from, int to) {
        this.numbers = numbers;
        this.from = from;
        this.to = to;
    }

    @Override
    public void run() {
        for (int i = from; i < to; i++) {
            sum += numbers[i];
        }
    }

    int getSum() {
        return sum;
    }
}

public class Main {
    public static void main(String[] args) throws InterruptedException {
        int[] numbers = new int[1000];
        Random random = new Random();
        for (int i = 0; i < numbers.length; i++) {
            numbers[i] = random.nextInt(100) + 1;
        }

        long start = System.nanoTime();
        int sum = 0;
        for (int number : numbers) {
            sum += number;
        }
        long sequentialTime = System.nanoTime() - start;

        start = System.nanoTime();
        SumThread[] threads = new SumThread[4];
        // Каждый поток складывает свои 250 чисел
        for (int i = 0; i < threads.length; i++) {
            int from = i * numbers.length / threads.length;
            int to = (i + 1) * numbers.length / threads.length;
            threads[i] = new SumThread(numbers, from, to);
            threads[i].start();
        }

        int parallelSum = 0;
        for (SumThread thread : threads) {
            // Сначала ждём завершения потока, потом берём его сумму
            thread.join();
            parallelSum += thread.getSum();
        }
        long parallelTime = System.nanoTime() - start;

        System.out.println("Последовательно: сумма = " + sum + ", время = " + sequentialTime + " нс");
        System.out.println("В 4 потока: сумма = " + parallelSum + ", время = " + parallelTime + " нс");

        if (sum != parallelSum) {
            System.out.println("Ошибка: суммы не совпадают");
            return;
        }
        System.out.println("Суммы совпадают");
        if (sequentialTime < parallelTime) {
            System.out.println("Последовательное сложение быстрее");
        } else if (parallelTime < sequentialTime) {
            System.out.println("Параллельное сложение быстрее");
        } else {
            System.out.println("Время одинаковое");
        }
    }
}
