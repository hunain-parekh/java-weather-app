import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Simple JSONObject implementation for parsing weather API responses
 * This is a basic implementation that covers the needs of the weather app
 */
public class JSONObject {
    private Map<String, Object> map;
    
    public JSONObject() {
        this.map = new HashMap<>();
    }
    
    public JSONObject(String json) {
        this.map = new HashMap<>();
        parse(json);
    }
    
    /**
     * Parse JSON string into map
     */
    private void parse(String json) {
        // Remove whitespace and braces
        json = json.trim();
        if (json.startsWith("{") && json.endsWith("}")) {
            json = json.substring(1, json.length() - 1);
        }
        
        // Simple parsing - split by commas and handle nested objects
        int braceCount = 0;
        int bracketCount = 0;
        int start = 0;
        boolean inString = false;
        boolean escaped = false;
        
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            
            if (escaped) {
                escaped = false;
                continue;
            }
            
            if (c == '\\') {
                escaped = true;
                continue;
            }
            
            if (c == '"' && !escaped) {
                inString = !inString;
                continue;
            }
            
            if (!inString) {
                if (c == '{') braceCount++;
                else if (c == '}') braceCount--;
                else if (c == '[') bracketCount++;
                else if (c == ']') bracketCount--;
                else if (c == ',' && braceCount == 0 && bracketCount == 0) {
                    parseKeyValue(json.substring(start, i));
                    start = i + 1;
                }
            }
        }
        
        // Parse the last key-value pair
        if (start < json.length()) {
            parseKeyValue(json.substring(start));
        }
    }
    
    /**
     * Parse a single key-value pair
     */
    private void parseKeyValue(String kv) {
        kv = kv.trim();
        int colonIndex = kv.indexOf(':');
        if (colonIndex > 0) {
            String key = kv.substring(0, colonIndex).trim();
            String value = kv.substring(colonIndex + 1).trim();
            
            // Remove quotes from key
            if (key.startsWith("\"") && key.endsWith("\"")) {
                key = key.substring(1, key.length() - 1);
            }
            
            // Parse value
            Object parsedValue = parseValue(value);
            map.put(key, parsedValue);
        }
    }
    
    /**
     * Parse a JSON value
     */
    private Object parseValue(String value) {
        value = value.trim();
        
        // String
        if (value.startsWith("\"") && value.endsWith("\"")) {
            return value.substring(1, value.length() - 1);
        }
        
        // Number
        if (value.matches("-?\\d+(\\.\\d+)?")) {
            if (value.contains(".")) {
                return Double.parseDouble(value);
            } else {
                return Long.parseLong(value);
            }
        }
        
        // Boolean
        if (value.equals("true")) return true;
        if (value.equals("false")) return false;
        
        // Null
        if (value.equals("null")) return null;
        
        // Object
        if (value.startsWith("{") && value.endsWith("}")) {
            return new JSONObject(value);
        }
        
        // Array
        if (value.startsWith("[") && value.endsWith("]")) {
            return parseArray(value);
        }
        
        return value;
    }
    
    /**
     * Parse JSON array
     */
    private JSONArray parseArray(String arrayStr) {
        arrayStr = arrayStr.trim();
        if (arrayStr.startsWith("[") && arrayStr.endsWith("]")) {
            arrayStr = arrayStr.substring(1, arrayStr.length() - 1);
        }
        
        JSONArray array = new JSONArray();
        int braceCount = 0;
        int bracketCount = 0;
        int start = 0;
        boolean inString = false;
        boolean escaped = false;
        
        for (int i = 0; i < arrayStr.length(); i++) {
            char c = arrayStr.charAt(i);
            
            if (escaped) {
                escaped = false;
                continue;
            }
            
            if (c == '\\') {
                escaped = true;
                continue;
            }
            
            if (c == '"' && !escaped) {
                inString = !inString;
                continue;
            }
            
            if (!inString) {
                if (c == '{') braceCount++;
                else if (c == '}') braceCount--;
                else if (c == '[') bracketCount++;
                else if (c == ']') bracketCount--;
                else if (c == ',' && braceCount == 0 && bracketCount == 0) {
                    String element = arrayStr.substring(start, i).trim();
                    array.put(parseValue(element));
                    start = i + 1;
                }
            }
        }
        
        // Parse the last element
        if (start < arrayStr.length()) {
            String element = arrayStr.substring(start).trim();
            array.put(parseValue(element));
        }
        
        return array;
    }
    
    /**
     * Get string value
     */
    public String getString(String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }
    
    /**
     * Get double value
     */
    public double getDouble(String key) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return 0.0;
    }
    
    /**
     * Get int value
     */
    public int getInt(String key) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return 0;
    }
    
    /**
     * Get long value
     */
    public long getLong(String key) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return 0L;
    }
    
    /**
     * Get boolean value
     */
    public boolean getBoolean(String key) {
        Object value = map.get(key);
        return value instanceof Boolean ? (Boolean) value : false;
    }
    
    /**
     * Get JSONObject value
     */
    public JSONObject getJSONObject(String key) {
        Object value = map.get(key);
        return value instanceof JSONObject ? (JSONObject) value : null;
    }
    
    /**
     * Get JSONArray value
     */
    public JSONArray getJSONArray(String key) {
        Object value = map.get(key);
        return value instanceof JSONArray ? (JSONArray) value : null;
    }
    
    /**
     * Check if key exists
     */
    public boolean has(String key) {
        return map.containsKey(key);
    }
    
    /**
     * Get all keys
     */
    public Set<String> keySet() {
        return map.keySet();
    }
    
    /**
     * Get size
     */
    public int length() {
        return map.size();
    }
    
    /**
     * Put value
     */
    public JSONObject put(String key, Object value) {
        map.put(key, value);
        return this;
    }
    
    /**
     * Remove key
     */
    public Object remove(String key) {
        return map.remove(key);
    }
    
    /**
     * Clear all entries
     */
    public void clear() {
        map.clear();
    }
    
    /**
     * Check if empty
     */
    public boolean isEmpty() {
        return map.isEmpty();
    }
    
    /**
     * Convert to string
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!first) {
                sb.append(",");
            }
            sb.append("\"").append(entry.getKey()).append("\":");
            Object value = entry.getValue();
            if (value instanceof String) {
                sb.append("\"").append(value).append("\"");
            } else {
                sb.append(value);
            }
            first = false;
        }
        sb.append("}");
        return sb.toString();
    }
}
