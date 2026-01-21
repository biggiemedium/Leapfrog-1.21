package dev.px.leapfrog.Module. api;

import java.util. Arrays;
import java.util. List;
import java.util. stream.Collectors;

public enum Type {
    Combat(SubType. GENERAL, SubType.OFFENSE, SubType.DEFENSE),
    Exploit(SubType. GENERAL, SubType.ADVANCED, SubType.PACKET),
    Utility(SubType.GENERAL, SubType.CHAT, SubType.MISC),
    Movement(SubType.GENERAL, SubType.SPEED, SubType. ELYTRA, SubType. FLIGHT),
    Visual(SubType.GENERAL, SubType. WORLD, SubType.ESP);

    private final SubType[] subTypes;

    Type(SubType... subTypes) {
        this.subTypes = subTypes;
    }

    public SubType[] getSubTypes() {
        return subTypes;
    }

    public List<String> getSubTypeNames() {
        return Arrays. stream(subTypes)
                .map(SubType::getDisplayName)
                .collect(Collectors.toList());
    }

    public SubType getSubType(SubType subType) {
        return Arrays. stream(subTypes)
                .filter(st -> st == subType)
                .findFirst()
                .orElse(null);
    }

    public boolean hasSubType(SubType subType) {
        return Arrays. stream(subTypes)
                .anyMatch(st -> st == subType);
    }

    public SubType getDefaultSubType() {
        return subTypes.length > 0 ? subTypes[0] : SubType.NONE;
    }
}