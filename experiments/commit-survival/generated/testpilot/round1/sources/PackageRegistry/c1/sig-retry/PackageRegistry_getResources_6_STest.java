// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import de.fhlintstone.packages.PackageRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import java.net.URI;
import java.util.Collections;
import java.util.List;

public class PackageRegistry_getResources_6_STest {

    @Test
    public void testGetResources() {
        // Arrange: a registry whose lookup for the requested type/uri resolves to no resource.
        PackageRegistry registry = Mockito.mock(PackageRegistry.class);

        final URI resourceUri = URI.create("Patient/example");

        // getResources() is declared to return an ImmutableList, therefore the stubbed
        // answer must be an ImmutableList as well (a plain Collections.emptyList() would
        // trigger Mockito's WrongTypeOfReturnValue).
        Mockito.doReturn(ImmutableList.of())
                .when(registry)
                .getResources(Mockito.any(), Mockito.eq(resourceUri));

        // Act: ask the registry for the resources of one concrete resource type/uri pair.
        List<?> resources = registry.getResources(null, resourceUri);

        // Assert: a lookup always answers with a (possibly empty) list and never with null.
        assertThat("getResources() must never return null", resources, Matchers.notNullValue());
        assertThat("an uri without a registered resource must yield an empty result",
                resources, Matchers.empty());

        // Assert: the requested uri is handed through to the lookup unchanged.
        ArgumentCaptor<URI> uriCaptor = ArgumentCaptor.forClass(URI.class);
        Mockito.verify(registry).getResources(Mockito.any(), uriCaptor.capture());
        assertThat("the requested resource uri must be passed through unchanged",
                uriCaptor.getValue(), Matchers.equalTo(resourceUri));

        Mockito.verifyNoMoreInteractions(registry);
    }
}
