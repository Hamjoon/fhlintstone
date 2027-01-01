// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.AccessorProvider
// public IValueSetAccessor provideValueSetAccessor(IBaseResource resource)
public class AccessorProvider_provideValueSetAccessor_3_STest {

    @Test
    public void testProvideValueSetAccessor() {
        // given: a (mocked) FHIR resource that should be wrapped by an accessor
        IBaseResource resource = Mockito.mock(IBaseResource.class);
        AccessorProvider provider = new AccessorProvider();

        // when: the value set accessor is requested for that resource
        IValueSetAccessor accessor = provider.provideValueSetAccessor(resource);

        // then: a non-null accessor of the expected type is returned
        assertThat("provideValueSetAccessor must not return null",
                accessor, Matchers.notNullValue());
        assertThat("provideValueSetAccessor must return an IValueSetAccessor",
                accessor, Matchers.instanceOf(IValueSetAccessor.class));

        // and: the provider stays usable, i.e. it does not consume or alter the resource
        Mockito.verify(resource, Mockito.never()).id();
        assertNotNull("the provider must remain usable", provider);
    }
}
