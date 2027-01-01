package de.fhlintstone.fhir;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.fhir.IResourceUtilities.ResourceURIContents;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition as StructureDefinitionR4b;
import org.hl7.fhir.r5.model.StructureDefinition as StructureDefinitionR5;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.context.FhirVersionEnum;
import org.junit.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * JUnit‑4 test suite for {@link ResourceUtilities}.
 *
 * The tests cover:
 * <ul>
 *   <li>readResourceURL for supported versions (R4, R4B, R5) and edge cases.</li>
 *   <li>readResourceURI – the composition of readResourceURL + parseResourceURI.</li>
 *   <li>parseResourceURI – normal, version‑suffixed and malformed inputs.</li>
 *   <li>determineURIFromTypeCode – all branches, including error handling.</li>
 * </ul>
 *
 * Real FHIR model objects (StructureDefinition) are used instead of mocks
 * to stay within the “no‑mocking” rule.
 */
public class ResourceUtilitiesTest {

    private final ResourceUtilities utils = new ResourceUtilities();

    /* ----------------------------------------------------------------------
     * Helper classes for the “null version” and “unsupported version” cases.
     * ---------------------------------------------------------------------- */

    /** StructureDefinition that pretends to have no FHIR version. */
    private static class NullVersionStructureDefinition extends StructureDefinition {
        @Override
        public FhirVersionEnum getStructureFhirVersionEnum() {
            return null;
        }
    }

    /** StructureDefinition that pretends to be an unsupported version (DSTU2). */
    private static class UnsupportedVersionStructureDefinition extends StructureDefinition {
        @Override
        public FhirVersionEnum getStructureFhirVersionEnum() {
            return FhirVersionEnum.DSTU2; // not handled in the switch‑case
        }
    }

    /* ----------------------------------------------------------------------
     * readResourceURL – happy path for each supported version
     * ---------------------------------------------------------------------- */

    @Test
    public void readResourceURL_R4_withUrl() {
        StructureDefinition sd = new StructureDefinition();
        sd.setUrl("http://example.org/fhir/StructureDefinition/MyProfile");
        Optional<String> result = utils.readResourceURL(sd);
        assertTrue(result.isPresent());
        assertEquals("http://example.org/fhir/StructureDefinition/MyProfile", result.get());
    }

    @Test
    public void readResourceURL_R4_withoutUrl() {
        StructureDefinition sd = new StructureDefinition(); // url defaults to null/empty
        Optional<String> result = utils.readResourceURL(sd);
        assertFalse(result.isPresent());
    }

    @Test
    public void readResourceURL_R4B_withUrl() {
        StructureDefinitionR4b sd = new StructureDefinitionR4b();
        sd.setUrl("http://example.org/fhir/StructureDefinition/R4b");
        Optional<String> result = utils.readResourceURL(sd);
        assertTrue(result.isPresent());
        assertEquals("http://example.org/fhir/StructureDefinition/R4b", result.get());
    }

    @Test
    public void readResourceURL_R5_withUrl() {
        StructureDefinitionR5 sd = new StructureDefinitionR5();
        sd.setUrl("http://example.org/fhir/StructureDefinition/R5");
        Optional<String> result = utils.readResourceURL(sd);
        assertTrue(result.isPresent());
        assertEquals("http://example.org/fhir/StructureDefinition/R5", result.get());
    }

    /* ----------------------------------------------------------------------
     * readResourceURL – error handling
     * ---------------------------------------------------------------------- */

