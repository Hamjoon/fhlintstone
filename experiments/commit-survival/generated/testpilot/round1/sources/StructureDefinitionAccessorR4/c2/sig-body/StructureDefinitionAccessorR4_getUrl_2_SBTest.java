// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public Optional<String> getUrl()
// @Override
//     public Optional<String> getUrl() {
//         if (this.structureDefinition.hasUrl()) {
//             return Optional.of(this.structureDefinition.getUrl());
//         } else {
//             return Optional.empty();
//         }
//     }
public class StructureDefinitionAccessorR4_getUrl_2_SBTest {

    private static final String EXPECTED_URL = "http://hl7.org/fhir/StructureDefinition/patient";

    @Test
    public void testGetUrl() throws Exception {
        // given: a StructureDefinition that carries a url
        final StructureDefinition withUrl = new StructureDefinition();
        withUrl.setUrl(EXPECTED_URL);
        assertTrue(withUrl.hasUrl());

        final StructureDefinitionAccessorR4 accessor = newAccessor(withUrl);

        // when / then: the url is wrapped into an Optional
        assertNotNull(accessor.getUrl());
        assertTrue(accessor.getUrl().isPresent());
        assertEquals(EXPECTED_URL, accessor.getUrl().get());
        assertThat(accessor.getUrl(), Matchers.is(Matchers.equalTo(Optional.of(EXPECTED_URL))));

        // and: a StructureDefinition without a url results in an empty Optional
        final StructureDefinition withoutUrl = new StructureDefinition();
        assertFalse(withoutUrl.hasUrl());

        final StructureDefinitionAccessorR4 emptyAccessor = newAccessor(withoutUrl);

        assertNotNull(emptyAccessor.getUrl());
        assertFalse(emptyAccessor.getUrl().isPresent());
        assertThat(emptyAccessor.getUrl(), Matchers.is(Matchers.equalTo(Optional.<String>empty())));
        assertEquals(Optional.empty(), emptyAccessor.getUrl());
    }

    /**
     * Creates the accessor for the given StructureDefinition, filling any additional
     * constructor parameters (e.g. an {@link IAccessorCache}) with a mock.
     */
    private static StructureDefinitionAccessorR4 newAccessor(final StructureDefinition structureDefinition) throws Exception {
        for (final Constructor<?> constructor : StructureDefinitionAccessorR4.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isAssignableFrom(StructureDefinition.class)) {
                    arguments[i] = structureDefinition;
                } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = Mockito.mock(IAccessorCache.class);
                } else {
                    usable = false;
                    break;
                }
            }

            if (usable) {
                constructor.setAccessible(true);
                return (StructureDefinitionAccessorR4) constructor.newInstance(arguments);
            }
        }
        throw new IllegalStateException("Could not instantiate " + StructureDefinitionAccessorR4.class.getName());
    }
}
