package core.tools;

import core.game.node.entity.npc.drop.DropFrequency;
import core.game.node.item.ChanceItem;
import core.game.node.item.Item;
import core.game.node.item.WeightedChanceItem;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Represents a class used for random methods.
 *
 * @author Vexia
 */
public class RandomFunction {

    /**
     * The random instance.
     */
    public static final Random RANDOM = new Random();

    /**
     * Method used to ease the access of the random class.
     *
     * @param a the minimum random value.
     * @param b the maximum random value.
     * @return the value as an {@link Double}.
     */
    public static final double random(double a, double b) {
        final double min = Math.min(a, b);
        final double max = Math.max(a, b);
        return min + (max - min) * RANDOM.nextDouble();
    }

    /**
     * Method used to ease the access of the random class.
     *
     * @param a the minimum random value.
     * @param b the maximum random value.
     * @return the value as an {@link Integer}.
     */
    public static final int random(int a, int b) {
        final int n = Math.abs(b - a);
        return Math.min(a, b) + (n == 0 ? 0 : random(n));
    }

    /**
     * Rolls an integer within an inclusive range.
     */
    public static int randomInclusive(int a, int b) {
        final int min = Math.min(a, b);
        final int max = Math.max(a, b);
        if (min == max) return min;
        final long range = (long) max - min + 1;
        if (range <= Integer.MAX_VALUE) {
            return min + random((int) range);
        }
        return (int) ThreadLocalRandom.current().nextLong(min, (long) max + 1);
    }

    /**
     * Method to roll for a random 1/X chance
     *
     * @param chance the 1/chance rate for the roll to succeed
     * @return true if you hit the roll, false otherwise
     */
    public static boolean roll(int chance) {
        if (chance <= 1) return true;
        return random(chance) == 1;
    }

    /**
     * Calculates the chance of succeeding at a skilling event
     *
     * @param low   - Success chance at level 1
     * @param high  - Success chance at level 99
     * @param level - Level required
     * @return percent chance of success
     */
    public static double getSkillSuccessChance(double low, double high, int level) {
        // 99 & 98 numbers should *not* be adjusted for level cap > 99
        int value = (int) (Math.floor(low * ((99 - level) / 98.0)) + Math.floor(high * ((level - 1) / 98.0)) + 1);
        return Math.min(Math.max(value / 256D, 0), 1) * 100.0;
    }


    /**
     * Returns either the supplied integer, or -1 times the supplied integer.
     *
     * @param value the value.
     * @return the integer.
     */
    public static int randomSign(int value) {
        return RANDOM.nextBoolean() ? value : -value;
    }

    /**
     * Method used to return the integer.
     *
     * @param maxValue the value.
     * @return the value.
     */
    public static final int getRandom(int maxValue) {
        return (int) (Math.random() * (maxValue + 1));
    }

    /**
     * Method used to return the random double.
     *
     * @param maxValue the value.
     * @return the double.
     */
    public static final double getRandomDouble(double maxValue) {
        return (Math.random() * (maxValue + 1));
    }

    /**
     * Method used to ease the access of the random class.
     *
     * @param maxValue the maximum value.
     * @return the random integer.
     */
    public static final int random(int maxValue) {
        if (maxValue <= 0) {
            return 0;
        }
        return RANDOM.nextInt(maxValue);
    }

    public static final double randomDouble(double maxValue) {
        return ThreadLocalRandom.current().nextDouble(0.0, maxValue);
    }

    public static final double randomDouble(double min, double max) {
        return ThreadLocalRandom.current().nextDouble(min, max);
    }

    public static int nextInt(int val) {
        return random(val);
    }

    /**
     * Generates a random number with a distrobution like:
     * Where intensity is how intense the peak is (higher = more steep)
     * *
     * *   *
     * *      *
     * * *          * *
     * * *                  * * *
     */
    public static int normalRandDist(int max, int intensity) {
        int sum = 0;
        for (int j = 0; j < intensity; j++) {
            sum += RANDOM.nextInt(max);
        }
        return sum / intensity;
    }

