import java.lang.reflect.Method;
import java.util.*;
/** Finds every @Test method in the given classes and runs it. Stand-in for JUnit in this sandbox only. */
public class MiniJUnitRunner {
    public static void main(String[] classNames) throws Exception {
        int pass = 0, fail = 0;
        for (String cn : classNames) {
            Class<?> c = Class.forName(cn);
            for (Method m : c.getDeclaredMethods()) {
                if (m.getAnnotation(org.junit.jupiter.api.Test.class) == null) continue;
                var ctor = c.getDeclaredConstructor(); ctor.setAccessible(true); m.setAccessible(true);
                try { m.invoke(ctor.newInstance()); pass++; System.out.println("PASS  " + c.getSimpleName() + "." + m.getName()); }
                catch (Exception e) { fail++; System.out.println("FAIL  " + c.getSimpleName() + "." + m.getName() + " : " + e.getCause()); }
            }
        }
        System.out.println("\nTests passed: " + pass + "   failed: " + fail);
        if (fail > 0) System.exit(1);
    }
}
