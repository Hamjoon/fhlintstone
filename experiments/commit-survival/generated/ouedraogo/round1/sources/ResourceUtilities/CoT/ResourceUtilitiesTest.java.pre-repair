/*
 * Unit tests for de.fhlintstone.fhir.ResourceUtilities
 */
package de.fhlintstone.fhir;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import org.hamcrest.Matchers;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link ResourceUtilities}.
 *
 * <p>Real HAPI FHIR model objects are used wherever possible; {@link IBaseResource} is only
 * stubbed with Mockito for the cases that cannot be built with real objects (missing /
 * unsupported FHIR version).
 */
public class ResourceUtilitiesTest {

    private static final String PATIENT_URL = "http://hl7.org/fhir/StructureDefinition/Patient";

    private ResourceUtilities utilities;

    @Before
    public void setUp() {
        utilities = new ResourceUtilities();
    }

    // ------------------------------------------------------------------------
    // readResourceURL(IBaseResource)
    // ------------------------------------------------------------------------

    @Test
    public void readResourceURLShouldReturnUrlOfR4MetadataResource() {
        final org.hl7.fhir.r4.model.StructureDefinition resource =
                new org.hl7.fhir.r4.model.StructureDefinition();
        resource.setUrl(PATIENT_URL);

        final Optional<String> result = utilities.readResourceURL(resource);

        assertEquals(Optional.of(PATIENT_URL), result);
    }

    @Test
    public void readResourceURLShouldReturnUrlOfR4BMetadataResource() {
        final org.hl7.fhir.r4b.model.StructureDefinition resource =
                new org.hl7.fhir.r4b.model.StructureDefinition();
        resource.setUrl(PATIENT_URL);

        assertEquals(Optional.of(PATIENT_URL), utilities.readResourceURL(resource));
    }

    @Test
    public void readResourceURLShouldReturnUrlOfR5MetadataResource() {
        final org.hl7.fhir.r5.model.StructureDefinition resource =
                new org.hl7.fhir.r5.model.StructureDefinition();
        resource.setUrl(PATIENT_URL);

        assertEquals(Optional.of(PATIENT_URL), utilities.readResourceURL(resource));
    }

    @Test
    public void readResourceURLShouldReturnEmptyWhenResourceHasNoUrl() {
        final org.hl7.fhir.r4.model.StructureDefinition resource =
                new org.hl7.fhir.r4.model.StructureDefinition();

        assertEquals(Optional.empty(), utilities.readResourceURL(resource));
    }

    @Test
    public void readResourceURLShouldReturnEmptyWhenUrlIsEmptyString() {
        final org.hl7.fhir.r4.model.StructureDefinition resource =
                new org.hl7.fhir.r4.model.StructureDefinition();
        resource.setUrl("");

        assertEquals(Optional.empty(), utilities.readResourceURL(resource));
    }

    @Test
    public void readResourceURLShouldReturnRawUrlIncludingVersionSuffix() {
        final org.hl7.fhir.r4.model.StructureDefinition resource =
                new org.hl7.fhir.r4.model.StructureDefinition();
        resource.setUrl(PATIENT_URL + "|4.0.1");

        // readResourceURL does NOT strip the version suffix
        assertEquals(Optional.of(PATIENT_URL + "|4.0.1"), utilities.readResourceURL(resource));
    }

    @Test
    public void readResourceURLShouldReturnEmptyForResourceThatIsNoMetadataResource() {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(resource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4);

        assertEquals(Optional.empty(), utilities.readResourceURL(resource));
    }

    @Test
    public void readResourceURLShouldThrowWhenNoFhirVersionIsReported() {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(resource.getStructureFhirVersionEnum()).thenReturn(null);

        final IllegalArgumentException exception = expectException(
                IllegalArgumentException.class, () -> utilities.readResourceURL(resource));

        assertThat(exception.getMessage(), Matchers.is("No FHIR version reported for resource"));
    }

    @Test
    public void readResourceURLShouldThrowForUnsupportedFhirVersion() {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(resource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.DSTU3);

        expectException(UnsupportedFHIRVersionException.class,
                () -> utilities.readResourceURL(resource));
    }

