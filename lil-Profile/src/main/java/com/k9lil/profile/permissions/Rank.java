package com.k9lil.profile.permissions;

public class Rank {
    private final String id;
    private final String prefix;
    private final int weight;
    private final String messageColor;

    public Rank(String id, String prefix, int weight, String messageColor) {
        this.id = id;
        this.prefix = prefix;
        this.weight = weight;
        this.messageColor = messageColor;
    }

    public String getId() {
        return id;
    }

    public String getPrefix() {
        return prefix;
    }

    public int getWeight() {
        return weight;
    }

    public String getMessageColor() {
        return messageColor;
    }

    public WeightIdentifier getWeightIdentifier() {
        return WeightIdentifier.fromWeight(this.weight);
    }

    public boolean isStaffRank(){
        return getWeightIdentifier() == WeightIdentifier.STAFF;
    }
}
