// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.CodeableConcept;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.Invocation;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B
// public ImmutableList<ICanonicalTypeAccessor> getValueSet()
// @Override
//     public ImmutableList<ICanonicalTypeAccessor> getValueSet() {
//         return this.component.getValueSet().stream()
//                 .map(filter -> getCache().getAccessor(filter, ICanonicalTypeAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ConceptSetComponentAccessorR4B_getValueSet_3_SBTest {

    @Test
    public void testGetValueSet() throws Exception {
        // --- given ---------------------------------------------------------
        CodeableConcept firstFilter = new CodeableConcept();
        firstFilter.addCoding()
                .setSystem("http://snomed.info/sct")
                .setCode("373095005");

        CodeableConcept secondFilter = new CodeableConcept();
        secondFilter.addCoding()
                .setSystem("http://www.whocc.no/atc")
                .setCode("N05A");

        final ImmutableList<CodeableConcept> filters = ImmutableList.of(firstFilter, secondFilter);

        // The concrete type of the wrapped component is not reachable from this test
        // (it is not part of org.hl7.fhir.r4b.model), therefore it is resolved via
        // reflection and mocked dynamically.
        Class<?> componentType = findComponentType();

        Answer<Object> componentAnswer = new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                if ("getValueSet".equals(invocation.getMethod().getName())) {
                    return filters;
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };

        Object component = Mockito.mock(componentType, componentAnswer);

        ICanonicalTypeAccessor firstAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor secondAccessor = Mockito.mock(ICanonicalTypeAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(firstFilter, ICanonicalTypeAccessor.class))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondFilter, ICanonicalTypeAccessor.class))
                .thenReturn(secondAccessor);

        ConceptSetComponentAccessorR4B accessor = newAccessor(component, cache);

        // --- when ----------------------------------------------------------
        ImmutableList<ICanonicalTypeAccessor> valueSet = accessor.getValueSet();

        // --- then ----------------------------------------------------------
        assertThat(valueSet, notNullValue());
        assertThat(valueSet, hasSize(2));
        assertThat(valueSet, contains(firstAccessor, secondAccessor));
        assertSame(firstAccessor, valueSet.get(0));
        assertSame(secondAccessor, valueSet.get(1));
        assertThat(valueSet.get(0), sameInstance(firstAccessor));
        assertThat(valueSet.get(1), sameInstance(secondAccessor));

        assertTrue("component.getValueSet() was never called",
                wasInvoked(component, "getValueSet"));
        Mockito.verify(cache).getAccessor(firstFilter, ICanonicalTypeAccessor.class);
        Mockito.verify(cache).getAccessor(secondFilter, ICanonicalTypeAccessor.class);
    }

    /**
     * Resolves the type of the component that is wrapped by the accessor.
     */
    private static Class<?> findComponentType() {
        for (Class<?> type = ConceptSetComponentAccessorR4B.class;
             type != null && type != Object.class;
             type = type.getSuperclass()) {

            for (Constructor<?> constructor : type.getDeclaredConstructors()) {
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                if (parameterTypes.length != 2) {
                    continue;
                }
                Class<?> candidate = IAccessorCache.class.isAssignableFrom(parameterTypes[0])
                        ? parameterTypes[1]
                        : parameterTypes[0];
                if (IAccessorCache.class.isAssignableFrom(candidate)) {
                    continue;
                }
                if (declaresGetValueSet(candidate)) {
                    return candidate;
                }
            }
        }
        throw new IllegalStateException(
                "Unable to determine the component type of ConceptSetComponentAccessorR4B");
    }

    /**
     * Creates the accessor instance without referring to the (unknown) component type.
     */
    private static ConceptSetComponentAccessorR4B newAccessor(Object component, IAccessorCache cache)
            throws Exception {
        for (Class<?> type = ConceptSetComponentAccessorR4B.class;
             type != null && type != Object.class;
             type = type.getSuperclass()) {

            for (Constructor<?> constructor : type.getDeclaredConstructors()) {
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                if (parameterTypes.length != 2) {
                    continue;
                }
                Object[] arguments;
                if (IAccessorCache.class.isAssignableFrom(parameterTypes[0])
                        && parameterTypes[1].isInstance(component)) {
                    arguments = new Object[]{cache, component};
                } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[1])
                        && parameterTypes[0].isInstance(component)) {
                    arguments = new Object[]{component, cache};
                } else {
                    continue;
                }
                constructor.setAccessible(true);
                return (ConceptSetComponentAccessorR4B) constructor.newInstance(arguments);
            }
        }
        throw new IllegalStateException(
                "Unable to instantiate ConceptSetComponentAccessorR4B");
    }

    private static boolean declaresGetValueSet(Class<?> type) {
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if ("getValueSet".equals(method.getName())) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean wasInvoked(Object mock, String methodName) {
        for (Invocation invocation : Mockito.mockingDetails(mock).getInvocations()) {
            if (invocation.getMethod().getName().equals(methodName)) {
                return true;
            }
        }
        return false;
    }
}
