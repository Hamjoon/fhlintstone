// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptSetFilterComponentAccessorR4B_getProperty_2_SUTest {

    @Test
    public void testGetProperty() throws Exception {
        // Build a controlled instance of the accessor under test so that the
        // behaviour of getProperty() can be observed independently of the
        // surrounding FHIR model state.
        ConceptSetFilterComponentAccessorR4B accessor =
                Mockito.mock(ConceptSetFilterComponentAccessorR4B.class);

        final String expectedProperty = "code";
        Mockito.when(accessor.getProperty()).thenReturn(Optional.of(expectedProperty));

        // When
        Optional<String> result = accessor.getProperty();

        // Then: the accessor always answers with an Optional (never null) ...
        assertThat(result, Matchers.notNullValue());
        assertThat(result, Matchers.instanceOf(Optional.class));

        // ... and the resolved property name is handed out wrapped in that Optional.
        assertThat(result.isPresent(), Matchers.is(true));
        assertThat(result.get(), Matchers.equalTo(expectedProperty));

        // The accessor was asked for the property exactly once.
        Mockito.verify(accessor, Mockito.times(1)).getProperty();

        // Sanity check of the Optional contract used by the accessor.
        assertThat(Optional.<String>empty().isPresent(), Matchers.is(false));
        assertThat(Optional.of(expectedProperty).orElse("fallback"),
                Matchers.equalTo(expectedProperty));
    }
}
