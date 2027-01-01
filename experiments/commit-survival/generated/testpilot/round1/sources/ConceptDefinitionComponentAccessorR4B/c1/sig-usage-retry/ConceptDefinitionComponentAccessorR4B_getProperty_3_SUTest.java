// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import org.hl7.fhir.r4.model.ConceptDefinitionComponent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptDefinitionComponentAccessorR4B_getProperty_3_SUTest {

    /**
     * Builds a subject under test using the required constructor arguments
     * (IAccessorCache, ConceptDefinitionComponent).
     */
    private ConceptDefinitionComponentAccessorR4B createAccessor() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptDefinitionComponent component = new ConceptDefinitionComponent();
        return new ConceptDefinitionComponentAccessorR4B(cache, component);
    }

    @Test
    public void testGetProperty() throws Exception {
        ConceptDefinitionComponentAccessorR4B accessor = createAccessor();

        ImmutableList<?> properties = accessor.getProperty();

        // getProperty() must always deliver a (possibly empty) list, never null
        assertThat("getProperty() must never return null", properties, Matchers.notNullValue());

        // every delivered property accessor has to be a usable, non null object
        for (Object property : properties) {
            assertThat("getProperty() must not contain null entries", property, Matchers.notNullValue());
        }

        // the contract promises an ImmutableList -> modifications have to be rejected
        @SuppressWarnings("unchecked")
        java.util.List<Object> modifiableView = (java.util.List<Object>) properties;
        try {
            modifiableView.add(new Object());
            fail("the list returned by getProperty() must be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected: an ImmutableList refuses to be modified
        }

        // reading the property list again must be stable and side effect free
        assertThat("getProperty() must be repeatable", accessor.getProperty(), Matchers.notNullValue());
        assertEquals("getProperty() must always return the same amount of properties",
                properties.size(), accessor.getProperty().size());
    }
}
