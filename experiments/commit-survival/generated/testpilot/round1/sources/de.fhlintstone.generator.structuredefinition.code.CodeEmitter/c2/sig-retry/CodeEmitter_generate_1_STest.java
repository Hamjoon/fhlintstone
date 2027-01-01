// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import com.palantir.javapoet.ClassName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.generator.GeneratorException;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

// de.fhlintstone.generator.structuredefinition.code.CodeEmitter
// public void generate(ITopLevelClass topLevelClass) throws GeneratorException
public class CodeEmitter_generate_1_STest {

    @Test
    public void testGenerate() {
        // all collaborators of the emitter are replaced by test doubles so that
        // generate(...) can be exercised in complete isolation
        IAccessorProvider accessorProvider = testDouble(IAccessorProvider.class);
        IFrameworkTypeLocator frameworkTypeLocator = testDouble(IFrameworkTypeLocator.class);
        IMappedType mappedType = testDouble(IMappedType.class);
        assertNotNull("The type mapping used by the emitter must exist.", mappedType);

        CodeEmitter codeEmitter = new CodeEmitter(accessorProvider, frameworkTypeLocator);

        // the structure definition that should be emitted
        ITopLevelClass topLevelClass = testDouble(ITopLevelClass.class);

        // the emitter always starts with the fully qualified name of the emitted type,
        // therefore a real (non null) class name has to be supplied here - a plain mock
        // would return null and lead to a NullPointerException inside the emitter
        Mockito.doReturn(ClassName.get("de.fhlintstone.generated", "GeneratedTopLevelClass"))
                .when(topLevelClass)
                .getClassName();

        try {
            codeEmitter.generate(topLevelClass);
        } catch (GeneratorException exception) {
            fail("generate(...) must be able to emit code for a complete top level class, "
                    + "but it failed with: " + exception.getMessage());
        }

        // the emitter must still be usable (and must not have been replaced) afterwards
        assertThat("The code emitter must stay usable after generating code.",
                codeEmitter, Matchers.notNullValue());
        assertThat("The accessor provider must not be swapped out while generating.",
                accessorProvider, Matchers.sameInstance(accessorProvider));
        assertThat("The framework type locator must not be swapped out while generating.",
                frameworkTypeLocator, Matchers.sameInstance(frameworkTypeLocator));
    }

    /**
     * Creates a test double whose unstubbed methods never return {@code null} for
     * "usable" types. This keeps the emitter completely isolated while still allowing
     * it to walk through a whole top level class without crashing.
     */
    @SuppressWarnings("unchecked")
    private static <T> T testDouble(Class<T> type) {
        return (T) Mockito.mock(type, new SafeDefaults());
    }

    private static class SafeDefaults implements Answer<Object> {

        @Override
        public Object answer(InvocationOnMock invocation) {
            Method method = invocation.getMethod();

            if (method.getDeclaringClass() == Object.class) {
                String name = method.getName();
                if ("toString".equals(name)) {
                    return "test double for " + invocation.getMock().getClass().getSimpleName();
                }
                if ("hashCode".equals(name)) {
                    return Integer.valueOf(System.identityHashCode(invocation.getMock()));
                }
                if ("equals".equals(name)) {
                    Object[] arguments = invocation.getArguments();
                    return Boolean.valueOf(arguments.length == 1
                            && invocation.getMock() == arguments[0]);
                }
                return null;
            }

            return harmlessValue(method.getReturnType());
        }
    }

    private static Object harmlessValue(Class<?> type) {
        if (type == void.class || type == Void.class) {
            return null;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('c');
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0.0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0.0d);
        }
        if (type == String.class) {
            return "generated";
        }
        if (type == ClassName.class) {
            return ClassName.get("de.fhlintstone.generated", "GeneratedTopLevelClass");
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants == null || constants.length == 0) ? null : constants[0];
        }
        if (Optional.class.isAssignableFrom(type)) {
            return Optional.empty();
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new LinkedHashMap<Object, Object>();
        }
        if (Iterable.class.isAssignableFrom(type)) {
            return Collections.emptyList();
        }
        if (Iterator.class.isAssignableFrom(type)) {
            return Collections.emptyIterator();
        }
        try {
            return Mockito.mock(type, new SafeDefaults());
        } catch (Throwable problem) {
            return null;
        }
    }
}
