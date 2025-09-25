import java.util.ArrayList;
import java.util.List;

public class Knapsack {
    private int capacity;
    private List<Item> items;

    private List<Item> best;
    private int bestValue = 0;
    private int bestWeight = 0;
    private boolean[] bestCharacteristics;
    private final Object lock = new Object();

    public Knapsack(String path) {
        items = new ArrayList<>();
        best = new ArrayList<>();
        List<String> data = DataReader.readDataset(path);
        capacity = Integer.parseInt(data.get(0));
        for (int i = 1; i < data.size(); i++) {
            String[] sItem = data.get(i).split(" ");
            items.add(new Item(Integer.parseInt(sItem[0]), Integer.parseInt(sItem[1])));
        }
        bestCharacteristics = new boolean[items.size()];
    }

    public void bruteForce(int numThreads) {
        int totalCombinations = (int) Math.pow(2, items.size());
        int combinationsPerThread = totalCombinations / numThreads;

        Thread[] threads = new Thread[numThreads];
        for (int i = 0; i < numThreads; i++) {
            int start = i * combinationsPerThread;
            int end = (i == numThreads - 1) ? totalCombinations : start + combinationsPerThread;
            threads[i] = new Thread(new KnapsackTask(start, end));
            threads[i].start();
        }

        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        System.out.println("BEST SOLUTION: " + best + " Total value: " + bestValue + " Total weight: " + bestWeight);
        System.out.println("Best characteristic vector: ");
        for (boolean characteristic : bestCharacteristics) {
            System.out.print(characteristic ? "1" : "0");
        }
        System.out.println();
    }

    private class KnapsackTask implements Runnable {
        private int start;
        private int end;

        public KnapsackTask(int start, int end) {
            this.start = start;
            this.end = end;
        }

        @Override
        public void run() {
            boolean[] characteristics = new boolean[items.size()];
            for (int i = start; i < end; i++) {
                int totalWeight = 0;
                int totalValue = 0;
                for (int j = 0; j < characteristics.length; j++) {
                    characteristics[j] = (i & (1 << j)) != 0;
                    if (characteristics[j]) {
                        totalWeight += items.get(j).getWeight();
                        totalValue += items.get(j).getValue();
                    }
                }
                if (totalWeight <= capacity) {
                    synchronized (lock) {
                        if (totalValue > bestValue) {
                            best.clear();
                            bestWeight = totalWeight;
                            bestValue = totalValue;
                            System.arraycopy(characteristics, 0, bestCharacteristics, 0, characteristics.length);
                            for (int j = 0; j < characteristics.length; j++) {
                                if (characteristics[j]) {
                                    best.add(items.get(j));
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
