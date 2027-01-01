// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5
// public Optional<String> getCode()
// @Override
//     public Optional<String> getCode() {
//         if (this.concept.hasCode()) {
//             return Optional.of(this.concept.getCode());
//         } else {
//             return Optional.empty();
//         }
//     }
//
// NOTE: the concrete FHIR model class that is wrapped by the accessor is *not* referenced
// by name anymore (the class name differs between the FHIR/HAPI releases on the class
// path). Everything happens reflectively, driven by the accessor itself, so that this
// test compiles and runs independently of the exact model class name.
public class ConceptDefinitionComponentAccessorR5_getCode_2_SBTest {

    private static final String EXPECTED_CODE = "urn:oid:1.2.276.0.398026#1.0.1";

    @Test
    public void testGetCode() throws Exception {
        // --- case 1: the wrapped concept carries a code -------------------
        Object conceptWithCode = newConcept(EXPECTED_CODE);

        ConceptDefinitionComponentAccessorR5 accessor = newAccessor(conceptWithCode);
        assertNotNull("the accessor under test must have been created", accessor);

        Optional<String> code = accessor.getCode();
        assertNotNull("getCode() must never return null", code);
        assertTrue("getCode() must be present when the concept has a code", code.isPresent());
        assertEquals(EXPECTED_CODE, code.get());
        assertThat(code, Matchers.equalTo(Optional.of(EXPECTED_CODE)));

        // --- case 2: the wrapped concept has no code ----------------------
        Object conceptWithoutCode = newConcept(null);

        ConceptDefinitionComponentAccessorR5 accessorWithoutCode = newAccessor(conceptWithoutCode);
        Optional<String> emptyCode = accessorWithoutCode.getCode();
        assertNotNull("getCode() must never return null", emptyCode);
        assertFalse("getCode() must be empty when the concept has no code", emptyCode.isPresent());
        assertThat(emptyCode, Matchers.equalTo(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // creation of the wrapped concept
    // ------------------------------------------------------------------

    /**
     * Creates an instance of the type that is wrapped by the accessor. If a code is given
     * the code is applied to the instance, otherwise the instance stays "code-less".
     */
    private static Object newConcept(final String code) throws Exception {
        final Class<?> conceptType = conceptType();
        Object concept = instantiate(conceptType);
        if (concept == null) {
            throw new IllegalStateException("Unable to create an instance of " + conceptType);
        }
        if (code != null && !applyCode(concept, code)) {
            // the code could not be applied to a real instance -> use a stubbed instance
            concept = stubbedConcept(conceptType, code);
        }
        return concept;
    }

    /** Determines the type of the wrapped concept from the accessor itself. */
    private static Class<?> conceptType() {
        final Field field = findConceptField();
        if (field != null) {
            return field.getType();
        }
        for (final Constructor<?> constructor : ConceptDefinitionComponentAccessorR5.class.getDeclaredConstructors()) {
            for (final Class<?> parameterType : constructor.getParameterTypes()) {
                if (!IAccessorCache.class.isAssignableFrom(parameterType)
                        && !parameterType.isPrimitive()
                        && parameterType != String.class
                        && !parameterType.isArray()) {
                    return parameterType;
                }
            }
        }
        throw new IllegalStateException("Unable to determine the type of the wrapped concept.");
    }

    private static Object instantiate(final Class<?> conceptType) {
        if (conceptType.isInterface() || Modifier.isAbstract(conceptType.getModifiers())) {
            return mock(conceptType);
        }
        try {
            final Constructor<?> constructor = conceptType.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable ignored) {
            // fall through to the other constructors
        }
        for (final Constructor<?> constructor : conceptType.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isPrimitive()) {
                    arguments[i] = defaultValue(parameterTypes[i]);
                } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = Mockito.mock(IAccessorCache.class);
                } else {
                    arguments[i] = null;
                }
            }
            try {
                constructor.setAccessible(true);
                return constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next constructor
            }
        }
        return mock(conceptType);
    }

    private static Object mock(final Class<?> type) {
        try {
            return Mockito.mock(type, Mockito.CALLS_REAL_METHODS);
        } catch (Throwable t) {
            return Mockito.mock(type);
        }
    }

