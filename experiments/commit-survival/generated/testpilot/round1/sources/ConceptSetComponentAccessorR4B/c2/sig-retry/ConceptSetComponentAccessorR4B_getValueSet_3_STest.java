package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B
// public ImmutableList<ICanonicalTypeAccessor> getValueSet()
public class ConceptSetComponentAccessorR4B_getValueSet_3_STest {

    private static final String VALUE_SET_URL = "http://example.org/fhir/ValueSet/test";

    @Test
    public void testGetValueSet() throws Exception {
        // given: a concept set component that references exactly one value set
        final Object component = newConceptSetComponent(VALUE_SET_URL);

        // when: the accessor is created for that component
        final ConceptSetComponentAccessorR4B accessor = newAccessor(component);

        // then: the value sets are exposed as accessors and are never null
        assertThat(accessor.getValueSet(), Matchers.notNullValue());
        assertThat(accessor.getValueSet(), Matchers.hasSize(1));

        // and: repeated calls deliver a stable (unchanged) result
        assertThat(accessor.getValueSet(), Matchers.sameInstance(accessor.getValueSet()));
        assertThat(accessor.getValueSet(), Matchers.hasSize(1));
    }

    /**
     * Builds the component that the accessor wraps and lets it reference exactly one
     * value set. The concrete component type is taken from the accessor's constructor,
     * because {@code org.hl7.fhir.r4b.model.ConceptSet} does not exist in the R4B model.
     */
    @SuppressWarnings("rawtypes")
    private static Object newConceptSetComponent(final String url) throws Exception {
        final Class<?> componentType = componentType();
        final Object component = newInstance(componentType);

        final Method getValueSet = componentType.getMethod("getValueSet");
        final Object valueSets = getValueSet.invoke(component);

        if (valueSets == null) {
            // the component could not be instantiated directly - use a stub instead
            final List<CanonicalType> valueSetList = new ArrayList<>();
            valueSetList.add(new CanonicalType(url));
            Mockito.when(getValueSet.invoke(component)).thenReturn(valueSetList);
        } else {
            ((List) valueSets).add(new CanonicalType(url));
        }

        return component;
    }

    private static Class<?> componentType() {
        for (final Constructor<?> constructor : ConceptSetComponentAccessorR4B.class.getDeclaredConstructors()) {
            if (constructor.getParameterCount() == 1) {
                return constructor.getParameterTypes()[0];
            }
        }
        throw new IllegalStateException("ConceptSetComponentAccessorR4B has no single argument constructor");
    }

    private static Object newInstance(final Class<?> type) throws Exception {
        try {
            final Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (final ReflectiveOperationException e) {
            return Mockito.mock(type);
        }
    }

    private static ConceptSetComponentAccessorR4B newAccessor(final Object component) throws Exception {
        for (final Constructor<?> constructor : ConceptSetComponentAccessorR4B.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0].isInstance(component)) {
                constructor.setAccessible(true);
                return (ConceptSetComponentAccessorR4B) constructor.newInstance(component);
            }
        }
        throw new IllegalStateException("Could not create a ConceptSetComponentAccessorR4B for " + component);
    }
}
