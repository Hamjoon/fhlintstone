// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4B;
import java.util.List;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4B
// public ImmutableList<IConceptSetComponentAccessor> getInclude()
public class ValueSetComposeComponentAccessorR4B_getInclude_1_STest {

    @Test
    public void testGetInclude() {
        // Arrange: build the wrapped FHIR R4B compose component and a mocked accessor cache
        ValueSet.ValueSetComposeComponent composeComponent = new ValueSet.ValueSetComposeComponent();
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // Act: create the accessor under test and read the included concept sets
        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(composeComponent, accessorCache);
        List<?> include = accessor.getInclude();

        // Assert: the include list is always provided (never null) and reflects the
        // (empty) set of included concept sets of the wrapped component
        assertThat(include, Matchers.notNullValue());
        assertThat(include, Matchers.<Object>empty());
    }
}
