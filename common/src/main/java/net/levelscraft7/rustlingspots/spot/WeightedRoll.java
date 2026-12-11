package net.levelscraft7.rustlingspots.spot;

import net.minecraft.util.RandomSource;

import java.util.Map;

final class WeightedRoll {
    private WeightedRoll() {
    }

    static long nextLong(RandomSource random, long bound) {
        if (bound <= 0L) {
            throw new IllegalArgumentException("bound must be positive");
        }
        if (bound <= Integer.MAX_VALUE) {
            return random.nextInt((int) bound);
        }

        long bits;
        long value;
        do {
            bits = random.nextLong() >>> 1;
            value = bits % bound;
        } while (bits - value + (bound - 1L) < 0L);
        return value;
    }

    static int selectIndex(RandomSource random, int[] weights) {
        long[] longWeights = new long[weights.length];
        for (int index = 0; index < weights.length; index++) {
            longWeights[index] = weights[index];
        }
        return selectIndex(random, longWeights);
    }

    static int selectIndex(RandomSource random, long[] weights) {
        long total = 0L;
        for (long weight : weights) {
            if (weight > 0L) {
                total = Math.addExact(total, weight);
            }
        }
        if (total == 0L) {
            return -1;
        }

        long roll = nextLong(random, total);
        long cursor = 0L;
        for (int index = 0; index < weights.length; index++) {
            if (weights[index] <= 0L) {
                continue;
            }
            cursor += weights[index];
            if (roll < cursor) {
                return index;
            }
        }
        throw new IllegalStateException("Weighted roll exceeded its validated total");
    }

    static <K> void mergeWeight(Map<K, Long> totals, K key, long weight) {
        if (weight < 0L) {
            throw new IllegalArgumentException("weight must not be negative");
        }
        totals.merge(key, weight, Math::addExact);
    }
}
