Here is a curated set of practice problems on Java Exception Handling, designed to cover conceptual depth, edge cases, compile-time rules, and real-world scenarios.

---

### Category 1: Exception Family Tree & Unchecked vs. Checked Exceptions

#### **Problem 1: Classifying `Throwable` Subclasses**

**Question:**
Examine the following code snippets. Which of these lines/methods will cause a **compilation error** if the checked exception is not declared or handled?

```java
public class ExceptionTreeQuiz {

    public void methodA() {
        throw new OutOfMemoryError("RAM Full");
    }

    public void methodB() {
        throw new IllegalArgumentException("Invalid input");
    }

    public void methodC() {
        throw new Exception("Generic error");
    }

    public void methodD() {
        throw new Throwable("Base error");
    }

    public void methodE() {
        throw new NullPointerException("Null object");
    }
}

```

**Answer:**
`methodC()` and `methodD()` will fail to compile.

**Explanation:**

* `Throwable` is the root class of the exception hierarchy. Its direct subclasses are `Exception` and `Error`.
* **Checked Exceptions:** Any subclass of `Throwable` or `Exception` that is **NOT** a subclass of `RuntimeException` or `Error` is a checked exception. Thus, `Exception` and `Throwable` themselves are treated as checked exceptions and must either be caught or declared in a `throws` clause.
* **Unchecked Exceptions/Errors:** `Error` (e.g., `OutOfMemoryError`) and `RuntimeException` (e.g., `IllegalArgumentException`, `NullPointerException`) are unchecked, so they do not require explicit handling or declaration.

---

### Category 2: Exception Handling in Method Overriding (Inheritance)

#### **Problem 2: Method Overriding and `throws` Clause Rules**

**Question:**
Consider the superclass `Parent` and sub-classes trying to override `processData()`. Identify which subclasses (`ChildA`, `ChildB`, `ChildC`, `ChildD`) will compile successfully and which will cause a compilation error.

```java
import java.io.IOException;
import java.io.FileNotFoundException;
import java.sql.SQLException;

class Parent {
    public void processData() throws IOException {
        System.out.println("Processing in Parent");
    }
}

class ChildA extends Parent {
    // Attempt 1
    @Override
    public void processData() throws FileNotFoundException {
        System.out.println("Processing in ChildA");
    }
}

class ChildB extends Parent {
    // Attempt 2
    @Override
    public void processData() throws Exception {
        System.out.println("Processing in ChildB");
    }
}

class ChildC extends Parent {
    // Attempt 3
    @Override
    public void processData() throws ArithmeticException {
        System.out.println("Processing in ChildC");
    }
}

class ChildD extends Parent {
    // Attempt 4
    @Override
    public void processData() {
        System.out.println("Processing in ChildD");
    }
}

```

**Answer:**

* `ChildA`: **Compiles**
* `ChildB`: **Compilation Error**
* `ChildC`: **Compiles**
* `ChildD`: **Compiles**

**Rules for Overriding Methods with Exceptions:**

1. **Broader Checked Exceptions:** An overriding method cannot declare broader or new checked exceptions than those declared by the superclass method. (`ChildB` fails because `Exception` is broader/a supertype of `IOException`).
2. **Subtype Checked Exceptions:** An overriding method can declare narrower (subclass) checked exceptions. (`ChildA` succeeds because `FileNotFoundException` extends `IOException`).
3. **No Exception:** An overriding method can choose not to declare any checked exception at all (`ChildD`).
4. **Unchecked Exceptions:** Rules regarding overriding apply **only to checked exceptions**. An overriding method can throw any `RuntimeException` or `Error` regardless of the superclass declaration (`ChildC` throwing `ArithmeticException`).

---

### Category 3: Multi-Catch Blocks & Type Relationships

#### **Problem 3: Multi-Catch Compilation Errors & Reassignment**

**Question:**
Identify all compilation errors in the following code block:

```java
import java.io.IOException;
import java.sql.SQLException;

public class MultiCatchTest {
    public static void testMultiCatch() {
        try {
            executeOperation();
        } catch (FileNotFoundException | IOException e) { // Line A
            e = new IOException("Rethrown");              // Line B
            System.out.println(e.getMessage());
        } catch (ArithmeticException | IllegalArgumentException e) { // Line C
            e.printStackTrace();
            e = new ArithmeticException();               // Line D
        }
    }

    private static void executeOperation() throws IOException, SQLException {
        // dummy execution
    }
}

```

