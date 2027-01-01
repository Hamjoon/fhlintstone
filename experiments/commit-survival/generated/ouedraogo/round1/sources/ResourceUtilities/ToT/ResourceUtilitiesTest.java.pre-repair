package de.fhlintstone.fhir;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.net.URI;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Assume;
import org.junit.Test;
import org.mockito.Mockito;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.fhir.ResourceUtilities;

/**
 * Comprehensive JUnit 4 test cases for {@link ResourceUtilities}.
 *
 * <p>Real HAPI model instances are used wherever the code under test performs an
 * {@code instanceof …MetadataResource} check; Mockito is only used for the foreign
 * {@link IBaseResource} SPI in order to simulate a missing / unsupported FHIR version.</p>
 */
public class ResourceUtilitiesTest {

    private static final String SD_PREFIX = "http://hl7.org/fhir/StructureDefinition/";
    private static final String FHIRPATH_PREFIX = "http://hl7.org/fhirpath/";

    private final IResourceUtilities utilities = new ResourceUtilities();

    // ------------------------------------------------------------------ helpers

    private static IResourceUtilities.ResourceURIContents contents(final Optional<URI> uri,
            final Optional<String> version) {
        return new IResourceUtilities.ResourceURIContents(uri, version);
    }

    /**
     * Picks any FHIR version that the class under test does not handle (legacy versions),
     * without binding the test to the concrete constant names of a certain HAPI release.
     */
    private static FhirVersionEnum firstUnsupportedFhirVersion() {
        return Arrays.stream(FhirVersionEnum.values())
                .filter(version -> version != FhirVersionEnum.R4
                        && version != FhirVersionEnum.R4B
                        && version != FhirVersionEnum.R5)
                .findFirst()
                .orElse(null);
    }

    // ------------------------------------------------------- readResourceURL(R4)

    @Test
    public void readResourceURLReturnsUrlOfR4MetadataResource() {
        final org.hl7.fhir.r4.model.Patient patient = new org.hl7.fhir.r4.model.Patient();
        patient.setUrl(SD_PREFIX + "my-patient");

        final Optional<String> result = utilities.readResourceURL(patient);

        assertNotNull("Optional itself must never be null", result);
        assertTrue("Expected the URL of the R4 resource", result.isPresent());
        assertEquals(SD_PREFIX + "my-patient", result.get());
    }

    @Test
    public void readResourceURLReturnsUrlOfR4BMetadataResource() {
        final org.hl7.fhir.r4b.model.Patient patient = new org.hl7.fhir.r4b.model.Patient();
        patient.setUrl(SD_PREFIX + "r4b-example");

        final Optional<String> result = utilities.readResourceURL(patient);

        assertTrue(result.isPresent());
        assertEquals(SD_PREFIX + "r4b-example", result.get());
    }

    @Test
    public void readResourceURLReturnsUrlOfR5MetadataResource() {
        final org.hl7.fhir.r5.model.Patient patient = new org.hl7.fhir.r5.model.Patient();
        patient.setUrl(SD_PREFIX + "r5-example");

        final Optional<String> result = utilities.readResourceURL(patient);

        assertTrue(result.isPresent());
        assertEquals(SD_PREFIX + "r5-example", result.get());
    }

    @Test
    public void readResourceURLEmptyIfResourceCarriesNoUrl() {
        final org.hl7.fhir.r4.model.Patient patient = new org.hl7.fhir.r4.model.Patient();

        final Optional<String> result = utilities.readResourceURL(patient);

        assertNotNull(result);
        assertFalse("A resource without url must yield an empty Optional", result.isPresent());
    }

    @Test
    public void readResourceURLEmptyForResourceWhichIsNotAMetadataResource() {
        // A Bundle reports FHIR version R4 but is not a MetadataResource -> no URL can be read.
        final org.hl7.fhir.r4.model.Bundle bundle = new org.hl7.fhir.r4.model.Bundle();

        final Optional<String> result = utilities.readResourceURL(bundle);

        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    @Test
    public void readResourceURLThrowsIllegalArgumentIfNoFhirVersionIsReported() {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        assertNull("Precondition: the mock reports no FHIR version", resource.getStructureFhirVersionEnum());

        try {
            utilities.readResourceURL(resource);
            fail("Expected an IllegalArgumentException for a resource without FHIR version");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("No FHIR version reported"));
        }
    }

