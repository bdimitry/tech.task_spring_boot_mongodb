package com.example.task.example;

public class InterfaceStaticDefaultExample {

    interface MessageFormatter {
        String format(String name);

        default String formatWithPrefix(String name) {
            return "[INFO] " + format(name);
        }

        static boolean isBlank(String value) {
            return value == null || value.isBlank();
        }
    }

    static class FriendlyFormatter implements MessageFormatter {
        @Override
        public String format(String name) {
            if (MessageFormatter.isBlank(name)) {
                return "Hello, guest!";
            }

            return "Hello, " + name + "!";
        }
    }

    public static void main(String[] args) {
        MessageFormatter formatter = new FriendlyFormatter();

        System.out.println(formatter.format("Dmytro"));
        System.out.println(formatter.formatWithPrefix("Dmytro"));
        System.out.println("Blank value: " + MessageFormatter.isBlank("   "));
    }
}
