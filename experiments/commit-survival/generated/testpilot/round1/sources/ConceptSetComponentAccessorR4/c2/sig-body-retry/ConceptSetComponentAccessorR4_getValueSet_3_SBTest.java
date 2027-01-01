package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.List;

import org.hl7.fhir.r4.model.CanonicalType;

import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

/**
 * Tests {@code ConceptSetComponentAccessorR4#getValueSet()}.
 *
 * <p>The wrapped component type is not available as
 * {@code org.hl7.fhir.r4.model.ConceptSetComponent} (that symbol does not exist in the
 * R4 model package), therefore the component type is resolved from the constructor
 * signature of the accessor instead of being referenced by name.</p>
 */
public class ConceptSetComponentAccessorR4_getValueSet_3_SBTest {

    @Test
    public void testGetValueSet() throws Exception {
        // given: a component that carries two canonical value set references
        final List<CanonicalType> valueSets = Arrays.asList(
                new CanonicalType("http://example.com/fhir/ValueSet/lab-codes"),
                new CanonicalType("http://example.com/fhir/ValueSet/additional-codes"));

        Object component = Mockito.mock(componentClass(), componentAnswer(valueSets));

        // the cache hands out a (mocked) accessor for every requested type
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.any()))
                .thenAnswer(invocation -> Mockito.mock((Class<?>) invocation.getArgument(1)));

        ConceptSetComponentAccessorR4 accessor = newAccessor(component, cache);

        // when
        List<?> valueSet = accessor.getValueSet();

        // then: every canonical type of the component is mapped to an accessor
        assertThat(valueSet, notNullValue());
        assertNotNull(valueSet);
        assertEquals(2, valueSet.size());
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.any());
    }

    /**
     * A stand in for the component: it reports the two canonical value set references
     * and falls back to the normal default answers for everything else.
     */
    private static Answer<Object> componentAnswer(final List<CanonicalType> valueSets) {
        return invocation -> {
            if ("getValueSet".equals(invocation.getMethod().getName())) {
                return valueSets;
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        };
    }

    /**
     * The type of the wrapped component, taken from the accessor's constructor.
     */
    private static Class<?> componentClass() {
        return accessorConstructor().getParameterTypes()[0];
    }

    private static ConceptSetComponentAccessorR4 newAccessor(Object component, IAccessorCache cache)
            throws Exception {
        Constructor<?> constructor = accessorConstructor();
        constructor.setAccessible(true);
        return (ConceptSetComponentAccessorR4) constructor.newInstance(component, cache);
    }

    private static Constructor<?> accessorConstructor() {
        for (Constructor<?> constructor : ConceptSetComponentAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 2 && IAccessorCache.class.isAssignableFrom(parameterTypes[1])) {
                return constructor;
            }
        }
        throw new IllegalStateException(
                "ConceptSetComponentAccessorR4 provides no (component, cache) constructor");
    }
}
