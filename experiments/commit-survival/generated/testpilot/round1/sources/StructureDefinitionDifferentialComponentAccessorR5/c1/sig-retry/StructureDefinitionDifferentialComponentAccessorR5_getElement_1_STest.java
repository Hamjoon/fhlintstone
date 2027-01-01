// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;

import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StructureDefinition;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;

import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;

// de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR5
// public ImmutableList<IElementDefinitionAccessor> getElement()
public class StructureDefinitionDifferentialComponentAccessorR5_getElement_1_STest {

    @Test
    public void testGetElement() {
        // The accessor cache is only used to hand out child accessors. A plain mock would
        // return null for those lookups, which makes the immutable list builder blow up with
        // a NullPointerException, therefore every lookup is answered with a usable instance.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class,
                StructureDefinitionDifferentialComponentAccessorR5_getElement_1_STest::childLookupAnswer);

        // Build a differential component that carries two element definitions.
        StructureDefinition.StructureDefinitionDifferentialComponent component =
                new StructureDefinition.StructureDefinitionDifferentialComponent();
        component.addElement(new ElementDefinition("ele-1"));
        component.addElement(new ElementDefinition("ele-2"));

        StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, component);

        // getElement() must never return null ...
        assertThat(accessor.getElement(), Matchers.notNullValue());

        // ... and it must expose every element definition of the wrapped component.
        assertEquals(2, accessor.getElement().size());
    }

    /**
     * Answers any cache lookup with an instance of the (possibly generic) return type so that
     * {@code getElement()} always receives a non-null child accessor.
     */
    private static Object childLookupAnswer(InvocationOnMock invocation) throws Throwable {
        Method method = invocation.getMethod();

        // Never interfere with the usual Object contract.
        if (method.getDeclaringClass() == Object.class) {
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        }

        Class<?> returnType = resolveReturnType(method);

        if (returnType == null || returnType.isPrimitive() || returnType == Void.TYPE) {
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        }

        try {
            return Mockito.mock(returnType);
        } catch (Throwable t) {
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        }
    }

    private static Class<?> resolveReturnType(Method method) {
        Type genericReturnType = method.getGenericReturnType();

        // Generic lookups (e.g. "<T> T getAccessor(...)") erase to Object; use the first
        // meaningful upper bound instead so the returned instance can be cast safely.
        if (genericReturnType instanceof TypeVariable) {
            Type[] bounds = ((TypeVariable<?>) genericReturnType).getBounds();
            for (Type bound : bounds) {
                Class<?> candidate = toRawClass(bound);
                if (candidate != null && candidate != Object.class) {
                    return candidate;
                }
            }
        }

        return toRawClass(genericReturnType);
    }

    private static Class<?> toRawClass(Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof java.lang.reflect.ParameterizedType) {
            Type raw = ((java.lang.reflect.ParameterizedType) type).getRawType();
            return toRawClass(raw);
        }
        return null;
    }
}
