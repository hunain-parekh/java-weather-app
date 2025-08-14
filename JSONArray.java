import java.util.ArrayList;
import java.util.List;

/**
 * Simple JSONArray implementation for parsing weather API responses
 * This is a basic implementation that covers the needs of the weather app
 */
public class JSONArray {
    private List<Object> list;
    
    public JSONArray() {
        this.list = new ArrayList<>();
    }
    
    public JSONArray(String json) {
        this.list = new ArrayList<>();
        parse(json);
    }
    
    /**
     * Parse JSON array string
     */
    private void parse(String json) {
        json = json.trim();
        if (json.startsWith("[") && json.endsWith("]")) {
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
                    String element = json.substring(start, i).trim();
                    put(parseValue(element));
                    start = i + 1;
                }
            }
        }
        
        // Parse the last element
        if (start < json.length()) {
            String element = json.substring(start).trim();
            put(parseValue(element));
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
            return new JSONArray(value);
        }
        
        return value;
    }
    
    /**
     * Get string at index
     */
    public String getString(int index) {
        Object value = get(index);
        return value != null ? value.toString() : null;
    }
    
    /**
     * Get double at index
     */
    public double getDouble(int index) {
        Object value = get(index);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return 0.0;
    }
    
    /**
     * Get int at index
     */
    public int getInt(int index) {
        Object value = get(index);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return 0;
    }
    
    /**
     * Get long at index
     */
    public long getLong(int index) {
        Object value = get(index);
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return 0L;
    }
    
    /**
     * Get boolean at index
     */
    public boolean getBoolean(int index) {
        Object value = get(index);
        return value instanceof Boolean ? (Boolean) value : false;
    }
    
    /**
     * Get JSONObject at index
     */
    public JSONObject getJSONObject(int index) {
        Object value = get(index);
        return value instanceof JSONObject ? (JSONObject) value : null;
    }
    
    /**
     * Get JSONArray at index
     */
    public JSONArray getJSONArray(int index) {
        Object value = get(index);
        return value instanceof JSONArray ? (JSONArray) value : null;
    }
    
    /**
     * Get object at index
     */
    public Object get(int index) {
        if (index >= 0 && index < list.size()) {
            return list.get(index);
        }
        return null;
    }
    
    /**
     * Put value at end
     */
    public JSONArray put(Object value) {
        list.add(value);
        return this;
    }
    
    /**
     * Put value at specific index
     */
    public JSONArray put(int index, Object value) {
        while (list.size() <= index) {
            list.add(null);
        }
        list.set(index, value);
        return this;
    }
    
    /**
     * Get length
     */
    public int length() {
        return list.size();
    }
    
    /**
     * Check if empty
     */
    public boolean isEmpty() {
        return list.isEmpty();
    }
    
    /**
     * Clear all elements
     */
    public void clear() {
        list.clear();
    }
    
    /**
     * Remove element at index
     */
    public Object remove(int index) {
        if (index >= 0 && index < list.size()) {
            return list.remove(index);
        }
        return null;
    }
    
    /**
     * Check if contains value
     */
    public boolean contains(Object value) {
        return list.contains(value);
    }
    
    /**
     * Get index of value
     */
    public int indexOf(Object value) {
        return list.indexOf(value);
    }
    
    /**
     * Convert to string
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            Object value = list.get(i);
            if (value instanceof String) {
                sb.append("\"").append(value).append("\"");
            } else {
                sb.append(value);
            }
        }
        sb.append("]");
        return sb.toString();
    }
}