    /**
     * Generates a random number with a distribution like:
     * *
     * *   *
     * *      *
     * * *          * *
     * * *                  * * *
     */
    public static int normalRandDist(int max) {
        return (RANDOM.nextInt(max) + RANDOM.nextInt(max)) / 2;
    }

    /**
     * Generates a random number with a distribution like:
     * <p>
     * *
     * *
     * *
     * *
     * See some results: https://www.desmos.com/calculator/clzv66l7hk
     */
    public static int linearDecreaseRand(int max) {
        double seed = RANDOM.nextDouble();
        double modifier = RANDOM.nextDouble();
        return (int) (seed * modifier * max);
    }

    /**
     * Generates a random number likely in the area above val (I think)
     */
    public static int normalPlusWeightRandDist(int val, int weight) {
        int normalDistRand = (RANDOM.nextInt(val) + RANDOM.nextInt(val)) / 2;
        return normalDistRand / 2 + weight < val ? normalDistRand / 2 + weight : normalPlusWeightRandDist(val, weight - 1);
    }

    /**
     * Gets a chance item.
     *
     * @param items the items.
     * @return the chance.
     */
    public static final ChanceItem getChanceItem(final ChanceItem[] items) {
        double total = 0;
        for (ChanceItem item : items) {
            double weight = item.getChanceRate();
            if (Double.isFinite(weight) && weight > 0) total += weight;
        }
        if (!Double.isFinite(total) || total <= 0) return null;
        return ChanceItem.getItem(randomDouble(total), items);
    }

    public static List<Item> rollChanceTable(boolean atLeastOne, List<ChanceItem> table) {
        final List<Item> rewards = new ArrayList<>();
        final List<ChanceItem> chanceTable = new ArrayList<>();
        for (ChanceItem item : table) {
            double rate = chanceRate(item);
            if (Double.isFinite(rate) && rate > 1) chanceTable.add(item);
        }
        if (!chanceTable.isEmpty()) {
            do {
                Collections.shuffle(chanceTable);
                for (ChanceItem item : chanceTable) {
                    if (RANDOM.nextDouble() < 1.0 / chanceRate(item)) {
                        rewards.add(item.getRandomItem());
                        break;
                    }
                }
            } while (atLeastOne && table.size() > 1 && rewards.isEmpty());
        }
        for (ChanceItem item : table) {
            if (chanceRate(item) == 1) rewards.add(item.getRandomItem());
        }
        return rewards;
    }

    private static double chanceRate(ChanceItem item) {
        return item.getChanceRate() == 0.0
                ? DropFrequency.rate(item.getDropFrequency()) : item.getChanceRate();
    }

    public static List<Item> rollChanceTable(boolean atLeastOne, ChanceItem... table) {
        return rollChanceTable(atLeastOne, Arrays.asList(table));
    }

    public static Item rollWeightedChanceTable(WeightedChanceItem... table) {
        return rollWeightedChanceTable(Arrays.asList(table));
    }

    public static Item rollWeightedChanceTable(List<WeightedChanceItem> table) {
        long total = 0;
        for (WeightedChanceItem item : table) {
            if (item.weight > 0) total += item.weight;
        }
        if (total == 0) return null;
        long roll = total <= Integer.MAX_VALUE ? random((int) total) : ThreadLocalRandom.current().nextLong(total);
        for (WeightedChanceItem item : table) {
            if (item.weight <= 0) continue;
            if (roll < item.weight) return item.getItem();
            roll -= item.weight;
        }
        return null;
    }

    /**
     * Gets random element.
     *
     * @param <T>   the type parameter
     * @param array the array
     * @return the random element
     */
    public static <T> T getRandomElement(T[] array) {
        return (T) array[randomize(array.length)];
    }

    /**
     * Randomize int.
     *
     * @param value the value
     * @return the int
     */
    public static int randomize(int value) {
        if (value < 1) {
            return 0;
        }
        return RANDOM.nextInt(value);
    }

    /**
     * Next bool boolean.
     *
     * @return the boolean
     */
    public static boolean nextBool() {
        return RANDOM.nextBoolean();
    }
}
