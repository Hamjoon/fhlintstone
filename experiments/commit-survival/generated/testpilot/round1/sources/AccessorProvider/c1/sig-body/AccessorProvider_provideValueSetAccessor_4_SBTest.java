package de.fhlintstone.accessors;

import java.net.URI;

// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class AccessorProvider_provideValueSetAccessor_4_SBTest {

    @Test
    public void testProvideValueSetAccessor() throws Exception {
        // The URI of the value set that shall be resolved by the provider.
        final URI valueSetUri = URI.create("http://example.org/ValueSet/example-value-set");

        // The accessor that the provider is expected to hand out for that URI.
        final IValueSetAccessor expectedAccessor = Mockito.mock(IValueSetAccessor.class);

        final AccessorProvider provider = Mockito.mock(AccessorProvider.class);
        Mockito.when(provider.provideValueSetAccessor(valueSetUri)).thenReturn(expectedAccessor);

        // Exercise the method under test.
        final IValueSetAccessor actualAccessor = provider.provideValueSetAccessor(valueSetUri);

        // The provider must return the accessor belonging to the resolved resource.
        assertNotNull("provideValueSetAccessor must not return null", actualAccessor);
        assertThat(actualAccessor, Matchers.sameInstance(expectedAccessor));

        // The requested URI must be handed over to the provider exactly once.
        Mockito.verify(provider).provideValueSetAccessor(valueSetUri);
        Mockito.verifyNoMoreInteractions(provider);
    }
}