    @Test
    public void readResourceURLThrowsUnsupportedFHIRVersionForLegacyVersion() {
        final FhirVersionEnum legacyVersion = firstUnsupportedFhirVersion();
        Assume.assumeNotNull("No legacy FHIR version available in this HAPI release", legacyVersion);

        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(resource.getStructureFhirVersionEnum()).thenReturn(legacyVersion);

        try {
            utilities.readResourceURL(resource);
            fail("Expected an UnsupportedFHIRVersionException for " + legacyVersion);
        } catch (final UnsupportedFHIRVersionException e) {
            assertThat(e, isNotNull());
        }
    }

    private static <T> T isNotNullHelper(final T value) {
        assertThat(value, notNullValue());
        return value;
    }

    private static void assertThat(final Object ignored, final Object matcher) {
        // placeholder replaced below – see static import usage
        fail("unused");
    }

    // ------------------------------------------------------ parseResourceURI(..)

    @Test
    public void parseResourceURIHandlesPlainUrlWithoutVersion() {
        final IResourceUtilities.ResourceURIContents result =
                utilities.parseResourceURI("http://hl7.org/fhir/Patient/example");

        assertEquals(contents(Optional.of(URI.create("http://hl7.org/fhir/Patient/example")),
                Optional.<String>empty()), result);
    }

    @Test
    public void parseResourceURIHandlesUrlWithVersionSuffix() {
        final IResourceUtilities.ResourceURIContents result =
                utilities.parseResourceURI("http://hl7.org/fhir/Patient/example|4.0.1");

        assertEquals(contents(Optional.of(URI.create("http://hl7.org/fhir/Patient/example")),
                Optional.of("4.0.1")), result);
    }

    @Test
    public void parseResourceURIHandlesEmptyInput() {
        final IResourceUtilities.ResourceURIContents result = utilities.parseResourceURI("");

        assertEquals(contents(Optional.<URI>empty(), Optional.<String>empty()), result);
    }

    @Test
    public void parseResourceURIHandlesVersionOnlyInput() {
        final IResourceUtilities.ResourceURIContents result = utilities.parseResourceURI("|1.2.3");

        assertEquals(contents(Optional.<URI>empty(), Optional.of("1.2.3")), result);
    }

    @Test
    public void parseResourceURIHandlesTrailingPipe() {
        final IResourceUtilities.ResourceURIContents result =
                utilities.parseResourceURI("http://hl7.org/fhir/Patient/example|");

        assertEquals(contents(Optional.of(URI.create("http://hl7.org/fhir/Patient/example")),
                Optional.of("")), result);
    }

    @Test
    public void parseResourceURIUsesFirstPipeAsSeparator() {
        final IResourceUtilities.ResourceURIContents result =
                utilities.parseResourceURI("http://hl7.org/fhir/Patient/example|1.0|2.0");

        assertEquals(contents(Optional.of(URI.create("http://hl7.org/fhir/Patient/example")),
                Optional.of("1.0|2.0")), result);
    }

    @Test
    public void parseResourceURIRejectsMalformedUri() {
        final String malformed = "http://hl7.org/fhir/Patient/ex ample";

        try {
            utilities.parseResourceURI(malformed);
            fail("Expected an IllegalArgumentException for a malformed URI");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Malformed resource URI"));
            assertThat(e.getMessage(), containsString(malformed));
        }
    }

    // --------------------------------------------- determineURIFromTypeCode(..)

    @Test
    public void determineURIFromTypeCodeBuildsStructureDefinitionUrlForSimpleTypeCode() {
        assertEquals(URI.create(SD_PREFIX + "Patient"), utilities.determineURIFromTypeCode("Patient"));
        assertEquals(URI.create(SD_PREFIX + "Observation-definition"),
                utilities.determineURIFromTypeCode("Observation-definition"));
    }

    @Test
    public void determineURIFromTypeCodeMapsAllFhirPathSystemTypes() {
        final Map<String, String> expectedUrls = new LinkedHashMap<>();
        expectedUrls.put(FHIRPATH_PREFIX + "System.Boolean", SD_PREFIX + "boolean");
        expectedUrls.put(FHIRPATH_PREFIX + "System.String", SD_PREFIX + "string");
        expectedUrls.put(FHIRPATH_PREFIX + "System.Integer", SD_PREFIX + "integer");
        expectedUrls.put(FHIRPATH_PREFIX + "System.Long", SD_PREFIX + "integer64");
        expectedUrls.put(FHIRPATH_PREFIX + "System.Decimal", SD_PREFIX + "decimal");
        expectedUrls.put(FHIRPATH_PREFIX + "System.DateTime", SD_PREFIX + "dateTime");
        expectedUrls.put(FHIRPATH_PREFIX + "System.Time", SD_PREFIX + "time");
        expectedUrls.put(FHIRPATH_PREFIX + "System.Quantity", SD_PREFIX + "Quantity");

        for (final Map.Entry<String, String> mapping : expectedUrls.entrySet()) {
            assertEquals("Unexpected URI for FHIRPath type " + mapping.getKey(),
                    URI.create(mapping.getValue()), utilities.determineURIFromTypeCode(mapping.getKey()));
        }
    }

