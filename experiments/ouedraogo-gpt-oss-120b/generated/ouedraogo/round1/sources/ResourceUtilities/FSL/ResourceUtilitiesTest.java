package de.fhlintstone.fhir;

import de.fhlintstone.fhir.ResourceUtilities;
import de.fhlintstone.fhir.IResourceUtilities.ResourceURIContents;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition as StructureDefinitionR4B;
import org.hl7.fhir.r5.model.StructureDefinition as StructureDefinitionR5;
import org.hl7.fhir.dstu3.model.StructureDefinition as StructureDefinitionDSTU3;
import org.hl7.fhir.r4.model.MetadataResource;
import org.hl7.fhir.r4b.model.MetadataResource as MetadataResourceR4B;
import org.hl7.fhir.r5.model.MetadataResource as MetadataResourceR5;
import org.hl7.fhir.r4.model.Resource;
import org.hl7.fhir.r4b.model.Resource as ResourceR4B;
import org.hl7.fhir.r5.model.Resource as ResourceR5;
import org.hl7.fhir.dstu3.model.Resource as ResourceDSTU3;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URI;
import java.util.Optional;

/**
 * Comprehensive unit tests for {@link ResourceUtilities}.
 *
 * The tests cover:
 * <ul>
 *   <li>readResourceURL for supported FHIR versions (R4, R4B, R5) and empty URL handling.</li>
 *   <li>readResourceURI – integration of readResourceURL and parseResourceURI.</li>
 *   <li>parseResourceURI – normal URI, URI with version suffix, empty string and malformed URI.</li>
 *   <li>determineURIFromTypeCode – all known FHIR‑path mappings, unknown mapping, non‑HTTP shortcuts and
 *       already‑qualified HTTP URIs.</li>
 *   <li>Unsupported FHIR version handling (DSTU3) which must raise {@link UnsupportedFHIRVersionException}.</li>
 * </ul>
 */
public class ResourceUtilitiesTest {

    private final ResourceUtilities utils = new ResourceUtilities();

    /* ----------------------------------------------------------------------
     * Helper methods to create concrete MetadataResource instances for each
     * supported FHIR version.
     * ---------------------------------------------------------------------- */
    private StructureDefinition createR4Resource(String url) {
        StructureDefinition sd = new StructureDefinition();
        sd.setUrl(url);
        return sd;
    }

    private StructureDefinitionR4B createR4BResource(String url) {
        StructureDefinitionR4B sd = new StructureDefinitionR4B();
        sd.setUrl(url);
        return sd;
    }

    private StructureDefinitionR5 createR5Resource(String url) {
        StructureDefinitionR5 sd = new StructureDefinitionR5();
        sd.setUrl(url);
        return sd;
    }

    private StructureDefinitionDSTU3 createDSTU3Resource(String url) {
        StructureDefinitionDSTU3 sd = new StructureDefinitionDSTU3();
        sd.setUrl(url);
        return sd;
    }

    /* ----------------------------------------------------------------------
     * readResourceURL()
     * ---------------------------------------------------------------------- */

    @Test
    public void readResourceURL_R4_WithUrl_ReturnsOptional() {
        String testUrl = "http://example.org/fhir/StructureDefinition/Test";
        StructureDefinition resource = createR4Resource(testUrl);

        Optional<String> result = utils.readResourceURL(resource);
        assertTrue("URL should be present", result.isPresent());
        assertEquals(testUrl, result.get());
    }

    @Test
    public void readResourceURL_R4B_WithEmptyUrl_ReturnsEmptyOptional() {
        StructureDefinitionR4B resource = createR4BResource(""); // empty URL
        Optional<String> result = utils.readResourceURL(resource);
        assertFalse("Empty URL should yield Optional.empty()", result.isPresent());
    }

