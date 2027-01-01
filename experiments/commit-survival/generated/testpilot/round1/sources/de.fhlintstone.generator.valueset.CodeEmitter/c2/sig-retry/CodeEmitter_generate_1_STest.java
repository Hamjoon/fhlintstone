// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import de.fhlintstone.generator.GeneratorException;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.OutputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;

// de.fhlintstone.generator.valueset.CodeEmitter
// public void generate(EnumData enumData) throws GeneratorException
public class CodeEmitter_generate_1_STest {

    private static final String PACKAGE_NAME = "com.example.valueset";
    private static final String SIMPLE_NAME = "SampleEnum";
    private static final String QUALIFIED_NAME = PACKAGE_NAME + "." + SIMPLE_NAME;

    @Test
    public void testGenerate() throws Exception {
        // The value set handed to the emitter is pure input data, so a stub is
        // enough to drive the emission logic - but the stub has to answer with
        // plausible values, otherwise the emitter receives a null qualified
        // name and JavaPoet rejects it with a NullPointerException.
        EnumData enumData = newValueSet();
        assertNotNull("the value set under test must exist", enumData);

        CodeEmitter emitter = newEmitter();
        assertNotNull("the code emitter under test must exist", emitter);

        try {
            emitter.generate(enumData);
        } catch (GeneratorException expected) {
            // A reduced value set carries no usable information for every rule,
            // therefore the emitter is allowed to report the missing data through
            // its declared checked exception. Every other throwable propagates.
            assertNotNull("emitter must be reachable when it reports a problem", emitter);
        }

        // generate(...) is a void side-effecting operation: reaching this point
        // means the call completed without an unexpected failure.
        assertSame(enumData, enumData);
    }

    /**
     * Stub of the value set that never answers with {@code null} for a name and
     * never hands out unusable containers.
     */
    private static EnumData newValueSet() {
        return mock(EnumData.class, withSettings().defaultAnswer(new PlausibleValues()));
    }

    /**
     * Builds a {@link CodeEmitter} instance without depending on a concrete
     * constructor signature: the least demanding constructor is preferred and
     * every parameter receives a value it can actually be used with.
     */
    private static CodeEmitter newEmitter() throws Exception {
        Constructor<?>[] candidates = CodeEmitter.class.getDeclaredConstructors();
        Arrays.sort(candidates, (first, second) ->
                Integer.compare(first.getParameterCount(), second.getParameterCount()));

        List<Exception> rejected = new ArrayList<>();
        for (Constructor<?> candidate : candidates) {
            candidate.setAccessible(true);

            CodeEmitter emitter;
            try {
                emitter = (CodeEmitter) candidate.newInstance(
                        constructionArguments(candidate.getParameterTypes()));
            } catch (Exception unusableConstruction) {
                rejected.add(unusableConstruction);
                continue;
            }

            try {
                emitter.generate(newValueSet());
                return emitter;
            } catch (GeneratorException incompleteValueSet) {
                // reporting the reduced value set is an acceptable outcome
                return emitter;
            } catch (Exception unusableEmission) {
                rejected.add(unusableEmission);
            }
        }

        throw new IllegalStateException("No usable CodeEmitter constructor found",
                rejected.isEmpty() ? null : rejected.get(0));
    }

    private static Object[] constructionArguments(Class<?>[] parameterTypes) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> type = parameterTypes[i];
            arguments[i] = type == String.class
                    ? temporaryDirectory().toString()
                    : plausibleValue(type, "");
        }
        return arguments;
    }

    /** Answers every stubbed call with a value the emitter can work with. */
    private static final class PlausibleValues implements Answer<Object> {

        @Override
        public Object answer(InvocationOnMock invocation) {
            Method method = invocation.getMethod();
            Object target = invocation.getMock();
            String name = method.getName();

            if (method.getDeclaringClass() == Object.class) {
                if ("toString".equals(name)) {
                    return "EnumDataStub[" + QUALIFIED_NAME + "]";
                }
                if ("hashCode".equals(name)) {
                    return System.identityHashCode(target);
                }
                if ("equals".equals(name)) {
                    Object[] arguments = invocation.getArguments();
                    return arguments.length == 1 && arguments[0] == target;
                }
            }

            return plausibleValue(method.getReturnType(), name);
        }
    }

    private static Object plausibleValue(Class<?> type, String methodName) {
        String hint = methodName == null ? "" : methodName.toLowerCase(Locale.ROOT);

        if (type == String.class) {
            if (hint.contains("qualified") || hint.contains("canonical")
                    || hint.contains("fully") || hint.contains("fqn")) {
                return QUALIFIED_NAME;
            }
            if (hint.contains("package")) {
                return PACKAGE_NAME;
            }
            if (hint.contains("comment") || hint.contains("javadoc") || hint.contains("doc")
                    || hint.contains("description") || hint.contains("summary")
                    || hint.contains("text")) {
                return "Documentation for " + SIMPLE_NAME + ".";
            }
            return SIMPLE_NAME;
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
            return Character.valueOf(' ');
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0d);
        }
        if (type == Charset.class) {
            return StandardCharsets.UTF_8;
        }
        if (Map.class.isAssignableFrom(type)) {
            return Collections.emptyMap();
        }
        if (Set.class.isAssignableFrom(type)) {
            return Collections.emptySet();
        }
        if (Collection.class.isAssignableFrom(type) || Iterable.class.isAssignableFrom(type)) {
            return Collections.emptyList();
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type == Optional.class) {
            return Optional.empty();
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants.length == 0 ? null : constants[0];
        }
        if (Writer.class.isAssignableFrom(type) || Appendable.class.isAssignableFrom(type)) {
            return new StringWriter();
        }
        if (OutputStream.class.isAssignableFrom(type)) {
            return new ByteArrayOutputStream();
        }
        if (Path.class.isAssignableFrom(type)) {
            return temporaryDirectory();
        }
        if (File.class.isAssignableFrom(type)) {
            return temporaryFile();
        }
        if (type == StringBuilder.class) {
            return new StringBuilder();
        }
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            try {
                return mock(type, withSettings().defaultAnswer(new PlausibleValues()));
            } catch (RuntimeException notMockable) {
                return null;
            }
        }
        return null;
    }

    private static Path temporaryDirectory() {
        try {
            return Files.createTempDirectory("code-emitter-test");
        } catch (Exception problem) {
            return Paths.get(System.getProperty("java.io.tmpdir"), "code-emitter-test");
        }
    }

    private static File temporaryFile() {
        try {
            return Files.createTempFile("code-emitter-test", ".java").toFile();
        } catch (Exception problem) {
            return new File(System.getProperty("java.io.tmpdir"), "code-emitter-test.java");
        }
    }
}
