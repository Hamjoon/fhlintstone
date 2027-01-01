// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

// de.fhlintstone.accessors.model.StringifiedValue
// public String toString()
// @Override
//     public String toString() {
//         return "StringifiedValue [datatype=" + this.datatype + ", value=" + this.value + "]";
//     }
public class StringifiedValue_toString_1_SBTest {

    private static final String DATATYPE = "xs:string";
    private static final String VALUE = "hello world";

    @Test
    public void testToString() throws Exception {
        StringifiedValue instance = createInstance(DATATYPE, VALUE);

        assertNotNull("instance under test must not be null", instance);

        String expected = "StringifiedValue [datatype=" + DATATYPE + ", value=" + VALUE + "]";
        String actual = instance.toString();

        assertEquals(expected, actual);
        assertThat(actual, Matchers.containsString("StringifiedValue"));
        assertThat(actual, Matchers.containsString("datatype=" + DATATYPE));
        assertThat(actual, Matchers.containsString("value=" + VALUE));
    }

    /**
     * Builds a StringifiedValue carrying the given datatype/value pair. A two argument
     * constructor (datatype first, value second) is preferred; otherwise the fields are
     * populated reflectively.
     */
    private static StringifiedValue createInstance(String datatype, String value) throws Exception {
        for (Constructor<?> constructor : StringifiedValue.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 2) {
                constructor.setAccessible(true);
                Object first = convert(parameterTypes[0], datatype);
                Object second = convert(parameterTypes[1], value);
                return (StringifiedValue) constructor.newInstance(first, second);
            }
        }

        Constructor<?> empty = StringifiedValue.class.getDeclaredConstructor();
        empty.setAccessible(true);
        StringifiedValue instance = (StringifiedValue) empty.newInstance();
        setField(instance, "datatype", datatype);
        setField(instance, "value", value);
        return instance;
    }

    private static Object convert(Class<?> targetType, String source) {
        if (targetType == String.class || targetType == Object.class || targetType.isAssignableFrom(String.class)) {
            return source;
        }
        if (targetType == CharSequence.class) {
            return source;
        }
        return source;
    }

    private static void setField(StringifiedValue target, String fieldName, Object fieldValue) throws Exception {
        Field field = findField(target.getClass(), fieldName);
        field.setAccessible(true);
        field.set(target, fieldValue);
    }

    private static Field findField(Class<?> type, String fieldName) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(fieldName);
    }
}
