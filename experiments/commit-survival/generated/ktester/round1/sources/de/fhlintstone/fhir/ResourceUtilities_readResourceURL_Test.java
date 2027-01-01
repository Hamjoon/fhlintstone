package de.fhlintstone.fhir;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import java.lang.reflect.Proxy;
// Add other imports if necessary
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import java.util.stream.Collectors;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MockitoExtension.class)
// test method - therefore stub strictness is relaxed to avoid false "unnecessary stubbing" errors.
@MockitoSettings(strictness = Strictness.LENIENT)
class ResourceUtilities_readResourceURL_Test {

    private static final String RESOURCE_URL = "http://foo.bar/baz";

    /**
     * Target under test - instantiated per test method (no state is shared).
     */
    private IResourceUtilities resourceUtilities;

    /**
     * Test doubles for the {@link IBaseResource} parameter of the focal method.
     */
    @Mock
    private IBaseResource resourceWithoutVersion;

    private org.hl7.fhir.r4.model.MetadataResource r4Resource;

    private org.hl7.fhir.r4b.model.MetadataResource r4bResource;

    private org.hl7.fhir.r5.model.MetadataResource r5Resource;

    private org.hl7.fhir.r4.model.Patient r4NonMetadataResource;

    private org.hl7.fhir.dstu3.model.MetadataResource dstu3Resource;

    static class TestR4MetadataResource extends org.hl7.fhir.r4.model.CapabilityStatement {

        private static final long serialVersionUID = 1L;
    }

    static class TestR4BMetadataResource extends org.hl7.fhir.r4b.model.CapabilityStatement {

        private static final long serialVersionUID = 1L;
    }

    static class TestR5MetadataResource extends org.hl7.fhir.r5.model.CapabilityStatement {

        private static final long serialVersionUID = 1L;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: the object under test
        this.resourceUtilities = new ResourceUtilities();
        // Given: a resource which does not report any FHIR version
        this.resourceWithoutVersion = mock(IBaseResource.class);
        when(this.resourceWithoutVersion.getStructureFhirVersionEnum()).thenReturn(null);
        // Given: a valid R4 metadata resource
        this.r4Resource = mock(org.hl7.fhir.r4.model.MetadataResource.class);
        lenient().when(this.r4Resource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4);
        lenient().when(this.r4Resource.getUrl()).thenReturn(RESOURCE_URL);
        // Given: a valid R4B metadata resource
        this.r4bResource = mock(org.hl7.fhir.r4b.model.MetadataResource.class);
        lenient().when(this.r4bResource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4B);
        lenient().when(this.r4bResource.getUrl()).thenReturn(RESOURCE_URL);
        // Given: a valid R5 metadata resource
        this.r5Resource = mock(org.hl7.fhir.r5.model.MetadataResource.class);
        lenient().when(this.r5Resource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R5);
        lenient().when(this.r5Resource.getUrl()).thenReturn(RESOURCE_URL);
        // Given: an R4 resource which is no MetadataResource
        this.r4NonMetadataResource = mock(org.hl7.fhir.r4.model.Patient.class);
        lenient().when(this.r4NonMetadataResource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4);
        // Given: a resource of an unsupported (legacy) FHIR version
        this.dstu3Resource = mock(org.hl7.fhir.dstu3.model.MetadataResource.class);
        lenient().when(this.dstu3Resource.getStructureFhirVersionEnum()).thenReturn(anyUnsupportedFhirVersion());
    }

    @AfterEach
    void teardownAfterEach() {
        // Release all references so that no test can influence another one.
        this.resourceUtilities = null;
        this.resourceWithoutVersion = null;
        this.r4Resource = null;
        this.r4bResource = null;
        this.r5Resource = null;
        this.r4NonMetadataResource = null;
        this.dstu3Resource = null;
    }

    /**
     * Creates a genuine {@link IBaseResource} implementation (by means of a dynamic proxy) which
     * answers {@code null} to every method call - i.e. a resource which cannot report a version.
     */
    private static IBaseResource createResourceWithoutFhirVersion() {
        return (IBaseResource) Proxy.newProxyInstance(ResourceUtilities_readResourceURL_Test.class.getClassLoader(), new Class<?>[] { IBaseResource.class }, (proxy, method, args) -> {
            switch(method.getName()) {
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == (args == null || args.length == 0 ? null : args[0]);
                case "toString":
                    return "ResourceWithoutFhirVersion";
                default:
                    return null;
            }
        });
    }

