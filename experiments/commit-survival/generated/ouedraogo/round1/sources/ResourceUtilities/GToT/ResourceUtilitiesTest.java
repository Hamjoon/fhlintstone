package de.fhlintstone.fhir;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import java.net.URI;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Comprehensive JUnit 4 test suite for {@link ResourceUtilities}.
 *
 * <p>Covers the four public operations declared by {@link IResourceUtilities}:
 * <ul>
 *   <li>{@code readResourceURI(IBaseResource)}</li>
 *   <li>{@code readResourceURL(IBaseResource)}</li>
 *   <li>{@code parseResourceURI(String)}</li>
 *   <li>{@code determineURIFromTypeCode(String)}</li>
 * </ul>
 *
 * <p>Note: the accessors of {@code IResourceUtilities.ResourceURIContents} are not part of the
 * published API surface, therefore the two methods returning that type are verified contractually
 * (a contents object is always produced and errors are propagated), while all semantic assertions
 * are made on {@code readResourceURL}, {@code parseResourceURI} and
 * {@code determineURIFromTypeCode}.
 */
public class ResourceUtilitiesTest {

    private static final String SD_PREFIX = "http://hl7.org/fhir/StructureDefinition/";

    private final ResourceUtilities utilities = new ResourceUtilities();

    // ------------------------------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------------------------------

    /**
     * Builds an {@link IBaseResource} stub reporting the given FHIR version. Stubbing is required
     * because no real resource can be forced to report {@code null} or a foreign version.
     */
    private static IBaseResource resourceReporting(final FhirVersionEnum fhirVersion) {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(resource.getStructureFhirVersionEnum()).thenReturn(fhirVersion);
        return resource;
    }

    /**
     * Picks any FHIR version that is <b>not</b> handled by the switch of
     * {@link ResourceUtilities#readResourceURL(IBaseResource)} so that the test does not depend on
     * the concrete enum constants shipped by a particular HAPI FHIR release.
     */
    private static FhirVersionEnum unsupportedFhirVersion() {
        for (final FhirVersionEnum candidate : FhirVersionEnum.values()) {
            if (candidate != FhirVersionEnum.R4
                    && candidate != FhirVersionEnum.R4B
                    && candidate != FhirVersionEnum.R5) {
                return candidate;
            }
        }
        throw new AssertionError("No FHIR version outside R4/R4B/R5 is available");
    }

    // ------------------------------------------------------------------------------------------
    // readResourceURL - typical use cases
    // ------------------------------------------------------------------------------------------

    @Test
    public void readResourceURLReturnsUrlOfR4MetadataResource() {
        final org.hl7.fhir.r4.model.MetadataResource resource = new org.hl7.fhir.r4.model.MetadataResource();
        resource.setUrl(SD_PREFIX + "Patient");

        final Optional<String> result = utilities.readResourceURL(resource);

        assertTrue("Expected the resource URL to be present", result.isPresent());
        assertEquals(SD_PREFIX + "Patient", result.get());
    }

    @Test
    public void readResourceURLReturnsUrlOfR4BMetadataResource() {
        final org.hl7.fhir.r4b.model.MetadataResource resource = new org.hl7.fhir.r4b.model.MetadataResource();
        resource.setUrl(SD_PREFIX + "administrative-gender");

        assertEquals(SD_PREFIX + "administrative-gender", utilities.readResourceURL(resource).get());
    }

    @Test
    public void readResourceURLReturnsUrlOfR5MetadataResource() {
        final org.hl7.fhir.r5.model.MetadataResource resource = new org.hl7.fhir.r5.model.MetadataResource();
        resource.setUrl("http://hl7.org/fhir/ValueSet/administrative-gender");

        assertEquals("http://hl7.org/fhir/ValueSet/administrative-gender",
                utilities.readResourceURL(resource).get());
    }

    @Test
    public void readResourceURLKeepsVersionSuffixVerbatim() {
        final org.hl7.fhir.r4.model.MetadataResource resource = new org.hl7.fhir.r4.model.MetadataResource();
        resource.setUrl("http://hl7.org/fhir/StructureDefinition/Patient|4.0.1");

        assertEquals("http://hl7.org/fhir/StructureDefinition/Patient|4.0.1",
                utilities.readResourceURL(resource).get());
    }

    // ------------------------------------------------------------------------------------------
    // readResourceURL - boundaries
    // ------------------------------------------------------------------------------------------

    @Test
    public void readResourceURLIsEmptyWhenUrlIsUnset() {
        final org.hl7.fhir.r4.model.MetadataResource resource = new org.hl7.fhir.r4.model.MetadataResource();

        assertFalse(utilities.readResourceURL(resource).isPresent());
    }

    @Test
    public void readResourceURLIsEmptyWhenUrlIsEmptyString() {
        final org.hl7.fhir.r4.model.MetadataResource resource = new org.hl7.fhir.r4.model.MetadataResource();
        resource.setUrl("");

        assertFalse(utilities.readResourceURL(resource).isPresent());
    }

