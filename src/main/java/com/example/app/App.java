package com.example.app;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.LinkedHashMap;
import java.util.Map;

public class App {
  private static MathContext MC = MathContext.DECIMAL64; // precision
  private static final Map<String, BigDecimal> VARS = new LinkedHashMap<>(); // variables

  static {
    VARS.put("ans", BigDecimal.ZERO);
  }

  public static void main(String[] args) throws Exception {
    Banner.printWelcome(true);
    printHelp();

    BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
    while (true) {
      System.out.print("> ");
      String line = in.readLine();
      if (line == null)
        break; // EOF (Ctrl+D)
      line = line.trim();
      if (line.isEmpty())
        continue;

      // meta-commands start with colon
      if (line.startsWith(":")) {
        if (!handleCommand(line))
          break; // return false on :quit
        continue;
      }

      try {
        // assignment? e.g., x = 2+3
        int eq = topLevelEquals(line);
        if (eq > 0) {
          String name = line.substring(0, eq).trim();
          String expr = line.substring(eq + 1).trim();
          if (!isValidIdent(name)) {
            System.out.println("! Invalid variable name: " + name);
            continue;
          }
          var tree = ExpressionTreeBuilder.fromInfix(expr);
          var val = TreeEvaluator.evaluate(tree, VARS, MC);
          VARS.put(name, val);
          VARS.put("ans", val);
          System.out.println(name + " = " + pretty(val));
        } else {
          // plain expression
          var tree = ExpressionTreeBuilder.fromInfix(line);
          var val = TreeEvaluator.evaluate(tree, VARS, MC);
          VARS.put("ans", val);
          System.out.println(pretty(val));
        }
      } catch (Exception ex) {
        System.out.println("! Error: " + ex.getMessage());
      }
    }
  }

  // handle :commands
  private static boolean handleCommand(String line) {
    String[] parts = line.split("\\s+");
    String cmd = parts[0];

    switch (cmd) {
      case ":help" -> printHelp();
      case ":vars" -> {
        if (VARS.isEmpty()) {
          System.out.println("(no vars)");
          break;
        }
        VARS.forEach((k, v) -> System.out.println(k + " = " + pretty(v)));
      }
      case ":precision" -> {
        if (parts.length == 1) {
          System.out.println("Current MathContext: " + MC);
        } else {
          try {
            int p = Integer.parseInt(parts[1]);
            MC = new MathContext(p);
            System.out.println("Precision set to " + p + " digits.");
          } catch (NumberFormatException e) {
            System.out.println("! Usage: :precision <digits>");
          }
        }
      }
      case ":clear" -> {
        VARS.clear();
        VARS.put("ans", BigDecimal.ZERO);
        System.out.println("Variables cleared.");
      }
      case ":ops" -> {
        System.out.println("Operators/functions available:");
        System.out.println("  +  -  *  /  ^  (unary - as -x)");
        System.out.println("  sqrt(x), max(x,y)");
        System.out.println("Tip: add more in Operators.register(...)");
      }
      case ":quit", ":q", ":exit" -> {
        return false;
      }
      default -> System.out.println("! Unknown command. Try :help");
    }
    return true;
  }

  private static void printHelp() {
    System.out.println("""
        Commands:
          • Type math: 3+4*5,  -(2+3)*4,  a^2 + sqrt(b),  max(3*5, 2^4)
          • Assign vars: x = 2+3     (then use x in other expressions)
          • Special var: ans         (last result)
          • :vars                    (list variables)
          • :precision <digits>      (set BigDecimal precision, e.g., 50)
          • :ops                     (list operators/functions)
          • :clear                   (clear variables)
          • :help                    (this help)
          • :quit                    (exit)
        """);
  }

  // helper: pretty BigDecimal (strip trailing zeros)
  private static String pretty(BigDecimal v) {
    v = v.stripTrailingZeros();
    return v.toPlainString();
  }

  // find '=' at top-level (not inside parentheses)
  private static int topLevelEquals(String s) {
    int depth = 0;
    for (int i = 0; i < s.length(); i++) {
      char c = s.charAt(i);
      if (c == '(')
        depth++;
      else if (c == ')')
        depth = Math.max(0, depth - 1);
      else if (c == '=' && depth == 0)
        return i;
    }
    return -1;
  }

  private static boolean isValidIdent(String name) {
    if (name.isEmpty())
      return false;
    if (!Character.isLetter(name.charAt(0)))
      return false;
    for (int i = 1; i < name.length(); i++) {
      char c = name.charAt(i);
      if (!(Character.isLetterOrDigit(c) || c == '_'))
        return false;
    }
    return true;
  }
}
