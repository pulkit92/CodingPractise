package interview.lld;

import java.util.HashMap;
import java.util.Map;

/**
 * LLD: Memory Leak Detector
 *
 * Operations:
 *   alloc(id, size)  — register a memory allocation
 *   dealloc(id)      — free a previously allocated block
 *   summary()        — report all blocks still in memory (leaked)
 *
 * Design:
 *   HashMap<id, MemoryBlock> tracks live allocations.
 *   alloc  → put into map     O(1)
 *   dealloc → remove from map O(1)
 *   summary → iterate map     O(n) where n = leaked blocks
 */
public class MemoryLeakDetectorDemo {

    // ── Model ──────────────────────────────────────────────────────────────
    static class MemoryBlock {
        final int id;
        final int size;
        final long allocatedAt; // epoch ms — useful for ordering leaks

        MemoryBlock(int id, int size) {
            this.id = id;
            this.size = size;
            this.allocatedAt = System.currentTimeMillis();
        }

        @Override
        public String toString() {
            return "Block[id=" + id + ", size=" + size + "B, allocatedAt=" + allocatedAt + "]";
        }
    }

    // ── Detector ───────────────────────────────────────────────────────────
    static class MemoryLeakDetector {

        // live allocations: id → block
        private final Map<Integer, MemoryBlock> allocations = new HashMap<>();

        /**
         * Register a new memory allocation.
         * If id already exists, warn and overwrite (re-alloc scenario).
         */
        public void alloc(int id, int size) {
            if (size <= 0) {
                System.out.println("[WARN] alloc: invalid size " + size + " for id=" + id);
                return;
            }
            if (allocations.containsKey(id)) {
                System.out.println("[WARN] alloc: id=" + id + " already allocated — overwriting (possible leak)");
            }
            allocations.put(id, new MemoryBlock(id, size));
            System.out.println("[ALLOC] id=" + id + ", size=" + size + "B");
        }

        /**
         * Free a previously allocated block.
         * If id not found, warn (double-free or invalid free).
         */
        public void dealloc(int id) {
            MemoryBlock removed = allocations.remove(id);
            if (removed == null) {
                System.out.println("[WARN] dealloc: id=" + id + " not found — double-free or invalid");
            } else {
                System.out.println("[DEALLOC] id=" + id + ", size=" + removed.size + "B freed");
            }
        }

        /**
         * Print summary of all leaked (un-freed) memory blocks.
         * Leaked = still present in map after program logic ends.
         */
        public void summary() {
            System.out.println("\n===== Memory Leak Summary =====");
            if (allocations.isEmpty()) {
                System.out.println("No leaks detected. All memory freed.");
                System.out.println("===============================\n");
                return;
            }

            int totalLeaked = 0;
            System.out.println("Leaked blocks (" + allocations.size() + "):");
            for (MemoryBlock block : allocations.values()) {
                System.out.println("  " + block);
                totalLeaked += block.size;
            }
            System.out.println("Total leaked: " + totalLeaked + "B");
            System.out.println("===============================\n");
        }
    }

    // ── Demo ───────────────────────────────────────────────────────────────
    public static void main(String[] args) {

        MemoryLeakDetector detector = new MemoryLeakDetector();

        // Normal allocations
        detector.alloc(1, 64);
        detector.alloc(2, 128);
        detector.alloc(3, 256);

        // Free some
        detector.dealloc(1);
        detector.dealloc(2);

        // Edge: double-free
        detector.dealloc(2);

        // Edge: re-alloc same id
        detector.alloc(3, 512);

        // New allocation never freed
        detector.alloc(4, 32);

        // Summary — blocks 3 and 4 should be reported as leaked
        detector.summary();

        // Free remaining
        detector.dealloc(3);
        detector.dealloc(4);

        // Clean summary
        detector.summary();
    }
}
