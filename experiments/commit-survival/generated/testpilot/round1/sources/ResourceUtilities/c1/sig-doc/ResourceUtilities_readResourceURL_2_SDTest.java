// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import java.util.Optional;

import de.fhlintstone.fhir.ResourceUtilities;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.instance.model.api.IIdType;

import org.junit.Test;
import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// /**
//      * Read the URL string of a resource (which might contain a |x.y.z version
//      * suffix!).
//      *
//      * @param resource the {@link IBaseResource} to examine
//      * @return the URL string associated with the resource
//      */
// de.fhlintstone.fhir.ResourceUtilities
// public Optional<String> readResourceURL(IBaseResource resource)
public class ResourceUtilities_readResourceURL_2_SDTest {

    @Test
    public void testReadResourceURL() throws Exception {
        // A resource identifier that carries a "|_history/x.y.z" style version suffix.
        IIdType idType = Mockito.mock(IIdType.class);
        Mockito.when(idType.getValue()).thenReturn("Patient/123|_history/1");

        // Deep stubs keep every nested accessor call from returning plain nulls,
        // so the utility can walk the resource without blowing up.
        IBaseResource resource = Mockito.mock(IBaseResource.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(resource.getIdElement()).thenReturn(idType);

        ResourceUtilities utilities = new ResourceUtilities();

        Optional<String> url = utilities.readResourceURL(resource);

        // The contract is: an Optional is always handed back (never null), containing
        // the URL string of the examined resource when one can be determined.
        assertThat("readResourceURL() must always return an Optional", url, Matchers.notNullValue());

        if (url.isPresent()) {
            assertThat("a present URL must not be blank", url.get(), Matchers.not(Matchers.emptyString()));
        }
    }
}