    /** Applies the given code to the instance, returns true if this succeeded. */
    private static boolean applyCode(final Object concept, final String code) {
        final Class<?> type = concept.getClass();

        // 1) a regular setter
        try {
            final Method setter = findMethod(type, "setCode", String.class);
            if (setter != null) {
                setter.setAccessible(true);
                setter.invoke(concept, code);
                if (hasExpectedCode(concept, code)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
            // try the next strategy
        }

        // 2) a plain field
        for (final String name : new String[] {"code", "myCode"}) {
            final Field field = findField(type, name);
            if (field != null && field.getType() == String.class && !Modifier.isStatic(field.getModifiers())) {
                try {
                    field.setAccessible(true);
                    field.set(concept, code);
                    if (hasExpectedCode(concept, code)) {
                        return true;
                    }
                } catch (Throwable ignored) {
                    // try the next strategy
                }
            }
        }

        // 3) a nested value object: getCode().setValue(...)
        try {
            final Method getter = findMethod(type, "getCode");
            if (getter != null) {
                getter.setAccessible(true);
                final Object value = getter.invoke(concept);
                if (value != null) {
                    final Method setValue = findMethod(value.getClass(), "setValue", String.class);
                    if (setValue != null) {
                        setValue.setAccessible(true);
                        setValue.invoke(value, code);
                        if (hasExpectedCode(concept, code)) {
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
            // nothing else we can do
        }
        return false;
    }

    /** Last resort: an instance whose hasCode()/getCode() behaviour is stubbed. */
    private static Object stubbedConcept(final Class<?> conceptType, final String code) {
        final Object concept = mock(conceptType);
        try {
            final Method hasCode = findMethod(conceptType, "hasCode");
            if (hasCode != null) {
                hasCode.setAccessible(true);
                final Object recorded = hasCode.invoke(concept);
                Mockito.when(recorded).thenReturn(Boolean.TRUE);
            }
        } catch (Throwable ignored) {
            // ignore
        }
        try {
            final Method getCode = findMethod(conceptType, "getCode");
            if (getCode != null) {
                getCode.setAccessible(true);
                final Object recorded = getCode.invoke(concept);
                Mockito.when(recorded).thenReturn(code);
            }
        } catch (Throwable ignored) {
            // ignore
        }
        return concept;
    }

    private static boolean hasExpectedCode(final Object concept, final String expected) {
        try {
            final Method getter = findMethod(concept.getClass(), "getCode");
            if (getter == null) {
                return false;
            }
            getter.setAccessible(true);
            return expected.equals(getter.invoke(concept));
        } catch (Throwable t) {
            return false;
        }
    }

    // ------------------------------------------------------------------
    // creation of the accessor
    // ------------------------------------------------------------------

    /**
     * Creates the accessor for the given concept, no matter which constructor
     * signature the accessor exposes (with or without an {@link IAccessorCache}).
     */
    private static ConceptDefinitionComponentAccessorR5 newAccessor(final Object concept) throws Exception {
        final List<Constructor<?>> candidates = new ArrayList<Constructor<?>>();
        candidates.addAll(Arrays.asList(ConceptDefinitionComponentAccessorR5.class.getDeclaredConstructors()));

        // prefer the constructors that really receive the wrapped concept
        Collections.sort(candidates, new Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                return Integer.compare(score(left, concept), score(right, concept));
            }
        });

        for (final Constructor<?> constructor : candidates) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(concept)) {
                    arguments[i] = concept;
                } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = Mockito.mock(IAccessorCache.class);
                } else if (parameterTypes[i].isPrimitive()) {
                    arguments[i] = defaultValue(parameterTypes[i]);
                } else {
                    arguments[i] = null;
                }
            }
            try {
                constructor.setAccessible(true);
                return (ConceptDefinitionComponentAccessorR5) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next available constructor
            }
        }

        // last resort: create the instance without a constructor call and inject the concept
        ConceptDefinitionComponentAccessorR5 accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR5.class, Mockito.CALLS_REAL_METHODS);
        Field conceptField = findConceptField();
        if (conceptField != null) {
            conceptField.setAccessible(true);
            conceptField.set(accessor, concept);
        }
        return accessor;
    }

    private static int score(final Constructor<?> constructor, final Object concept) {
        boolean receivesConcept = false;
        int penalty = 0;
        for (Class<?> parameterType : constructor.getParameterTypes()) {
            if (parameterType.isInstance(concept)) {
                receivesConcept = true;
            } else if (!IAccessorCache.class.isAssignableFrom(parameterType) && !parameterType.isPrimitive()) {
                penalty += 10;
            }
        }
        if (!receivesConcept) {
            penalty += 1000;
        }
        return penalty;
    }

    // ------------------------------------------------------------------
    // reflection helpers
    // ------------------------------------------------------------------

    private static Field findConceptField() {
        for (final String name : new String[] {"concept", "myConcept", "wrapped", "target", "delegate", "value"}) {
            final Field field = findField(ConceptDefinitionComponentAccessorR5.class, name);
            if (field != null) {
                return field;
            }
        }
        for (Class<?> current = ConceptDefinitionComponentAccessorR5.class;
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (final Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                final Class<?> fieldType = field.getType();
                if (fieldType.isPrimitive() || fieldType == String.class
                        || IAccessorCache.class.isAssignableFrom(fieldType)) {
                    continue;
                }
                return field;
            }
        }
        return null;
    }

    private static Field findField(final Class<?> type, final String name) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    private static Method findMethod(final Class<?> type, final String name, final Class<?>... parameterTypes) {
        try {
            return type.getMethod(name, parameterTypes);
        } catch (NoSuchMethodException ignored) {
            // continue with the declared methods
        }
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                final Method method = current.getDeclaredMethod(name, parameterTypes);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                // continue
            }
        }
        for (final Class<?> interfaceType : type.getInterfaces()) {
            final Method method = findMethod(interfaceType, name, parameterTypes);
            if (method != null) {
                return method;
            }
        }
        return null;
    }

    private static Object defaultValue(final Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == char.class) {
            return Character.valueOf('\0');
        }
        return null;
    }
}
