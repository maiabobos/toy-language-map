package interpreter.model.adt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

class AdtConcurrencyTest {
    private static final int THREADS = 8;
    private static final int PER_THREAD = 5_000;
    private static final int TOTAL = THREADS * PER_THREAD;

    // Runs the task in THREADS threads at the same time. The task receives the first number of
    // its own range (0, 5000, 10000, ...). Any exception thrown inside a thread is rethrown here.
    private static void inParallel(ThreadTask task) throws Exception {
        CountDownLatch start = new CountDownLatch(1);              // all the threads begin together
        try (var executor = Executors.newFixedThreadPool(THREADS)) {
            List<Future<?>> futures = new ArrayList<>();
            for (int t = 0; t < THREADS; t++) {
                int base = t * PER_THREAD;
                futures.add(executor.submit(() -> {
                    start.await();
                    task.run(base);
                    return null;
                }));
            }
            start.countDown();
            for (Future<?> future : futures)
                future.get();
        }
    }

    private interface ThreadTask {
        void run(int base) throws Exception;
    }

    @Test
    void concurrentHeapAllocationsLoseNothingAndGetDistinctAddresses() throws Exception {
        IHeap heap = new MyHeap();
        Set<Integer> addresses = ConcurrentHashMap.newKeySet();    // the addresses the heap handed out

        inParallel(base -> {
            for (int i = 0; i < PER_THREAD; i++)
                addresses.add(heap.allocate(new IntValue(base + i)));
        });

        assertEquals(TOTAL, addresses.size());                     // no address was given out twice
        assertEquals(TOTAL, heap.getContent().size());             // no allocation was lost
    }

    @Test
    void concurrentListAddsLoseNothing() throws Exception {
        IList<Integer> list = new MyList<>();

        inParallel(base -> {
            for (int i = 0; i < PER_THREAD; i++)
                list.add(base + i);
        });

        assertEquals(TOTAL, list.size());
    }

    @Test
    void concurrentDictionaryPutsLoseNothing() throws Exception {
        IDictionary<Integer, Integer> dictionary = new MyDictionary<>();

        inParallel(base -> {
            for (int i = 0; i < PER_THREAD; i++)
                dictionary.put(base + i, base + i);                // every thread uses its own keys
        });

        assertEquals(TOTAL, dictionary.toMap().size());
    }
}