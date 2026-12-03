import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import javax.tools.ToolProvider;

/**
 * Regression tests for the book's Java/JDBC examples, in the style of
 * pg_regress / regresql: each {@code @Regress.Test} method of {@link Cases} runs an
 * example, and what it prints is compared with expected/&lt;method&gt;.out.
 *
 * <pre>
 *   java tests/java/Regress.java            # compare against expected/
 *   java tests/java/Regress.java --update   # rewrite expected/, review the diff
 * </pre>
 *
 * Run from the repository root with the pgjdbc jar on CLASSPATH and a database
 * reachable through JDBC_URL / JDBC_USER / JDBC_PASSWORD ({@code make test-java}).
 */
public class Regress {

    @Retention(RetentionPolicy.RUNTIME)
    public @interface Test {
    }

    static final Path HERE = Path.of("tests", "java");

    public static void main(String[] args) throws Exception {
        boolean update = Arrays.asList(args).contains("--update");
        List<Method> tests = new ArrayList<>();
        for (Method m : Cases.class.getDeclaredMethods()) {
            if (m.isAnnotationPresent(Test.class)) {
                tests.add(m);
            }
        }
        tests.sort(Comparator.comparing(Method::getName));

        int failed = 0;
        for (Method test : tests) {
            String name = test.getName();
            Path expected = HERE.resolve("expected").resolve(name + ".out");
            String actual;
            try {
                actual = capture(test);
            } catch (Throwable t) {
                // a crash is never recorded as expected output
                System.out.println("FAILED   " + name);
                t.printStackTrace(System.out);
                failed++;
                continue;
            }
            if (update) {
                Files.writeString(expected, actual);
                System.out.println("update   " + name);
            } else if (Files.exists(expected) && Files.readString(expected).equals(actual)) {
                System.out.println("ok       " + name);
            } else {
                System.out.println("FAILED   " + name);
                System.out.println("--- " + expected);
                System.out.print(Files.exists(expected) ? Files.readString(expected) : "(missing)\n");
                System.out.println("+++ actual");
                System.out.print(actual);
                failed++;
            }
        }
        System.out.printf("%d tests, %d failed%n", tests.size(), failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    /** Standard output of a test, followed by what it sent to java.util.logging. */
    private static String capture(Method test) throws Throwable {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        StringBuilder log = new StringBuilder();
        Handler handler = new Handler() {
            @Override
            public void publish(LogRecord r) {
                // first line only: stack traces are not stable output
                log.append(r.getLevel().getName()).append(": ")
                   .append(String.valueOf(r.getMessage()).lines().findFirst().orElse(""))
                   .append('\n');
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        };
        Logger root = Logger.getLogger("");
        Handler[] defaults = root.getHandlers();
        for (Handler h : defaults) {
            root.removeHandler(h);
        }
        root.addHandler(handler);
        PrintStream stdout = System.out;
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
        try {
            test.invoke(null);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        } finally {
            System.setOut(stdout);
            root.removeHandler(handler);
            for (Handler h : defaults) {
                root.addHandler(h);
            }
        }
        return out.toString(StandardCharsets.UTF_8) + log;
    }

    /** Compile a complete example program and call its main() by reflection. */
    static void program(String source) throws Exception {
        Path file = Path.of(source);
        run(file, file.getFileName().toString().replace(".java", ""));
    }

    /**
     * Run a code fragment as the book prints it: it is pasted, unmodified, into
     * FragmentWrapper.java.in, which declares what the book leaves out.
     */
    static void fragment(String source) throws Exception {
        String code = Files.readString(HERE.resolve("FragmentWrapper.java.in"))
                           .replace("//@FRAGMENT@", Files.readString(Path.of(source)));
        Path file = Files.createTempDirectory("fragment").resolve("FragmentWrapper.java");
        Files.writeString(file, code);
        run(file, "FragmentWrapper");
    }

    private static void run(Path source, String className) throws Exception {
        Path classes = Files.createTempDirectory("classes");
        int status = ToolProvider.getSystemJavaCompiler().run(
            null, null, null, "-d", classes.toString(),
            "-classpath", System.getProperty("java.class.path"), source.toString());
        if (status != 0) {
            throw new IOException("compilation failed: " + source);
        }
        // one class loader per example, so that they share no static state
        try (URLClassLoader loader = new URLClassLoader(new URL[] {classes.toUri().toURL()})) {
            loader.loadClass(className)
                  .getMethod("main", String[].class)
                  .invoke(null, (Object) new String[0]);
        }
    }
}