    @Test
    public void readResourceURL_nullVersion_throwsIllegalArgumentException() {
        NullVersionStructureDefinition sd = new NullVersionStructureDefinition();
        try {
            utils.readResourceURL(sd);
            fail("Expected IllegalArgumentException due to null FHIR version");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("No FHIR version reported"));
        }
    }

    @Test
    public void readResourceURL_unsupportedVersion_throwsUnsupportedFHIRVersionException() {
        UnsupportedVersionStructureDefinition sd = new UnsupportedVersionStructureDefinition();
        try {
            utils.readResourceURL(sd);
            fail("Expected UnsupportedFHIRVersionException for DSTU2");
        } catch (UnsupportedFHIRVersionException e) {
            assertEquals(FhirVersionEnum.DSTU2, e.getMessage() == null ? null : FhirVersionEnum.DSTU2);
        }
    }

    /* ----------------------------------------------------------------------
     * readResourceURI – composition tests
     * ---------------------------------------------------------------------- */

    @Test
    public void readResourceURI_withVersionSuffix() {
        StructureDefinition sd = new StructureDefinition();
        sd.setUrl("http://example.org/StructureDefinition|2.0.1");
        ResourceURIContents contents = utils.readResourceURI(sd);

        assertTrue(contents.getUri().isPresent());
        assertEquals(URI.create("http://example.org/StructureDefinition"), contents.getUri().get());

        assertTrue(contents.getVersion().isPresent());
        assertEquals("2.0.1", contents.getVersion().get());
    }

    @Test
    public void readResourceURI_withoutUrl_returnsEmptyContents() {
        StructureDefinition sd = new StructureDefinition(); // url null
        ResourceURIContents contents = utils.readResourceURI(sd);
        assertFalse(contents.getUri().isPresent());
        assertFalse(contents.getVersion().isPresent());
    }

    /* ----------------------------------------------------------------------
     * parseResourceURI – normal cases
     * ---------------------------------------------------------------------- */

    @Test
    public void parseResourceURI_validWithoutVersion() {
        String url = "http://example.org/fhir/StructureDefinition/MyType";
        ResourceURIContents result = utils.parseResourceURI(url);

        assertTrue(result.getUri().isPresent());
        assertEquals(URI.create(url), result.getUri().get());
        assertFalse(result.getVersion().isPresent());
    }

    @Test
    public void parseResourceURI_validWithVersion() {
        String url = "http://example.org/fhir/StructureDefinition/MyType|3.5.2";
        ResourceURIContents result = utils.parseResourceURI(url);

        assertTrue(result.getUri().isPresent());
        assertEquals(URI.create("http://example.org/fhir/StructureDefinition/MyType"), result.getUri().get());

        assertTrue(result.getVersion().isPresent());
        assertEquals("3.5.2", result.getVersion().get());
    }

    @Test
    public void parseResourceURI_malformedUri_throwsIllegalArgumentException() {
        String malformed = "http://[bad address]/";
        try {
            utils.parseResourceURI(malformed);
            fail("Expected IllegalArgumentException for malformed URI");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Malformed resource URI"));
        }
    }

    @Test
    public void parseResourceURI_emptyString_returnsEmptyContents() {
        ResourceURIContents result = utils.parseResourceURI("");
        assertFalse(result.getUri().isPresent());
        assertFalse(result.getVersion().isPresent());
    }

    /* ----------------------------------------------------------------------
     * determineURIFromTypeCode – known FHIRPath types
     * ---------------------------------------------------------------------- */

    @Test
    public void determineURIFromTypeCode_fhirPathKnownTypes() {
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/boolean"),
                utils.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Boolean"));
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/string"),
                utils.determineURIFromTypeCode("http://hl7.org/fhirpath/System.String"));
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/integer"),
                utils.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Integer"));
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/integer64"),
                utils.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Long"));
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/decimal"),
                utils.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Decimal"));
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/dateTime"),
                utils.determineURIFromTypeCode("http://hl7.org/fhirpath/System.DateTime"));
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/time"),
                utils.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Time"));
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/Quantity"),
                utils.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Quantity"));
    }

    @Test
    public void determineURIFromTypeCode_fhirPathUnknown_throwsIllegalArgumentException() {
        String unknown = "http://hl7.org/fhirpath/System.Unknown";
        try {
            utils.determineURIFromTypeCode(unknown);
            fail("Expected IllegalArgumentException for unknown FHIRPath type");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unknown FHIRpath type"));
        }
    }

    /* ----------------------------------------------------------------------
     * determineURIFromTypeCode – non‑http and http cases
     * ---------------------------------------------------------------------- */

    @Test
    public void determineURIFromTypeCode_nonHttpPrependsBase() {
        String typeCode = "Observation";
        URI expected = URI.create("http://hl7.org/fhir/StructureDefinition/Observation");
        assertEquals(expected, utils.determineURIFromTypeCode(typeCode));
    }

    @Test
    public void determineURIFromTypeCode_httpUrlReturnedUnchanged() {
        String url = "http://custom.org/fhir/StructureDefinition/Custom";
        assertEquals(URI.create(url), utils.determineURIFromTypeCode(url));
    }
}
