package de.fhlintstone.fhir;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.when;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import java.net.URI;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ResourceUtilities}.
 */
public class ResourceUtilitiesTest {

    private final ResourceUtilities underTest = new ResourceUtilities();

    // ------------------------------------------------------------------
    // readResourceURL
    // ------------------------------------------------------------------

    @Test
    public void testReadResourceURLWithR4MetadataResource() {
        final var structureDefinition = new org.hl7.fhir.r4.model.StructureDefinition();
        structureDefinition.setUrl("http://hl7.org/fhir/StructureDefinition/Patient");

        final Optional<String> result = underTest.readResourceURL(structureDefinition);

        assertTrue(result.isPresent());
        assertEquals("http://hl7.org/fhir/StructureDefinition/Patient", result.get());
    }

    @Test
    public void testReadResourceURLWithR4MetadataResourceContainingVersion() {
        final var structureDefinition = new org.hl7.fhir.r4.model.StructureDefinition();
        structureDefinition.setUrl("http://hl7.org/fhir/StructureDefinition/Patient|4.0.1");

        final Optional<String> result = underTest.readResourceURL(structureDefinition);

        assertThat(result, Matchers.is(Optional.of("http://hl7.org/fhir/StructureDefinition/Patient|4.0.1")));
    }

    @Test
    public void testReadResourceURLWithR4MetadataResourceWithoutUrl() {
        final var structureDefinition = new org.hl7.fhir.r4.model.StructureDefinition();
        // no URL set -> empty result

        final Optional<String> result = underTest.readResourceURL(structureDefinition);

        assertFalse(result.isPresent());
        assertThat(result, Matchers.is(Optional.empty()));
    }

    @Test
    public void testReadResourceURLWithR4NonMetadataResource() {
        final var patient = new org.hl7.fhir.r4.model.Patient();

        final Optional<String> result = underTest.readResourceURL(patient);

        assertFalse(result.isPresent());
    }

    @Test
    public void testReadResourceURLWithR4BMetadataResource() {
        final var codeSystem = new org.hl7.fhir.r4b.model.CodeSystem();
        codeSystem.setUrl("http://hl7.org/fhir/CodeSystem/test-r4b");

        final Optional<String> result = underTest.readResourceURL(codeSystem);

        assertThat(result, Matchers.is(Optional.of("http://hl7.org/fhir/CodeSystem/test-r4b")));
    }

    @Test
    public void testReadResourceURLWithR4BNonMetadataResource() {
        final var patient = new org.hl7.fhir.r4b.model.Patient();

        assertFalse(underTest.readResourceURL(patient).isPresent());
    }

    @Test
    public void testReadResourceURLWithR5MetadataResource() {
        final var capabilityStatement = new org.hl7.fhir.r5.model.CapabilityStatement();
        capabilityStatement.setUrl("http://hl7.org/fhir/CapabilityStatement/test-r5");

        final Optional<String> result = underTest.readResourceURL(capabilityStatement);

        assertThat(result, Matchers.is(Optional.of("http://hl7.org/fhir/CapabilityStatement/test-r5")));
    }

    @Test
    public void testReadResourceURLWithR5NonMetadataResource() {
        final var patient = new org.hl7.fhir.r5.model.Patient();

        assertFalse(underTest.readResourceURL(patient).isPresent());
    }

