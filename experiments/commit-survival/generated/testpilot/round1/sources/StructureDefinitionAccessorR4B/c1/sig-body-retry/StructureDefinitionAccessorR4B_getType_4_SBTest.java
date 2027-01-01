package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Optional;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public Optional<String> getType()
public class StructureDefinitionAccessorR4B_getType_4_SBTest {

    /**
     * Builds a {@link StructureDefinitionAccessorR4B}.
     * <p>
     * The accessor's constructor expects an {@code IAccessorCache} together with an
     * {@code org.hl7.fhir.r4b.model.StructureDefinition}. Since the cache type is not part of
     * the public API contract under test, it is resolved reflectively and a harmless stub
     * instance is supplied, so that the test only depends on the accessor itself.
     */
    private static StructureDefinitionAccessorR4B newAccessor(
            org.hl7.fhir.r4b.model.StructureDefinition structureDefinition) {
        assertNotNull("StructureDefinition must not be null", structureDefinition);

        for (Constructor<?> constructor : StructureDefinitionAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length != 2) {
                continue;
            }
            if (!parameterTypes[1].isAssignableFrom(structureDefinition.getClass())) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                Object cache = createStub(parameterTypes[0]);
                return (StructureDefinitionAccessorR4B) constructor.newInstance(cache, structureDefinition);
            } catch (ReflectiveOperationException e) {
                throw new AssertionError("Unable to instantiate StructureDefinitionAccessorR4B", e);
            }
        }
        throw new AssertionError("No suitable constructor found for StructureDefinitionAccessorR4B");
    }

    private static Object createStub(Class<?> type) {
        if (type == null || type.equals(Object.class)) {
            return null;
        }
        if (type.isInterface()) {
            InvocationHandler handler = new InvocationHandler() {
                @Override
                public Object invoke(Object proxy, Method method, Object[] args) {
                    return defaultValue(method.getReturnType());
                }
            };
            return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] { type }, handler);
        }
        try {
            Constructor<?> noArg = type.getDeclaredConstructor();
            noArg.setAccessible(true);
            return noArg.newInstance();
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    private static Object defaultValue(Class<?> returnType) {
        if (returnType == null || !returnType.isPrimitive()) {
            if (returnType != null && Optional.class.isAssignableFrom(returnType)) {
                return Optional.empty();
            }
            return null;
        }
        if (returnType.equals(boolean.class)) {
            return Boolean.FALSE;
        }
        if (returnType.equals(byte.class)) {
            return (byte) 0;
        }
        if (returnType.equals(short.class)) {
            return (short) 0;
        }
        if (returnType.equals(int.class)) {
            return Integer.valueOf(0);
        }
        if (returnType.equals(long.class)) {
            return Long.valueOf(0L);
        }
        if (returnType.equals(float.class)) {
            return Float.valueOf(0f);
        }
        if (returnType.equals(double.class)) {
            return Double.valueOf(0d);
        }
        if (returnType.equals(char.class)) {
            return Character.valueOf('\0');
        }
        return null;
    }

    @Test
    public void testGetType() {
        // --- case 1: the wrapped StructureDefinition carries a type ---------------
        org.hl7.fhir.r4b.model.StructureDefinition structureDefinition =
                new org.hl7.fhir.r4b.model.StructureDefinition();
        structureDefinition.setType("Patient");
        assertTrue(structureDefinition.hasType());

        StructureDefinitionAccessorR4B accessor = newAccessor(structureDefinition);

        Optional<String> type = accessor.getType();

        assertTrue("getType() must return a present Optional when a type exists",
                type.isPresent());
        assertEquals("Patient", type.get());
        assertThat(type, Matchers.equalTo(Optional.of("Patient")));

        // --- case 2: the wrapped StructureDefinition has no type ------------------
        org.hl7.fhir.r4b.model.StructureDefinition withoutType =
                new org.hl7.fhir.r4b.model.StructureDefinition();
        assertFalse(withoutType.hasType());

        StructureDefinitionAccessorR4B emptyAccessor = newAccessor(withoutType);

        Optional<String> emptyType = emptyAccessor.getType();

        assertFalse("getType() must return an empty Optional when no type exists",
                emptyType.isPresent());
        assertThat(emptyType, Matchers.equalTo(Optional.<String>empty()));
        assertEquals(Optional.empty(), emptyType);
    }
}
