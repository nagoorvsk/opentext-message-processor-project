package com.procesor.util;

public class RunLengthCodec {

    public static String encode(String s) {
        if (s == null || s.isEmpty())
            return s;

        StringBuilder out = new StringBuilder();
        int n = s.length();
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            int j = i + 1;
            while (j < n && s.charAt(j) == c) j++;
            int count = j - i;
            out.append(c);
            if (count > 1) out.append(count);
            i = j;
        }
        return out.toString();
    }

    public static String decode(String s) {
        if (s == null || s.isEmpty()) return s;
        StringBuilder out = new StringBuilder();
        int n = s.length();
        int i = 0;
        while (i < n) {
            char c = s.charAt(i++);
            if (!Character.isLetter(c)) {
                throw new IllegalArgumentException("Invalid format: expected letter at pos " + (i - 1));
            }
            int count = 0;
            while (i < n && Character.isDigit(s.charAt(i))) {
                count = count * 10 + (s.charAt(i) - '0');
                i++;
            }
            if (count == 0)
                count = 1;

            for (int k = 0; k < count; k++){
                out.append(c);
            }

        }
        return out.toString();
    }
}
