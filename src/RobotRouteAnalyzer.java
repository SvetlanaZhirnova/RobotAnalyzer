import java.util.*;

public class RobotRouteAnalyzer {
    public static final Map<Integer, Integer> sizeToFreq = new HashMap<>();

    public static void main(String[] args) throws InterruptedException {
        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < 1000; i++) {
            Thread thread = new Thread(new RouteAnalyzer());
            threads.add(thread);
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        printStatistics();
    }

    private static void printStatistics() {
        Optional<Map.Entry<Integer, Integer>> mostFrequent = sizeToFreq.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue());

        if (mostFrequent.isPresent()) {
            System.out.println("Самое частое количество повторений " +
                    mostFrequent.get().getKey() + " (встретилось " +
                    mostFrequent.get().getValue() + " раз)");
        }

        System.out.println("Другие размеры:");
        sizeToFreq.entrySet()
                .stream()
                .sorted(Map.Entry.<Integer, Integer>comparingByValue().reversed())
                .forEach(entry -> {
                    if (!entry.equals(mostFrequent.orElse(null))) {
                        System.out.println("- " + entry.getKey() + " (" + entry.getValue() + " раз)");
                    }
                });
    }

    public static String generateRoute(String letters, int length) {
        Random random = new Random();
        StringBuilder route = new StringBuilder();
        for (int i = 0; i < length; i++) {
            route.append(letters.charAt(random.nextInt(letters.length())));
        }
        return route.toString();
    }

    static class RouteAnalyzer implements Runnable {
        @Override
        public void run() {
            String route = generateRoute("RLRFR", 100);
            long countR = route.chars().filter(ch -> ch == 'R').count();

            System.out.println(Thread.currentThread().getName() + ": R count = " + countR);
            
            synchronized (sizeToFreq) {
                sizeToFreq.merge((int) countR, 1, Integer::sum);
            }
        }
    }
}
