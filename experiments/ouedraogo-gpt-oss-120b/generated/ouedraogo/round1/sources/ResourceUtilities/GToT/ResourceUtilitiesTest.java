package de.fhlintstone.fhir;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition as StructureDefinitionR4B;
import org.hl7.fhir.r5.model.StructureDefinition as StructureDefinitionR5;
import org.hl7.fhir.dstu3.model.StructureDefinition as StructureDefinitionDSTU3;
import org.junit.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ResourceUtilities}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures.</li>
 *   <li>Normal (“happy‑path”) behaviour.</li>
 *   <li>Edge‑cases and exceptional conditions.</li>
 * </ul>
 *
 * No mocking frameworks are used – all objects are created via real constructors
 * from the libraries that appear in the source code.
 */
public class ResourceUtilitiesTest {

    private final ResourceUtilities util = new ResourceUtilities();

    /* --------------------------------------------------------------------- *
     *  1.  PUBLIC METHOD SIGNATURES (extracted from the source)            *
     * --------------------------------------------------------------------- *
     *
     *  ResourceURIContents readResourceURI(IBaseResource resource)
     *  Optional<String>      readResourceURL(IBaseResource resource)
     *  ResourceURIContents   parseResourceURI(String resourceURL)
     *  URI                   determineURIFromTypeCode(String typeCode)
     *
     *  All tests below correspond to one of the methods above.
     */

    /* --------------------------------------------------------------------- *
     *  2.  BASIC “HAPPY‑PATH” TESTS                                        *
     * --------------------------------------------------------------------- */

    @Test
    public void testReadResourceURL_R4_WithUrl() {
        StructureDefinition sd = new StructureDefinition();
        sd.setUrl("http://example.org/fhir/StructureDefinition/MyResource");
        Optional<String> result = util.readResourceURL(sd);
        assertTrue(result.isPresent());
        assertEquals("http://example.org/fhir/StructureDefinition/MyResource", result.get());
    }

    @Test
    public void testReadResourceURL_R4B_WithUrl() {
        StructureDefinitionR4B sd = new StructureDefinitionR4B();
        sd.setUrl("http://example.org/fhir/StructureDefinition/MyR4BResource");
        Optional<String> result = util.readResourceURL(sd);
        assertTrue(result.isPresent());
        assertEquals("http://example.org/fhir/StructureDefinition/MyR4BResource", result.get());
    }

    @Test
    public void testReadResourceURL_R5_WithUrl() {
        StructureDefinitionR5 sd = new StructureDefinitionR5();
        sd.setUrl("http://example.org/fhir/StructureDefinition/MyR5Resource");
        Optional<String> result = util.readResourceURL(sd);
        assertTrue(result.isPresent());
        assertEquals("http://example.org/fhir/StructureDefinition/MyR5Resource", result.get());
    }

    @Test
    public void testReadResourceURL_R4_EmptyUrl() {
        StructureDefinition sd = new StructureDefinition(); // url stays null/empty
        Optional<String> result = util.readResourceURL(sd);
        assertFalse(result.isPresent());
    }

    @Test
    public void testParseResourceURI_WithVersion() {
        String input = "http://example.org/fhir/StructureDefinition/MyRes|1.2.3";
        IResourceUtilities.ResourceURIContents contents = util.parseResourceURI(input);

        assertTrue(contents.getResourceUri().isPresent());
        assertEquals(URI.create("http://example.org/fhir/StructureDefinition/MyRes"),
                     contents.getResourceUri().get());

        assertTrue(contents.getResourceVersion().isPresent());
        assertEquals("1.2.3", contents.getResourceVersion().get());
    }

    @Test
    public void testParseResourceURI_WithoutVersion() {
        String input = "http://example.org/fhir/StructureDefinition/MyRes";
        IResourceUtilities.ResourceURIContents contents = util.parseResourceURI(input);

        assertTrue(contents.getResourceUri().isPresent());
        assertEquals(URI.create("http://example.org/fhir/StructureDefinition/MyRes"),
                     contents.getResourceUri().get());

        assertFalse(contents.getResourceVersion().isPresent());
    }

    @Test
    public void testDetermineURIFromTypeCode_KnownFhirPath() {
        String typeCode = "http://hl7.org/fhirpath/System.Boolean";
        URI result = util.determineURIFromTypeCode(typeCode);
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/boolean"), result);
    }

    @Test
    public void testDetermineURIFromTypeCode_NonHttpPrefix() {
        String typeCode = "Observation";
        URI result = util.determineURIFromTypeCode(typeCode);
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/Observation"), result);
    }

    @Test
    public void testDetermineURIFromTypeCode_AlreadyHttp() {
        String typeCode = "http://custom.org/fhir/StructureDefinition/Custom";
        URI result = util.determineURIFromTypeCode(typeCode);
        assertEquals(URI.create("http://custom.org/fhir/StructureDefinition/Custom"), result);
    }

    @Test
    public void testReadResourceURI_CombinedHappyPath() {
        StructureDefinition sd = new StructureDefinition();
        sd.setUrl("http://example.org/fhir/StructureDefinition/MyRes|2.0");
        IResourceUtilities.ResourceURIContents contents = util.readResourceURI(sd);

        assertTrue(contents.getResourceUri().isPresent());
        assertEquals(URI.create("http://example.org/fhir/StructureDefinition/MyRes"),
                     contents.getResourceUri().get());

        assertTrue(contents.getResourceVersion().isPresent());
        assertEquals("2.0", contents.getResourceVersion().get());
    }

    /* --------------------------------------------------------------------- *
     *  3.  EDGE‑CASE & EXCEPTION TESTS                                      *
     * --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testReadResourceURL_NullVersionThrows() {
        // Sub‑class that forces a null version
        class NullVersionSD extends StructureDefinition {
            @Override
            public org.hl7.fhir.r4.model.FhirVersionEnum getStructureFhirVersionEnum() {
                return null;
            }
        }
        NullVersionSD sd = new NullVersionSD();
        util.readResourceURL(sd); // should throw IllegalArgumentException
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void testReadResourceURL_UnsupportedVersionThrows() {
        // DSTU3 resources are not handled by the switch‑statement
        StructureDefinitionDSTU3 sd = new StructureDefinitionDSTU3();
        sd.setUrl("http://example.org/fhir/StructureDefinition/Dstu3Res");
        util.readResourceURL(sd); // should throw UnsupportedFHIRVersionException
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseResourceURI_MalformedUriThrows() {
        String malformed = "http://[invalid-uri]";
        util.parseResourceURI(malformed);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDetermineURIFromTypeCode_UnknownFhirPathThrows() {
        String unknown = "http://hl7.org/fhirpath/System.Unknown";
        util.determineURIFromTypeCode(unknown);
    }

    @Test
    public void testReadResourceURI_NoUrlPresent() {
        StructureDefinition sd = new StructureDefinition(); // url stays empty
        IResourceUtilities.ResourceURIContents contents = util.readResourceURI(sd);
        assertFalse(contents.getResourceUri().isPresent());
        assertFalse(contents.getResourceVersion().isPresent());
    }

    @Test
    public void testParseResourceURI_EmptyString() {
        IResourceUtilities.ResourceURIContents contents = util.parseResourceURI("");
        assertFalse(contents.getResourceUri().isPresent());
        assertFalse(contents.getResourceVersion().isPresent());
    }

    @Test
    public void testDetermineURIFromTypeCode_EmptyString() {
        // Empty string does not start with "http", so it is treated as a type code
        URI result = util.determineURIFromTypeCode("");
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/"), result);
    }
}
