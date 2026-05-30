package fxa.projects.helper;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class InputParser {
    public static Map<String, String> parseInputTokens(String[] inputTokens) {
        Map<String, String> result = new HashMap<>();

        String[] inputTokensAfterCommand = Arrays.stream(inputTokens)
                .skip(1)
                .collect(Collectors.joining(" "))
                .split("--");

        for (String inputToken : inputTokensAfterCommand) {
            String trimmedInputToken = inputToken.trim();
            if (trimmedInputToken.isEmpty()) {
                continue;
            }

            int spaceIndex = trimmedInputToken.indexOf(" ");
            if (spaceIndex == -1) {
                IO.println("Invalid input: \"" + trimmedInputToken + "\", must be in the format of \"--field value>\"");
                break;
            } else {
                String fieldName = trimmedInputToken.substring(0, spaceIndex);

                switch (fieldName) {
                    case "description", "amount", "expense-category", "max-amount", "year", "month":
                        result.put(fieldName, trimmedInputToken.substring(spaceIndex + 1));
                        break;
                    default:
                        break;
                }
            }
        }

        return result;
    }
}
