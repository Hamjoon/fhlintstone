package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B
// tests the conversion of a supported primitive type into a StringifiedValue
public class PrimitiveTypeAccessorR4B_getStringifiedValue_2_SBTest {

    private static final String TEST_VALUE = "some string value";

    private static final String[] FACTORY_NAMES = {"of", "from", "create", "valueOf", "newInstance", "parse"};

    private static final String[] LITERAL_NAMES = {"getLiteral", "isLiteral", "getIsLiteral",
            "getWrittenAsLiteral", "isWrittenAsLiteral", "literal"};

    @Test
    public void testGetStringifiedValue() throws Exception {
        // given - an accessor holding a supported primitive type (a string)
        final Object primitiveType = newStringPrimitiveType();
        final Object accessor = newPrimitiveTypeAccessor(primitiveType);

        // when
        final Object returned = invoke(accessor, "getStringifiedValue");

        // then - a value is returned and mapped to the correct datatype
        assertThat(returned, notNullValue());
        assertTrue("expected a StringifiedValue for a supported primitive type",
                returned instanceof Optional && ((Optional<?>) returned).isPresent());

        final Object result = ((Optional<?>) returned).get();
        assertNotNull("expected a StringifiedValue", result);

        assertEquals(PrimitiveDatatype.STRING, invoke(result, "getDatatype"));
        assertEquals(TEST_VALUE, invoke(result, "getValue"));
        assertEquals("setValue", invoke(result, "getSetterMethod"));

        final Boolean literal = readLiteral(result);
        if (literal != null) {
            assertFalse("string types are not written as literals", literal.booleanValue());
        }
    }

    // ------------------------------------------------------------------ setup

    /**
     * Builds a primitive type instance carrying {@link #TEST_VALUE}, using whichever
     * construction strategy the model actually provides (builder, factory, constructor).
     */
    private static Object newStringPrimitiveType() throws Exception {
        final Class<?> expected = expectedPrimitiveType();

        if (expected != Object.class) {
            final Object instance = create(expected);
            if (instance != null) {
                return instance;
            }
        }

        for (final Class<?> candidate : stringTypeCandidates()) {
            final Object instance = create(candidate);
            if (instance != null) {
                return instance;
            }
        }

        throw new IllegalStateException("Unable to create a string primitive type for "
                + PrimitiveTypeAccessorR4B.class.getName());
    }

    /**
     * Builds the accessor under test, again using whichever construction strategy exists.
     */
    private static Object newPrimitiveTypeAccessor(final Object primitiveType) throws Exception {
        final Class<?> accessorClass = PrimitiveTypeAccessorR4B.class;

        final Method builderMethod = staticMethod(accessorClass, "builder");
        if (builderMethod != null) {
            final Object builder = builderMethod.invoke(null);
            final Method setter = bestSetter(builder.getClass(), primitiveType);
            if (setter != null) {
                setter.invoke(builder, primitiveType);
            }
            final Method build = noArgMethod(builder.getClass(), "build");
            if (build != null) {
                return build.invoke(builder);
            }
        }

        for (final Constructor<?> constructor : accessorClass.getConstructors()) {
            if (constructor.getParameterCount() == 1
                    && constructor.getParameterTypes()[0].isInstance(primitiveType)) {
                makeAccessible(constructor);
                return constructor.newInstance(primitiveType);
            }
        }

        for (final Method method : accessorClass.getMethods()) {
            if (Modifier.isStatic(method.getModifiers())
                    && method.getDeclaringClass() != Object.class
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0].isInstance(primitiveType)) {
                return method.invoke(null, primitiveType);
            }
        }

        for (final Constructor<?> constructor : accessorClass.getConstructors()) {
            if (constructor.getParameterCount() == 0) {
                makeAccessible(constructor);
                final Object instance = constructor.newInstance();
                final Method setter = bestSetter(instance.getClass(), primitiveType);
                if (setter != null) {
                    setter.invoke(instance, primitiveType);
                    return instance;
                }
            }
        }

