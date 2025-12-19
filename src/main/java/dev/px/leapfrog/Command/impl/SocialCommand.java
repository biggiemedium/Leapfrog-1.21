package dev.px.leapfrog. Command.impl;

import dev. px.leapfrog.Command.Command;
import dev.px.leapfrog. Leapfrog;
import dev. px.leapfrog. Util.ADT.EntityTracker. Social. Relationship;
import dev.px.leapfrog.Util.ADT.EntityTracker. Social.SocialProfile;
import dev.px.leapfrog.Util. Render.ChatUtil;
import net.minecraft.util.Formatting;

import java.util. ArrayList;
import java.util.Arrays;

@Command.CommandInterface(
        name = "Social",
        aliases = {"s", "friend", "f", "relation"},
        description = "Manage player relationships",
        usage = "social <add/remove/set/list/clear> [player] [relation]",
        category = Command.Category. UTILITY
)
public class SocialCommand extends Command {

    @Override
    public boolean execute(String[] args) {
        if (args.length == 0) {
            showHelp();
            return false;
        }

        String action = args[0].toLowerCase();

        switch (action) {
            case "add", "a" -> {
                if (args.length < 2) {
                    ChatUtil.error("Usage: social add <player> [relation]");
                    return false;
                }
                String player = args[1];
                Relationship relation = args.length >= 3 ? parseRelation(args[2]) : Relationship.FRIEND;

                if (relation == null) {
                    ChatUtil. error("Invalid relation.  Use: friend, cool, neutral, avoid, hostile");
                    return false;
                }

                return addRelation(player, relation);
            }
            case "remove", "r", "del", "delete" -> {
                if (args.length < 2) {
                    ChatUtil.error("Usage: social remove <player>");
                    return false;
                }
                return removeRelation(args[1]);
            }
            case "set", "update" -> {
                if (args. length < 3) {
                    ChatUtil. error("Usage: social set <player> <relation>");
                    return false;
                }
                Relationship relation = parseRelation(args[2]);
                if (relation == null) {
                    ChatUtil.error("Invalid relation. Use: friend, cool, neutral, avoid, hostile");
                    return false;
                }
                return setRelation(args[1], relation);
            }
            case "list", "l", "show" -> {
                if (args.length >= 2) {
                    Relationship relation = parseRelation(args[1]);
                    if (relation == null) {
                        ChatUtil.error("Invalid relation. Use: friend, cool, neutral, avoid, hostile, all");
                        return false;
                    }
                    return listByRelation(relation);
                }
                return listAll();
            }
            case "clear", "reset" -> {
                if (args.length >= 2) {
                    Relationship relation = parseRelation(args[1]);
                    if (relation == null) {
                        ChatUtil. error("Invalid relation. Use: friend, cool, neutral, avoid, hostile, all");
                        return false;
                    }
                    return clearRelation(relation);
                }
                return clearAll();
            }
            case "info", "check" -> {
                if (args.length < 2) {
                    ChatUtil.error("Usage: social info <player>");
                    return false;
                }
                return showInfo(args[1]);
            }
            case "help", "h", "?" -> {
                showHelp();
                return true;
            }
            default -> {
                ChatUtil.error("Unknown action: " + action);
                showHelp();
                return false;
            }
        }
    }

    private boolean addRelation(String player, Relationship relation) {
        if (Leapfrog.SOCIAL. isTracked(player)) {
            Relationship current = Leapfrog. SOCIAL.getRelation(player);
            ChatUtil.message()
                    .prefix("Social")
                    .text(player, Formatting.YELLOW)
                    .text(" is already tracked as ")
                    .text(current. name(), getRelationColor(current))
                    .text(". Use ")
                    .text("set", Formatting.WHITE)
                    .text(" to change.")
                    .send();
            return false;
        }

        Leapfrog.SOCIAL. setRelation(player, relation);
        ChatUtil.message()
                .prefix("Social")
                .text("Added ")
                .text(player, getRelationColor(relation))
                .text(" as ")
                .text(relation.name(), getRelationColor(relation))
                .send();
        return true;
    }

