import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ShiftReduceParser {

    public static boolean shiftReduceParse(String text) {

        List<String> tokens = new ArrayList<>();

        for (char ch : text.toCharArray()) {
            if (!Character.isWhitespace(ch)) {
                tokens.add(String.valueOf(ch));
            }
        }

        List<String> stack = new ArrayList<>();
        int i = 0;

        while (i < tokens.size()) {

            // SHIFT the next terminal
            stack.add(tokens.get(i));
            i++;

            // REDUCE whenever possible
            while (true) {

                String lookahead = (i < tokens.size())
                        ? tokens.get(i) : "$";

                boolean changed = false;

                // F -> a | b | c
                if (!stack.isEmpty() &&
                    Arrays.asList("a", "b", "c")
                    .contains(stack.get(stack.size() - 1))) {

                    stack.set(stack.size() - 1, "F");
                    changed = true;
                }

                // T * F -> T
                else if (stack.size() >= 3 &&
                    stack.subList(stack.size() - 3, stack.size())
                    .equals(Arrays.asList("T", "*", "F"))) {

                    stack.subList(stack.size() - 3, stack.size())
                         .clear();
                    stack.add("T");
                    changed = true;
                }

                // F -> T
                else if (!stack.isEmpty() &&
                    stack.get(stack.size() - 1).equals("F")) {

                    stack.set(stack.size() - 1, "T");
                    changed = true;
                }

                // E + T -> E
                else if (stack.size() >= 3 &&
                    stack.subList(stack.size() - 3, stack.size())
                    .equals(Arrays.asList("E", "+", "T")) &&
                    lookahead.equals("$")) {

                    stack.subList(stack.size() - 3, stack.size())
                         .clear();
                    stack.add("E");
                    changed = true;
                }

                // T -> E
                else if (!stack.isEmpty() &&
                    stack.get(stack.size() - 1).equals("T") &&
                    !lookahead.equals("+") &&
                    !lookahead.equals("*")) {

                    stack.set(stack.size() - 1, "E");
                    changed = true;
                }

                if (!changed) {
                    break;
                }
            }
        }

        return stack.equals(Arrays.asList("E"));
    }

    public static void main(String[] args) {

        String sentence = "a + b * c";

        if (shiftReduceParse(sentence)) {
            System.out.println("Accepted");
        } else {
            System.out.println("Rejected");
        }
    }
}
