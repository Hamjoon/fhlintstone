// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

// de.fhlintstone.accessors.model.BaseAccessorR4
// public String toString()
// @Override
//     public String toString() {
//         return this.base.toString();
//     }
public class BaseAccessorR4_toString_1_SBUTest {

    @Test
    public void testToString() throws Exception {
        // Create the accessor without invoking any constructor (it may be abstract or
        // require a wrapped "base" object we do not know at compile time).
        BaseAccessorR4 accessor = Mockito.mock(BaseAccessorR4.class,
                Mockito.withSettings().defaultAnswer(org.mockito.Answers.CALLS_REAL_METHODS));

        // Inject the wrapped base object so that toString() can delegate to it.
        Field baseField = findField(BaseAccessorR4.class, "base");
        baseField.setAccessible(true);
        Object base = newBase(baseField.getType());
        baseField.set(accessor, base);

        String expected = base.toString();
        String actual = accessor.toString();

        // toString() must simply delegate to the wrapped base object.
        assertThat(actual, Matchers.notNullValue());
        assertThat(actual, Matchers.is(expected));
        assertEquals(expected, actual);
    }

    private static Object newBase(Class<?> baseType) throws Exception {
        try {
            Constructor<?> ctor = baseType.getDeclaredConstructor();
            ctor.setAccessible(true);
            return ctor.newInstance();
        } catch (Exception ignored) {
            return Mockito.mock(baseType);
        }
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("No field named '" + name + "' found in " + type.getName());
    }
}