    private boolean removeRelation(String player) {
        if (!Leapfrog. SOCIAL.isTracked(player)) {
            ChatUtil.message()
                    .prefix("Social")
                    .text(player, Formatting.YELLOW)
                    .text(" is not tracked")
                    .send();
            return false;
        }

        Relationship relation = Leapfrog. SOCIAL.getRelation(player);
        Leapfrog.SOCIAL.removeProfile(player);
        ChatUtil.message()
                .prefix("Social")
                .text("Removed ")
                .text(player, Formatting.RED)
                .text(" (was ")
                .text(relation.name(), getRelationColor(relation))
                .text(")")
                .send();
        return true;
    }

    private boolean setRelation(String player, Relationship relation) {
        boolean wasTracked = Leapfrog.SOCIAL.isTracked(player);
        Relationship oldRelation = wasTracked ? Leapfrog.SOCIAL.getRelation(player) : null;

        Leapfrog.SOCIAL. setRelation(player, relation);

        if (wasTracked) {
            ChatUtil.message()
                    .prefix("Social")
                    .text("Updated ")
                    .text(player, getRelationColor(relation))
                    .text(" from ")
                    .text(oldRelation.name(), getRelationColor(oldRelation))
                    .text(" to ")
                    .text(relation.name(), getRelationColor(relation))
                    .send();
        } else {
            ChatUtil.message()
                    .prefix("Social")
                    .text("Set ")
                    .text(player, getRelationColor(relation))
                    .text(" as ")
                    .text(relation.name(), getRelationColor(relation))
                    .send();
        }
        return true;
    }

    private boolean listAll() {
        if (Leapfrog. SOCIAL.isEmpty()) {
            ChatUtil.message()
                    . prefix("Social")
                    . text("No players tracked")
                    .send();
            return true;
        }

        ChatUtil.message()
                .text("Social List", Formatting.LIGHT_PURPLE, Formatting.BOLD)
                .text(" (" + Leapfrog. SOCIAL.getProfileCount() + " players)", Formatting.GRAY)
                .send();

        for (Relationship relation : Relationship.values()) {
            ArrayList<SocialProfile> profiles = Leapfrog.SOCIAL. getProfilesByRelation(relation);
            if (! profiles.isEmpty()) {
                ChatUtil.message()
                        . text(relation.name(), getRelationColor(relation), Formatting.BOLD)
                        .text(" (" + profiles.size() + "): ", Formatting.GRAY)
                        .text(String.join(", ", profiles.stream().map(SocialProfile::getName).toArray(String[]::new)), Formatting.WHITE)
                        .send();
            }
        }
        return true;
    }

    private boolean listByRelation(Relationship relation) {
        ArrayList<SocialProfile> profiles = Leapfrog.SOCIAL. getProfilesByRelation(relation);

        ChatUtil.message()
                .text(relation.name() + " Players", getRelationColor(relation), Formatting.BOLD)
                .text(" (" + profiles.size() + ")", Formatting.GRAY)
                .send();

        if (profiles.isEmpty()) {
            ChatUtil.message()
                    .text("No players with this relation", Formatting. GRAY)
                    .send();
        } else {
            for (SocialProfile profile : profiles) {
                ChatUtil.message()
                        .text("- ", Formatting.DARK_GRAY)
                        .text(profile.getName(), getRelationColor(relation))
                        .send();
            }
        }
        return true;
    }

    private boolean clearRelation(Relationship relation) {
        ArrayList<SocialProfile> profiles = Leapfrog.SOCIAL. getProfilesByRelation(relation);

        if (profiles. isEmpty()) {
            ChatUtil. message()
                    .prefix("Social")
                    .text("No players with relation ")
                    .text(relation. name(), getRelationColor(relation))
                    .send();
            return false;
        }

        int count = profiles.size();
        profiles.forEach(p -> Leapfrog. SOCIAL.removeProfile(p. getName()));

        ChatUtil.message()
                .prefix("Social")
                .text("Removed " + count + " ", Formatting.RED)
                .text(relation.name(), getRelationColor(relation))
                .text(" players", Formatting.WHITE)
                .send();
        return true;
    }

