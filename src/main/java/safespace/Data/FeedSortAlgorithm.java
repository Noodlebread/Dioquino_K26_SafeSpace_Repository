package safespace.Data;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FeedSortAlgorithm {

    public enum SortMode {
        AZ,
        NEWEST,
        OLDEST
    }

    public static List<Category> mergeSort(
            List<Category> posts,
            SortMode mode) {

        List<Category> sorted =
                new ArrayList<>(posts);

        if (sorted.size() < 2) {
            return sorted;
        }

        mergeSort(
                sorted,
                0,
                sorted.size() - 1,
                comparator(mode)
        );

        return sorted;
    }

    private static void mergeSort(
            List<Category> posts,
            int left,
            int right,
            Comparator<Category> comparator) {

        if (left >= right) {
            return;
        }

        int middle =
                left + (right - left) / 2;

        mergeSort(
                posts,
                left,
                middle,
                comparator
        );

        mergeSort(
                posts,
                middle + 1,
                right,
                comparator
        );

        merge(
                posts,
                left,
                middle,
                right,
                comparator
        );
    }

    private static void merge(
            List<Category> posts,
            int left,
            int middle,
            int right,
            Comparator<Category> comparator) {

        List<Category> merged =
                new ArrayList<>(right - left + 1);

        int first = left;
        int second = middle + 1;

        while (first <= middle
                && second <= right) {

            if (comparator.compare(
                    posts.get(first),
                    posts.get(second)
            ) <= 0) {

                merged.add(posts.get(first++));
            } else {
                merged.add(posts.get(second++));
            }
        }

        while (first <= middle) {
            merged.add(posts.get(first++));
        }

        while (second <= right) {
            merged.add(posts.get(second++));
        }

        for (int i = 0; i < merged.size(); i++) {
            posts.set(
                    left + i,
                    merged.get(i)
            );
        }
    }

    private static Comparator<Category> comparator(
            SortMode mode) {

        Comparator<Category> byTitle =
                Comparator.comparing(
                        post -> safe(post.getTitle()),
                        String.CASE_INSENSITIVE_ORDER
                );

        if (mode == SortMode.NEWEST) {
            return (a, b) -> {
                long first = a.getCreatedAt();
                long second = b.getCreatedAt();

                if (first <= 0 && second <= 0) {
                    return 0;
                }

                if (first <= 0) {
                    return 1;
                }

                if (second <= 0) {
                    return -1;
                }

                return Long.compare(
                        second,
                        first
                );
            };
        }

        if (mode == SortMode.OLDEST) {
            return (a, b) ->
                    compareDates(
                            a.getCreatedAt(),
                            b.getCreatedAt()
                    );
        }

        return byTitle;
    }

    private static int compareDates(
            long first,
            long second) {

        boolean firstUnknown = first <= 0;
        boolean secondUnknown = second <= 0;

        if (firstUnknown && secondUnknown) {
            return 0;
        }

        if (firstUnknown) {
            return 1;
        }

        if (secondUnknown) {
            return -1;
        }

        return Long.compare(
                first,
                second
        );
    }

    private static String safe(String value) {
        return value == null
                ? ""
                : value;
    }
}