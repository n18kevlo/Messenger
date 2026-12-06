package messenger.server;

import messenger.exception.InvalidCommandException;

import java.util.List;

public class CommandParser {
    public Command parse(String line) throws InvalidCommandException {
        if (line == null || line.trim().isEmpty()) {
            throw new InvalidCommandException("Empty command");
        }

        String trimmed = line.trim();
        String[] firstSplit = trimmed.split("\\s+", 2);
        String rawCommand = firstSplit[0];
        String commandName = rawCommand.toUpperCase();
        String rest;
        if (firstSplit.length > 1) {
            rest = firstSplit[1];
        } else {
            rest = "";
        }
        switch (commandName) {
            case "HISTORY", "USERS", "QUIT", "ROOMS" : {
                if (!rest.isEmpty()) {
                    throw new InvalidCommandException("Usage: " + commandName);
                }
                return new Command(commandName, List.of());
            }
            case "MSG" : {
                if (rest.isEmpty()) {
                    throw new InvalidCommandException("Usage: MSG <text>");
                }
                return new Command("MSG", List.of(rest));
            }
            case "JOIN" : {
                String[] parts = rest.split("\\s+");
                if (rest.isEmpty() || parts.length != 1) {
                    throw new InvalidCommandException("Usage: JOIN <room>");
                }
                return new Command("JOIN", List.of(parts[0]));
            }
            case "REGISTER" : {
                String[] parts = rest.split("\\s+");
                if (rest.isEmpty() || parts.length != 2) {
                    throw new InvalidCommandException("Usage: REGISTER <username> <password>");
                }
                return new Command("REGISTER", List.of(parts[0], parts[1]));
            }
            case "LOGIN" : {
                String[] parts = rest.split("\\s+");
                if (rest.isEmpty() || parts.length != 2) {
                    throw new InvalidCommandException("Usage: LOGIN <username> <password>");
                }
                return new Command("LOGIN", List.of(parts[0], parts[1]));
            }
            case "W" : {
                String[] parts = rest.split("\\s+", 2);
                if (rest.isEmpty() || parts.length < 2 || parts[1].isEmpty()) {
                    throw new InvalidCommandException("Usage: W <username> <text>");
                }
                return new Command("W", List.of(parts[0], parts[1]));
            }
            default:
                throw new InvalidCommandException("Unknown command: " + rawCommand);
        }
    }
}
