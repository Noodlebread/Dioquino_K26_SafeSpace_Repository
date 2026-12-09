package safespace.Data;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import safespace.AccountManager.AuthManager;
import safespace.StorageManager.DataManager;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class BookmarkManager {
    private static String filePathForUser() { return "bookmarks/bookmarkHistory_" + safeUser() + ".json"; }
    private static String safeUser() { String id = AuthManager.getActiveId(); return id == null ? "guest" : id.replaceAll("[^a-zA-Z0-9._-]", "_"); }
    private static String loadedUser;
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static Node top;
    private static boolean loaded;

    private static final class Node {
        final String id;
        Node next;

        Node(String id, Node next) {
            this.id = id;
            this.next = next;
        }
    }

    private BookmarkManager() {}

    private static void ensureLoaded() {
        String currentUser = safeUser();
        if (!currentUser.equals(loadedUser)) {
            top = null;
            loaded = false;
            loadedUser = currentUser;
        }
        if (loaded) return;

        loaded = true;
        File file = new File(filePathForUser());

        if (!file.isFile()) return;

        try {
            List<String> ids = MAPPER.readValue(
                    file,
                    new TypeReference<List<String>>() {}
            );

            
            for (int i = ids.size() - 1; i >= 0; i--) {
                String id = ids.get(i);

                if (id != null && !contains(id)) {
                    top = new Node(id, top);
                }
            }
        } catch (IOException e) {
            System.err.println(
                    "Could not load bookmarks: " + e.getMessage()
            );
        }
    }

    public static synchronized boolean isBookmarked(String id) {
        ensureLoaded();
        return id != null && contains(id);
    }

    



    public static synchronized boolean toggle(Category category) {
        if (category == null || category.getId() == null) {
            return false;
        }

        ensureLoaded();

        boolean nowBookmarked;

        if (remove(category.getId())) {
            nowBookmarked = false;
        } else {
            top = new Node(category.getId(), top);
            nowBookmarked = true;
        }

        save();
        return nowBookmarked;
    }

    
    public static synchronized List<Category> getBookmarkedGuides() {
        ensureLoaded();
        DataManager.loadCategories();

        List<Category> result = new ArrayList<>();

        for (Node node = top; node != null; node = node.next) {
            for (Category category : DataManager.getCategoryArray()) {
                if (category != null && node.id.equals(category.getId())) {
                    result.add(category);
                    break;
                }
            }
        }

        return result;
    }

    private static boolean contains(String id) {
        for (Node node = top; node != null; node = node.next) {
            if (node.id.equals(id)) {
                return true;
            }
        }

        return false;
    }

    private static boolean remove(String id) {
        Node previous = null;
        Node current = top;

        while (current != null) {
            if (current.id.equals(id)) {
                if (previous == null) {
                    top = current.next;
                } else {
                    previous.next = current.next;
                }

                return true;
            }

            previous = current;
            current = current.next;
        }

        return false;
    }

    private static void save() {
        List<String> ids = new ArrayList<>();

        for (Node node = top; node != null; node = node.next) {
            ids.add(node.id);
        }

        try {
            MAPPER.writerWithDefaultPrettyPrinter()
                    .writeValue(new File(filePathForUser()), ids);
        } catch (IOException e) {
            System.err.println(
                    "Could not save bookmarks: " + e.getMessage()
            );
        }
    }
}