    // ------------------------------------------------------------------------
    // readResourceURI(IBaseResource)
    // ------------------------------------------------------------------------

    @Test
    public void readResourceURIShouldSplitUrlIntoUriAndVersion() {
        final org.hl7.fhir.r4.model.StructureDefinition resource =
                new org.hl7.fhir.r4.model.StructureDefinition();
        resource.setUrl(PATIENT_URL + "|4.0.1");

        final IResourceUtilities.ResourceURIContents contents = utilities.readResourceURI(resource);

        assertNotNull(contents);
        assertEquals(Optional.of(URI.create(PATIENT_URL)), uriOf(contents));
        assertEquals(Optional.of("4.0.1"), versionOf(contents));
    }

    @Test
    public void readResourceURIShouldReturnEmptyVersionWhenUrlHasNoSuffix() {
        final org.hl7.fhir.r4.model.StructureDefinition resource =
                new org.hl7.fhir.r4.model.StructureDefinition();
        resource.setUrl(PATIENT_URL);

        final IResourceUtilities.ResourceURIContents contents = utilities.readResourceURI(resource);

        assertEquals(Optional.of(URI.create(PATIENT_URL)), uriOf(contents));
        assertEquals(Optional.empty(), versionOf(contents));
    }

    @Test
    public void readResourceURIShouldReturnEmptyContentsWhenResourceHasNoUrl() {
        final org.hl7.fhir.r4.model.StructureDefinition resource =
                new org.hl7.fhir.r4.model.StructureDefinition();

        final IResourceUtilities.ResourceURIContents contents = utilities.readResourceURI(resource);

        assertNotNull(contents);
        assertEquals(Optional.empty(), uriOf(contents));
        assertEquals(Optional.empty(), versionOf(contents));
    }

    @Test
    public void readResourceURIShouldThrowForMalformedUrl() {
        final org.hl7.fhir.r4.model.StructureDefinition resource =
                new org.hl7.fhir.r4.model.StructureDefinition();
        resource.setUrl("http://hl7.org/fhir/Structure Definition/Patient");

        final IllegalArgumentException exception = expectException(
                IllegalArgumentException.class, () -> utilities.readResourceURI(resource));

        assertThat(exception.getMessage(), Matchers.containsString("Malformed resource URI"));
    }

    // ------------------------------------------------------------------------
    // parseResourceURI(String)
    // ------------------------------------------------------------------------

    @Test
    public void parseResourceURIWithoutVersionSuffix() {
        final IResourceUtilities.ResourceURIContents contents =
                utilities.parseResourceURI(PATIENT_URL);

        assertEquals(Optional.of(URI.create(PATIENT_URL)), uriOf(contents));
        assertEquals(Optional.empty(), versionOf(contents));
    }

    @Test
    public void parseResourceURIWithVersionSuffix() {
        final IResourceUtilities.ResourceURIContents contents =
                utilities.parseResourceURI(PATIENT_URL + "|4.0.1");

        assertEquals(Optional.of(URI.create(PATIENT_URL)), uriOf(contents));
        assertEquals(Optional.of("4.0.1"), versionOf(contents));
    }

    @Test
    public void parseResourceURIWithEmptyVersionSuffix() {
        final IResourceUtilities.ResourceURIContents contents =
                utilities.parseResourceURI(PATIENT_URL + "|");

        assertEquals(Optional.of(URI.create(PATIENT_URL)), uriOf(contents));
        assertEquals(Optional.of(""), versionOf(contents));
    }

    @Test
    public void parseResourceURIWithOnlyVersionSuffix() {
        final IResourceUtilities.ResourceURIContents contents =
                utilities.parseResourceURI("|1.0.0");

        assertEquals(Optional.empty(), uriOf(contents));
        assertEquals(Optional.of("1.0.0"), versionOf(contents));
    }

    @Test
    public void parseResourceURIOfEmptyString() {
        final IResourceUtilities.ResourceURIContents contents = utilities.parseResourceURI("");

        assertNotNull(contents);
        assertEquals(Optional.empty(), uriOf(contents));
        assertEquals(Optional.empty(), versionOf(contents));
    }

