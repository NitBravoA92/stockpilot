package io.github.nitbravoa92.stockpilot.shared;

import java.util.Arrays;
import java.util.List;

public record CodedLabel(String code, String label) {

    public static <E extends Enum<E> & Labeled> CodedLabel from(E value) {
        return new CodedLabel(value.name(), value.label());
    }

    public static <E extends Enum<E> & Labeled> List<CodedLabel> all(E[] values) {
        return Arrays.stream(values).map(CodedLabel::from).toList();
    }
}
