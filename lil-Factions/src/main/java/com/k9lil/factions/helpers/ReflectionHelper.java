package com.k9lil.factions.helpers;

import java.lang.reflect.Field;

public class ReflectionHelper {
    public static <T> void setPrivateField(Class<?> clazz, T instance, String fieldName, Object value) {
        try {
            Field field = clazz.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(instance, value);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