    @Test
    public void parseResourceURISplitsAtFirstPipeOnly() {
        final IResourceUtilities.ResourceURIContents contents =
                utilities.parseResourceURI(PATIENT_URL + "|4.0.1|5.0.0");

        assertEquals(Optional.of(URI.create(PATIENT_URL)), uriOf(contents));
        assertEquals(Optional.of("4.0.1|5.0.0"), versionOf(contents));
    }

    @Test
    public void parseResourceURIWithRelativeName() {
        final IResourceUtilities.ResourceURIContents contents =
                utilities.parseResourceURI("Patient");

        assertEquals(Optional.of(URI.create("Patient")), uriOf(contents));
        assertEquals(Optional.empty(), versionOf(contents));
    }

    @Test
    public void parseResourceURIWithUrn() {
        final IResourceUtilities.ResourceURIContents contents =
                utilities.parseResourceURI("urn:oid:1.2.3|2");

        assertEquals(Optional.of(URI.create("urn:oid:1.2.3")), uriOf(contents));
        assertEquals(Optional.of("2"), versionOf(contents));
    }

    @Test
    public void parseResourceURIRejectsMalformedUri() {
        final IllegalArgumentException exception = expectException(
                IllegalArgumentException.class,
                () -> utilities.parseResourceURI("http://hl7.org/fhir/Structure Definition/Patient"));

        assertThat(exception.getMessage(),
                Matchers.is("Malformed resource URI: http://hl7.org/fhir/Structure Definition/Patient"));
    }

    @Test
    public void parseResourceURIErrorMessageUsesUriWithoutVersionSuffix() {
        final IllegalArgumentException exception = expectException(
                IllegalArgumentException.class, () -> utilities.parseResourceURI("http://a b|1.0.0"));

        assertThat(exception.getMessage(), Matchers.is("Malformed resource URI: http://a b"));
    }

    @Test
    public void parseResourceURIRejectsNullInput() {
        expectException(NullPointerException.class, () -> utilities.parseResourceURI(null));
    }

    // ------------------------------------------------------------------------
    // determineURIFromTypeCode(String)
    // ------------------------------------------------------------------------

    @Test
    public void determineURIFromTypeCodeShouldPrefixShortTypeCode() {
        final URI result = utilities.determineURIFromTypeCode("Patient");

        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/Patient"), result);
        assertThat(result.toString(), Matchers.startsWith("http://hl7.org/fhir/StructureDefinition/"));
    }

    @Test
    public void determineURIFromTypeCodeShouldMapAllFhirPathSystemTypes() {
        final Map<String, String> expected = new LinkedHashMap<>();
        expected.put("http://hl7.org/fhirpath/System.Boolean",
                "http://hl7.org/fhir/StructureDefinition/boolean");
        expected.put("http://hl7.org/fhirpath/System.String",
                "http://hl7.org/fhir/StructureDefinition/string");
        expected.put("http://hl7.org/fhirpath/System.Integer",
                "http://hl7.org/fhir/StructureDefinition/integer");
        expected.put("http://hl7.org/fhirpath/System.Long",
                "http://hl7.org/fhir/StructureDefinition/integer64");
        expected.put("http://hl7.org/fhirpath/System.Decimal",
                "http://hl7.org/fhir/StructureDefinition/decimal");
        expected.put("http://hl7.org/fhirpath/System.DateTime",
                "http://hl7.org/fhir/StructureDefinition/dateTime");
        expected.put("http://hl7.org/fhirpath/System.Time",
                "http://hl7.org/fhir/StructureDefinition/time");
        expected.put("http://hl7.org/fhirpath/System.Quantity",
                "http://hl7.org/fhir/StructureDefinition/Quantity");

        for (final Map.Entry<String, String> entry : expected.entrySet()) {
            assertEquals("Mapping for " + entry.getKey(),
                    URI.create(entry.getValue()), utilities.determineURIFromTypeCode(entry.getKey()));
        }
    }

    @Test
    public void determineURIFromTypeCodeShouldKeepAbsoluteHttpUrl() {
        final String url = "http://hl7.org/fhir/CodeSystem/example";

        assertEquals(URI.create(url), utilities.determineURIFromTypeCode(url));
    }

