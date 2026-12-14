package org.junit.jupiter.api;
import java.util.Objects;
public class Assertions {
    public interface Executable { void execute() throws Throwable; }
    public static void assertEquals(Object e, Object a) { if (!Objects.equals(e, a)) throw new AssertionError("expected <" + e + "> but was <" + a + ">"); }
    public static void assertTrue(boolean c) { if (!c) throw new AssertionError("expected true"); }
    public static void assertFalse(boolean c) { if (c) throw new AssertionError("expected false"); }
    public static void assertNull(Object o) { if (o != null) throw new AssertionError("expected null but was <" + o + ">"); }
    public static <T extends Throwable> T assertThrows(Class<T> type, Executable ex) {
        try { ex.execute(); } catch (Throwable t) { if (type.isInstance(t)) return type.cast(t); throw new AssertionError("wrong exception " + t); }
        throw new AssertionError("expected " + type.getSimpleName() + " but nothing was thrown");
    }
}
