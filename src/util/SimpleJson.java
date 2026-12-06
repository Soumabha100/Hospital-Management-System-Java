package util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lightweight JSON helper using only Core Java 17.
 * Supports converting flat records to JSON ("stringify") and reading them back ("parse").
 */
public class SimpleJson {

    private SimpleJson() {
    }

    /**
     * Converts a list of key-value maps into a formatted JSON array string.
     */
    public static String stringify(List<Map<String, Object>> rows) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");

        for (int r = 0; r < rows.size(); r++) {
            Map<String, Object> row = rows.get(r);
            sb.append("  {\n");

            int fieldIndex = 0;
            for (Map.Entry<String, Object> entry : row.entrySet()) {
                sb.append("    \"")
                  .append(escape(entry.getKey()))
                  .append("\": ");

                Object value = entry.getValue();
                if (value instanceof Number || value instanceof Boolean) {
                    sb.append(value);
                } else {
                    String text = value == null ? "" : value.toString();
                    sb.append("\"").append(escape(text)).append("\"");
                }

                fieldIndex++;
                if (fieldIndex < row.size()) {
                    sb.append(",");
                }
                sb.append("\n");
            }

            sb.append("  }");
            if (r < rows.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }

        sb.append("]");
        return sb.toString();
    }

    /**
     * Parses a JSON array of flat objects ([{...}, {...}]) into a list of string maps.
     */
    public static List<Map<String, String>> parse(String json) {
        List<Map<String, String>> result = new ArrayList<>();
        if (json == null || json.isBlank()) {
            return result;
        }

        JsonCursor cursor = new JsonCursor(json);
        cursor.skipWhitespace();
        cursor.expect('[');

        while (cursor.hasNext()) {
            cursor.skipWhitespace();
            if (cursor.peek() == ']') {
                cursor.next();
                break;
            }
            if (cursor.peek() == ',') {
                cursor.next();
                continue;
            }

            result.add(readObject(cursor));
        }

        return result;
    }

    private static Map<String, String> readObject(JsonCursor cursor) {
        Map<String, String> map = new LinkedHashMap<>();
        cursor.expect('{');

        while (cursor.hasNext()) {
            cursor.skipWhitespace();
            if (cursor.peek() == '}') {
                cursor.next();
                break;
            }
            if (cursor.peek() == ',') {
                cursor.next();
                continue;
            }

            String key = cursor.readQuotedString();
            cursor.skipWhitespace();
            cursor.expect(':');
            cursor.skipWhitespace();

            String value = (cursor.peek() == '"')
                    ? cursor.readQuotedString()
                    : cursor.readUnquotedValue();

            map.put(key, value);
        }

        return map;
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }

    /** Small character-by-character reader so commas/braces inside text values never break parsing. */
    private static class JsonCursor {
        private final String text;
        private int pos = 0;

        JsonCursor(String text) {
            this.text = text;
        }

        boolean hasNext() {
            return pos < text.length();
        }

        char peek() {
            if (!hasNext()) {
                throw new IllegalArgumentException("Unexpected end of JSON.");
            }
            return text.charAt(pos);
        }

        char next() {
            if (!hasNext()) {
                throw new IllegalArgumentException("Unexpected end of JSON.");
            }
            return text.charAt(pos++);
        }

        void skipWhitespace() {
            while (hasNext() && Character.isWhitespace(text.charAt(pos))) {
                pos++;
            }
        }

        void expect(char expected) {
            char actual = next();
            if (actual != expected) {
                throw new IllegalArgumentException("Expected '" + expected + "' but found '" + actual + "'.");
            }
        }

        String readQuotedString() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (hasNext()) {
                char c = next();
                if (c == '\\') {
                    char escaped = next();
                    switch (escaped) {
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        default -> sb.append(escaped);
                    }
                } else if (c == '"') {
                    return sb.toString();
                } else {
                    sb.append(c);
                }
            }
            throw new IllegalArgumentException("Unterminated string in JSON.");
        }

        String readUnquotedValue() {
            StringBuilder sb = new StringBuilder();
            while (hasNext()) {
                char c = peek();
                if (c == ',' || c == '}' || Character.isWhitespace(c)) {
                    break;
                }
                sb.append(next());
            }
            return sb.toString();
        }
    }
}
