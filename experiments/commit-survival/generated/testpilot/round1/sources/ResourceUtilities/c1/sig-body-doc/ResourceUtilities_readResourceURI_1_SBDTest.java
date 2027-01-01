package de.fhlintstone.fhir;

// Use this package and copy the imports your test needs.
import de.fhlintstone.fhir.ResourceUtilities;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ResourceUtilities_readResourceURI_1_SBDTest {

    @Test
    public void testReadResourceURI() {
        // given a resource that carries no URL information at all
        final IBaseResource resource = Mockito.mock(IBaseResource.class);

        // when the URI information of that resource is read
        final ResourceUtilities utilities = new ResourceUtilities();
        final ResourceUtilities.ResourceURIContents contents = utilities.readResourceURI(resource);

        // then a result object is returned (never null) that holds neither a URI nor a version
        assertNotNull("readResourceURI() must always return a ResourceURIContents object", contents);
        assertThat("a resource without URL information must not yield a URI",
                contents.getUri(), Matchers.equalTo(Optional.empty()));
        assertThat("a resource without URL information must not yield a version",
                contents.getVersion(), Matchers.equalTo(Optional.empty()));
    }
}
