package de.fhlintstone.fhir;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.fhir.IResourceUtilities.ResourceURIContents;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition as StructureDefinitionR4B;
import org.hl7.fhir.r5.model.StructureDefinition as StructureDefinitionR5;
import org.hl7.fhir.dstu3.model.StructureDefinition as StructureDefinitionDSTU3;
import org.hl7.fhir.r4.model.MetadataResource;
import org.hl7.fhir.r4b.model.MetadataResource as MetadataResourceR4B;
import org.hl7.fhir.r5.model.MetadataResource as MetadataResourceR5;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4b.model.CanonicalType as CanonicalTypeR4B;
import org.hl7.fhir.r5.model.CanonicalType as CanonicalTypeR5;
import org.hl7.fhir.r4.model.Resource;
import org.hl7.fhir.r4b.model.Resource as ResourceR4B;
import org.hl7.fhir.r5.model.Resource as ResourceR5;
import org.hl7.fhir.instance.model.api.IBaseResource;
import ca.uhn.fhir.context.FhirVersionEnum;
import org.junit.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.*;

public class ResourceUtilitiesTest {

    // ------------------------------------------------------------------------
    // Public methods of ResourceUtilities (extracted)
    // ------------------------------------------------------------------------
    // ResourceURIContents readResourceURI(IBaseResource resource)
    // Optional<String>    readResourceURL(IBaseResource resource)
    // ResourceURIContents parseResourceURI(String resourceURL)
    // URI                 determineURIFromTypeCode(String typeCode)

    private final ResourceUtilities utils = new ResourceUtilities();

    // ------------------------------------------------------------------------
    // Basic functional tests
    // ------------------------------------------------------------------------

    @Test
    public void testReadResourceURL_R4_WithUrl() {
        StructureDefinition sd = new StructureDefinition();
        sd.setUrl("http://example.org/fhir/StructureDefinition/MyResource");
        Optional<String> result = utils.readResourceURL(sd);
        assertTrue(result.isPresent());
        assertEquals("http://example.org/fhir/StructureDefinition/MyResource", result.get());
    }

    @Test
    public void testReadResourceURL_R4B_WithUrl() {
        StructureDefinitionR4B sd = new StructureDefinitionR4B();
        sd.setUrl("http://example.org/fhir/StructureDefinition/MyResourceR4B");
        Optional<String> result = utils.readResourceURL(sd);
        assertTrue(result.isPresent());
        assertEquals("http://example.org/fhir/StructureDefinition/MyResourceR4B", result.get());
    }

    @Test
    public void testReadResourceURL_R5_WithUrl() {
        StructureDefinitionR5 sd = new StructureDefinitionR5();
        sd.setUrl("http://example.org/fhir/StructureDefinition/MyResourceR5");
        Optional<String> result = utils.readResourceURL(sd);
        assertTrue(result.isPresent());
        assertEquals("http://example.org/fhir/StructureDefinition/MyResourceR5", result.get());
    }

    @Test
    public void testReadResourceURL_NoUrl_ReturnsEmpty() {
        StructureDefinition sd = new StructureDefinition(); // url left null/empty
        Optional<String> result = utils.readResourceURL(sd);
        assertFalse(result.isPresent());
    }

    @Test
    public void testReadResourceURI_WithUrlAndVersion() {
        StructureDefinition sd = new StructureDefinition();
        sd.setUrl("http://example.org/fhir/StructureDefinition/MyResource|1.2.3");
        ResourceURIContents contents = utils.readResourceURI(sd);
        assertTrue(contents.getResourceURI().isPresent());
        assertEquals("http://example.org/fhir/StructureDefinition/MyResource", contents.getResourceURI().get().toString());
        assertTrue(contents.getVersion().isPresent());
        assertEquals("1.2.3", contents.getVersion().get());
    }

    @Test
    public void testReadResourceURI_NoUrl() {
        StructureDefinition sd = new StructureDefinition(); // url empty
        ResourceURIContents contents = utils.readResourceURI(sd);
        assertFalse(contents.getResourceURI().isPresent());
        assertFalse(contents.getVersion().isPresent());
    }