    /**
     * Data driven boundary cases for the url string handling.
     */
    static Stream<Arguments> urlBoundaryCases() {
        final String prefix = "http://hl7.org/fhir/CapabilityStatement/";
        final String longUrl = prefix + "a".repeat(10000 - prefix.length());
        return // whitespace only urls are considered "present"
        // whitespace only urls are considered "present"
        Stream.// very long urls are returned verbatim (no truncation / length validation)
        of(// arbitrary URI schemes are accepted (no URI parsing at all)
        Arguments.of("\t\n  ", true, "\t\n  "), // unicode characters are preserved (no percent encoding / charset conversion)
        Arguments.of(longUrl, true, longUrl), // an empty url is NOT substituted by the resource id or name
        Arguments.of("urn:oid:1.2.3.4.5", true, "urn:oid:1.2.3.4.5"), Arguments.of("http://beispiel.de/fhir/ValueSet/größe ä ö ü", true, "http://beispiel.de/fhir/ValueSet/größe ä ö ü"), Arguments.of("", false, null));
    }

    /**
     * All FHIR versions which are NOT supported by the focal method. The concrete enum constants
     * differ between the HAPI releases, therefore they are determined dynamically.
     */
    private static List<FhirVersionEnum> unsupportedFhirVersions() {
        return Arrays.stream(FhirVersionEnum.values()).filter(version -> version != FhirVersionEnum.R4 && version != FhirVersionEnum.R4B && version != FhirVersionEnum.R5).collect(Collectors.toList());
    }

    /**
     * An arbitrary (but deterministic) FHIR version which is rejected by the focal method.
     */
    private static FhirVersionEnum anyUnsupportedFhirVersion() {
        final List<FhirVersionEnum> versions = unsupportedFhirVersions();
        return versions.isEmpty() ? FhirVersionEnum.R4 : versions.get(0);
    }

    /**
     * Data driven source for all unsupported FHIR versions.
     */
    static Stream<Arguments> unsupportedFhirVersionCases() {
        return unsupportedFhirVersions().stream().map(version -> Arguments.of((Object) version));
    }

    /**
     * Creates a test double of an arbitrary (given) metadata resource type which reports the given
     * FHIR version and answers the given url.
     */
//     private static <T extends IBaseResource> T createMetadataResourceDouble(final Class<T> type, final FhirVersionEnum version, final String url) {
//         final T resource = mock(type);
//         lenient().when(resource.getStructureFhirVersionEnum()).thenReturn(version);
//         lenient().when(resource.getUrl()).thenReturn(url);
//         return resource;
//     }

    @Test
    @DisplayName("readResourceURL() returns the url of an R4 MetadataResource")
    void test_ReadResourceURL_WithValidR4Resource() {
        // When
        final Optional<String> url = this.resourceUtilities.readResourceURL(this.r4Resource);
        // Then
        assertTrue(url.isPresent());
        assertEquals(RESOURCE_URL, url.get());
    }

    @Test
    @DisplayName("readResourceURL() returns the url of an R4B MetadataResource")
    void test_ReadResourceURL_WithValidR4BResource() {
        // When
        final Optional<String> url = this.resourceUtilities.readResourceURL(this.r4bResource);
        // Then
        assertTrue(url.isPresent());
        assertEquals(RESOURCE_URL, url.get());
    }

    @Test
    @DisplayName("readResourceURL() returns the url of an R5 MetadataResource")
    void test_ReadResourceURL_WithValidR5Resource() {
        // When
        final Optional<String> url = this.resourceUtilities.readResourceURL(this.r5Resource);
        // Then
        assertTrue(url.isPresent());
        assertEquals(RESOURCE_URL, url.get());
    }

    @Test
    @DisplayName("readResourceURL() returns an empty Optional if the url is missing")
    void test_ReadResourceURL_WithNoUrl() {
        // Given
        when(this.r4Resource.getUrl()).thenReturn("");
        // When
        final Optional<String> url = this.resourceUtilities.readResourceURL(this.r4Resource);
        // Then
        assertFalse(url.isPresent());
    }

