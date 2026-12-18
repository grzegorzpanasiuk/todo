package com.grzegorzpanasiuk.console;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommandTest {

    @Test
    void fromText_commandName_returnsMatchingCommand() {
        assertEquals(Command.ADD, Command.fromText("ADD"));
    }

    @Test
    void fromText_otherCommandName_returnsMatchingCommand() {
        assertEquals(Command.LIST, Command.fromText("LIST"));
    }

    @Test
    void fromText_lowercaseCommandName_returnsMatchingCommand() {
        assertEquals(Command.MARK, Command.fromText("mark"));
    }

    @Test
    void fromText_unrecognizedText_returnsUnknown() {
        assertEquals(Command.UNKNOWN, Command.fromText("foo"));
    }

    @Test
    void allowedCommands_always_doesNotIncludeUnknown() {
        assertFalse(Command.allowedCommands().contains(Command.UNKNOWN));
    }
}