// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

public class CodeSystemAccessorR4B_getName_1_SBUTest {

    @Test
    public void testGetName() throws Exception {
        // 1) a wrapped code system without a name leads to an empty Optional
        CodeSystemAccessorR4B accessorWithoutName = createAccessor(null);
        Optional<String> resultWithoutName = accessorWithoutName.getName();
        assertNotNull("getName() must never return null", resultWithoutName);
        assertFalse("getName() must be empty when the code system has no name",
                resultWithoutName.isPresent());

        // 2) a wrapped code system carrying a name leads to an Optional holding that name
        String expectedName = "urn:fhlintstone:code-system:test";
        CodeSystemAccessorR4B accessorWithName = createAccessor(expectedName);
        Optional<String> resultWithName = accessorWithName.getName();
        assertNotNull("getName() must never return null", resultWithName);
        assertTrue("getName() must be present when the code system has a name",
                resultWithName.isPresent());
        assertThat(resultWithName, Matchers.equalTo(Optional.of(expectedName)));
        assertThat(resultWithName.get(), Matchers.equalTo(expectedName));
    }

    /**
     * Creates an accessor wrapping a freshly instantiated code system, optionally carrying the given name.
     */
    private static CodeSystemAccessorR4B createAccessor(String name) throws Exception {
        Class<?> codeSystemType = resolveCodeSystemType();
        Object codeSystem = codeSystemType.getDeclaredConstructor().newInstance();
        if (name != null) {
            Method setName = codeSystemType.getMethod("setName", String.class);
            setName.invoke(codeSystem, name);
        }

        Constructor<?> constructor = findCodeSystemConstructor(codeSystemType);
        if (constructor != null) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                if (codeSystemType.equals(parameterTypes[i])) {
                    arguments[i] = codeSystem;
                } else {
                    arguments[i] = mockArgument(parameterTypes[i]);
                }
            }
            return (CodeSystemAccessorR4B) constructor.newInstance(arguments);
        }

        // fallback: create the accessor without arguments and inject the code system
        CodeSystemAccessorR4B accessor = createDefaultConstructedAccessor();
        Field field = findField(CodeSystemAccessorR4B.class, "codeSystem");
        assertNotNull("the accessor must expose the wrapped code system", field);
        field.set(accessor, codeSystem);
        return accessor;
    }

    private static Class<?> resolveCodeSystemType() {
        for (Constructor<?> constructor : CodeSystemAccessorR4B.class.getDeclaredConstructors()) {
            for (Class<?> parameterType : constructor.getParameterTypes()) {
                if ("CodeSystem".equals(parameterType.getSimpleName())) {
                    return parameterType;
                }
            }
        }
        Field field = findField(CodeSystemAccessorR4B.class, "codeSystem");
        if (field != null) {
            return field.getType();
        }
        String[] candidates = {"org.hl7.fhir.r4b.model.CodeSystem", "org.hl7.fhir.r4.model.CodeSystem"};
        for (String candidate : candidates) {
            try {
                return Class.forName(candidate);
            } catch (ClassNotFoundException ignored) {
                // try the next candidate
            }
        }
        throw new IllegalStateException("Could not determine the type of the wrapped code system");
    }

    private static Constructor<?> findCodeSystemConstructor(Class<?> codeSystemType) {
        for (Constructor<?> constructor : CodeSystemAccessorR4B.class.getDeclaredConstructors()) {
            for (Class<?> parameterType : constructor.getParameterTypes()) {
                if (codeSystemType.equals(parameterType)) {
                    return constructor;
                }
            }
        }
        return null;
    }

    private static CodeSystemAccessorR4B createDefaultConstructedAccessor() throws Exception {
        Constructor<?> best = null;
        for (Constructor<?> constructor : CodeSystemAccessorR4B.class.getDeclaredConstructors()) {
            if (best == null || constructor.getParameterCount() < best.getParameterCount()) {
                best = constructor;
            }
        }
        assertNotNull("the accessor must provide a usable constructor", best);
        best.setAccessible(true);
        Class<?>[] parameterTypes = best.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = mockArgument(parameterTypes[i]);
        }
        return (CodeSystemAccessorR4B) best.newInstance(arguments);
    }

    private static Object mockArgument(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class) {
            return Character.valueOf('\0');
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0F);
        }
        if (type == double.class) {
            return Double.valueOf(0D);
        }
        if (type == void.class) {
            return null;
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable throwable) {
            return null;
        }
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // look in the next superclass
            }
        }
        return null;
    }
}