    @Test
    @DisplayName("readResourceURL() returns an empty Optional for a non MetadataResource")
    void test_ReadResourceURL_WithNonMetadataResource() {
        // When
        final Optional<String> url = this.resourceUtilities.readResourceURL(this.r4NonMetadataResource);
        // Then
        assertFalse(url.isPresent());
    }

    @Test
    @DisplayName("readResourceURL() must throw an IllegalArgumentException if no FHIR version is reported")
    void test_ReadResourceURL_MustThrowException_OnMissingFhirVersion() {
        // Scenario 1: a mocked resource which reports no FHIR version at all
        final IllegalArgumentException thrownForMock = assertThrows(IllegalArgumentException.class, () -> this.resourceUtilities.readResourceURL(this.resourceWithoutVersion));
        assertEquals("No FHIR version reported for resource", thrownForMock.getMessage());
        // Scenario 2: the very same branch verified with a genuine (non mocked) implementation
        // which is unable to determine its structure FHIR version.
        final IBaseResource genuineResource = createResourceWithoutFhirVersion();
        assertNull(genuineResource.getStructureFhirVersionEnum());
        final IllegalArgumentException thrownForRealObject = assertThrows(IllegalArgumentException.class, () -> this.resourceUtilities.readResourceURL(genuineResource));
        assertEquals("No FHIR version reported for resource", thrownForRealObject.getMessage());
    }

    @Test
    @DisplayName("readResourceURL() must throw an UnsupportedFHIRVersionException for unsupported FHIR versions")
    void test_ReadResourceURL_MustThrowException_OnUnsupportedFhirVersion() {
        // When / Then
        assertThrows(UnsupportedFHIRVersionException.class, () -> this.resourceUtilities.readResourceURL(this.dstu3Resource));
    }

    @Test
    @DisplayName("readResourceURL() evaluates R4 resources (metadata + non metadata, null/empty url)")
    void test_ReadResourceURL_WithR4Resources() {
        // Scenario 1: mocked R4 MetadataResource with a valid url -> url is returned
        final Optional<String> mockedUrl = this.resourceUtilities.readResourceURL(this.r4Resource);
        assertTrue(mockedUrl.isPresent());
        assertEquals(RESOURCE_URL, mockedUrl.get());
        // Scenario 2: a genuine R4 MetadataResource (subclass) -> instanceof matching works
        final TestR4MetadataResource realResource = new TestR4MetadataResource();
        realResource.setUrl("http://example.de/fhir/ValueSet/test");
        assertEquals(FhirVersionEnum.R4, realResource.getStructureFhirVersionEnum());
        final Optional<String> realUrl = this.resourceUtilities.readResourceURL(realResource);
        assertTrue(realUrl.isPresent());
        assertEquals("http://example.de/fhir/ValueSet/test", realUrl.get());
        // Scenario 3: an R4 resource which is NOT a MetadataResource -> empty Optional
        assertFalse(this.resourceUtilities.readResourceURL(this.r4NonMetadataResource).isPresent());
        assertFalse(this.resourceUtilities.readResourceURL(new org.hl7.fhir.r4.model.Patient()).isPresent());
        // Scenario 4: an R4 MetadataResource whose url is null -> empty Optional
        final TestR4MetadataResource nullUrlResource = new TestR4MetadataResource();
        assertNull(nullUrlResource.getUrl());
        assertFalse(this.resourceUtilities.readResourceURL(nullUrlResource).isPresent());
        // Scenario 5: an R4 MetadataResource whose url is assigned an empty string. The HAPI model
        // normalises empty values to null, therefore no usable url exists -> empty Optional.
        final TestR4MetadataResource emptyUrlResource = new TestR4MetadataResource();
        emptyUrlResource.setUrl("");
        assertNull(emptyUrlResource.getUrl());
        assertFalse(this.resourceUtilities.readResourceURL(emptyUrlResource).isPresent());
    }

