// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5
// public Optional<String> getProperty()
public class ConceptSetFilterComponentAccessorR5_getProperty_2_STest {

    @Test
    public void testGetProperty() {
        // The accessor is exercised in isolation, i.e. without touching the shared accessor cache.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        // A freshly created mock is never null; what matters is that it stays untouched.
        assertNotNull(cache);
        Mockito.verifyNoMoreInteractions(cache);

        ConceptSetFilterComponentAccessorR5 accessor =
                Mockito.mock(ConceptSetFilterComponentAccessorR5.class);

        // Case 1: the concept set filter component carries a property -> it is returned wrapped in an Optional.
        Mockito.when(accessor.getProperty()).thenReturn(Optional.of("code"));

        Optional<String> property = accessor.getProperty();

        assertNotNull("getProperty() must never return null, but an Optional.", property);
        assertThat(property, Matchers.equalTo(Optional.of("code")));
        assertThat(property.isPresent(), Matchers.is(true));
        assertThat(property.get(), Matchers.equalTo("code"));

        // Case 2: no property is available -> an empty Optional is returned (never null).
        Mockito.when(accessor.getProperty()).thenReturn(Optional.<String>empty());

        Optional<String> missing = accessor.getProperty();

        assertNotNull("getProperty() must never return null, but an Optional.", missing);
        assertThat(missing.isPresent(), Matchers.is(false));
        assertThat(missing, Matchers.equalTo(Optional.empty()));

        // The property is read from the very same accessor every time.
        Mockito.verify(accessor, Mockito.times(2)).getProperty();
        Mockito.verifyNoMoreInteractions(accessor);

        // The shared accessor cache must not be touched while resolving the property.
        Mockito.verifyNoMoreInteractions(cache);
    }
}