    @Test
    public void testReadResourceURLWithoutReportedFhirVersion() {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        when(resource.getStructureFhirVersionEnum()).thenReturn(null);

        try {
            underTest.readResourceURL(resource);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("No FHIR version"));
        }
    }

    @Test
    public void testReadResourceURLWithUnsupportedFhirVersion() {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        when(resource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.DSTU2);

        try {
            underTest.readResourceURL(resource);
            fail("Expected UnsupportedFHIRVersionException");
        } catch (final UnsupportedFHIRVersionException expected) {
            assertNotNull(expected);
        }
    }

    // ------------------------------------------------------------------
    // parseResourceURI
    // ------------------------------------------------------------------

    @Test
    public void testParseResourceURIWithoutVersion() {
        final var contents = underTest.parseResourceURI("http://hl7.org/fhir/StructureDefinition/Patient");

        assertNotNull(contents);
        assertThat(contents.uri(), Matchers.is(Optional.of(URI.create("http://hl7.org/fhir/StructureDefinition/Patient"))));
        assertThat(contents.version(), Matchers.is(Optional.empty()));
    }

    @Test
    public void testParseResourceURIWithVersion() {
        final var contents = underTest.parseResourceURI("http://hl7.org/fhir/StructureDefinition/Patient|4.0.1");

        assertThat(contents.uri(),
                Matchers.is(Optional.of(URI.create("http://hl7.org/fhir/StructureDefinition/Patient"))));
        assertThat(contents.version(), Matchers.is(Optional.of("4.0.1")));
    }

    @Test
    public void testParseResourceURIEmptyString() {
        final var contents = underTest.parseResourceURI("");

        assertThat(contents.uri(), Matchers.is(Optional.empty()));
        assertThat(contents.version(), Matchers.is(Optional.empty()));
    }

    @Test
    public void testParseResourceURIOnlyVersion() {
        final var contents = underTest.parseResourceURI("|1.2.3");

        assertThat(contents.uri(), Matchers.is(Optional.empty()));
        assertThat(contents.version(), Matchers.is(Optional.of("1.2.3")));
    }

    @Test
    public void testParseResourceURIEmptyVersion() {
        final var contents = underTest.parseResourceURI("http://hl7.org/fhir/StructureDefinition/Patient|");

        assertThat(contents.uri(),
                Matchers.is(Optional.of(URI.create("http://hl7.org/fhir/StructureDefinition/Patient"))));
        assertThat(contents.version(), Matchers.is(Optional.of("")));
    }

    @Test
    public void testParseResourceURIKeepsEverythingAfterFirstPipeAsVersion() {
        final var contents = underTest.parseResourceURI("http://hl7.org/fhir/StructureDefinition/Patient|4.0.1|extra");

        assertThat(contents.uri(),
                Matchers.is(Optional.of(URI.create("http://hl7.org/fhir/StructureDefinition/Patient"))));
        assertThat(contents.version(), Matchers.is(Optional.of("4.0.1|extra")));
    }

    @Test
    public void testParseResourceURIWithMalformedUri() {
        try {
            underTest.parseResourceURI("http://hl7.org/fhir/Structure Definition/Patient");
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("Malformed resource URI"));
            assertNotNull(expected.getCause());
        }
    }

    @Test
    public void testParseResourceURIWithMalformedUriAndVersion() {
        try {
            underTest.parseResourceURI("invalid uri|1.0");
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("Malformed resource URI"));
        }
    }

    // ------------------------------------------------------------------
    // readResourceURI
    // ------------------------------------------------------------------

    @Test
    public void testReadResourceURIWithVersionedUrl() {
        final var structureDefinition = new org.hl7.fhir.r4.model.StructureDefinition();
        structureDefinition.setUrl("http://hl7.org/fhir/StructureDefinition/Patient|4.0.1");

        final var contents = underTest.readResourceURI(structureDefinition);

        assertThat(contents.uri(),
                Matchers.is(Optional.of(URI.create("http://hl7.org/fhir/StructureDefinition/Patient"))));
        assertThat(contents.version(), Matchers.is(Optional.of("4.0.1")));
    }

    @Test
    public void testReadResourceURIWithoutUrl() {
        final var patient = new org.hl7.fhir.r4.model.Patient();

        final var contents = underTest.readResourceURI(patient);

        assertThat(contents.uri(), Matchers.is(Optional.empty()));
        assertThat(contents.version(), Matchers.is(Optional.empty()));
    }

    @Test
    public void testReadResourceURIWithEmptyUrl() {
        final var structureDefinition = new org.hl7.fhir.r4.model.StructureDefinition();

        final var contents = underTest.readResourceURI(structureDefinition);

        assertThat(contents.uri(), Matchers.is(Optional.empty()));
        assertThat(contents.version(), Matchers.is(Optional.empty()));
    }

    @Test
    public void testReadResourceURIWithoutFhirVersion() {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        when(resource.getStructureFhirVersionEnum()).thenReturn(null);

        try {
            underTest.readResourceURI(resource);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("No FHIR version"));
        }
    }

    @Test
    public void testReadResourceURIWithUnsupportedFhirVersion() {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        when(resource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.DSTU2);

        try {
            underTest.readResourceURI(resource);
            fail("Expected UnsupportedFHIRVersionException");
        } catch (final UnsupportedFHIRVersionException expected) {
            assertNotNull(expected);
        }
    }

    // ------------------------------------------------------------------
    // determineURIFromTypeCode
    // ------------------------------------------------------------------

    @Test
    public void testDetermineURIFromPlainTypeCode() {
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/Patient"),
                underTest.determineURIFromTypeCode("Patient"));
    }

    @Test
    public void testDetermineURIFromUnknownTypeCode() {
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/MyOwnResource"),
                underTest.determineURIFromTypeCode("MyOwnResource"));
    }

    @Test
    public void testDetermineURIFromFullHttpUrl() {
        final String url = "http://example.com/fhir/StructureDefinition/SomeExtension";
        assertEquals(URI.create(url), underTest.determineURIFromTypeCode(url));
    }

    @Test
    public void testDetermineURIFromFullHttpsUrl() {
        final String url = "https://example.com/fhir/StructureDefinition/SomeExtension";
        assertEquals(URI.create(url), underTest.determineURIFromTypeCode(url));
    }

    @Test
    public void testDetermineURIFromFhirPathBoolean() {
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/boolean"),
                underTest.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Boolean"));
    }

    @Test
    public void testDetermineURIFromFhirPathString() {
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/string"),
                underTest.determineURIFromTypeCode("http://hl7.org/fhirpath/System.String"));
    }

    @Test
    public void testDetermineURIFromFhirPathInteger() {
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/integer"),
                underTest.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Integer"));
    }

    @Test
    public void testDetermineURIFromFhirPathLong() {
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/integer64"),
                underTest.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Long"));
    }

    @Test
    public void testDetermineURIFromFhirPathDecimal() {
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/decimal"),
                underTest.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Decimal"));
    }

    @Test
    public void testDetermineURIFromFhirPathDateTime() {
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/dateTime"),
                underTest.determineURIFromTypeCode("http://hl7.org/fhirpath/System.DateTime"));
    }

    @Test
    public void testDetermineURIFromFhirPathTime() {
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/time"),
                underTest.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Time"));
    }

    @Test
    public void testDetermineURIFromFhirPathQuantity() {
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/Quantity"),
                underTest.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Quantity"));
    }

    @Test
    public void testDetermineURIFromUnknownFhirPathType() {
        try {
            underTest.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Unknown");
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("Unknown FHIRpath type"));
        }
    }

    @Test
    public void testDetermineURIIsUsableInParseResourceURI() {
        final URI uri = underTest.determineURIFromTypeCode("Observation");
        final var contents = underTest.parseResourceURI(uri.toString() + "|5.0.0");

        assertThat(contents.uri(), Matchers.is(Optional.of(uri)));
        assertThat(contents.version(), Matchers.is(Optional.of("5.0.0")));
    }
}
