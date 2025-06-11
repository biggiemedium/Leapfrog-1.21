package dev.px.leapfrog.Manager.Client;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Account.Account;

import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Supplier;

/**
 * Manages accounts and lets you perform in-game accounts swap, login, or logouts
 *
 * @see dev.px.leapfrog.Util.Account.MicrosoftAuth
 */
public class AccountManager extends ArrayList<Account> {

    private Account currentAccount;

    public AccountManager() {

    }

    /**
     * Registers an account to the manager
     * @param account The account to register
     */
    public void register(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null.");
        }

        if (this.stream().anyMatch(a -> a.getUsername().equalsIgnoreCase(account.getUsername()))) {
            throw new IllegalArgumentException("Account already registered: " + account.getUsername());
        }

        this.add(account);
        Leapfrog.LOGGER.info("Registered account: " + account.getUsername());
    }

    /**
     * Gets an account by username
     * @param username The username supplier
     * @return Account or null if not found
     */
    public Account getAccountByUsername(Supplier<String> username) {
        return this.stream()
                .filter(account -> account.getUsername().equalsIgnoreCase(username.get()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets an account by username
     * @param username The username string
     * @return Account or null if not found
     */
    public Account getAccountByUsername(String username) {
        return this.stream()
                .filter(account -> account.getUsername().equalsIgnoreCase(username))
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets an account by its class
     * @param <T> The type of account
     * @param clazz The class of the account
     * @return The account instance, or null if not found
     */
    public <T extends Account> Account getAccount(Class<T> clazz) {
        return this.stream()
                .filter(account -> account.getClass() == clazz)
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets an account by its class from a supplier
     * @param <T> The type of account
     * @param clazz The supplier of the account class
     * @return The account instance, or null if not found
     */
    public <T extends Account> Account getAccount(Supplier<Class<T>> clazz) {
        return this.stream()
                .filter(account -> account.getClass() == clazz.get())
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets an account by its class and casts it to the specific type
     * @param <T> The type of account
     * @param clazz The class of the account
     * @return The account instance cast to the proper type, or null if not found
     */
    public <T extends Account> T getAccountByClass(Class<T> clazz) {
        for (Account account : this) {
            if (!clazz.isInstance(account)) continue;
            return (T) account;
        }
        return null;
    }

    /**
     * Gets an account by its class from a supplier and casts it to the specific type
     * @param <T> The type of account
     * @param clazz The supplier of the account class
     * @return The account instance cast to the proper type, or null if not found
     */
    public <T extends Account> T getAccountByClass(Supplier<Class<T>> clazz) {
        for (Account account : this) {
            if (!clazz.get().isInstance(account)) continue;
            return (T) account;
        }
        return null;
    }

    /**
     * Sets the current active account
     * @param account The account to set as current
     */
    public void setCurrentAccount(Account account) {
        if (account != null && !this.contains(account)) {
            throw new IllegalArgumentException("Account not registered in manager");
        }
        this.currentAccount = account;
        if (account != null) {
            Leapfrog.LOGGER.info("Set current account: " + account.getUsername());
        }
    }

    /**
     * Gets the current active account
     * @return The current account or null if none set
     */
    public Account getCurrentAccount() {
        return currentAccount;
    }

    /**
     * Checks if an account is currently active
     * @param account The account to check
     * @return True if the account is current, false otherwise
     */
    public boolean isCurrentAccount(Account account) {
        return currentAccount != null && currentAccount.equals(account);
    }

    /**
     * Checks if an account exists by username
     * @param username The username to check
     * @return True if account exists, false otherwise
     */
    public boolean hasAccount(String username) {
        return this.stream().anyMatch(account -> account.getUsername().equalsIgnoreCase(username));
    }

    /**
     * Removes an account by username
     * @param username The username of the account to remove
     * @return True if account was removed, false if not found
     */
    public boolean removeAccount(String username) {
        Account account = getAccountByUsername(username);
        if (account != null) {
            if (isCurrentAccount(account)) {
                setCurrentAccount(null);
            }
            boolean removed = this.remove(account);
            if (removed) {
                Leapfrog.LOGGER.info("Removed account: " + username);
            }
            return removed;
        }
        return false;
    }

    /**
     * Gets all registered accounts
     * @return Collection of all accounts
     */
    public Collection<Account> getAllAccounts() {
        return this;
    }

    /**
     * Gets the number of registered accounts
     * @return The account count
     */
    public int getAccountCount() {
        return this.size();
    }
}
