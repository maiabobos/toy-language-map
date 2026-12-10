package interpreter.model.adt;

import interpreter.exceptions.ADTException;

import java.util.HashMap;
import java.util.Map;

public class MyDictionary<K, V> implements IDictionary<K, V> {
    private final Map<K, V> dictionary = new HashMap<>();

    @Override
    public synchronized boolean isDefined(K key) {
            if(dictionary.containsKey(key))
                return true;
            return false;
    }

    @Override
    public synchronized V lookup(K key) throws ADTException {
        if(dictionary.containsKey(key))
            return dictionary.get(key);
        throw new ADTException("Key " + key + " is not defined");
    }

    @Override
    public synchronized void put(K key, V val) {
        dictionary.put(key, val);
    }

    @Override
    public synchronized void update(K key, V val) throws ADTException {
        if (!dictionary.containsKey(key))
            throw new ADTException("Cannot update undefined key " + key);
        dictionary.put(key, val);
    }

    @Override
    public synchronized void remove(K key) throws ADTException {
        if (!dictionary.containsKey(key))
            throw new ADTException("Cannot remve undefined key " + key);
        dictionary.remove(key);
    }

    @Override
    public synchronized Map<K, V> toMap() {
        return Map.copyOf(dictionary);
    }

    @Override
    public synchronized IDictionary<K, V> copy() {
        MyDictionary<K, V> result = new MyDictionary<>();
        for (Map.Entry<K,V> entry : dictionary.entrySet())
            result.put(entry.getKey(), entry.getValue());
        return result;
    }

    @Override
    public String toString() {
        return dictionary.toString();
    }
}
