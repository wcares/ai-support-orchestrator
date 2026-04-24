import java.net.URI;
import java.net.http.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class LoadTest {
    private static final String URL   = "http://localhost:8080/api/tickets";
    private static final int REQUESTS = 500;
    private static final int THREADS  = 50;
    private static final String[] BODIES = {
        "{\"customerId\":\"LT-001\",\"subject\":\"Billing\",\"body\":\"I was charged twice this month\"}",
        "{\"customerId\":\"LT-002\",\"subject\":\"Tech\",\"body\":\"My app keeps crashing on startup\"}",
        "{\"customerId\":\"LT-003\",\"subject\":\"Account\",\"body\":\"I cannot access my account settings\"}",
        "{\"customerId\":\"LT-004\",\"subject\":\"General\",\"body\":\"What are your support hours?\"}",
        "{\"customerId\":\"LT-005\",\"subject\":\"Urgent\",\"body\":\"This is unacceptable I am contacting my lawyer\"}",
    };

    public static void main(String[] args) throws Exception {
        System.out.println("=== MSCS3254 Phase 3 Load Test — 500 Concurrent Requests ===");
        HttpClient client = HttpClient.newBuilder().connectTimeout(java.time.Duration.ofSeconds(10)).build();
        ExecutorService exec = Executors.newFixedThreadPool(THREADS);
        AtomicInteger success = new AtomicInteger(), errors = new AtomicInteger();
        List<Long> times = new CopyOnWriteArrayList<>();
        CountDownLatch latch = new CountDownLatch(REQUESTS);
        long start = System.currentTimeMillis();

        for (int i = 0; i < REQUESTS; i++) {
            final String body = BODIES[i % BODIES.length];
            exec.submit(() -> {
                try {
                    long s = System.currentTimeMillis();
                    var req = HttpRequest.newBuilder().uri(URI.create(URL))
                        .header("Content-Type","application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(body)).build();
                    var res = client.send(req, HttpResponse.BodyHandlers.ofString());
                    times.add(System.currentTimeMillis() - s);
                    if (res.statusCode() == 200) success.incrementAndGet();
                    else errors.incrementAndGet();
                } catch (Exception e) { errors.incrementAndGet(); }
                finally { latch.countDown(); }
            });
        }

        latch.await(120, TimeUnit.SECONDS);
        exec.shutdown();
        long total = System.currentTimeMillis() - start;

        List<Long> sorted = new ArrayList<>(times);
        Collections.sort(sorted);
        double avg  = sorted.stream().mapToLong(Long::longValue).average().orElse(0);
        long p50    = sorted.isEmpty() ? 0 : sorted.get((int)(sorted.size()*0.50));
        long p95    = sorted.isEmpty() ? 0 : sorted.get((int)(sorted.size()*0.95));
        long p99    = sorted.isEmpty() ? 0 : sorted.get((int)(sorted.size()*0.99));
        long max    = sorted.isEmpty() ? 0 : sorted.get(sorted.size()-1);
        double err  = (double) errors.get() / REQUESTS * 100;
        double tput = (double) success.get() / (total / 1000.0);

        System.out.println("\n=== RESULTS ===");
        System.out.println("Total Requests   : " + REQUESTS);
        System.out.println("Successful       : " + success.get());
        System.out.println("Failed           : " + errors.get());
        System.out.printf ("Error Rate       : %.2f%%%n", err);
        System.out.printf ("Throughput       : %.1f req/sec%n", tput);
        System.out.println("Total Duration   : " + total + "ms");
        System.out.println("\n=== RESPONSE TIMES ===");
        System.out.printf ("Average          : %.1fms%n", avg);
        System.out.println("P50              : " + p50 + "ms");
        System.out.println("P95              : " + p95 + "ms");
        System.out.println("P99              : " + p99 + "ms");
        System.out.println("Max              : " + max + "ms");
        System.out.println("\n=== NFR VALIDATION ===");
        System.out.println("NFR-002 P95<=3000ms : " + (p95<=3000?"PASS":"FAIL") + " ["+p95+"ms]");
        System.out.println("NFR-005 500 requests: " + (success.get()>=450?"PASS":"FAIL") + " ["+success.get()+"/500]");
        System.out.printf ("Error Rate <5%%      : %s [%.2f%%]%n", err<5?"PASS":"FAIL", err);
    }
}
