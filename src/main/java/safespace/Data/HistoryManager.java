package safespace.Data;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import safespace.AccountManager.AuthManager;
import safespace.StorageManager.DataManager;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class HistoryManager {

    private static String filePathForUser() { return "history/viewingHistory_" + safeUser() + ".json"; }
    private static String safeUser() { String id = AuthManager.getActiveId(); return id == null ? "guest" : id.replaceAll("[^a-zA-Z0-9._-]", "_"); }
    private static String loadedUser;
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static Node head;
    private static Node tail;
    private static boolean loaded;

    
    private static final class Node {
        private final String id;
        private Node next;

        private Node(String id) {
            this.id = id;
        }
    }

    private HistoryManager() {}

    private static void ensureLoaded() {
        String currentUser = safeUser();
        if (!currentUser.equals(loadedUser)) {
            head = null; tail = null;
            loaded = false;
            loadedUser = currentUser;
        }
        if (loaded) return;
        loaded = true;

        File file = new File(filePathForUser());
        if (!file.isFile()) return;

        try {
            List<String> savedIds = MAPPER.readValue(
                    file, new TypeReference<List<String>>() {}
            );

            for (String id : savedIds) {
                if (id != null && !id.isBlank() && !contains(id)) {
                    appendLast(id);
                }
            }
        } catch (IOException e) {
            System.err.println(
                    "Could not load viewing history: " + e.getMessage()
            );
        }
    }

    public static synchronized void recordViewed(Category post) {
        if (post == null || post.getId() == null
                || post.getId().isBlank()) {
            return;
        }

        ensureLoaded();
        remove(post.getId());

        Node node = new Node(post.getId());
        node.next = head;
        head = node;

        if (tail == null) {
            tail = node;
        }

        save();
    }

    
    public static synchronized List<Category> getRecentlyViewed() {
        ensureLoaded();
        DataManager.loadCategories();

        List<Category> result = new ArrayList<>();

        for (Node node = head; node != null; node = node.next) {
            for (Category post : DataManager.getCategoryArray()) {
                if (post != null && node.id.equals(post.getId())) {
                    result.add(post);
                    break;
                }
            }
        }

        return result;
    }

    public static synchronized void clear() {
        ensureLoaded();
        head = null;
        tail = null;
        save();
    }

    private static boolean contains(String id) {
        for (Node node = head; node != null; node = node.next) {
            if (node.id.equals(id)) return true;
        }
        return false;
    }

    private static void appendLast(String id) {
        Node node = new Node(id);

        if (head == null) {
            head = node;
            tail = node;
        } else {
            tail.next = node;
            tail = node;
        }
    }

    private static boolean remove(String id) {
        Node previous = null;
        Node current = head;

        while (current != null) {
            if (current.id.equals(id)) {
                if (previous == null) {
                    head = current.next;
                } else {
                    previous.next = current.next;
                }

                if (current == tail) {
                    tail = previous;
                }

                if (head == null) {
                    tail = null;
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

        for (Node node = head; node != null; node = node.next) {
            ids.add(node.id);
        }

        try {
            MAPPER.writerWithDefaultPrettyPrinter()
                    .writeValue(new File(filePathForUser()), ids);
        } catch (IOException e) {
            System.err.println(
                    "Could not save viewing history: " + e.getMessage()
            );
        }
    }
}