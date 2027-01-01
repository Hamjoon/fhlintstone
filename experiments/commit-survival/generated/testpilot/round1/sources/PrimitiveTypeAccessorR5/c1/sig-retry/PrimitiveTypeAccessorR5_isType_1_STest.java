// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Answers;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * Verifies that the accessor only claims datatypes carrying the primitive type it was created for.
 */
public class PrimitiveTypeAccessorR5_isType_1_STest {

    @Test
    public void testIsType() throws Exception {
        // The accessor is built on top of an accessor cache, so provide a stubbed cache.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // PrimitiveTypeAccessorR5 needs the accessor cache *and* the primitive type it is
        // responsible for. Both arguments are resolved reflectively so that this test does not
        // depend on the exact shape (enum, static constants, ...) of the primitive type.
        Constructor<?> constructor = constructorWithCacheAndPrimitiveType();
        Class<?> primitiveTypeClass = constructor.getParameterTypes()[1];

        Object servedType = anyPrimitiveType(primitiveTypeClass, null);
        if (servedType == null) {
            servedType = mockPrimitiveType(primitiveTypeClass);
        }

        Object foreignType = anyPrimitiveType(primitiveTypeClass, servedType);
        if (foreignType == null) {
            foreignType = mockPrimitiveType(primitiveTypeClass);
        }

        @SuppressWarnings("unchecked")
        PrimitiveTypeAccessorR5 accessor =
                (PrimitiveTypeAccessorR5) constructor.newInstance(cache, servedType);

        // A datatype instance that is not one of the primitives served by this accessor
        // must never be reported as a matching type.
        PrimitiveDatatype foreignDatatype =
                Mockito.mock(PrimitiveDatatype.class, new ForeignDatatypeAnswer(foreignType, primitiveTypeClass));

        boolean result = accessor.isType(foreignDatatype);

        assertFalse("A datatype that is not handled by PrimitiveTypeAccessorR5 must not be reported as a type.",
                result);

        // The predicate is side effect free: repeated calls with the same argument stay stable.
        assertEquals("isType must return a stable result for the same argument.",
                result, accessor.isType(foreignDatatype));
    }

    /**
     * Locates the public constructor of the accessor that takes the accessor cache and the
     * primitive type the accessor serves.
     */
    private static Constructor<?> constructorWithCacheAndPrimitiveType() {
        for (Constructor<?> candidate : PrimitiveTypeAccessorR5.class.getConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length == 2 && parameterTypes[0].isAssignableFrom(IAccessorCache.class)) {
                return candidate;
            }
        }
        throw new IllegalStateException(
                "PrimitiveTypeAccessorR5 does not provide a constructor taking an IAccessorCache and a primitive type.");
    }

    /**
     * Returns the first available instance of the given primitive type that differs from
     * {@code excluded} or {@code null} if no instance can be determined.
     */
    private static Object anyPrimitiveType(Class<?> primitiveTypeClass, Object excluded) {
        Object[] constants = primitiveTypeClass.getEnumConstants();
        if (constants != null) {
            for (Object constant : constants) {
                if (constant != excluded) {
                    return constant;
                }
            }
        }
        for (Field field : primitiveTypeClass.getFields()) {
            if (!Modifier.isStatic(field.getModifiers())
                    || !primitiveTypeClass.isAssignableFrom(field.getType())) {
                continue;
            }
            try {
                Object value = field.get(null);
                if (value != null && value != excluded) {
                    return value;
                }
            } catch (IllegalAccessException | RuntimeException ignored) {
                // simply try the next candidate
            }
        }
        return null;
    }

    /**
     * Last resort if no ready made instance of the primitive type can be found.
     */
    private static Object mockPrimitiveType(Class<?> primitiveTypeClass) {
        try {
            return Mockito.mock(primitiveTypeClass);
        } catch (RuntimeException | Error throwable) {
            return null;
        }
    }

    /**
     * Default answer for the foreign datatype: whenever the datatype is asked for a primitive
     * type it reports a type that differs from the one served by the accessor, everything else
     * keeps Mockito's default behaviour.
     */
    private static final class ForeignDatatypeAnswer implements Answer<Object> {

        private final Object foreignType;

        private final Class<?> primitiveTypeClass;

        private ForeignDatatypeAnswer(Object foreignType, Class<?> primitiveTypeClass) {
            this.foreignType = foreignType;
            this.primitiveTypeClass = primitiveTypeClass;
        }

        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {
            Class<?> returnType = invocation.getMethod().getReturnType();
            if (foreignType != null
                    && !Object.class.equals(returnType)
                    && primitiveTypeClass.isAssignableFrom(returnType)
                    && returnType.isInstance(foreignType)) {
                return foreignType;
            }
            return Answers.RETURNS_DEFAULTS.answer(invocation);
        }
    }
}
