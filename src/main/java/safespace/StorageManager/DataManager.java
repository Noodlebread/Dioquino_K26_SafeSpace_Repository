
package safespace.StorageManager;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import safespace.Data.Category;
import safespace.AccountManager.AuthManager;
import safespace.Data.CustomDynamicArray;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DataManager {

    
    private static final String FILE_PATH = "posts/postsData.json";

    private static final ObjectMapper mapper = new ObjectMapper();

    private static CustomDynamicArray<Category> categoryArray =
            new CustomDynamicArray<>();

    public static CustomDynamicArray<Category> getCategoryArray() {
        return categoryArray;
    }

    
    public static void loadCategories() {

        File file = new File(FILE_PATH);

        if (!file.exists()) {
            return;
        }

        try {

            List<Category> loadedList = mapper.readValue(
                    file,
                    new TypeReference<ArrayList<Category>>() {}
            );

            categoryArray = new CustomDynamicArray<>();

            for (Category category : loadedList) {
                categoryArray.add(category);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    
    public static void saveCategories() {

        try {

            File file = new File(FILE_PATH);

            
            file.getParentFile().mkdirs();

            List<Category> tempContainer = new ArrayList<>();

            for (Category category : categoryArray) {
                tempContainer.add(category);
            }

            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(file, tempContainer);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void addGuide(Category category) {

        if (category.getUploaderOwner() == null) {
            category.setUploaderOwner(
                    AuthManager.getActiveId()
            );
        }

        if (category.getCreatedAt() <= 0) {
            category.setCreatedAt(
                    System.currentTimeMillis()
            );
        }

        categoryArray.add(category);

        saveCategories();
    }

    public static void updateGuide(Category updatedCategory) {

        for (int i = 0; i < categoryArray.getSize(); i++) {

            if (categoryArray.get(i)
                    .getId()
                    .equals(updatedCategory.getId())) {

                Category existing = categoryArray.get(i);

                existing.setTitle(updatedCategory.getTitle());
                existing.setSubtitle(updatedCategory.getSubtitle());
                existing.setBody(updatedCategory.getBody());
                existing.setCategory(updatedCategory.getCategory());
                existing.setStatus(updatedCategory.getStatus());
                existing.setAudioPath(updatedCategory.getAudioPath());

                break;
            }
        }

        saveCategories();
    }

    public static void deleteGuide(int index) {

        categoryArray.remove(index);

        saveCategories();
    }

    public static void deleteOwnedGuide(Category category) {

        if (category == null
                || !java.util.Objects.equals(
                category.getUploaderOwner(),
                AuthManager.getActiveId())) {

            return;
        }

        for (int i = 0; i < categoryArray.getSize(); i++) {

            Category stored = categoryArray.get(i);

            if (stored != null
                    && category.getId().equals(stored.getId())) {

                categoryArray.remove(i);

                saveCategories();

                return;
            }
        }
    }
}
