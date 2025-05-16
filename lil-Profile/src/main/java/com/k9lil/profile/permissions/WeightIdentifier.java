package com.k9lil.profile.permissions;

public enum WeightIdentifier {
    NON_STAFF,
    STAFF;

    public static WeightIdentifier fromWeight(int weight) {
        if (weight < 10) {
            return NON_STAFF;
        }
        return STAFF;
    }
}
