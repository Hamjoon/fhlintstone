package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

import static org.junit.Assert.*;

public class CodeSystemAccessorR4B_getUrl_2_SBTest {

    /**
     * Builds a {@link CodeSystemAccessorR4B} around the given {@link CodeSystem}.
     * <p>
     * The lookup is done reflectively and deliberately searches the <b>whole</b> class
     * hierarchy (the declaring constructor is often inherited from an abstract base
     * accessor, which {@code getDeclaredConstructors()} of the concrete class does not
     * return - that was the reason for the previous "No suitable constructor found"
     * failure). As a last resort a static factory method or a plain constructor call
     * combined with reflective field injection is used.
     */
    private static CodeSystemAccessorR4B createAccessor(CodeSystem codeSystem) throws Exception {
        // 1) a constructor somewhere in the hierarchy that accepts the code system
        for (Class<?> type = CodeSystemAccessorR4B.class;
             type != null && type != Object.class;
             type = type.getSuperclass()) {

            for (Constructor<?> candidate : type.getDeclaredConstructors()) {
                Class<?>[] parameterTypes = candidate.getParameterTypes();
                if (!acceptsCodeSystem(parameterTypes)) {
                    continue;
                }
                CodeSystemAccessorR4B accessor = instantiate(candidate, codeSystem);
                if (accessor != null) {
                    return accessor;
                }
            }
        }

        // 2) a static factory method that accepts the code system
        for (Class<?> type = CodeSystemAccessorR4B.class;
             type != null && type != Object.class;
             type = type.getSuperclass()) {

            for (Method method : type.getDeclaredMethods()) {
                if (!Modifier.isStatic(method.getModifiers())) {
                    continue;
                }
                if (!CodeSystemAccessorR4B.class.isAssignableFrom(method.getReturnType())) {
                    continue;
                }
                Class<?>[] parameterTypes = method.getParameterTypes();
                if (!acceptsCodeSystem(parameterTypes)) {
                    continue;
                }
                try {
                    method.setAccessible(true);
                    Object result = method.invoke(null, buildArguments(parameterTypes, codeSystem));
                    if (result instanceof CodeSystemAccessorR4B) {
                        return (CodeSystemAccessorR4B) result;
                    }
                } catch (Exception ignored) {
                    // try the next candidate
                }
            }
        }

        // 3) fallback: any usable constructor + reflective injection of the resource
        for (Class<?> type = CodeSystemAccessorR4B.class;
             type != null && type != Object.class;
             type = type.getSuperclass()) {

            for (Constructor<?> candidate : type.getDeclaredConstructors()) {
                CodeSystemAccessorR4B accessor = instantiate(candidate, codeSystem);
                if (accessor != null) {
                    injectCodeSystem(accessor, codeSystem);
                    return accessor;
                }
            }
        }

        throw new IllegalStateException("Could not create a CodeSystemAccessorR4B for "
                + CodeSystem.class.getName());
    }

    private static boolean acceptsCodeSystem(Class<?>[] parameterTypes) {
        for (Class<?> parameterType : parameterTypes) {
            if (parameterType.isAssignableFrom(CodeSystem.class)) {
                return true;
            }
        }
        return false;
    }

    private static CodeSystemAccessorR4B instantiate(Constructor<?> candidate, CodeSystem codeSystem) {
        try {
            candidate.setAccessible(true);
            Object[] arguments = buildArguments(candidate.getParameterTypes(), codeSystem);
            Object instance = candidate.newInstance(arguments);
            if (instance instanceof CodeSystemAccessorR4B) {
                return (CodeSystemAccessorR4B) instance;
            }
        } catch (Exception ignored) {
            // try the next candidate
        }
        return null;
    }

    private static Object[] buildArguments(Class<?>[] parameterTypes, CodeSystem codeSystem) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType.isAssignableFrom(CodeSystem.class)) {
                arguments[i] = codeSystem;
            } else if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                arguments[i] = Mockito.mock(IAccessorCache.class);
            } else if (parameterType.isPrimitive()) {
                arguments[i] = defaultValue(parameterType);
            } else {
                arguments[i] = null;
            }
        }
        return arguments;
    }

    private static Object defaultValue(Class<?> primitiveType) {
        if (boolean.class.equals(primitiveType)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(primitiveType)) {
            return (byte) 0;
        }
        if (short.class.equals(primitiveType)) {
            return (short) 0;
        }
        if (int.class.equals(primitiveType)) {
            return 0;
        }
        if (long.class.equals(primitiveType)) {
            return 0L;
        }
        if (float.class.equals(primitiveType)) {
            return 0.0f;
        }
        if (double.class.equals(primitiveType)) {
            return 0d;
        }
        if (char.class.equals(primitiveType)) {
            return (char) 0;
        }
        return null;
    }

    private static void injectCodeSystem(CodeSystemAccessorR4B accessor, CodeSystem codeSystem) {
        for (Class<?> type = CodeSystemAccessorR4B.class;
             type != null && type != Object.class;
             type = type.getSuperclass()) {

            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (!field.getType().isAssignableFrom(CodeSystem.class)) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    field.set(accessor, codeSystem);
                } catch (Exception ignored) {
                    // ignore unwritable fields
                }
            }
        }
    }

    @Test
    public void testGetUrl() throws Exception {
        // given: a code system that carries a url
        String expectedUrl = "http://example.org/fhir/CodeSystem/test-codes";
        CodeSystem codeSystemWithUrl = new CodeSystem();
        codeSystemWithUrl.setUrl(expectedUrl);

        CodeSystemAccessorR4B accessorWithUrl = createAccessor(codeSystemWithUrl);

        // when
        Optional<String> url = accessorWithUrl.getUrl();

        // then
        assertNotNull("getUrl() must never return null", url);
        assertTrue("A code system with a url must return an present value", url.isPresent());
        assertEquals(expectedUrl, url.get());

        // and: a code system without a url yields an empty optional
        CodeSystem codeSystemWithoutUrl = new CodeSystem();
        CodeSystemAccessorR4B accessorWithoutUrl = createAccessor(codeSystemWithoutUrl);

        Optional<String> emptyUrl = accessorWithoutUrl.getUrl();

        assertNotNull("getUrl() must never return null", emptyUrl);
        assertFalse("A code system without a url must return an empty optional", emptyUrl.isPresent());
    }
}
