package dev.px.leapfrog.Util.File.Impl;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Account.Account;
import dev.px.leapfrog.Util.File.File;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public class AccountConfig extends File {

    public AccountConfig() {
        super("accounts", "Auth", true);
    }

    @Override
    public void save() {
        if (Leapfrog.ACCOUNT != null && !Leapfrog.ACCOUNT.getAllAccounts().isEmpty()) {
            JsonArray accountsArray = new JsonArray();

            for (Account account : Leapfrog.ACCOUNT.getAllAccounts()) {
                JsonObject accountObj = new JsonObject();
                accountObj.addProperty("username", account.getUsername());
                accountObj.addProperty("accessToken", account.getAccessToken());
                accountObj.addProperty("refreshToken", account.getRefreshToken());
                accountObj.addProperty("lastUsed", System.currentTimeMillis());
                accountsArray.add(accountObj);
            }

            config.add("accounts", accountsArray);

            if (Leapfrog.ACCOUNT.getCurrentAccount() != null) {
                config.addProperty("currentAccount", Leapfrog.ACCOUNT.getCurrentAccount().getUsername());
            }

            write();
        }
    }

    @Override
    public void load() {
        if (Leapfrog.ACCOUNT == null) return;

        if (config.has("accounts")) {
            JsonArray accountsArray = config.getAsJsonArray("accounts");

            for (JsonElement element : accountsArray) {
                JsonObject accountObj = element.getAsJsonObject();

                String username = accountObj.get("username").getAsString();
                String accessToken = accountObj.get("accessToken").getAsString();
                String refreshToken = accountObj.get("refreshToken").getAsString();

                Account account = new Account(refreshToken, accessToken, username);

                try {
                    if (!Leapfrog.ACCOUNT.hasAccount(username)) {
                        Leapfrog.ACCOUNT.register(account);
                    }
                } catch (Exception e) {
                    Leapfrog.LOGGER.warn("Failed to load account: " + username, e);
                }
            }
        }

        if (config.has("currentAccount")) {
            String currentUsername = config.get("currentAccount").getAsString();
            Account currentAccount = Leapfrog.ACCOUNT.getAccountByUsername(currentUsername);
            if (currentAccount != null) {
                Leapfrog.ACCOUNT.setCurrentAccount(currentAccount);
            }
        }
    }
}