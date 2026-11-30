package io.github.joelyeen.mekanismfabric.compat.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A reader and writer for the small subset of TOML that mod configs use: tables, comments, booleans, numbers, strings and
 * flat lists. Keys are returned by their full dotted path.
 */
final class Toml {

    private Toml() {
    }

    /** Reads the file's contents into a map from full key path (a list of names) to raw value. Unparseable lines are skipped. */
    static Map<List<String>, Object> read(List<String> lines) {
        Map<List<String>, Object> values = new LinkedHashMap<>();
        List<String> table = new ArrayList<>();
        for (String raw : lines) {
            String line = stripComment(raw).trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.startsWith("[") && line.endsWith("]") && !line.startsWith("[[")) {
                table = splitPath(line.substring(1, line.length() - 1).trim());
                continue;
            }
            int eq = line.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            String key = line.substring(0, eq).trim();
            Object value = parseValue(line.substring(eq + 1).trim());
            if (value != null) {
                List<String> path = new ArrayList<>(table);
                path.addAll(splitPath(key));
                values.put(path, value);
            }
        }
        return values;
    }

    private static List<String> splitPath(String path) {
        List<String> parts = new ArrayList<>();
        for (String part : path.split("\\.")) {
            String trimmed = part.trim();
            if (trimmed.length() >= 2 && trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
                trimmed = trimmed.substring(1, trimmed.length() - 1);
            }
            parts.add(trimmed);
        }
        return parts;
    }

    private static String stripComment(String line) {
        boolean inString = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\\' && inString) {
                i++;
            } else if (c == '"') {
                inString = !inString;
            } else if (c == '#' && !inString) {
                return line.substring(0, i);
            }
        }
        return line;
    }

    private static Object parseValue(String text) {
        if (text.isEmpty()) {
            return null;
        } else if (text.equals("true")) {
            return Boolean.TRUE;
        } else if (text.equals("false")) {
            return Boolean.FALSE;
        } else if (text.startsWith("\"")) {
            int[] end = new int[1];
            String string = parseString(text, 0, end);
            return string;
        } else if (text.startsWith("[")) {
            return parseList(text);
        }
        String number = text.replace("_", "");
        try {
            if (number.startsWith("0x") || number.startsWith("0X")) {
                return Long.decode(number);
            } else if (number.contains(".") || number.contains("e") || number.contains("E") || number.contains("n")) {
                return Double.valueOf(number.equals("inf") || number.equals("+inf") ? "Infinity" : number.equals("-inf") ? "-Infinity" : number);
            }
            long parsed = Long.parseLong(number);
            return parsed >= Integer.MIN_VALUE && parsed <= Integer.MAX_VALUE ? (Object) Integer.valueOf((int) parsed) : (Object) Long.valueOf(parsed);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static List<Object> parseList(String text) {
        List<Object> list = new ArrayList<>();
        int i = 1;
        while (i < text.length()) {
            char c = text.charAt(i);
            if (c == ']') {
                return list;
            } else if (c == ',' || Character.isWhitespace(c)) {
                i++;
            } else if (c == '"') {
                int[] end = new int[1];
                String string = parseString(text, i, end);
                if (string == null) {
                    return null;
                }
                list.add(string);
                i = end[0];
            } else {
                int next = i;
                while (next < text.length() && text.charAt(next) != ',' && text.charAt(next) != ']') {
                    next++;
                }
                Object element = parseValue(text.substring(i, next).trim());
                if (element == null) {
                    return null;
                }
                list.add(element);
                i = next;
            }
        }
        return null;
    }

    /** Parses the quoted string starting at {@code start}, storing the index after its closing quote in {@code end}. */
    private static String parseString(String text, int start, int[] end) {
        StringBuilder builder = new StringBuilder();
        for (int i = start + 1; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '"') {
                end[0] = i + 1;
                return builder.toString();
            } else if (c == '\\' && i + 1 < text.length()) {
                char escaped = text.charAt(++i);
                switch (escaped) {
                    case 'n' -> builder.append('\n');
                    case 't' -> builder.append('\t');
                    case 'r' -> builder.append('\r');
                    case 'u' -> {
                        if (i + 4 < text.length()) {
                            builder.append((char) Integer.parseInt(text.substring(i + 1, i + 5), 16));
                            i += 4;
                        }
                    }
                    default -> builder.append(escaped);
                }
            } else {
                builder.append(c);
            }
        }
        return null;
    }

    static String format(Object value) {
        if (value instanceof String string) {
            return quote(string);
        } else if (value instanceof Enum<?> constant) {
            return quote(constant.name());
        } else if (value instanceof Double d) {
            return d.isInfinite() ? (d > 0 ? "inf" : "-inf") : d.isNaN() ? "nan" : d.toString();
        } else if (value instanceof List<?> list) {
            StringBuilder builder = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) {
                    builder.append(", ");
                }
                builder.append(format(list.get(i)));
            }
            return builder.append(']').toString();
        }
        return String.valueOf(value);
    }

    private static String quote(String string) {
        StringBuilder builder = new StringBuilder("\"");
        for (char c : string.toCharArray()) {
            switch (c) {
                case '"' -> builder.append("\\\"");
                case '\\' -> builder.append("\\\\");
                case '\n' -> builder.append("\\n");
                case '\t' -> builder.append("\\t");
                case '\r' -> builder.append("\\r");
                default -> builder.append(c);
            }
        }
        return builder.append('"').toString();
    }
}