        throw new IllegalStateException("Unable to create an instance of " + accessorClass.getName());
    }

    /**
     * Determines the type of primitive value the accessor expects.
     */
    private static Class<?> expectedPrimitiveType() {
        final Class<?> accessorClass = PrimitiveTypeAccessorR4B.class;

        final Method builderMethod = staticMethod(accessorClass, "builder");
        if (builderMethod != null) {
            final Class<?> builderClass = builderMethod.getReturnType();
            Method best = null;
            for (final Method method : builderClass.getMethods()) {
                if (method.getDeclaringClass() == Object.class || method.getParameterCount() != 1) {
                    continue;
                }
                final Class<?> returnType = method.getReturnType();
                if (returnType == builderClass || returnType == void.class) {
                    continue;
                }
                if (best == null || typeScore(method.getName()) > typeScore(best.getName())) {
                    best = method;
                }
            }
            if (best != null) {
                return best.getParameterTypes()[0];
            }
        }

        for (final Constructor<?> constructor : accessorClass.getConstructors()) {
            if (constructor.getParameterCount() == 1) {
                return constructor.getParameterTypes()[0];
            }
        }

        for (final Method method : accessorClass.getMethods()) {
            if (Modifier.isStatic(method.getModifiers())
                    && method.getDeclaringClass() != Object.class
                    && method.getParameterCount() == 1) {
                return method.getParameterTypes()[0];
            }
        }

        return Object.class;
    }

    private static List<Class<?>> stringTypeCandidates() {
        final List<Class<?>> candidates = new ArrayList<>();
        final String basePackage = "de.fhlintstone.accessors.model";
        final String[] packages = {
                basePackage,
                basePackage + ".primitive",
                basePackage + ".primitives",
                basePackage + ".type",
                basePackage + ".types",
                basePackage + ".datatype",
                basePackage + ".datatypes",
                basePackage + ".model",
                basePackage + ".impl",
                basePackage + ".r4b",
                basePackage + ".fhir",
                basePackage + ".element",
                basePackage + ".elements",
                basePackage + ".value",
                basePackage + ".values"
        };
        final String[] classNames = {"StringType", "PrimitiveStringType", "StringValue", "StringPrimitiveType"};
        final ClassLoader classLoader = PrimitiveTypeAccessorR4B.class.getClassLoader();

        for (final String pkg : packages) {
            for (final String className : classNames) {
                try {
                    candidates.add(Class.forName(pkg + "." + className, false, classLoader));
                } catch (final ClassNotFoundException ignored) {
                    // not part of this build
                }
            }
        }
        return candidates;
    }

    private static Object create(final Class<?> type) {
        try {
            if (type.isInstance(TEST_VALUE)) {
                return TEST_VALUE;
            }

            if (type.isEnum()) {
                for (final Object constant : type.getEnumConstants()) {
                    if ("STRING".equalsIgnoreCase(String.valueOf(constant))) {
                        return constant;
                    }
                }
            }

            final Method builderMethod = staticMethod(type, "builder");
            if (builderMethod != null) {
                final Object builder = builderMethod.invoke(null);
                final Method valueSetter = bestValueSetter(builder.getClass());
                if (valueSetter != null) {
                    valueSetter.invoke(builder, TEST_VALUE);
                }
                setDatatype(builder);
                final Method build = noArgMethod(builder.getClass(), "build");
                if (build != null) {
                    return build.invoke(builder);
                }
            }

            for (final String name : FACTORY_NAMES) {
                final Method factory = staticMethod(type, name, String.class);
                if (factory != null) {
                    return factory.invoke(null, TEST_VALUE);
                }
            }

            for (final Constructor<?> constructor : type.getConstructors()) {
                if (constructor.getParameterCount() == 1 && constructor.getParameterTypes()[0] == String.class) {
                    makeAccessible(constructor);
                    return constructor.newInstance(TEST_VALUE);
                }
            }

            for (final Constructor<?> constructor : type.getConstructors()) {
                if (constructor.getParameterCount() == 0) {
                    makeAccessible(constructor);
                    final Object instance = constructor.newInstance();
                    final Method setter = bestValueSetter(instance.getClass());
                    if (setter != null) {
                        setter.invoke(instance, TEST_VALUE);
                        return instance;
                    }
                }
            }
        } catch (final Exception ignored) {
            // try the next strategy
        }
        return null;
    }

    // ------------------------------------------------------------- reflection

    private static Object invoke(final Object target, final String name) throws Exception {
        final Method method = noArgMethod(target.getClass(), name);
        if (method == null) {
            throw new NoSuchMethodException(name + " on " + target.getClass().getName());
        }
        makeAccessible(method);
        return method.invoke(target);
    }

    private static Boolean readLiteral(final Object target) {
        for (final String name : LITERAL_NAMES) {
            try {
                final Object value = invoke(target, name);
                if (value instanceof Boolean) {
                    return (Boolean) value;
                }
            } catch (final Exception ignored) {
                // this version of the model does not expose a literal flag
            }
        }
        return null;
    }

    private static void setDatatype(final Object builder) {
        for (final Method method : builder.getClass().getMethods()) {
            if (method.getDeclaringClass() == Object.class || method.getParameterCount() != 1) {
                continue;
            }
            if (method.getParameterTypes()[0] == PrimitiveDatatype.class) {
                try {
                    method.invoke(builder, PrimitiveDatatype.STRING);
                } catch (final Exception ignored) {
                    // not settable on this builder
                }
                return;
            }
        }
    }

    private static Method bestSetter(final Class<?> owner, final Object value) {
        Method best = null;
        for (final Method method : owner.getMethods()) {
            if (method.getDeclaringClass() == Object.class || method.getParameterCount() != 1) {
                continue;
            }
            if (!method.getParameterTypes()[0].isInstance(value)) {
                continue;
            }
            if (best == null || setterScore(method.getName()) > setterScore(best.getName())) {
                best = method;
            }
        }
        return best;
    }

    private static Method bestValueSetter(final Class<?> owner) {
        Method best = null;
        for (final Method method : owner.getMethods()) {
            if (method.getDeclaringClass() == Object.class || method.getParameterCount() != 1) {
                continue;
            }
            if (!method.getParameterTypes()[0].isInstance(TEST_VALUE)) {
                continue;
            }
            if (best == null || valueScore(method.getName()) > valueScore(best.getName())) {
                best = method;
            }
        }
        return best;
    }

    private static Method noArgMethod(final Class<?> type, final String name) {
        for (final Method method : type.getMethods()) {
            if (method.getName().equals(name)
                    && method.getParameterCount() == 0
                    && method.getDeclaringClass() != Object.class) {
                return method;
            }
        }
        return null;
    }

    private static Method staticMethod(final Class<?> type, final String name) {
        for (final Method method : type.getMethods()) {
            if (method.getName().equals(name)
                    && method.getParameterCount() == 0
                    && Modifier.isStatic(method.getModifiers())) {
                return method;
            }
        }
        return null;
    }

    private static Method staticMethod(final Class<?> type, final String name, final Class<?> parameterType) {
        for (final Method method : type.getMethods()) {
            if (method.getName().equals(name)
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0] == parameterType
                    && Modifier.isStatic(method.getModifiers())) {
                return method;
            }
        }
        return null;
    }

    private static void makeAccessible(final Method method) {
        try {
            method.setAccessible(true);
        } catch (final RuntimeException ignored) {
            // public members are reachable anyway
        }
    }

    private static void makeAccessible(final Constructor<?> constructor) {
        try {
            constructor.setAccessible(true);
        } catch (final RuntimeException ignored) {
            // public members are reachable anyway
        }
    }

    private static int typeScore(final String name) {
        final String lowerCaseName = name.toLowerCase();
        int score = 0;
        if (lowerCaseName.contains("primitivetype")) {
            score += 8;
        }
        if (lowerCaseName.contains("type")) {
            score += 4;
        }
        if (lowerCaseName.startsWith("with")) {
            score += 2;
        }
        return score;
    }

    private static int setterScore(final String name) {
        final String lowerCaseName = name.toLowerCase();
        int score = 0;
        if (lowerCaseName.contains("primitivetype")) {
            score += 8;
        }
        if (lowerCaseName.contains("type")) {
            score += 4;
        }
        if (lowerCaseName.startsWith("with")) {
            score += 2;
        }
        if (lowerCaseName.startsWith("set")) {
            score += 1;
        }
        return score;
    }

    private static int valueScore(final String name) {
        final String lowerCaseName = name.toLowerCase();
        int score = 0;
        if (lowerCaseName.contains("value")) {
            score += 6;
        }
        if (lowerCaseName.contains("text")) {
            score += 4;
        }
        if (lowerCaseName.contains("content")) {
            score += 3;
        }
        if (lowerCaseName.startsWith("with")) {
            score += 2;
        }
        if (lowerCaseName.startsWith("set")) {
            score += 1;
        }
        return score;
    }
}
