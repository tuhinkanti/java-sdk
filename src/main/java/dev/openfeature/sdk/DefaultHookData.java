package dev.openfeature.sdk;

import java.util.Map;
import java.util.Objects;

/**
 * Default implementation of HookData.
 */
public class DefaultHookData implements HookData {
    private String firstKey;
    private Object firstValue;
    private boolean hasFirstEntry;
    private Map<String, Object> data;

    @Override
    public void set(String key, Object value) {
        if (data != null) {
            data.put(key, value);
        } else if (!hasFirstEntry || Objects.equals(firstKey, key)) {
            firstKey = key;
            firstValue = value;
            hasFirstEntry = true;
        } else {
            data = HashMapUtils.forEntries(2);
            data.put(firstKey, firstValue);
            data.put(key, value);
            firstKey = null;
            firstValue = null;
            hasFirstEntry = false;
        }
    }

    @Override
    public Object get(String key) {
        if (data != null) {
            return data.get(key);
        }
        return hasFirstEntry && Objects.equals(firstKey, key) ? firstValue : null;
    }

    @Override
    public <T> T get(String key, Class<T> type) {
        Object value = get(key);
        if (value == null) {
            return null;
        }
        if (!type.isInstance(value)) {
            throw new ClassCastException("Value for key '" + key + "' is not of type " + type.getName());
        }
        return type.cast(value);
    }
}
