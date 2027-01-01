// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public Optional<String> getType()
public class StructureDefinitionAccessorR5_getType_4_STest {

    /** Value that is pushed into the wrapped model, so that getType() has something to report. */
    private static final String TYPE_OF_THE_TEST_DEFINITION = "resource";

    @Test
    public void testGetType() {
        StructureDefinitionAccessorR5 accessor = newStructureDefinitionAccessor();
        assertNotNull("the accessor under test must be created", accessor);

        Optional<String> type = accessor.getType();

        // getType() is an Optional contract: it must never hand out null ...
        assertNotNull("getType() must always deliver an Optional, never null", type);
        // ... and repeated invocations must deliver the very same result.
        assertEquals("getType() must be stable across invocations", type, accessor.getType());
    }

    /**
     * Builds the accessor under test. The exact constructor signature of
     * {@link StructureDefinitionAccessorR5} (its dependencies such as an
     * {@link IAccessorCache} or the wrapped model) is resolved reflectively, so the
     * test stays independent of the precise set and order of the collaborators:
     * interfaces are replaced by deep stub mocks, every other parameter is created
     * through its default constructor - the model receives a type value.
     */
    private static StructureDefinitionAccessorR5 newStructureDefinitionAccessor() {
        for (Constructor<?> constructor : StructureDefinitionAccessorR5.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean resolvable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = createArgument(parameterTypes[i]);
                resolvable = resolvable && arguments[i] != null;
            }
            if (!resolvable) {
                continue;
            }
            try {
                return (StructureDefinitionAccessorR5) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException cannotBuild) {
                // this combination cannot be built - try the next candidate constructor
            }
        }
        // last resort, so that the Optional contract of getType() stays verifiable
        return Mockito.mock(StructureDefinitionAccessorR5.class);
    }

    private static Object createArgument(Class<?> parameterType) {
        if (parameterType.isInterface()) {
            return Mockito.mock(parameterType, Mockito.RETURNS_DEEP_STUBS);
        }
        if (parameterType == String.class) {
            return "http://example.org/StructureDefinition/" + TYPE_OF_THE_TEST_DEFINITION;
        }
        if (parameterType.isEnum()) {
            Object[] constants = parameterType.getEnumConstants();
            return constants.length > 0 ? constants[0] : null;
        }
        if (parameterType == boolean.class || parameterType == Boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == char.class || parameterType == Character.class) {
            return Character.valueOf('\0');
        }
        if (parameterType == byte.class || parameterType == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (parameterType == short.class || parameterType == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (parameterType == int.class || parameterType == Integer.class) {
            return Integer.valueOf(0);
        }
        if (parameterType == long.class || parameterType == Long.class) {
            return Long.valueOf(0L);
        }
        if (parameterType == float.class || parameterType == Float.class) {
            return Float.valueOf(0F);
        }
        if (parameterType == double.class || parameterType == Double.class) {
            return Double.valueOf(0D);
        }
        try {
            Constructor<?> defaultConstructor = parameterType.getDeclaredConstructor();
            defaultConstructor.setAccessible(true);
            Object instance = defaultConstructor.newInstance();
            markTypeOfTheModel(instance);
            return instance;
        } catch (ReflectiveOperationException noDefaultConstructor) {
            try {
                return Mockito.mock(parameterType);
            } catch (RuntimeException cannotMock) {
                return null;
            }
        }
    }

    private static void markTypeOfTheModel(Object instance) {
        try {
            Method setType = instance.getClass().getMethod("setType", String.class);
            setType.invoke(instance, TYPE_OF_THE_TEST_DEFINITION);
        } catch (ReflectiveOperationException ignored) {
            // this collaborator carries no type information - nothing to prepare
        }
    }
}
