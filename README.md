# ULTIMITE CALCULATOR

A Java/Maven **expression-tree calculator** with a friendly REPL and ASCII banner.
Parses infix math (with variables, unary minus, and parentheses) into a binary tree and evaluates it using `BigDecimal` precision. Easily extensible via pluggable operators/functions.

---

## ✨ Features
- Infix parsing → binary `StringTree`
- REPL with history-like workflow (stdin)
- Variables & assignment (`x = 2+3`) + special `ans`
- Configurable precision (`MathContext`)
- Built-in ops: `+ - * / ^` (right-assoc `^`, unary `-`)
- Built-in funcs: `sqrt(x)`, `max(x,y)`
- Easy extension: add new ops in `Operators`

---

## 📦 Requirements
- **Java 17+**
- **Maven 3.8+**

---

## 🧪 Quick Start

```bash
# compile & run via exec plugin (see pom.xml)
mvn -q clean package
mvn -q exec:java

OR

java -cp target/classes com.example.app.App