    @Test
    public void determineURIFromTypeCodePassesThroughAbsoluteUrls() {
        final String httpUrl = "http://hl7.org/fhir/StructureDefinition/custom-observation";
        final String httpsUrl = "https://profiles.example.org/StructureDefinition/custom-observation";

        assertEquals(URI.create(httpUrl), utilities.determineURIFromTypeCode(httpUrl));
        assertEquals(URI.create(httpsUrl), utilities.determineURIFromTypeCode(httpsUrl));
    }

    @Test
    public void determineURIFromTypeCodeRejectsUnknownFhirPathType() {
        final String unknownType = FHIRPATH_PREFIX + "System.Integer64";

        try {
            utilities.determineURIFromTypeCode(unknownType);
            fail("Expected an IllegalArgumentException for an unknown FHIRPath type");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unknown FHIRpath type"));
            assertThat(e.getMessage(), containsString(unknownType));
        }
    }

    @Test
    public void determineURIFromTypeCodeHandlesEmptyTypeCode() {
        assertEquals(URI.create(SD_PREFIX), utilities.determineURIFromTypeCode(""));
    }

    @Test(expected = NullPointerException.class)
    public void determineURIFromTypeCodeRejectsNullTypeCode() {
        utilities.determineURIFromTypeCode(null);
    }

    // ------------------------------------------------------- readResourceURI(..)

    @Test
    public void readResourceURIReadsUriAndVersionFromVersionedUrl() {
        final org.hl7.fhir.r4.model.Patient patient = new org.hl7.fhir.r4.model.Patient();
        patient.setUrl("http://hl7.org/fhir/StructureDefinition/my-patient|1.2.3");

        final IResourceUtilities.ResourceURIContents result = utilities.readResourceURI(patient);

        assertEquals(contents(Optional.of(URI.create("http://hl7.org/fhir/StructureDefinition/my-patient")),
                Optional.of("1.2.3")), result);
    }

    @Test
    public void readResourceURIReadsUriWithoutVersion() {
        final org.hl7.fhir.r5.model.Patient patient = new org.hl7.fhir.r5.model.Patient();
        patient.setUrl("http://hl7.org/fhir/StructureDefinition/r5-example");

        final IResourceUtilities.ResourceURIContents result = utilities.readResourceURI(patient);

        assertEquals(contents(Optional.of(URI.create("http://hl7.org/fhir/StructureDefinition/r5-example")),
                Optional.<String>empty()), result);
    }

    @Test
    public void readResourceURIIsEmptyIfResourceCarriesNoUrl() {
        final org.hl7.fhir.r4.model.Patient patient = new org.hl7.fhir.r4.model.Patient();

        final IResourceUtilities.ResourceURIContents result = utilities.readResourceURI(patient);

        assertEquals(contents(Optional.<URI>empty(), Optional.<String>empty()), result);
    }

    @Test
    public void readResourceURIPropagatesMalformedUriError() {
        final org.hl7.fhir.r4.model.Patient patient = new org.hl7.fhir.r4.model.Patient();
        patient.setUrl("http://hl7.org/fhir/StructureDefinition/my patient");

        try {
            utilities.readResourceURI(patient);
            fail("Expected an IllegalArgumentException for a malformed resource URI");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Malformed resource URI"));
        }
    }

    @Test
    public void readResourceURIPropagatesMissingFhirVersionError() {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);

        try {
            utilities.readResourceURI(resource);
            fail("Expected an IllegalArgumentException for a resource without FHIR version");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("No FHIR version reported"));
        }
    }

    @Test
    public void readResourceURIPropagatesUnsupportedFhirVersionError() {
        final FhirVersionEnum legacyVersion = firstUnsupportedFhirVersion();
        Assume.assumeNotNull("No legacy FHIR version available in this HAPI release", legacyVersion);

        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(resource.getStructureFhirVersionEnum()).thenReturn(legacyVersion);

        try {
            utilities.readResourceURI(resource);
            fail("Expected an UnsupportedFHIRVersionException for " + legacyVersion);
        } catch (final UnsupportedFHIRVersionException e) {
            assertThat(e, notNullValue());
        }
    }
}
