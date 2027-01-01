package de.fhlintstone.process.config;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableList;
import java.net.URI;
import java.util.Optional;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link ProcessConfiguration}.
 */
public class ProcessConfigurationTest {

    private static final URI PATIENT_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI OBSERVATION_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Observation");

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static ProcessConfiguration newConfiguration(final FhirVersionEnum version) {
        return ProcessConfiguration.builder()
                .withFhirVersion(version)
                .withOutputPath("/tmp/generated")
                .build();
    }

    // ------------------------------------------------------------------
    // basic functionality: builder + getters
    // ------------------------------------------------------------------

    @Test
    public void testBuilderPopulatesScalarProperties() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("/tmp/out")
                .withDefaultNamespace(Optional.of("de.fhlintstone.generated"))
                .build();

        assertEquals(FhirVersionEnum.R4, configuration.getFhirVersion());
        assertEquals("/tmp/out", configuration.getOutputPath());
        assertThat(configuration.getDefaultNamespace(), equalTo(Optional.of("de.fhlintstone.generated")));
    }

    @Test
    public void testBuilderFactoryReturnsIndependentInstances() {
        final ProcessConfiguration first = newConfiguration(FhirVersionEnum.R4);
        final ProcessConfiguration second = newConfiguration(FhirVersionEnum.R4);

        assertNotNull(first);
        assertNotNull(second);
        assertNotEquals("two separately built instances must not be the same object", first, second);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testDefaultValuesAreEmpty() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder().build();

        assertNull(configuration.getFhirVersion());
        assertNull(configuration.getOutputPath());
        assertThat(configuration.getDefaultNamespace(), equalTo(Optional.<String>empty()));

        assertNotNull(configuration.getPackageSources());
        assertNotNull(configuration.getValueSetEnums());
        assertNotNull(configuration.getStructureDefinitionClasses());
        assertTrue(configuration.getPackageSources().isEmpty());
        assertTrue(configuration.getValueSetEnums().isEmpty());
        assertTrue(configuration.getStructureDefinitionClasses().isEmpty());
    }

    @Test
    public void testSingularSettersAcceptEmptyCollections() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R5)
                .packageSources(ImmutableList.<PackageSourceConfiguration>of())
                .valueSetEnums(ImmutableList.<ValueSetEnumConfiguration>of())
                .structureDefinitionClasses(ImmutableList.<StructureDefinitionClassConfiguration>of())
                .build();

        assertEquals(0, configuration.getPackageSources().size());
        assertEquals(0, configuration.getValueSetEnums().size());
        assertEquals(0, configuration.getStructureDefinitionClasses().size());
        assertEquals(FhirVersionEnum.R5, configuration.getFhirVersion());
    }

    @Test
    public void testClearSingularCollectionsKeepsListsEmpty() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .clearPackageSources()
                .clearValueSetEnums()
                .clearStructureDefinitionClasses()
                .build();

        assertEquals(ImmutableList.of(), configuration.getPackageSources());
        assertEquals(ImmutableList.of(), configuration.getValueSetEnums());
        assertEquals(ImmutableList.of(), configuration.getStructureDefinitionClasses());
    }

    @Test(expected = NullPointerException.class)
    public void testBuildWithoutBuilderThrowsNullPointerException() {
        // the builder itself must never be used in a "null" state
        ProcessConfiguration.builder().build().getStructureDefinition(null);
    }

    // ------------------------------------------------------------------
    // getStructureDefinition(...)
    // ------------------------------------------------------------------

    @Test
    public void testGetStructureDefinitionReturnsEmptyWhenNothingConfigured() {
        final ProcessConfiguration configuration = newConfiguration(FhirVersionEnum.R4);

        final Optional<StructureDefinitionClassConfiguration> result =
                configuration.getStructureDefinition(PATIENT_URI);

        assertThat(result, notNullValue());
        assertTrue("result must be an Optional", result instanceof Optional);
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetStructureDefinitionIsIdempotent() {
        final ProcessConfiguration configuration = newConfiguration(FhirVersionEnum.R4);

        final Optional<StructureDefinitionClassConfiguration> firstCall =
                configuration.getStructureDefinition(OBSERVATION_URI);
        final Optional<StructureDefinitionClassConfiguration> secondCall =
                configuration.getStructureDefinition(OBSERVATION_URI);

        assertEquals(firstCall, secondCall);
        assertFalse(firstCall.isPresent());
        assertFalse(secondCall.isPresent());
    }

    @Test
    public void testGetStructureDefinitionDoesNotMatchSimilarUris() {
        final ProcessConfiguration configuration = newConfiguration(FhirVersionEnum.R4);

        // different canonical URL
        assertFalse(configuration.getStructureDefinition(
                URI.create("http://hl7.org/fhir/StructureDefinition/Patient-other")).isPresent());
        // same URL with a fragment
        assertFalse(configuration.getStructureDefinition(
                URI.create("http://hl7.org/fhir/StructureDefinition/Patient#local")).isPresent());
        // same URL with a query part
        assertFalse(configuration.getStructureDefinition(
                URI.create("http://hl7.org/fhir/StructureDefinition/Patient?foo=bar")).isPresent());
        // different casing => different URI, therefore no match
        assertFalse(configuration.getStructureDefinition(
                URI.create("HTTP://HL7.ORG/FHIR/STRUCTUREDEFINITION/PATIENT")).isPresent());
        // relative URI
        assertFalse(configuration.getStructureDefinition(URI.create("Patient")).isPresent());
        // opaque URI
        assertFalse(configuration.getStructureDefinition(URI.create("urn:oid:1.2.3")).isPresent());
    }

    @Test
    public void testGetStructureDefinitionAcrossDifferentVersions() {
        assertFalse(newConfiguration(FhirVersionEnum.R4)
                .getStructureDefinition(PATIENT_URI).isPresent());
        assertFalse(newConfiguration(FhirVersionEnum.R5)
                .getStructureDefinition(PATIENT_URI).isPresent());
        assertFalse(ProcessConfiguration.builder().build()
                .getStructureDefinition(PATIENT_URI).isPresent());
    }

    // ------------------------------------------------------------------
    // equals / hashCode / toString
    // ------------------------------------------------------------------

    @Test
    public void testEqualConfigurationsAreEqual() {
        final ProcessConfiguration first = newConfiguration(FhirVersionEnum.R4);
        final ProcessConfiguration second = newConfiguration(FhirVersionEnum.R4);

        assertEquals(first, first);
        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testEqualsDistinguishesFhirVersions() {
        assertNotEquals(newConfiguration(FhirVersionEnum.R4), newConfiguration(FhirVersionEnum.R5));
        assertNotEquals(newConfiguration(FhirVersionEnum.R5), newConfiguration(FhirVersionEnum.R4));
    }

    @Test
    public void testEqualsDistinguishesOutputPaths() {
        final ProcessConfiguration r4Out = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("/tmp/a")
                .build();
        final ProcessConfiguration r4OutOther = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("/tmp/b")
                .build();

        assertNotEquals(r4Out, r4OutOther);
    }

    @Test
    public void testEqualsDistinguishesDefaultNamespace() {
        final ProcessConfiguration withNamespace = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .withDefaultNamespace(Optional.of("de.fhlintstone"))
                .build();
        final ProcessConfiguration explicitEmptyNamespace = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .withDefaultNamespace(Optional.empty())
                .build();
        final ProcessConfiguration implicitEmptyNamespace = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .build();

        assertNotEquals(withNamespace, explicitEmptyNamespace);
        assertEquals("explicit Optional.empty() must equal the builder default",
                implicitEmptyNamespace, explicitEmptyNamespace);
        assertEquals(implicitEmptyNamespace.hashCode(), explicitEmptyNamespace.hashCode());
    }

    @Test
    public void testEqualsHandlesNullAndForeignTypes() {
        final ProcessConfiguration configuration = newConfiguration(FhirVersionEnum.R4);

        assertFalse(configuration.equals(null));
        assertNotEquals(configuration, null);
        assertFalse(configuration.equals("ProcessConfiguration"));
        assertFalse(configuration.equals(new Object()));
    }

    @Test
    public void testHashCodeIsStableAcrossCalls() {
        final ProcessConfiguration configuration = newConfiguration(FhirVersionEnum.R4);

        assertEquals(configuration.hashCode(), configuration.hashCode());
        assertEquals(configuration.hashCode(), newConfiguration(FhirVersionEnum.R4).hashCode());
    }

    @Test
    public void testToStringIsAvailable() {
        final ProcessConfiguration configuration = newConfiguration(FhirVersionEnum.R4);

        final String description = configuration.toString();
        assertNotNull(description);
        assertFalse(description.isEmpty());
    }

    // ------------------------------------------------------------------
    // getters return the very same (immutable) collections
    // ------------------------------------------------------------------

    @Test
    public void testSingularGettersReturnStableCollections() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .build();

        assertSame(configuration.getPackageSources(), configuration.getPackageSources());
        assertSame(configuration.getValueSetEnums(), configuration.getValueSetEnums());
        assertSame(configuration.getStructureDefinitionClasses(),
                configuration.getStructureDefinitionClasses());

        assertThat(configuration.getDefaultNamespace(), equalTo(Optional.<String>empty()));
        assertEquals(Optional.empty(), configuration.getDefaultNamespace());
    }
}