    private boolean clearAll() {
        int count = Leapfrog. SOCIAL.getProfileCount();

        if (count == 0) {
            ChatUtil. message()
                    .prefix("Social")
                    .text("No players to clear")
                    .send();
            return false;
        }

        Leapfrog.SOCIAL. clear();
        ChatUtil.message()
                .prefix("Social")
                .text("Cleared all " + count + " players", Formatting.RED)
                .send();
        return true;
    }

    private boolean showInfo(String player) {
        if (!Leapfrog. SOCIAL.isTracked(player)) {
            ChatUtil.message()
                    .prefix("Social")
                    .text(player, Formatting.YELLOW)
                    .text(" is not tracked (", Formatting.GRAY)
                    .text("NEUTRAL", Formatting.GRAY)
                    .text(" by default)", Formatting.GRAY)
                    .send();
            return true;
        }

        Relationship relation = Leapfrog.SOCIAL.getRelation(player);
        ChatUtil.message()
                .prefix("Social")
                .text(player, getRelationColor(relation))
                .text(" is ")
                .text(relation.name(), getRelationColor(relation))
                .send();
        return true;
    }

    private void showHelp() {
        ChatUtil.message()
                .text("Social Command Help", Formatting. LIGHT_PURPLE, Formatting.BOLD)
                .send();

        ChatUtil.message()
                .text("• ", Formatting.DARK_GRAY)
                .text("add/a", Formatting.AQUA)
                .text(" <player> [relation] - Add a player", Formatting.GRAY)
                .send();

        ChatUtil.message()
                .text("• ", Formatting.DARK_GRAY)
                .text("remove/r", Formatting.AQUA)
                .text(" <player> - Remove a player", Formatting. GRAY)
                .send();

        ChatUtil.message()
                .text("• ", Formatting.DARK_GRAY)
                .text("set", Formatting.AQUA)
                .text(" <player> <relation> - Update relation", Formatting.GRAY)
                .send();

        ChatUtil.message()
                .text("• ", Formatting.DARK_GRAY)
                .text("list/l", Formatting. AQUA)
                .text(" [relation] - List players", Formatting.GRAY)
                .send();

        ChatUtil.message()
                .text("• ", Formatting.DARK_GRAY)
                .text("clear", Formatting.AQUA)
                .text(" [relation] - Clear players", Formatting.GRAY)
                .send();

        ChatUtil.message()
                .text("• ", Formatting.DARK_GRAY)
                .text("info", Formatting.AQUA)
                .text(" <player> - Check player status", Formatting.GRAY)
                .send();

        ChatUtil.message()
                .text("Relations:  ", Formatting.GRAY)
                .text("friend", Formatting.GREEN)
                .text(", ", Formatting.DARK_GRAY)
                .text("cool", Formatting. AQUA)
                .text(", ", Formatting.DARK_GRAY)
                .text("neutral", Formatting.GRAY)
                .text(", ", Formatting.DARK_GRAY)
                .text("avoid", Formatting.YELLOW)
                .text(", ", Formatting.DARK_GRAY)
                .text("hostile", Formatting. DARK_RED)
                .send();
    }

    private Relationship parseRelation(String input) {
        return switch (input.toLowerCase()) {
            case "friend", "f" -> Relationship. FRIEND;
            case "cool", "c" -> Relationship. COOL;
            case "neutral", "n" -> Relationship. NEUTRAL;
            case "avoid", "a" -> Relationship. AVOID;
            case "hostile", "h", "enemy", "e" -> Relationship. HOSTILE;
            default -> null;
        };
    }

    private Formatting getRelationColor(Relationship relation) {
        return switch (relation) {
            case FRIEND -> Formatting.GREEN;
            case COOL -> Formatting.AQUA;
            case NEUTRAL -> Formatting.GRAY;
            case AVOID -> Formatting.YELLOW;
            case HOSTILE -> Formatting. DARK_RED;
        };
    }
}