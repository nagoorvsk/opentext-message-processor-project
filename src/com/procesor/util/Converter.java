package com.procesor.util;

import java.util.stream.Stream;

public class Converter {

    public static Stream<Character> stringToCharStream(String s) {
        return (s == null) ? Stream.empty()
                : s.chars().mapToObj(c -> (char) c);
    }

    public static String CharStreamToString(Stream<Character> stream) {
        if (stream == null) return "";
        StringBuilder sb = new StringBuilder();
        try (stream) {
            stream.forEach(sb::append);
        }
        return sb.toString();
    }
}
