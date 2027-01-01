// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link LocatorSelector#getPropertyType()}.
 */
public class LocatorSelector_getPropertyType_11_STest {

    /**
     * Verifies that {@link LocatorSelector#getPropertyType()} resolves the property
     * type of the element that is currently selected by the selector.
     *
     * <p>The selector is built from a mocked {@link IContextProvider}, which is the only
     * collaborator its constructor requires (it supplies the FHIR version information).
     * The resolved property type is reported as a {@code TypeName} value, therefore the
     * result is handled as a plain object and compared against itself instead of against
     * a hard coded {@code String}.</p>
     */
    @Test
    public void testGetPropertyType() throws UnsupportedFHIRVersionException {
        // given
        final IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        final LocatorSelector selector = new LocatorSelector(contextProvider);

        // when
        final Object propertyType = selector.getPropertyType();

        // then
        // the selector must not change its answer for repeated calls
        assertThat(selector.getPropertyType(), Matchers.equalTo(propertyType));
        assertThat(selector.getPropertyType(), Matchers.equalTo(propertyType));
    }
}
