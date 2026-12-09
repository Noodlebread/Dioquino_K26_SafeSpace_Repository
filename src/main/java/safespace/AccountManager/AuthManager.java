
package safespace.AccountManager;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AuthManager {

    private static final File FILE = new File("accounts/accountsData.json");

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private static List<Account> accounts = new ArrayList<>();

    private static boolean loaded = false;

    private static Account active;

    public static final class Account {

        public String role;
        public String username;
        public String firstName;
        public String lastName;
        public String email;
        public String password;

        public Account() {
        }

        public String getDisplayName() {
            if ("Student".equals(role)) {
                return username == null ? "" : username;
            }

            return ((firstName == null ? "" : firstName)
                    + " "
                    + (lastName == null ? "" : lastName)).trim();
        }
    }

    private static void loadAccounts() {

        if (loaded) {
            return;
        }

        if (FILE.exists()) {
            try {
                accounts = MAPPER.readValue(
                        FILE,
                        new TypeReference<List<Account>>() {}
                );

                if (accounts == null) {
                    accounts = new ArrayList<>();
                }

            } catch (IOException e) {
                System.out.println("Error loading accounts: " + e.getMessage());
                accounts = new ArrayList<>();
            }
        }

        loaded = true;
    }

    private static boolean saveAccounts() {

        try {
            MAPPER.writerWithDefaultPrettyPrinter()
                    .writeValue(FILE, accounts);

            return true;

        } catch (IOException e) {
            System.out.println("Error saving accounts: " + e.getMessage());
            return false;
        }
    }

    public static String registerStudent(
            String username,
            String email,
            String password
    ) {

        loadAccounts();

        username = username == null ? "" : username.trim();
        email = email == null ? "" : email.trim();

        if (username.isEmpty()
                || email.isEmpty()
                || password == null
                || password.isEmpty()) {

            return "Please fill in all required fields.";
        }

        for (Account account : accounts) {

            if ("Student".equals(account.role)) {

                if (account.username != null
                        && account.username.equalsIgnoreCase(username)) {

                    return "Username is already registered.";
                }

                if (account.email != null
                        && account.email.equalsIgnoreCase(email)) {

                    return "Email is already registered.";
                }
            }
        }

        Account newAccount = new Account();

        newAccount.role = "Student";
        newAccount.username = username;
        newAccount.email = email;
        newAccount.password = password;

        accounts.add(newAccount);

        if (!saveAccounts()) {
            accounts.remove(newAccount);
            return "Unable to save the account.";
        }

        return null;
    }

    public static String registerUploader(
            String firstName,
            String lastName,
            String email,
            String password
    ) {

        loadAccounts();

        firstName = firstName == null ? "" : firstName.trim();
        lastName = lastName == null ? "" : lastName.trim();
        email = email == null ? "" : email.trim();

        if (firstName.isEmpty()
                || lastName.isEmpty()
                || email.isEmpty()
                || password == null
                || password.isEmpty()) {

            return "Please fill in all required fields.";
        }

        for (Account account : accounts) {

            if ("Uploader".equals(account.role)
                    && account.email != null
                    && account.email.equalsIgnoreCase(email)) {

                return "Email is already registered to an uploader.";
            }
        }

        Account newAccount = new Account();

        newAccount.role = "Uploader";
        newAccount.firstName = firstName;
        newAccount.lastName = lastName;
        newAccount.email = email;
        newAccount.password = password;

        accounts.add(newAccount);

        if (!saveAccounts()) {
            accounts.remove(newAccount);
            return "Unable to save the account.";
        }

        return null;
    }

    public static String loginStudent(
            String identity,
            String password
    ) {

        loadAccounts();

        identity = identity == null ? "" : identity.trim();

        if (identity.isEmpty()
                || password == null
                || password.isEmpty()) {

            return "Please enter your username/email and password.";
        }

        for (Account account : accounts) {

            if (!"Student".equals(account.role)) {
                continue;
            }

            boolean matchesUsername =
                    account.username != null
                            && account.username.equalsIgnoreCase(identity);

            boolean matchesEmail =
                    account.email != null
                            && account.email.equalsIgnoreCase(identity);

            if (matchesUsername || matchesEmail) {

                if (account.password != null
                        && account.password.equals(password)) {

                    active = account;
                    return null;
                }

                return "Incorrect password.";
            }
        }

        return "No registered student account found.";
    }

    public static String loginUploader(
            String email,
            String password
    ) {

        loadAccounts();

        email = email == null ? "" : email.trim();

        if (email.isEmpty()
                || password == null
                || password.isEmpty()) {

            return "Please enter your email and password.";
        }

        for (Account account : accounts) {

            if (!"Uploader".equals(account.role)) {
                continue;
            }

            if (account.email != null
                    && account.email.equalsIgnoreCase(email)) {

                if (account.password != null
                        && account.password.equals(password)) {

                    active = account;
                    return null;
                }

                return "Incorrect password.";
            }
        }

        return "No registered uploader account found.";
    }

    public static Account getActive() {
        return active;
    }

    public static String getActiveId() {

        if (active == null) {
            return null;
        }

        if ("Student".equals(active.role)) {
            return active.username;
        }

        return active.email;
    }

    public static boolean isStudent() {
        return active != null && "Student".equals(active.role);
    }

    public static boolean isUploader() {
        return active != null && "Uploader".equals(active.role);
    }

    public static void logout() {
        active = null;
    }

    
    public static String resetStudentPassword(
            String identity,
            String newPassword
    ) {

        loadAccounts();

        identity = identity == null ? "" : identity.trim();

        if (identity.isEmpty()
                || newPassword == null
                || newPassword.isEmpty()) {

            return "Please fill in all required fields.";
        }

        for (Account account : accounts) {

            if (!"Student".equals(account.role)) {
                continue;
            }

            boolean matchesUsername =
                    account.username != null
                            && account.username.equalsIgnoreCase(identity);

            boolean matchesEmail =
                    account.email != null
                            && account.email.equalsIgnoreCase(identity);

            if (matchesUsername || matchesEmail) {

                if (account.password != null
                        && account.password.equals(newPassword)) {

                    return "The new password cannot be the same as your current password.";
                }

                String oldPassword = account.password;

                account.password = newPassword;

                if (!saveAccounts()) {

                    account.password = oldPassword;

                    return "Unable to save the password change.";
                }

                return null;
            }
        }

        return "No registered student account found.";
    }

    
    public static String resetUploaderPassword(
            String email,
            String newPassword
    ) {

        loadAccounts();

        email = email == null ? "" : email.trim();

        if (email.isEmpty()
                || newPassword == null
                || newPassword.isEmpty()) {

            return "Please fill in all required fields.";
        }

        for (Account account : accounts) {

            if (!"Uploader".equals(account.role)) {
                continue;
            }

            if (account.email != null
                    && account.email.equalsIgnoreCase(email)) {

                if (account.password != null
                        && account.password.equals(newPassword)) {

                    return "The new password cannot be the same as your current password.";
                }

                String oldPassword = account.password;

                account.password = newPassword;

                if (!saveAccounts()) {

                    account.password = oldPassword;

                    return "Unable to save the password change.";
                }

                return null;
            }
        }

        return "No registered uploader account found.";
    }

    public static String getUploaderName(String uploaderId) {

        loadAccounts();

        if (uploaderId == null || uploaderId.isBlank()) {
            return "Unknown Uploader";
        }

        for (Account account : accounts) {

            if ("Uploader".equals(account.role)
                    && account.email != null
                    && account.email.equalsIgnoreCase(uploaderId)) {

                return ((account.firstName == null ? "" : account.firstName)
                        + " "
                        + (account.lastName == null ? "" : account.lastName))
                        .trim();
            }
        }

        return "Unknown Uploader";
    }
}