    @Test
    public void testParseResourceURI_WithVersion() {
        String input = "http://example.org/fhir/StructureDefinition/Thing|4.5";
        ResourceURIContents contents = utils.parseResourceURI(input);
        assertTrue(contents.getResourceURI().isPresent());
        assertEquals("http://example.org/fhir/StructureDefinition/Thing", contents.getResourceURI().get().toString());
        assertTrue(contents.getVersion().isPresent());
        assertEquals("4.5", contents.getVersion().get());
    }

    @Test
    public void testParseResourceURI_WithoutVersion() {
        String input = "http://example.org/fhir/StructureDefinition/Thing";
        ResourceURIContents contents = utils.parseResourceURI(input);
        assertTrue(contents.getResourceURI().isPresent());
        assertEquals("http://example.org/fhir/StructureDefinition/Thing", contents.getResourceURI().get().toString());
        assertFalse(contents.getVersion().isPresent());
    }

    @Test
    public void testDetermineURIFromTypeCode_KnownFhirPathBoolean() {
        URI uri = utils.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Boolean");
        assertEquals("http://hl7.org/fhir/StructureDefinition/boolean", uri.toString());
    }

    @Test
    public void testDetermineURIFromTypeCode_KnownFhirPathString() {
        URI uri = utils.determineURIFromTypeCode("http://hl7.org/fhirpath/System.String");
        assertEquals("http://hl7.org/fhir/StructureDefinition/string", uri.toString());
    }

    @Test
    public void testDetermineURIFromTypeCode_NonHttpSimpleCode() {
        URI uri = utils.determineURIFromTypeCode("Patient");
        assertEquals("http://hl7.org/fhir/StructureDefinition/Patient", uri.toString());
    }

    @Test
    public void testDetermineURIFromTypeCode_AlreadyHttp() {
        URI uri = utils.determineURIFromTypeCode("http://custom.org/fhir/StructureDefinition/Custom");
        assertEquals("http://custom.org/fhir/StructureDefinition/Custom", uri.toString());
    }

    // ------------------------------------------------------------------------
    // Edge‑case and exception tests
    // ------------------------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void testReadResourceURL_NullVersionThrows() {
        // Create a subclass that forces getStructureFhirVersionEnum() to return null
        class NullVersionStructureDefinition extends StructureDefinition {
            @Override
            public FhirVersionEnum getStructureFhirVersionEnum() {
                return null;
            }
        }
        NullVersionStructureDefinition sd = new NullVersionStructureDefinition();
        utils.readResourceURL(sd);
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void testReadResourceURL_UnsupportedVersionThrows() {
        // DSTU3 is not handled by the switch -> should throw UnsupportedFHIRVersionException
        StructureDefinitionDSTU3 sd = new StructureDefinitionDSTU3();
        sd.setUrl("http://example.org/fhir/StructureDefinition/Dstu3");
        utils.readResourceURL(sd);
    }

    @Test
    public void testParseResourceURI_EmptyString() {
        ResourceURIContents contents = utils.parseResourceURI("");
        assertFalse(contents.getResourceURI().isPresent());
        assertFalse(contents.getVersion().isPresent());
    }

    @Test
    public void testParseResourceURI_OnlyVersionSuffix() {
        ResourceURIContents contents = utils.parseResourceURI("|2.0");
        assertFalse(contents.getResourceURI().isPresent());
        assertTrue(contents.getVersion().isPresent());
        assertEquals("2.0", contents.getVersion().get());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseResourceURI_MalformedUriThrows() {
        utils.parseResourceURI("ht!tp://[bad]");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDetermineURIFromTypeCode_UnknownFhirPathThrows() {
        utils.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Unknown");
    }

    @Test(expected = NullPointerException.class)
    public void testDetermineURIFromTypeCode_NullInput() {
        utils.determineURIFromTypeCode(null);
    }

    @Test(expected = NullPointerException.class)
    public void testParseResourceURI_NullInput() {
        utils.parseResourceURI(null);
    }

    @Test(expected = NullPointerException.class)
    public void testReadResourceURI_NullResource() {
        utils.readResourceURI(null);
    }
}