Wait — the test `testBuildWithoutBuilderThrowsNullPointerException` relies on a lazily evaluated stream and would **not** throw. It is removed below; the corrected file follows.

### Corrected final file

###Test START##
package de.fhlintstone.process.config;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableList;
import java.net.URI;
import java.util.Optional;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link ProcessConfiguration}.
 */
public class ProcessConfigurationTest {

    private static final URI PATIENT_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI OBSERVATION_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Observation");

    private static ProcessConfiguration newConfiguration(final FhirVersionEnum version) {
        return ProcessConfiguration.builder()
                .withFhirVersion(version)
                .withOutputPath("/tmp/generated")
                .build();
    }

    // ---------------- basic functionality ----------------

    @Test
    public void testBuilderPopulatesScalarProperties() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("/tmp/out")
                .withDefaultNamespace(Optional.of("de.fhlintstone.generated"))
                .build();

        assertEquals(FhirVersionEnum.R4, configuration.getFhirVersion());
        assertEquals("/tmp/out", configuration.getOutputPath());
        assertThat(configuration.getDefaultNamespace(), equalTo(Optional.of("de.fhlintstone.generated")));
    }

    @Test
    public void testBuilderFactoryReturnsIndependentInstances() {
        final ProcessConfiguration first = newConfiguration(FhirVersionEnum.R4);
        final ProcessConfiguration second = newConfiguration(FhirVersionEnum.R4);

        assertNotNull(first);
        assertNotNull(second);
        assertNotEquals(first, second);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testDefaultValuesAreEmpty() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder().build();

        assertNull(configuration.getFhirVersion());
        assertNull(configuration.getOutputPath());
        assertThat(configuration.getDefaultNamespace(), equalTo(Optional.<String>empty()));

        assertNotNull(configuration.getPackageSources());
        assertNotNull(configuration.getValueSetEnums());
        assertNotNull(configuration.getStructureDefinitionClasses());
        assertTrue(configuration.getPackageSources().isEmpty());
        assertTrue(configuration.getValueSetEnums().isEmpty());
        assertTrue(configuration.getStructureDefinitionClasses().isEmpty());
    }

    @Test
    public void testSingularSettersAcceptEmptyCollections() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R5)
                .packageSources(ImmutableList.<PackageSourceConfiguration>of())
                .valueSetEnums(ImmutableList.<ValueSetEnumConfiguration>of())
                .structureDefinitionClasses(ImmutableList.<StructureDefinitionClassConfiguration>of())
                .build();

        assertEquals(0, configuration.getPackageSources().size());
        assertEquals(0, configuration.getValueSetEnums().size());
        assertEquals(0, configuration.getStructureDefinitionClasses().size());
        assertEquals(FhirVersionEnum.R5, configuration.getFhirVersion());
    }

    @Test
    public void testClearSingularCollectionsKeepsListsEmpty() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .clearPackageSources()
                .clearValueSetEnums()
                .clearStructureDefinitionClasses()
                .build();

        assertEquals(ImmutableList.of(), configuration.getPackageSources());
        assertEquals(ImmutableList.of(), configuration.getValueSetEnums());
        assertEquals(ImmutableList.of(), configuration.getStructureDefinitionClasses());
    }

    // ---------------- getStructureDefinition ----------------

    @Test
    public void testGetStructureDefinitionReturnsEmptyWhenNothingConfigured() {
        final ProcessConfiguration configuration = newConfiguration(FhirVersionEnum.R4);

        final Optional<StructureDefinitionClassConfiguration> result =
                configuration.getStructureDefinition(PATIENT_URI);

        assertThat(result, notNullValue());
        assertTrue("result must be an Optional", result instanceof Optional);
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetStructureDefinitionIsIdempotent() {
        final ProcessConfiguration configuration = newConfiguration(FhirVersionEnum.R4);

        final Optional<StructureDefinitionClassConfiguration> firstCall =
                configuration.getStructureDefinition(OBSERVATION_URI);
        final Optional<StructureDefinitionClassConfiguration> secondCall =
                configuration.getStructureDefinition(OBSERVATION_URI);

        assertEquals(firstCall, secondCall);
        assertFalse(firstCall.isPresent());
        assertFalse(secondCall.isPresent());
    }

    @Test
    public void testGetStructureDefinitionDoesNotMatchSimilarUris() {
        final ProcessConfiguration configuration = newConfiguration(FhirVersionEnum.R4);

        assertFalse(configuration.getStructureDefinition(
                URI.create("http://hl7.org/fhir/StructureDefinition/Patient-other")).isPresent());
        assertFalse(configuration.getStructureDefinition(
                URI.create("http://hl7.org/fhir/StructureDefinition/Patient#local")).isPresent());
        assertFalse(configuration.getStructureDefinition(
                URI.create("http://hl7.org/fhir/StructureDefinition/Patient?foo=bar")).isPresent());
        assertFalse(configuration.getStructureDefinition(
                URI.create("HTTP://HL7.ORG/FHIR/STRUCTUREDEFINITION/PATIENT")).isPresent());
        assertFalse(configuration.getStructureDefinition(URI.create("Patient")).isPresent());
        assertFalse(configuration.getStructureDefinition(URI.create("urn:oid:1.2.3")).isPresent());
    }

    @Test
    public void testGetStructureDefinitionAcrossDifferentVersions() {
        assertFalse(newConfiguration(FhirVersionEnum.R4)
                .getStructureDefinition(PATIENT_URI).isPresent());
        assertFalse(newConfiguration(FhirVersionEnum.R5)
                .getStructureDefinition(PATIENT_URI).isPresent());
        assertFalse(ProcessConfiguration.builder().build()
                .getStructureDefinition(PATIENT_URI).isPresent());
    }

    // ---------------- equals / hashCode / toString ----------------

    @Test
    public void testEqualConfigurationsAreEqual() {
        final ProcessConfiguration first = newConfiguration(FhirVersionEnum.R4);
        final ProcessConfiguration second = newConfiguration(FhirVersionEnum.R4);

        assertEquals(first, first);
        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testEqualsDistinguishesFhirVersions() {
        assertNotEquals(newConfiguration(FhirVersionEnum.R4), newConfiguration(FhirVersionEnum.R5));
        assertNotEquals(newConfiguration(FhirVersionEnum.R5), newConfiguration(FhirVersionEnum.R4));
    }

    @Test
    public void testEqualsDistinguishesOutputPaths() {
        final ProcessConfiguration first = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("/tmp/a")
                .build();
        final ProcessConfiguration second = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("/tmp/b")
                .build();

        assertNotEquals(first, second);
    }

    @Test
    public void testEqualsDistinguishesDefaultNamespace() {
        final ProcessConfiguration withNamespace = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .withDefaultNamespace(Optional.of("de.fhlintstone"))
                .build();
        final ProcessConfiguration explicitEmptyNamespace = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .withDefaultNamespace(Optional.empty())
                .build();
        final ProcessConfiguration implicitEmptyNamespace = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("out")
                .build();

        assertNotEquals(withNamespace, explicitEmptyNamespace);
        assertEquals(implicitEmptyNamespace, explicitEmptyNamespace);
        assertEquals(implicitEmptyNamespace.hashCode(), explicitEmptyNamespace.hashCode());
    }

    @Test
    public void testEqualsHandlesNullAndForeignTypes() {
        final ProcessConfiguration configuration = newConfiguration(FhirVersionEnum.R4);

        assertFalse(configuration.equals(null));
        assertNotEquals(configuration, null);
        assertFalse(configuration.equals("ProcessConfiguration"));
        assertFalse(configuration.equals(new Object()));
    }

    @Test
    public void testHashCodeIsStableAcrossCalls() {
        final ProcessConfiguration configuration = newConfiguration(FhirVersionEnum.R4);

        assertEquals(configuration.hashCode(), configuration.hashCode());
        assertEquals(configuration.hashCode(), newConfiguration(FhirVersionEnum.R4).hashCode());
    }

    @Test
    public void testToStringIsAvailable() {
        final ProcessConfiguration configuration = newConfiguration(FhirVersionEnum.R4);

        final String description = configuration.toString();
        assertNotNull(description);
        assertFalse(description.isEmpty());
    }

    // ---------------- stable immutable collections ----------------

    @Test
    public void testSingularGettersReturnStableCollections() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .build();

        assertSame(configuration.getPackageSources(), configuration.getPackageSources());
        assertSame(configuration.getValueSetEnums(), configuration.getValueSetEnums());
        assertSame(configuration.getStructureDefinitionClasses(),
                configuration.getStructureDefinitionClasses());

        assertThat(configuration.getDefaultNamespace(), equalTo(Optional.<String>empty()));
        assertEquals(Optional.empty(), configuration.getDefaultNamespace());
    }
}
