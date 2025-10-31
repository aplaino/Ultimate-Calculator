package com.example.app;

public final class Banner {
    public static void printWelcome(boolean color) {
        String reset = color ? "\u001B[0m" : "";
        String cyan = color ? "\u001B[36m" : "";
        String bold = color ? "\u001B[1m" : "";

        String banner = """
                    ____________________________________________________________________________________
                   /   _\\/  __\\/  __//  _ Y__ __Y  __//  _ \\  /  _ \\\\  \\\\  \\  \\//\\  \\///_   \\/  _ \\/  __\\
                   |  /  |  \\/||  \\  | / \\| / \\ |  \\  | | \\|  | | // \\  /    \\  /  \\  /  /   /| / \\||  \\/|
                   |  \\__|    /|  /_ | |-|| | | |  /_ | |_/|  | |_\\\\ / /     / /   / /  /   /_| |-|||  __/
                   \\____/\\_/\\_\\\\____\\\\_/ \\| \\_/ \\____\\\\____/  \\____//_/     /_/   /_/   \\____/\\_/ \\|\\_/
                """;

        String title = """
                ┌─────────────────────────────────────────────────────────┐
                │           U L T I M I T E   C A L C U L A T O R         │
                └─────────────────────────────────────────────────────────┘
                """;

        String keypad = """
                     ┌───────────┬───────────┬───────────┬───────────┐
                     │    [ 7 ]  │    [ 8 ]  │    [ 9 ]  │    [ ÷ ]  │
                     ├───────────┼───────────┼───────────┼───────────┤
                     │    [ 4 ]  │    [ 5 ]  │    [ 6 ]  │    [ × ]  │
                     ├───────────┼───────────┼───────────┼───────────┤
                     │    [ 1 ]  │    [ 2 ]  │    [ 3 ]  │    [ − ]  │
                     ├───────────┼───────────┼───────────┼───────────┤
                     │    [ 0 ]  │    [ . ]  │   [ = ]   │    [ + ]  │
                     └───────────┴───────────┴───────────┴───────────┘
                """;

        System.out.println(cyan + bold + banner + reset);
        System.out.println(bold + title + reset);
        System.out.println(keypad);
        System.out.println("Tip: type expressions like  -(2+3)*4  or  max(3*5, 2^4)");
    }

    // quick demo
    public static void main(String[] args) {
        printWelcome(true); // set to false if your console doesn't support ANSI colors
    }
}