    @Test
    public void readResourceURL_R5_WithNullUrl_ReturnsEmptyOptional() {
        StructureDefinitionR5 resource = createR5Resource(null); // null URL
        Optional<String> result = utils.readResourceURL(resource);
        assertFalse("Null URL should yield Optional.empty()", result.isPresent());
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void readResourceURL_UnsupportedVersion_ThrowsException() {
        // DSTU3 is not handled in the switch‑statement → UnsupportedFHIRVersionException
        StructureDefinitionDSTU3 resource = createDSTU3Resource("http://example.org");
        utils.readResourceURL(resource);
    }

    @Test(expected = IllegalArgumentException.class)
    public void readResourceURL_NullVersion_ThrowsException() {
        // Create a minimal stub that returns null for the version.
        IBaseResource resource = new Resource() {
            @Override
            public org.hl7.fhir.instance.model.api.FhirVersionEnum getStructureFhirVersionEnum() {
                return null;
            }
        };
        utils.readResourceURL(resource);
    }

    /* ----------------------------------------------------------------------
     * readResourceURI()
     * ---------------------------------------------------------------------- */

    @Test
    public void readResourceURI_R4_WithVersionSuffix_ParsesBothParts() {
        String urlWithVersion = "http://example.org/fhir/StructureDefinition/Test|4.2.0";
        StructureDefinition resource = createR4Resource(urlWithVersion);

        ResourceURIContents contents = utils.readResourceURI(resource);
        assertTrue("URI part should be present", contents.getUri().isPresent());
        assertEquals(new URI("http://example.org/fhir/StructureDefinition/Test"),
                     contents.getUri().get());

        assertTrue("Version part should be present", contents.getVersion().isPresent());
        assertEquals("4.2.0", contents.getVersion().get());
    }

    @Test
    public void readResourceURI_R4_WithNoUrl_ReturnsEmptyContents() {
        StructureDefinition resource = createR4Resource(null);
        ResourceURIContents contents = utils.readResourceURI(resource);
        assertFalse("URI should be empty", contents.getUri().isPresent());
        assertFalse("Version should be empty", contents.getVersion().isPresent());
    }

    /* ----------------------------------------------------------------------
     * parseResourceURI()
     * ---------------------------------------------------------------------- */

    @Test
    public void parseResourceURI_ValidUriOnly() {
        String uriString = "https://fhir.example.org/ValueSet/xyz";
        ResourceURIContents result = utils.parseResourceURI(uriString);

        assertTrue(result.getUri().isPresent());
        assertEquals(URI.create(uriString), result.getUri().get());
        assertFalse("Version must be empty when no pipe is present", result.getVersion().isPresent());
    }

    @Test
    public void parseResourceURI_WithVersionSuffix() {
        String uriString = "https://fhir.example.org/CodeSystem/abc|2.0.1";
        ResourceURIContents result = utils.parseResourceURI(uriString);

        assertTrue(result.getUri().isPresent());
        assertEquals(URI.create("https://fhir.example.org/CodeSystem/abc"), result.getUri().get());

        assertTrue(result.getVersion().isPresent());
        assertEquals("2.0.1", result.getVersion().get());
    }

    @Test
    public void parseResourceURI_EmptyString_ReturnsEmptyContents() {
        ResourceURIContents result = utils.parseResourceURI("");
        assertFalse(result.getUri().isPresent());
        assertFalse(result.getVersion().isPresent());
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseResourceURI_MalformedUri_ThrowsException() {
        // The string before the pipe is not a legal URI.
        utils.parseResourceURI("http://[bad uri]|1.0");
    }

    /* ----------------------------------------------------------------------
     * determineURIFromTypeCode()
     * ---------------------------------------------------------------------- */

    @Test
    public void determineURIFromTypeCode_KnownFhirPathTypes() {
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

    @Test(expected = IllegalArgumentException.class)
    public void determineURIFromTypeCode_UnknownFhirPath_ThrowsException() {
        utils.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Unknown");
    }

    @Test
    public void determineURIFromTypeCode_NonHttpShortcut() {
        String typeCode = "Observation";
        URI expected = URI.create("http://hl7.org/fhir/StructureDefinition/Observation");
        assertEquals(expected, utils.determineURIFromTypeCode(typeCode));
    }

    @Test
    public void determineURIFromTypeCode_AlreadyHttpUri() {
        String typeCode = "http://custom.org/fhir/StructureDefinition/MyType";
        URI expected = URI.create(typeCode);
        assertEquals(expected, utils.determineURIFromTypeCode(typeCode));
    }
}
