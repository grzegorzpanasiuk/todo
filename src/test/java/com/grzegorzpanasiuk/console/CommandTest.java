package com.grzegorzpanasiuk.console;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CommandTest {

    @Test
    public void fromText_commandName_returnsMatchingCommand() {
        assertEquals(Command.ADD, Command.fromText("ADD"));
    }

    @Test
    public void fromText_otherCommandName_returnsMatchingCommand() {
        assertEquals(Command.LIST, Command.fromText("LIST"));
    }

    @Test
    public void fromText_lowercaseCommandName_returnsMatchingCommand() {
        assertEquals(Command.MARK, Command.fromText("mark"));
    }

    @Test
    public void fromText_unrecognizedText_returnsUnknown() {
        assertEquals(Command.UNKNOWN, Command.fromText("foo"));
    }

    @Test
    public void allowedCommands_always_doesNotIncludeUnknown() {
        assertFalse(Command.allowedCommands().contains(Command.UNKNOWN));
    }
}