    @Test
    public void determineURIFromTypeCodeShouldKeepAbsoluteHttpsUrl() {
        final String url = "https://example.org/StructureDefinition/example";

        assertEquals(URI.create(url), utilities.determineURIFromTypeCode(url));
    }

    @Test
    public void determineURIFromTypeCodeShouldThrowForUnknownFhirPathType() {
        final IllegalArgumentException exception = expectException(IllegalArgumentException.class,
                () -> utilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Foo"));

        assertThat(exception.getMessage(),
                Matchers.is("Unknown FHIRpath type http://hl7.org/fhirpath/System.Foo"));
    }

    @Test
    public void determineURIFromTypeCodeShouldHandleEmptyTypeCode() {
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/"),
                utilities.determineURIFromTypeCode(""));
    }

    @Test
    public void determineURIFromTypeCodeShouldThrowForNullTypeCode() {
        expectException(NullPointerException.class, () -> utilities.determineURIFromTypeCode(null));
    }

    @Test
    public void determineURIFromTypeCodeShouldThrowForIllegalCharacters() {
        expectException(IllegalArgumentException.class,
                () -> utilities.determineURIFromTypeCode("Patient with spaces"));
    }

    // ------------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------------

    /**
     * Runs {@code runnable} and returns the thrown exception of the expected type; fails the test
     * if no (or a different) exception is thrown.
     */
    private static <T extends Throwable> T expectException(final Class<T> expectedType,
                                                           final Runnable runnable) {
        try {
            runnable.run();
        } catch (final Throwable thrown) {
            assertThat("Unexpected exception type", thrown, Matchers.instanceOf(expectedType));
            return expectedType.cast(thrown);
        }
        fail("Expected " + expectedType.getName() + " to be thrown");
        return null; // not reached
    }

    private static Optional<URI> uriOf(final IResourceUtilities.ResourceURIContents contents) {
        return asOptional(valueOfType(contents, URI.class));
    }

    private static Optional<String> versionOf(final IResourceUtilities.ResourceURIContents contents) {
        return asOptional(valueOfType(contents, String.class));
    }

    @SuppressWarnings("unchecked")
    private static <T> Optional<T> asOptional(final Optional<?> optional) {
        return (Optional<T>) optional;
    }

    /**
     * Reads the {@link Optional} member of a {@link IResourceUtilities.ResourceURIContents} that
     * carries values of {@code valueType}. The member is located by its generic type so that the
     * test does not depend on the accessor naming convention (bean style {@code getUri()} vs.
     * record style {@code uri()}) of that value class.
     */
    private static Optional<?> valueOfType(final IResourceUtilities.ResourceURIContents contents,
                                           final Class<?> valueType) {
        assertNotNull("Resource URI contents must not be null", contents);

        for (final Method method : contents.getClass().getDeclaredMethods()) {
            if (method.getParameterCount() != 0 || method.isSynthetic()) {
                continue;
            }
            if (isOptionalOf(method.getGenericReturnType(), valueType)) {
                method.setAccessible(true);
                try {
                    return (Optional<?>) method.invoke(contents);
                } catch (final ReflectiveOperationException e) {
                    throw new AssertionError("Unable to read resource URI contents", e);
                }
            }
        }

        for (final Field field : contents.getClass().getDeclaredFields()) {
            if (field.isSynthetic()) {
                continue;
            }
            if (isOptionalOf(field.getGenericType(), valueType)) {
                field.setAccessible(true);
                try {
                    return (Optional<?>) field.get(contents);
                } catch (final ReflectiveOperationException e) {
                    throw new AssertionError("Unable to read resource URI contents", e);
                }
            }
        }

        throw new AssertionError("No Optional<" + valueType.getSimpleName()
                + "> member found in " + contents.getClass().getName());
    }

    private static boolean isOptionalOf(final Type type, final Class<?> valueType) {
        return type instanceof final ParameterizedType parameterizedType
                && Optional.class.equals(parameterizedType.getRawType())
                && parameterizedType.getActualTypeArguments().length == 1
                && parameterizedType.getActualTypeArguments()[0] instanceof final Class<?> argumentType
                && valueType.equals(argumentType);
    }
}
