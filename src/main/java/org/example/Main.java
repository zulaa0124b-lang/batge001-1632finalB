
package org.example;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    // Lists used by the search method
    static ArrayList<Integer> numbers = new ArrayList<>();
    static ArrayList<Character> operators = new ArrayList<>();
    static ArrayList<String> solutions = new ArrayList<>();

    public static void main(String[] args) throws IOException {

        Scanner console = new Scanner(System.in);

        System.out.print("Enter input file name: ");
        String fileName = console.nextLine();

        Scanner file = new Scanner(new File(fileName));

        int problem = 1;

        while (file.hasNextLine()) {

            String line = file.nextLine().trim();

            if (line.equals("=")) {
                break;
            }

            String digits = line.substring(0, line.length() - 1);

            System.out.println("Problem " + problem );

            // Search for solutions
            numbers.clear();
            operators.clear();
            solutions.clear();

            search(digits, 0);
            if (solutions.isEmpty()) {
                System.out.println("IMPOSSIBLE!");
            } else {
                for (String s: solutions) {
                    System.out.println(" " + s + "=");
                }
            }
            problem++;
        }

        file.close();
        console.close();
    }

    public static void search(String digits, int pos) {

        // Check if we have used all the digits
        if (pos == digits.length()) {

            if (!operators.isEmpty() &&
                    evaluate(numbers, operators) == 2000) {

                solutions.add(buildExpression());
            }

            return;
        }

        // Try different lengths for the next number
        for (int end = pos + 1; end <= digits.length(); end++) {

            String part = digits.substring(pos, end);

            // Skip numbers with leading zeros
            if (part.length() > 1 && part.charAt(0) == '0') {
                continue;
            }

            int number = Integer.parseInt(part);

            // If this is the first number, no operator is needed
            if (numbers.isEmpty()) {

                numbers.add(number);

                search(digits, end);

                numbers.remove(numbers.size() - 1);

            } else {

                // Try each available operator
                char[] choices = {'+', '-', '*'};

                for (char op : choices) {

                    operators.add(op);
                    numbers.add(number);

                    search(digits, end);

                    // Backtrack and try another possibility
                    numbers.remove(numbers.size() - 1);
                    operators.remove(operators.size() - 1);
                }
            }
        }
    }

    public static int evaluate(ArrayList<Integer> numbers,
                               ArrayList<Character> operators) {

        // Make copies of both lists
        ArrayList<Integer> nums = new ArrayList<>(numbers);
        ArrayList<Character> ops = new ArrayList<>(operators);

        // Handle multiplication first
        int i = 0;

        while (i < ops.size()) {

            if (ops.get(i) == '*') {

                int result = nums.get(i) * nums.get(i + 1);

                // Replace the two numbers with their product
                nums.set(i, result);
                nums.remove(i + 1);

                // Remove the multiplication operator
                ops.remove(i);

            } else {
                i++;
            }
        }

        // Handle addition and subtraction from left to right
        int result = nums.get(0);

        for (int j = 0; j < ops.size(); j++) {

            if (ops.get(j) == '+') {
                result += nums.get(j + 1);
            }
            else if (ops.get(j) == '-') {
                result -= nums.get(j + 1);
            }
        }

        return result;
    }

    public static String buildExpression() {

        String expression = "";

        for (int i = 0; i < numbers.size(); i++) {

            expression += numbers.get(i);

            if (i < operators.size()) {
                expression += operators.get(i);
            }
        }

        return expression;
    }
}
