package com.itsinbox.starter.util;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;

public final class ResourceBundleMap extends AbstractMap<String, String> {

    private final ResourceBundle bundle;

    public ResourceBundleMap(ResourceBundle bundle) {
        this.bundle = bundle;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof String)) return null;
        try {
            return bundle.getString((String) key);
        } catch (Exception e) {
            return "??" + key + "??";
        }
    }

    @Override
    public boolean containsKey(Object key) {
        return key instanceof String && bundle.containsKey((String) key);
    }

    @Override
    public Set<Map.Entry<String, String>> entrySet() {
        Set<Map.Entry<String, String>> entries = new HashSet<>();
        Enumeration<String> keys = bundle.getKeys();
        while (keys.hasMoreElements()) {
            String k = keys.nextElement();
            entries.add(new SimpleImmutableEntry<>(k, bundle.getString(k)));
        }
        return Collections.unmodifiableSet(entries);
    }
}