    @Test
    @DisplayName("readResourceURL() evaluates R4B resources (metadata + non metadata, cross version mismatch)")
    void test_ReadResourceURL_WithR4BResources() {
        // Scenario 1: mocked R4B MetadataResource with a valid url
        final Optional<String> mockedUrl = this.resourceUtilities.readResourceURL(this.r4bResource);
        assertTrue(mockedUrl.isPresent());
        assertEquals(RESOURCE_URL, mockedUrl.get());
        // Scenario 2: an R4B MetadataResource reporting FHIR version R4B with a valid url
        final org.hl7.fhir.r4b.model.MetadataResource realResource = createMetadataResourceDouble(org.hl7.fhir.r4b.model.MetadataResource.class, FhirVersionEnum.R4B, "http://hl7.org/fhir/4.3/CapabilityStatement/r4b-example");
        assertEquals(FhirVersionEnum.R4B, realResource.getStructureFhirVersionEnum());
        final Optional<String> realUrl = this.resourceUtilities.readResourceURL(realResource);
        assertTrue(realUrl.isPresent());
        assertEquals("http://hl7.org/fhir/4.3/CapabilityStatement/r4b-example", realUrl.get());
        // Scenario 3: an R4B resource which is NOT a MetadataResource -> empty Optional
        assertFalse(this.resourceUtilities.readResourceURL(new org.hl7.fhir.r4b.model.Patient()).isPresent());
        // Scenario 4: an R4B MetadataResource with a null url -> empty Optional
        final org.hl7.fhir.r4b.model.MetadataResource nullUrlResource = createMetadataResourceDouble(org.hl7.fhir.r4b.model.MetadataResource.class, FhirVersionEnum.R4B, null);
        assertNull(nullUrlResource.getUrl());
        assertFalse(this.resourceUtilities.readResourceURL(nullUrlResource).isPresent());
        // Scenario 5: inconsistent resource - an R4 MetadataResource which reports FHIR version
        // R4B. The switch dispatches solely on the reported version, therefore no url is read.
        final org.hl7.fhir.r4.model.MetadataResource inconsistent = mock(org.hl7.fhir.r4.model.MetadataResource.class);
        lenient().when(inconsistent.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4B);
        lenient().when(inconsistent.getUrl()).thenReturn(RESOURCE_URL);
        assertFalse(this.resourceUtilities.readResourceURL(inconsistent).isPresent());
    }

    @Test
    @DisplayName("readResourceURL() evaluates R5 resources (metadata + non metadata, empty url)")
    void test_ReadResourceURL_WithR5Resources() {
        // Scenario 1: mocked R5 MetadataResource with a valid url
        final Optional<String> mockedUrl = this.resourceUtilities.readResourceURL(this.r5Resource);
        assertTrue(mockedUrl.isPresent());
        assertEquals(RESOURCE_URL, mockedUrl.get());
        // Scenario 2: an R5 MetadataResource reporting FHIR version R5 with a valid url
        final org.hl7.fhir.r5.model.MetadataResource realResource = createMetadataResourceDouble(org.hl7.fhir.r5.model.MetadataResource.class, FhirVersionEnum.R5, "http://hl7.org/fhir/CapabilityStatement/r5-example");
        assertEquals(FhirVersionEnum.R5, realResource.getStructureFhirVersionEnum());
        final Optional<String> realUrl = this.resourceUtilities.readResourceURL(realResource);
        assertTrue(realUrl.isPresent());
        assertEquals("http://hl7.org/fhir/CapabilityStatement/r5-example", realUrl.get());
        // Scenario 3: an R5 resource which is NOT a MetadataResource -> empty Optional
        assertFalse(this.resourceUtilities.readResourceURL(new org.hl7.fhir.r5.model.Patient()).isPresent());
        // Scenario 4: an R5 MetadataResource with an empty url -> empty Optional
        final org.hl7.fhir.r5.model.MetadataResource emptyUrlResource = createMetadataResourceDouble(org.hl7.fhir.r5.model.MetadataResource.class, FhirVersionEnum.R5, "");
        assertFalse(this.resourceUtilities.readResourceURL(emptyUrlResource).isPresent());
    }

