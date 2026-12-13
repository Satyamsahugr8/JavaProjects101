import java.util.*;

public class MiniJson {
    private final String src;
    private int pos = 0;

    private MiniJson(String src) { this.src = src; }

    static Object parse(String json) {
        MiniJson p = new MiniJson(json);
        p.skipWhitespace();
        Object value = p.parseValue();
        return value;
    }

    private Object parseValue() {
        skipWhitespace();
        char c = peek();
        return switch (c) {
            case '{' -> parseObject();
            case '[' -> parseArray();
            case '"' -> parseString();
            case 't', 'f' -> parseBoolean();
            case 'n' -> parseNull();
            default -> parseNumber();
        };
    }

    private Map<String, Object> parseObject() {
        Map<String, Object> map = new LinkedHashMap<>();
        expect('{'); skipWhitespace();
        if (peek() == '}') { pos++; return map; }
        while (true) {
            skipWhitespace();
            String key = parseString();
            skipWhitespace(); expect(':');
            map.put(key, parseValue());
            skipWhitespace();
            if (peek() == ',') { pos++; continue; }
            expect('}'); break;
        }
        return map;
    }

    private List<Object> parseArray() {
        List<Object> list = new ArrayList<>();
        expect('['); skipWhitespace();
        if (peek() == ']') { pos++; return list; }
        while (true) {
            list.add(parseValue());
            skipWhitespace();
            if (peek() == ',') { pos++; continue; }
            expect(']'); break;
        }
        return list;
    }

    private String parseString() {
        expect('"');
        StringBuilder sb = new StringBuilder();
        while (peek() != '"') {
            char c = src.charAt(pos++);
            if (c == '\\') sb.append(src.charAt(pos++));   // keep escaped char
            else sb.append(c);
        }
        pos++;   // closing quote
        return sb.toString();
    }

    private Object parseNumber() {
        int start = pos;
        while (pos < src.length() && "-+.eE0123456789".indexOf(src.charAt(pos)) >= 0) pos++;
        String num = src.substring(start, pos);
        return num.contains(".") ? Double.parseDouble(num) : Long.parseLong(num);
    }

    private Boolean parseBoolean() {
        if (src.startsWith("true", pos)) { pos += 4; return true; }
        pos += 5; return false;
    }

    private Object parseNull() { pos += 4; return null; }

    private char peek() { return src.charAt(pos); }
    private void expect(char c) {
        if (src.charAt(pos) != c) throw new RuntimeException("expected " + c + " at " + pos);
        pos++;
    }
    private void skipWhitespace() {
        while (pos < src.length() && Character.isWhitespace(src.charAt(pos))) pos++;
    }

    public static void main(String[] args) {
        String json = """
            {
              "name": "ByteMart",
              "founded": 2024,
              "active": true,
              "courses": ["Java", "React", "Python"],
              "team": { "size": 2, "remote": true }
            }
            """;

        Object result = parse(json);
        Map<?, ?> obj = (Map<?, ?>) result;
        System.out.println("Parsed a " + result.getClass().getSimpleName());
        System.out.println("name    = " + obj.get("name"));
        System.out.println("founded = " + obj.get("founded"));
        System.out.println("courses = " + obj.get("courses"));
        System.out.println("team    = " + obj.get("team"));
    }
}
