package com.grzegorzpanasiuk.console;

import java.util.Arrays;
import java.util.List;

enum Command {
    ADD,
    CATEGORIZE,
    DELETE,
    EXIT,
    HELP,
    LIST,
    MARK,
    UNKNOWN;

    static Command fromText(String text) {
        try {
            return valueOf(text.toUpperCase());
        } catch (IllegalArgumentException e) {
            return UNKNOWN;
        }
    }

    static List<Command> allowedCommands() {
        return Arrays.stream(values())
                .filter(command -> command != UNKNOWN)
                .toList();
    }
}
