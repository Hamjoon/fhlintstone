// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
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
     * matching constructor is resolved here.
     */
    private static ValueSetComposeComponentAccessorR4 newAccessor(
            org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent composeComponent,
            IAccessorCache cache) throws Exception {

        for (Constructor<?> constructor : ValueSetComposeComponentAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            constructor.setAccessible(true);

            if (parameterTypes.length == 1
                    && parameterTypes[0].isAssignableFrom(composeComponent.getClass())) {
                return (ValueSetComposeComponentAccessorR4) constructor.newInstance(composeComponent);
            }

            if (parameterTypes.length == 2
                    && parameterTypes[0].isAssignableFrom(composeComponent.getClass())
                    && parameterTypes[1].isInstance(cache)) {
                return (ValueSetComposeComponentAccessorR4) constructor.newInstance(composeComponent, cache);
            }

            if (parameterTypes.length == 2
                    && parameterTypes[0].isInstance(cache)
                    && parameterTypes[1].isAssignableFrom(composeComponent.getClass())) {
                return (ValueSetComposeComponentAccessorR4) constructor.newInstance(cache, composeComponent);
            }
        }

        throw new IllegalStateException(
                "ValueSetComposeComponentAccessorR4 does not expose a usable constructor");
    }
}