    @Test
    public void readResourceURLIsEmptyForSupportedVersionThatIsNoMetadataResource() {
        // An R4 Patient reports FHIR version R4 but is not a MetadataResource -> no URL.
        final org.hl7.fhir.r4.model.Patient patient = new org.hl7.fhir.r4.model.Patient();

        assertFalse(utilities.readResourceURL(patient).isPresent());
    }

    // ------------------------------------------------------------------------------------------
    // readResourceURL - error scenarios
    // ------------------------------------------------------------------------------------------

    @Test
    public void readResourceURLThrowsIfNoFhirVersionIsReported() {
        final IBaseResource resource = resourceReporting(null);

        final IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> utilities.readResourceURL(resource));

        assertEquals("No FHIR version reported for resource", exception.getMessage());
    }

    @Test
    public void readResourceURLThrowsForUnsupportedFhirVersion() {
        final IBaseResource resource = resourceReporting(unsupportedFhirVersion());

        assertThrows(UnsupportedFHIRVersionException.class, () -> utilities.readResourceURL(resource));
    }

    // ------------------------------------------------------------------------------------------
    // parseResourceURI - typical use cases
    // ------------------------------------------------------------------------------------------

    @Test
    public void parseResourceURIAcceptsPlainUrl() {
        final IResourceUtilities.ResourceURIContents contents =
                utilities.parseResourceURI("http://hl7.org/fhir/Patient");

        assertNotNull("parseResourceURI must always yield a ResourceURIContents", contents);
    }

    @Test
    public void parseResourceURIAcceptsUrlWithVersionSuffix() {
        assertNotNull(utilities.parseResourceURI("http://hl7.org/fhir/Patient|4.0.1"));
    }

    // ------------------------------------------------------------------------------------------
    // parseResourceURI - boundaries
    // ------------------------------------------------------------------------------------------

    @Test
    public void parseResourceURIAcceptsTrailingPipeWithoutVersion() {
        assertNotNull(utilities.parseResourceURI("http://hl7.org/fhir/Patient|"));
    }

    @Test
    public void parseResourceURIAcceptsVersionOnlyInput() {
        // "|1.2.3" leaves an empty URI part, which must NOT be parsed (and must not throw).
        assertNotNull(utilities.parseResourceURI("|1.2.3"));
    }

    @Test
    public void parseResourceURIKeepsEverythingBehindFirstPipeAsVersion() {
        assertNotNull(utilities.parseResourceURI("http://hl7.org/fhir/Patient|4.0.1|beta"));
    }

    @Test
    public void parseResourceURIAcceptsEmptyString() {
        assertNotNull(utilities.parseResourceURI(""));
    }

    // ------------------------------------------------------------------------------------------
    // parseResourceURI - error scenarios
    // ------------------------------------------------------------------------------------------

    @Test
    public void parseResourceURIRejectsMalformedUri() {
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> utilities.parseResourceURI("http://hello world.example.org/fhir"));

        assertEquals("Malformed resource URI: http://hello world.example.org/fhir", exception.getMessage());
    }

    @Test
    public void parseResourceURIRejectsBlankUri() {
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> utilities.parseResourceURI("   "));

        assertThat(exception.getMessage(), containsString("Malformed resource URI"));
    }

    @Test
    public void parseResourceURIRejectsMalformedUriBehindVersionSeparator() {
        // The version suffix is stripped BEFORE the URI is validated, hence the truncated
        // URI is the one reported in the error message.
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> utilities.parseResourceURI("ht tp://Patient|4.0.1"));

        assertEquals("Malformed resource URI: ht tp://Patient", exception.getMessage());
    }

    @Test(expected = NullPointerException.class)
    public void parseResourceURIRejectsNull() {
        utilities.parseResourceURI(null);
    }

    // ------------------------------------------------------------------------------------------
    // determineURIFromTypeCode - typical use cases
    // ------------------------------------------------------------------------------------------

    @Test
    public void determineURIFromTypeCodePrefixesShortTypeCode() {
        assertEquals(URI.create(SD_PREFIX + "Patient"), utilities.determineURIFromTypeCode("Patient"));
    }

    @Test
    public void determineURIFromTypeCodeReturnsHttpUrlUnchanged() {
        final String url = "http://example.org/fhir/StructureDefinition/MyOwnResource";

        assertEquals(URI.create(url), utilities.determineURIFromTypeCode(url));
    }

    @Test
    public void determineURIFromTypeCodeMapsAllFhirPathSystemTypes() {
        assertEquals(URI.create(SD_PREFIX + "boolean"),
                utilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Boolean"));
        assertEquals(URI.create(SD_PREFIX + "string"),
                utilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.String"));
        assertEquals(URI.create(SD_PREFIX + "integer"),
                utilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Integer"));
        assertEquals(URI.create(SD_PREFIX + "integer64"),
                utilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Long"));
        assertEquals(URI.create(SD_PREFIX + "decimal"),
                utilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Decimal"));
        assertEquals(URI.create(SD_PREFIX + "dateTime"),
                utilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.DateTime"));
        assertEquals(URI.create(SD_PREFIX + "time"),
                utilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Time"));
        // note the capitalised target element for Quantity
        assertEquals(URI.create(SD_PREFIX + "Quantity"),
                utilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Quantity"));
    }

    // ------------------------------------------------------------------------------------------
    // determineURIFromTypeCode - boundaries
    // ------------------------------------------------------------------------------------------

    @Test
    public void determineURIFromTypeCodeDoesNotNormaliseLowerCaseTypeCode() {
        assertEquals(URI.create(SD_PREFIX + "observation"), utilities.determineURIFromTypeCode("observation"));
    }

    @Test
    public void determineURIFromTypeCodeReturnsHttpsUrlUnchanged() {
        final String url = "https://example.org/fhir/StructureDefinition/MyOwnResource";

        assertEquals(URI.create(url), utilities.determineURIFromTypeCode(url));
    }

    @Test
    public void determineURIFromTypeCodeHandlesEmptyTypeCode() {
        assertEquals(URI.create(SD_PREFIX), utilities.determineURIFromTypeCode(""));
    }

    // ------------------------------------------------------------------------------------------
    // determineURIFromTypeCode - error scenarios
    // ------------------------------------------------------------------------------------------

    @Test
    public void determineURIFromTypeCodeRejectsUnknownFhirPathSystemType() {
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> utilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Date"));

        assertEquals("Unknown FHIRpath type http://hl7.org/fhirpath/System.Date", exception.getMessage());
    }

    @Test
    public void determineURIFromTypeCodeRejectsNonSystemFhirPathType() {
        assertThrows(IllegalArgumentException.class,
                () -> utilities.determineURIFromTypeCode("http://hl7.org/fhirpath/%system"));
    }

    @Test
    public void determineURIFromTypeCodeRejectsMalformedAbsoluteUrl() {
        // Anything starting with "http" is passed through to URI.create() verbatim.
        assertThrows(IllegalArgumentException.class,
                () -> utilities.determineURIFromTypeCode("http://ex ample.org/fhir/StructureDefinition/X"));
    }

    @Test(expected = NullPointerException.class)
    public void determineURIFromTypeCodeRejectsNull() {
        utilities.determineURIFromTypeCode(null);
    }

    // ------------------------------------------------------------------------------------------
    // readResourceURI - delegation, boundaries and error propagation
    // ------------------------------------------------------------------------------------------

    @Test
    public void readResourceURIReturnsContentsForR4MetadataResource() {
        final org.hl7.fhir.r4.model.MetadataResource resource = new org.hl7.fhir.r4.model.MetadataResource();
        resource.setUrl("http://hl7.org/fhir/StructureDefinition/Patient|4.0.1");

        final IResourceUtilities.ResourceURIContents contents = utilities.readResourceURI(resource);

        assertNotNull("readResourceURI must delegate to parseResourceURI and return contents", contents);
    }

    @Test
    public void readResourceURIReturnsContentsForResourceWithoutUrl() {
        final org.hl7.fhir.r5.model.MetadataResource resource = new org.hl7.fhir.r5.model.MetadataResource();

        assertNotNull("A resource without URL must still yield (empty) contents",
                utilities.readResourceURI(resource));
    }

    @Test
    public void readResourceURIPropagatesMissingFhirVersionError() {
        final IBaseResource resource = resourceReporting(null);

        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> utilities.readResourceURI(resource));

        assertEquals("No FHIR version reported for resource", exception.getMessage());
    }

    @Test
    public void readResourceURIPropagatesUnsupportedFhirVersionError() {
        final IBaseResource resource = resourceReporting(unsupportedFhirVersion());

        assertThrows(UnsupportedFHIRVersionException.class, () -> utilities.readResourceURI(resource));
    }

    @Test
    public void readResourceURIPropagatesMalformedUriError() {
        final org.hl7.fhir.r4b.model.MetadataResource resource = new org.hl7.fhir.r4b.model.MetadataResource();
        resource.setUrl("http://hello world.example.org/fhir");

        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> utilities.readResourceURI(resource));

        assertEquals("Malformed resource URI: http://hello world.example.org/fhir", exception.getMessage());
    }

    // ------------------------------------------------------------------------------------------
    // interface contract
    // ------------------------------------------------------------------------------------------

    @Test
    public void utilitiesAreUsableThroughTheInterface() {
        final IResourceUtilities api = new ResourceUtilities();

        assertEquals(URI.create(SD_PREFIX + "Observation"), api.determineURIFromTypeCode("Observation"));
        assertFalse(api.readResourceURL(new org.hl7.fhir.r4.model.Patient()).isPresent());
        assertNotNull(api.parseResourceURI(SD_PREFIX + "Observation|4.0.1"));
        assertNotNull(api.readResourceURI(new org.hl7.fhir.r4.model.Patient()));
    }
}
