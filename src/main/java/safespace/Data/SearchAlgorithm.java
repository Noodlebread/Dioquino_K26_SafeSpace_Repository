package safespace.Data;

import java.util.ArrayList;
import java.util.List;

public class SearchAlgorithm {

    public static List<Category> search(
            CustomDynamicArray<Category> posts,
            String query) {

        List<Category> results = new ArrayList<>();

        String normalizedQuery = query == null
                ? ""
                : query.trim().toLowerCase();

        searchRecursive(posts, normalizedQuery, 0, results);

        return results;
    }

    private static void searchRecursive(
            CustomDynamicArray<Category> posts,
            String query,
            int index,
            List<Category> results) {

        
        if (index >= posts.getSize()) {
            return;
        }

        Category post = posts.get(index);

        
        if (post != null && matches(post, query)) {
            results.add(post);
        }

        
        searchRecursive(posts, query, index + 1, results);
    }

    private static boolean matches(Category post, String query) {
        if (query.isEmpty()) {
            return true;
        }

        return contains(post.getTitle(), query)
                || contains(post.getSubtitle(), query)
                || contains(post.getBody(), query)
                || contains(post.getCategory(), query);
    }

    private static boolean contains(String text, String query) {
        return text != null
                && text.toLowerCase().contains(query);
    }
}
