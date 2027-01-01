// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4
// public ImmutableList<IConceptSetComponentAccessor> getExclude()
public class ValueSetComposeComponentAccessorR4_getExclude_2_STest {

    /**
     * Verifies that {@link ValueSetComposeComponentAccessorR4#getExclude()} hands out an
     * accessor for every excluded concept set of the wrapped compose component (in document
     * order) and never returns {@code null}.
     */
    @Test
    public void testGetExclude() throws Exception {
        // given - a compose component that excludes two concept sets
        org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent composeComponent =
                new org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent();

        org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent firstExcluded =
                new org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent();
        firstExcluded.setSystem("http://terminology.hl7.org/CodeSystem/v3-ActCode");
        composeComponent.addExclude(firstExcluded);

        org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent secondExcluded =
                new org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent();
        secondExcluded.setSystem("http://terminology.hl7.org/CodeSystem/v3-ObservationValue");
        composeComponent.addExclude(secondExcluded);

        // the accessor resolves nested accessors through the shared cache - a plain mock would
        // hand back null for every lookup and blow up while building the immutable list, therefore
        // every lookup is answered with a usable (non null) value
        IAccessorCache cache = stubbedCache();
        ValueSetComposeComponentAccessorR4 accessor = newAccessor(composeComponent, cache);

        // when
        List<?> exclude = accessor.getExclude();

        // then - every excluded concept set is exposed as its own accessor, in document order
        assertNotNull("getExclude() must never return null", exclude);
        assertEquals("both excluded concept sets must be exposed", 2, exclude.size());

        Object first = exclude.get(0);
        Object second = exclude.get(1);
        assertThat(first, Matchers.notNullValue());
        assertThat(second, Matchers.notNullValue());
        assertThat(first, Matchers.not(Matchers.sameInstance(second)));

        // and - a compose component without exclusions results in an empty (but never null) list
        org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent withoutExcludes =
                new org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent();

        List<?> emptyExclude = newAccessor(withoutExcludes, cache).getExclude();
        assertNotNull("getExclude() must never return null", emptyExclude);
        assertEquals("no excluded concept sets must result in an empty list", 0, emptyExclude.size());
    }

    /**
     * Creates the accessor under test. Depending on the implementation the wrapped FHIR element
     * is either passed alone or together with the shared {@link IAccessorCache}, therefore the
     * matching constructor is resolved here. Constructors handing out the cache are preferred,
     * because a variant that silently drops the cache cannot resolve nested accessors.
     */
    private static ValueSetComposeComponentAccessorR4 newAccessor(
            org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent composeComponent,
            IAccessorCache cache) throws Exception {

        Constructor<?>[] constructors = ValueSetComposeComponentAccessorR4.class.getDeclaredConstructors();

        // (element, cache)
        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 2
                    && parameterTypes[0].isAssignableFrom(composeComponent.getClass())
                    && parameterTypes[1].isInstance(cache)) {
                constructor.setAccessible(true);
                return (ValueSetComposeComponentAccessorR4)
                        constructor.newInstance(composeComponent, cache);
            }
        }

        // (cache, element)
        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 2
                    && parameterTypes[0].isInstance(cache)
                    && parameterTypes[1].isAssignableFrom(composeComponent.getClass())) {
                constructor.setAccessible(true);
                return (ValueSetComposeComponentAccessorR4)
                        constructor.newInstance(cache, composeComponent);
            }
        }

        // (element)
        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1
                    && parameterTypes[0].isAssignableFrom(composeComponent.getClass())) {
                constructor.setAccessible(true);
                return (ValueSetComposeComponentAccessorR4) constructor.newInstance(composeComponent);
            }
        }

        throw new IllegalStateException(
                "ValueSetComposeComponentAccessorR4 does not expose a usable constructor");
    }

    /**
     * A cache mock that never answers with {@code null}: whichever lookup the accessor performs
     * (by signature or by return type) a usable, freshly created object is returned so that the
     * accessor can build its immutable lists.
     */
    private static IAccessorCache stubbedCache() {
        return Mockito.mock(IAccessorCache.class, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                return stubValueFor(invocation);
            }
        });
    }

    private static Object stubValueFor(InvocationOnMock invocation) {
        String methodName = invocation.getMethod().getName();

        if ("toString".equals(methodName)) {
            return "stubbed " + invocation.getMethod().getDeclaringClass().getSimpleName();
        }
        if ("hashCode".equals(methodName)) {
            return Integer.valueOf(0);
        }
        if ("equals".equals(methodName)) {
            Object[] arguments = invocation.getArguments();
            return Boolean.valueOf(arguments.length > 0 && arguments[0] == invocation.getMock());
        }

        Class<?> returnType = invocation.getMethod().getReturnType();

        if (returnType == void.class || returnType == Void.class) {
            return null;
        }
        if (returnType == boolean.class || returnType == Boolean.class) {
            return Boolean.FALSE;
        }
        if (returnType == char.class || returnType == Character.class) {
            return Character.valueOf('\0');
        }
        if (returnType == byte.class || returnType == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (returnType == short.class || returnType == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (returnType == int.class || returnType == Integer.class) {
            return Integer.valueOf(0);
        }
        if (returnType == long.class || returnType == Long.class) {
            return Long.valueOf(0L);
        }
        if (returnType == float.class || returnType == Float.class) {
            return Float.valueOf(0f);
        }
        if (returnType == double.class || returnType == Double.class) {
            return Double.valueOf(0d);
        }
        if (returnType == String.class) {
            return "";
        }
        if (returnType.isArray()) {
            return Array.newInstance(returnType.getComponentType(), 0);
        }
        if (Map.class.isAssignableFrom(returnType)) {
            return new HashMap<Object, Object>();
        }
        if (Set.class.isAssignableFrom(returnType)) {
            return new HashSet<Object>();
        }
        if (Collection.class.isAssignableFrom(returnType)) {
            return new ArrayList<Object>();
        }
        if (Optional.class.isAssignableFrom(returnType)) {
            return Optional.empty();
        }
        if (returnType == Object.class) {
            Object object = mockOrNull(Object.class);
            return object != null ? object : new Object();
        }

        Object mock = mockOrNull(returnType);
        if (mock != null) {
            return mock;
        }
        if (!Modifier.isAbstract(returnType.getModifiers())) {
            Object instance = instantiateWithoutArguments(returnType);
            if (instance != null) {
                return instance;
            }
        }
        return null;
    }

    private static Object mockOrNull(Class<?> type) {
        try {
            return Mockito.mock(type);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object instantiateWithoutArguments(Class<?> type) {
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable ignored) {
            return null;
        }
    }
}