    @ParameterizedTest(name = "[{index}] {0} is rejected with UnsupportedFHIRVersionException")
    @EnumSource(value = FhirVersionEnum.class, names = { "DSTU_3", "DSTU_1_0" })
    @DisplayName("readResourceURL() throws UnsupportedFHIRVersionException for unsupported FHIR versions")
    void test_ReadResourceURL_MustThrowException_OnUnsupportedFhirVersions(final FhirVersionEnum fhirVersion) {
        // Given: a resource reporting an unsupported (legacy) FHIR version
        final IBaseResource resource = mock(IBaseResource.class);
        when(resource.getStructureFhirVersionEnum()).thenReturn(fhirVersion);
        // When / Then: the default branch of the switch is entered and the exception is thrown
        final UnsupportedFHIRVersionException thrown = assertThrows(UnsupportedFHIRVersionException.class, () -> this.resourceUtilities.readResourceURL(resource));
        assertNotNull(thrown);
    }

    @Test
    @DisplayName("readResourceURL() never returns null and passes the raw url through verbatim")
    void test_ReadResourceURL_ReturnValueContract() {
        // Given: a url containing query parameters, a fragment and special characters
        final String specialUrl = "http://example.com/fhir/NamingSystem/system-with-special-chars?x=1&y=2#frag";
        final TestR4MetadataResource resource = new TestR4MetadataResource();
        resource.setUrl(specialUrl);
        // When
        final Optional<String> result = this.resourceUtilities.readResourceURL(resource);
        // Then: the raw url is returned unchanged (no trimming, encoding or validation)
        assertNotNull(result, "readResourceURL() must never return a null Optional");
        assertTrue(result.isPresent());
        assertEquals(specialUrl, result.get());
        // And: the "no usable url" path also yields a non null (but empty) Optional
        final Optional<String> emptyResult = this.resourceUtilities.readResourceURL(new TestR4MetadataResource());
        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());
        // And: the failure paths signal via exceptions instead of returning null
        assertThrows(IllegalArgumentException.class, () -> this.resourceUtilities.readResourceURL(this.resourceWithoutVersion));
        assertThrows(UnsupportedFHIRVersionException.class, () -> this.resourceUtilities.readResourceURL(this.dstu3Resource));
        // Note: the XSlf4j hooks (logger.entry(...), logger.exit(...) resp. logger.throwing(...))
        // are static facade calls of the generated logger. They are exercised by every invocation
        // above and neither alter the returned value nor the thrown exception.
    }

    @Test
    @DisplayName("readResourceURL() does not guard against null and propagates foreign exceptions as is")
    void test_ReadResourceURL_DefensiveHandlingOfNullAndFailingResources() {
        // Scenario 1: a null resource is not rejected explicitly -> NullPointerException
        assertThrows(NullPointerException.class, () -> this.resourceUtilities.readResourceURL(null));
        // Scenario 2: an exception raised while querying the FHIR version is propagated unchanged
        // (i.e. it is NOT translated into IllegalArgumentException / UnsupportedFHIRVersionException)
        final IBaseResource brokenResource = mock(IBaseResource.class);
        final IllegalStateException failure = new IllegalStateException("broken context");
        when(brokenResource.getStructureFhirVersionEnum()).thenThrow(failure);
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> this.resourceUtilities.readResourceURL(brokenResource));
        assertSame(failure, thrown);
    }

    @Test
    @DisplayName("readResourceURL() covers the remaining R5 branches (null url, subclass, concrete type, mismatch)")
    void test_ReadResourceURL_R5AdditionalCoverage() {
        // Scenario 1: an R5 MetadataResource with a null url -> empty Optional
        final org.hl7.fhir.r5.model.MetadataResource nullUrlResource = createMetadataResourceDouble(org.hl7.fhir.r5.model.MetadataResource.class, FhirVersionEnum.R5, null);
        assertNull(nullUrlResource.getUrl());
        assertFalse(this.resourceUtilities.readResourceURL(nullUrlResource).isPresent());
        // Scenario 2: a further R5 metadata resource double -> the url is wrapped into the Optional
        final org.hl7.fhir.r5.model.MetadataResource subclass = createMetadataResourceDouble(org.hl7.fhir.r5.model.MetadataResource.class, FhirVersionEnum.R5, "http://example.de/fhir/CodeSystem/r5-sub");
        assertEquals(Optional.of("http://example.de/fhir/CodeSystem/r5-sub"), this.resourceUtilities.readResourceURL(subclass));
        // Scenario 3: a concrete metadata resource shipped by the HAPI model (R4 flavour)
        final org.hl7.fhir.r4.model.ValueSet valueSet = new org.hl7.fhir.r4.model.ValueSet();
        valueSet.setUrl("http://hl7.org/fhir/ValueSet/r4-vs");
        assertEquals(Optional.of("http://hl7.org/fhir/ValueSet/r4-vs"), this.resourceUtilities.readResourceURL(valueSet));
        // Scenario 4: cross version inconsistency - a resource reporting FHIR version R4 although it
        // is no R4 MetadataResource. The R4 branch requires an org.hl7.fhir.r4.model.MetadataResource,
        // hence no url is found.
        final org.hl7.fhir.r5.model.MetadataResource inconsistent = mock(org.hl7.fhir.r5.model.MetadataResource.class);
        lenient().when(inconsistent.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4);
        lenient().when(inconsistent.getUrl()).thenReturn(RESOURCE_URL);
        assertFalse(this.resourceUtilities.readResourceURL(inconsistent).isPresent());
    }

    @Test
    @DisplayName("readResourceURL() covers the remaining R4B branches (subclass, blank url, no fallback)")
    void test_ReadResourceURL_R4BAdditionalCoverage() {
        // Scenario 1: an R4B metadata resource double carrying a url
        final org.hl7.fhir.r4b.model.MetadataResource subclass = createMetadataResourceDouble(org.hl7.fhir.r4b.model.MetadataResource.class, FhirVersionEnum.R4B, "http://example.de/fhir/PlanDefinition/r4b-sub");
        assertEquals(Optional.of("http://example.de/fhir/PlanDefinition/r4b-sub"), this.resourceUtilities.readResourceURL(subclass));
        // Scenario 2: a blank (but not empty) url - Strings.isNullOrEmpty() does not trim,
        // therefore the blank value is wrapped into the Optional.
        final org.hl7.fhir.r4b.model.MetadataResource blankUrlResource = createMetadataResourceDouble(org.hl7.fhir.r4b.model.MetadataResource.class, FhirVersionEnum.R4B, " ");
        assertEquals(Optional.of(" "), this.resourceUtilities.readResourceURL(blankUrlResource));
        // Scenario 3: an R4B resource carrying an id and a meta profile must NOT be used as a
        // fallback source for the url.
        final org.hl7.fhir.r4b.model.Patient patient = new org.hl7.fhir.r4b.model.Patient();
        patient.setId("some-patient-id");
        patient.getMeta().addProfile("http://example.de/fhir/StructureDefinition/patient");
        assertFalse(this.resourceUtilities.readResourceURL(patient).isPresent());
    }

    @ParameterizedTest(name = "[{index}] url=''{0}'' -> present: {1}")
    @MethodSource("urlBoundaryCases")
    @DisplayName("readResourceURL() honours the Strings.isNullOrEmpty() semantics for the url")
    void test_ReadResourceURL_UrlStringBoundaryConditions(final String url, final boolean expectedPresent, final String expectedValue) {
        // Given: an R4 metadata resource with the given url, id and name
        final TestR4MetadataResource resource = new TestR4MetadataResource();
        resource.setUrl(url);
        resource.setId("some-id");
        resource.setName("Some Name");
        // When
        final Optional<String> result = assertDoesNotThrow(() -> this.resourceUtilities.readResourceURL(resource));
        // Then
        assertNotNull(result);
        assertEquals(expectedPresent, result.isPresent());
        if (expectedPresent) {
            assertEquals(expectedValue, result.get());
        }
    }

    @Test
    @DisplayName("readResourceURL() rejects further legacy versions and reads the FHIR version exactly once")
    void test_ReadResourceURL_AdditionalUnsupportedVersions() {
        // Scenario 1: every remaining legacy version hits the default branch
        for (final FhirVersionEnum version : unsupportedFhirVersions()) {
            final IBaseResource resource = mock(IBaseResource.class);
            when(resource.getStructureFhirVersionEnum()).thenReturn(version);
            final UnsupportedFHIRVersionException thrown = assertThrows(UnsupportedFHIRVersionException.class, () -> this.resourceUtilities.readResourceURL(resource), () -> version.name() + " must be rejected with UnsupportedFHIRVersionException");
            assertNotNull(thrown);
        }
        // Scenario 2: the pre configured legacy model resource is rejected as well
        assertThrows(UnsupportedFHIRVersionException.class, () -> this.resourceUtilities.readResourceURL(this.dstu3Resource));
        // Scenario 3: the FHIR version is queried exactly once per invocation - an inconsistent
        // subsequent answer therefore cannot change the executed branch.
        final org.hl7.fhir.r4.model.MetadataResource flakyResource = mock(org.hl7.fhir.r4.model.MetadataResource.class);
        when(flakyResource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4, anyUnsupportedFhirVersion());
        when(flakyResource.getUrl()).thenReturn(RESOURCE_URL);
        final Optional<String> result = assertDoesNotThrow(() -> this.resourceUtilities.readResourceURL(flakyResource));
        assertEquals(Optional.of(RESOURCE_URL), result);
        verify(flakyResource, times(1)).getStructureFhirVersionEnum();
    }

    @Test
    @DisplayName("readResourceURL() works with concrete metadata resource subtypes of R4, R4B and R5")
    void test_ReadResourceURL_ConcreteMetadataResourceSubtypes() {
        // Scenario 1: R4 CapabilityStatement (a well known MetadataResource subtype)
        final org.hl7.fhir.r4.model.CapabilityStatement capabilityStatement = new org.hl7.fhir.r4.model.CapabilityStatement();
        capabilityStatement.setUrl("http://hl7.org/fhir/CapabilityStatement/hl7.fhir.core");
        assertEquals(Optional.of("http://hl7.org/fhir/CapabilityStatement/hl7.fhir.core"), this.resourceUtilities.readResourceURL(capabilityStatement));
        // Scenario 2: R4 StructureDefinition without a url -> empty Optional
        final org.hl7.fhir.r4.model.StructureDefinition structureDefinition = new org.hl7.fhir.r4.model.StructureDefinition();
        assertNull(structureDefinition.getUrl());
        assertFalse(this.resourceUtilities.readResourceURL(structureDefinition).isPresent());
        // Scenario 3: an R4B metadata resource with a url
        final org.hl7.fhir.r4b.model.MetadataResource codeSystemLike = createMetadataResourceDouble(org.hl7.fhir.r4b.model.MetadataResource.class, FhirVersionEnum.R4B, "http://fhir.de/CodeSystem/dimdi/icd-10-gm");
        assertEquals(Optional.of("http://fhir.de/CodeSystem/dimdi/icd-10-gm"), this.resourceUtilities.readResourceURL(codeSystemLike));
        // Scenario 4: an R5 metadata resource with an empty url -> empty Optional
        final org.hl7.fhir.r5.model.MetadataResource conceptMapLike = createMetadataResourceDouble(org.hl7.fhir.r5.model.MetadataResource.class, FhirVersionEnum.R5, "");
        assertFalse(this.resourceUtilities.readResourceURL(conceptMapLike).isPresent());
    }

    @Test
    @DisplayName("readResourceURL() is stateless, read only and behaves deterministically under parallel invocation")
    void test_ReadResourceURL_StatelessnessAndSideEffectFreedom() throws Exception {
        // Scenario 1: repeated invocations return distinct but equal results (no caching/degrading)
        final TestR4MetadataResource resource = new TestR4MetadataResource();
        resource.setUrl(RESOURCE_URL);
        final Optional<String> first = this.resourceUtilities.readResourceURL(resource);
        final Optional<String> second = this.resourceUtilities.readResourceURL(resource);
        assertNotSame(first, second);
        assertEquals(first, second);
        assertTrue(first.isPresent());
        assertEquals(RESOURCE_URL, first.get());
        // Scenario 2: the method is read only - only the version lookup and the url accessor
        // are invoked, nothing else touches the supplied resource.
        final org.hl7.fhir.r4.model.MetadataResource mockResource = mock(org.hl7.fhir.r4.model.MetadataResource.class);
        when(mockResource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4);
        when(mockResource.getUrl()).thenReturn(RESOURCE_URL);
        assertEquals(Optional.of(RESOURCE_URL), this.resourceUtilities.readResourceURL(mockResource));
        verify(mockResource, times(1)).getStructureFhirVersionEnum();
        verify(mockResource, times(1)).getUrl();
        verifyNoMoreInteractions(mockResource);
        // Scenario 3: aggregated negative path sweep - all "no usable url" combinations collapse
        // to Optional.empty() instead of null or an exception.
        final List<IBaseResource> negativeResources = Arrays.asList(new org.hl7.fhir.r4.model.Patient(), new org.hl7.fhir.r4b.model.Patient(), new org.hl7.fhir.r5.model.Patient(), new TestR4MetadataResource());
        for (final IBaseResource candidate : negativeResources) {
            final Optional<String> result = assertDoesNotThrow(() -> this.resourceUtilities.readResourceURL(candidate));
            assertNotNull(result);
            assertTrue(result.isEmpty(), "Expected an empty Optional for " + candidate.getClass().getName());
        }
        // Scenario 4: concurrent invocations of the singleton component - only local variables
        // are used, therefore the result is deterministic.
        final IResourceUtilities target = this.resourceUtilities;
        final TestR4MetadataResource sharedResource = new TestR4MetadataResource();
        sharedResource.setUrl("http://hl7.org/fhir/NamingSystem/example");
        final ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            final CountDownLatch startSignal = new CountDownLatch(1);
            final Callable<Optional<String>> invocation = () -> {
                startSignal.await();
                return target.readResourceURL(sharedResource);
            };
            final Future<Optional<String>> futureOne = executor.submit(invocation);
            final Future<Optional<String>> futureTwo = executor.submit(invocation);
            startSignal.countDown();
            assertEquals(Optional.of("http://hl7.org/fhir/NamingSystem/example"), futureOne.get(10, TimeUnit.SECONDS));
            assertEquals(Optional.of("http://hl7.org/fhir/NamingSystem/example"), futureTwo.get(10, TimeUnit.SECONDS));
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("readResourceURL() propagates exceptions thrown by the url accessor unchanged")
    void test_ReadResourceURL_PropagatesUrlAccessorFailures() {
        // Scenario 1: R4 branch - the instanceof match succeeds but getUrl() fails
        final org.hl7.fhir.r4.model.MetadataResource brokenR4 = mock(org.hl7.fhir.r4.model.MetadataResource.class);
        final RuntimeException r4Failure = new RuntimeException("broken url accessor");
        when(brokenR4.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4);
        when(brokenR4.getUrl()).thenThrow(r4Failure);
        final RuntimeException thrownR4 = assertThrows(RuntimeException.class, () -> this.resourceUtilities.readResourceURL(brokenR4));
        assertSame(r4Failure, thrownR4);
        // Scenario 2: R4B branch - same behaviour, independent of the selected switch case
        final org.hl7.fhir.r4b.model.MetadataResource brokenR4B = mock(org.hl7.fhir.r4b.model.MetadataResource.class);
        final IllegalStateException r4bFailure = new IllegalStateException("r4b model not initialised");
        when(brokenR4B.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4B);
        when(brokenR4B.getUrl()).thenThrow(r4bFailure);
        final IllegalStateException thrownR4B = assertThrows(IllegalStateException.class, () -> this.resourceUtilities.readResourceURL(brokenR4B));
        assertSame(r4bFailure, thrownR4B);
        // Scenario 3: R5 branch - a throwing accessor is NOT confused with a null url
        // (Strings.isNullOrEmpty(null) would yield Optional.empty(), here the NPE propagates).
        final org.hl7.fhir.r5.model.MetadataResource brokenR5 = mock(org.hl7.fhir.r5.model.MetadataResource.class);
        final NullPointerException r5Failure = new NullPointerException();
        when(brokenR5.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R5);
        when(brokenR5.getUrl()).thenThrow(r5Failure);
        final NullPointerException thrownR5 = assertThrows(NullPointerException.class, () -> this.resourceUtilities.readResourceURL(brokenR5));
        assertSame(r5Failure, thrownR5);
    }
}