**Answer:**

* **Line A:** Compilation Error — Inheritance hierarchy violation in multi-catch.
* **Line B:** Compilation Error — Attempting to reassign an implicitly `final` multi-catch parameter.
* **Line D:** Compilation Error — Attempting to reassign an implicitly `final` multi-catch parameter.

**Explanation:**

1. **Subclass-Superclass Rule in Multi-Catch:** In a multi-catch parameter (`A | B e`), `A` and `B` cannot have an inheritance relationship (i.e., one cannot be a subclass of the other). `FileNotFoundException` is a subclass of `IOException`, so `catch (FileNotFoundException | IOException e)` is redundant and prohibited by the compiler.
2. **Implicitly `final` Variable:** The exception parameter in a multi-catch block is implicitly `final`. You cannot reassign `e` to a new exception instance inside a multi-catch block (`Line B` and `Line D`).

---

### Category 4: Order of Catch Blocks & Subclassing

#### **Problem 4: Catch Block Order and Unreachable Code**

**Question:**
What is the outcome of compiling and running the following code?

```java
public class OrderTest {
    public static void main(String[] args) {
        try {
            int result = 10 / 0;
        } catch (Exception e) {
            System.out.println("Caught Exception");
        } catch (ArithmeticException e) {
            System.out.println("Caught ArithmeticException");
        } finally {
            System.out.println("Finally Block");
        }
    }
}

```

**Answer:**
**Compilation Error** at line `catch (ArithmeticException e)`.

**Explanation:**
When catching exceptions, Java searches for matching catch handlers top-to-bottom. Because `ArithmeticException` is a subclass of `Exception`, any instance of `ArithmeticException` will be caught by the first `catch (Exception e)` block. As a result, the `catch (ArithmeticException e)` block can never be reached, leading to a compile-time "unreachable code" error.

**Correct Order:** Derived/specific exception types must always precede base/generic exception types.

---

### Category 5: Custom Exceptions & Exception Chaining

#### **Problem 5: Custom Exception Hierarchy Design**

**Question:**
Design a custom exception framework for an e-commerce payment system:

1. Create a base checked exception `PaymentException`.
2. Create two sub-exceptions: `InsufficientFundsException` and `CardExpiredException`.
3. Write a method `processPayment(double amount, double balance)` that throws `InsufficientFundsException` when `balance < amount`.
4. Demonstrate **Exception Chaining** by catching a low-level `SQLException` inside a database call and throwing a `PaymentException` with the original exception attached as the cause.

**Solution Code:**

```java
// 1. Base Checked Exception
class PaymentException extends Exception {
    public PaymentException(String message) {
        super(message);
    }
    
    // Constructor supporting Exception Chaining
    public PaymentException(String message, Throwable cause) {
        super(message, cause);
    }
}

// 2. Specific Sub-exceptions
class InsufficientFundsException extends PaymentException {
    private final double deficit;

    public InsufficientFundsException(String message, double deficit) {
        super(message);
        this.deficit = deficit;
    }

    public double getDeficit() {
        return deficit;
    }
}

class CardExpiredException extends PaymentException {
    public CardExpiredException(String message) {
        super(message);
    }
}

// 3. Payment Processor Class
public class PaymentService {

    public void processPayment(double amount, double balance) throws InsufficientFundsException {
        if (balance < amount) {
            throw new InsufficientFundsException("Transaction declined: Not enough funds.", amount - balance);
        }
        System.out.println("Payment successful!");
    }

    // 4. Exception Chaining Example
    public void saveTransactionRecord() throws PaymentException {
        try {
            // Simulate low-level database failure
            throw new java.sql.SQLException("Database connection timeout");
        } catch (java.sql.SQLException e) {
            // Wrap low-level exception into domain-specific exception
            throw new PaymentException("Failed to persist transaction details", e);
        }
    }
}

```

**Key Takeaways:**

* **Exception Chaining** preserves the stack trace of the original cause (`Throwable cause`), aiding debugging while presenting a high-level domain exception to callers.
* Extending `Exception` directly creates a **Checked Exception**, requiring calling code to handle or declare it explicitly.