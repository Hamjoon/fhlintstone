package de.fhlintstone.fhir;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.fhir.IResourceUtilities.ResourceURIContents;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.CapabilityStatement as CapabilityStatementR4;
import org.hl7.fhir.r4b.model.CapabilityStatement as CapabilityStatementR4B;
import org.hl7.fhir.r5.model.CapabilityStatement as CapabilityStatementR5;
import org.hl7.fhir.dstu3.model.CapabilityStatement as CapabilityStatementDSTU3;
import org.hl7.fhir.r4.model.StructureDefinition as StructureDefinitionR4;
import org.hl7.fhir.r4b.model.StructureDefinition as StructureDefinitionR4B;
import org.hl7.fhir.r5.model.StructureDefinition as StructureDefinitionR5;
import org.junit.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ResourceUtilitiesTest {

    private final ResourceUtilities utils = new ResourceUtilities();

    /* -------------------------------------------------------------
     *  readResourceURL()
     * ------------------------------------------------------------- */

    @Test
    public void readResourceURL_R4_WithUrl_ReturnsOptional() {
        CapabilityStatementR4 cs = new CapabilityStatementR4();
        cs.setUrl("http://example.org/fhir/CapabilityStatement");
        Optional<String> result = utils.readResourceURL(cs);
        assertTrue(result.isPresent());
        assertEquals("http://example.org/fhir/CapabilityStatement", result.get());
    }

    @Test
    public void readResourceURL_R4B_EmptyUrl_ReturnsEmptyOptional() {
        CapabilityStatementR4B cs = new CapabilityStatementR4B();
        cs.setUrl("");               // explicitly empty
        Optional<String> result = utils.readResourceURL(cs);
        assertFalse(result.isPresent());
    }

    @Test
    public void readResourceURL_R5_NullUrl_ReturnsEmptyOptional() {
        CapabilityStatementR5 cs = new CapabilityStatementR5();
        cs.setUrl(null);             // null is allowed by the model
        Optional<String> result = utils.readResourceURL(cs);
        assertFalse(result.isPresent());
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void readResourceURL_UnsupportedVersion_ThrowsException() {
        // DSTU3 is not handled in the switch‑statement → should throw
        CapabilityStatementDSTU3 cs = new CapabilityStatementDSTU3();
        cs.setUrl("http://example.org/fhir/CapabilityStatement");
        utils.readResourceURL(cs);
    }

    /* -------------------------------------------------------------
     *  parseResourceURI()
     * ------------------------------------------------------------- */

    @Test
    public void parseResourceURI_NoVersion_ValidUri() {
        String url = "http://example.org/fhir/StructureDefinition/Patient";
        ResourceURIContents contents = utils.parseResourceURI(url);
        assertTrue(contents.getUri().isPresent());
        assertEquals(URI.create(url), contents.getUri().get());
        assertFalse(contents.getVersion().isPresent());
    }

    @Test
    public void parseResourceURI_WithVersion_ValidUri() {
        String url = "http://example.org/fhir/StructureDefinition/Patient|4.0.1";
        ResourceURIContents contents = utils.parseResourceURI(url);
        assertTrue(contents.getUri().isPresent());
        assertEquals(URI.create("http://example.org/fhir/StructureDefinition/Patient"), contents.getUri().get());
        assertTrue(contents.getVersion().isPresent());
        assertEquals("4.0.1", contents.getVersion().get());
    }

    @Test
    public void parseResourceURI_EmptyString_ReturnsEmptyContents() {
        ResourceURIContents contents = utils.parseResourceURI("");
        assertFalse(contents.getUri().isPresent());
        assertFalse(contents.getVersion().isPresent());
    }

    @Test
    public void parseResourceURI_MalformedUri_ThrowsIllegalArgumentException() {
        String malformed = "ht!tp://[invalid]";
        try {
            utils.parseResourceURI(malformed);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Malformed resource URI"));
        }
    }

    /* -------------------------------------------------------------
     *  readResourceURI() – integration of readResourceURL + parseResourceURI
     * ------------------------------------------------------------- */

    @Test
    public void readResourceURI_R4_WithVersionSuffix() {
        CapabilityStatementR4 cs = new CapabilityStatementR4();
        cs.setUrl("http://example.org/fhir/CapabilityStatement|2.0.0");
        ResourceURIContents contents = utils.readResourceURI(cs);
        assertTrue(contents.getUri().isPresent());
        assertEquals(URI.create("http://example.org/fhir/CapabilityStatement"), contents.getUri().get());
        assertTrue(contents.getVersion().isPresent());
        assertEquals("2.0.0", contents.getVersion().get());
    }

    @Test
    public void readResourceURI_R5_NoUrl_ReturnsEmptyContents() {
        CapabilityStatementR5 cs = new CapabilityStatementR5(); // url stays null
        ResourceURIContents contents = utils.readResourceURI(cs);
        assertFalse(contents.getUri().isPresent());
        assertFalse(contents.getVersion().isPresent());
    }

    /* -------------------------------------------------------------
     *  determineURIFromTypeCode()
     * ------------------------------------------------------------- */

    @Test
    public void determineURIFromTypeCode_FhirPathBoolean_ReturnsCorrectUri() {
        URI result = utils.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Boolean");
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/boolean"), result);
    }

    @Test
    public void determineURIFromTypeCode_FhirPathLong_ReturnsInteger64() {
        URI result = utils.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Long");
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/integer64"), result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void determineURIFromTypeCode_UnknownFhirPath_ThrowsException() {
        utils.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Unknown");
    }

    @Test
    public void determineURIFromTypeCode_NonHttp_ReturnsStructureDefinitionBase() {
        URI result = utils.determineURIFromTypeCode("Observation");
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/Observation"), result);
    }

    @Test
    public void determineURIFromTypeCode_AlreadyHttp_ReturnsSameUri() {
        String customUrl = "http://custom.org/fhir/StructureDefinition/MyType";
        URI result = utils.determineURIFromTypeCode(customUrl);
        assertEquals(URI.create(customUrl), result);
    }

    /* -------------------------------------------------------------
     *  Helper: ResourceURIContents accessors (generated by Lombok)
     * ------------------------------------------------------------- */

    // The Lombok‑generated getters are used throughout the tests, but we add
    // explicit static imports for readability.
    // No additional code needed here.
}
