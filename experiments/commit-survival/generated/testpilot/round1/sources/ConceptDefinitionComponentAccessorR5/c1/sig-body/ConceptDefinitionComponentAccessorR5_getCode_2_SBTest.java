// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ConceptDefinitionComponent;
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
public class ConceptDefinitionComponentAccessorR5_getCode_2_SBTest {

    /**
     * Builds the accessor for the given concept. The constructor lookup is done reflectively so that
     * the test works independently of additional (unused by getCode()) constructor parameters such as
     * an {@link IAccessorCache}.
     */
    private static ConceptDefinitionComponentAccessorR5 newAccessor(ConceptDefinitionComponent concept) throws Exception {
        for (Constructor<?> constructor : ConceptDefinitionComponentAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length > 0 && parameterTypes[0].isAssignableFrom(concept.getClass())) {
                Object[] arguments = new Object[parameterTypes.length];
                arguments[0] = concept;
                constructor.setAccessible(true);
                return (ConceptDefinitionComponentAccessorR5) constructor.newInstance(arguments);
            }
        }
        throw new IllegalStateException("No suitable constructor found for ConceptDefinitionComponentAccessorR5");
    }

    @Test
    public void testGetCode() throws Exception {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        ConceptDefinitionComponentAccessorR5 accessor = newAccessor(concept);

        // no code set -> Optional.empty()
        assertFalse(concept.hasCode());
        Optional<String> emptyResult = accessor.getCode();
        assertNotNull(emptyResult);
        assertFalse("getCode() must return an empty Optional when the concept has no code", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.is(Matchers.<String>empty()));

        // code set -> Optional.of(code)
        String expectedCode = "123456-7";
        concept.setCode(expectedCode);

        assertTrue(concept.hasCode());
        Optional<String> result = accessor.getCode();
        assertNotNull(result);
        assertTrue("getCode() must return a present Optional when the concept has a code", result.isPresent());
        assertEquals(expectedCode, result.get());
        assertThat(result, Matchers.is(Matchers.optional(Optional.of(expectedCode))));
    }
}
