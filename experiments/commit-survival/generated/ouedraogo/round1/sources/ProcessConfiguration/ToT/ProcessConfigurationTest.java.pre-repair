/*
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 */
package de.fhlintstone.process.config;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.net.URI;
import java.util.Collections;
import java.util.Optional;

import org.hamcrest.Matchers;
import org.junit.Test;

import ca.uhn.fhir.context.FhirVersionEnum;

/**
 * Tests for {@link ProcessConfiguration}.
 *
 * <p>Note on scope: {@code PackageSourceConfiguration}, {@code ValueSetEnumConfiguration} and
 * {@code StructureDefinitionClassConfiguration} publish no constructor, no builder and no accessor in
 * their public API. Consequently no non-empty collection can be created legally, and the "matching
 * entry found" branch of {@link ProcessConfiguration#getStructureDefinition(URI)} cannot be reached
 * from a black-box test. Everything that <em>is</em> observable is covered below.</p>
 */
public class ProcessConfigurationTest {

    private static final URI KNOWN_STRUCTURE_DEFINITION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/patient");
    private static final URI UNKNOWN_STRUCTURE_DEFINITION_URI =
            URI.create("http://example.org/fhir/StructureDefinition/does-not-exist");

    // ---------------------------------------------------------------------------------------------
    // builder() and the scalar properties
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testBuilderCreatesAConfigurationWithAllDefaults() {
        assertNotNull("The generated builder factory must never return null.", ProcessConfiguration.builder());

        ProcessConfiguration configuration = ProcessConfiguration.builder().build();

        assertNotNull(configuration);
        assertNull(configuration.getFhirVersion());
        assertNull(configuration.getOutputPath());
        assertThat(configuration.getDefaultNamespace(), Matchers.equalTo(Optional.empty()));
        assertTrue(configuration.getPackageSources().isEmpty());
        assertTrue(configuration.getValueSetEnums().isEmpty());
        assertTrue(configuration.getStructureDefinitionClasses().isEmpty());
    }

    @Test
    public void testGetFhirVersionReturnsTheConfiguredInstance() {
        ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .build();

        assertSame(FhirVersionEnum.R4, configuration.getFhirVersion());
    }

    @Test
    public void testGetFhirVersionIsNullWhenItWasNeverConfigured() {
        ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withOutputPath("target/generated-sources")
                .build();

        assertNull(configuration.getFhirVersion());
    }

    @Test
    public void testGetOutputPathReturnsTheConfiguredPathVerbatim() {
        ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withOutputPath("target/generated-sources")
                .build();

        assertThat(configuration.getOutputPath(), Matchers.equalTo("target/generated-sources"));
    }

    @Test
    public void testGetOutputPathIsNullWhenItWasNeverConfigured() {
        ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .build();

        assertNull(configuration.getOutputPath());
    }

    @Test
    public void testLaterBuilderCallsOverrideEarlierOnes() {
        ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withFhirVersion(otherFhirVersionThan(FhirVersionEnum.R4))
                .withOutputPath("/first")
                .withOutputPath("/second")
                .build();

        assertNotEquals(FhirVersionEnum.R4, configuration.getFhirVersion());
        assertEquals("/second", configuration.getOutputPath());
    }

    @Test
    public void testBuildingTwiceFromTheSameBuilderYieldsEqualConfigurations() {
        ProcessConfiguration.ProcessConfigurationBuilder builder = builderWithMandatoryFields();

        ProcessConfiguration first = builder.build();
        ProcessConfiguration second = builder.build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    // ---------------------------------------------------------------------------------------------
    // defaultNamespace (@Builder.Default on an Optional<String> field)
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testDefaultNamespaceIsEmptyByDefault() {
        ProcessConfiguration configuration = builderWithMandatoryFields().build();

        assertNotNull(configuration.getDefaultNamespace());
        assertFalse(configuration.getDefaultNamespace().isPresent());
        assertThat(configuration.getDefaultNamespace(), Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void testDefaultNamespaceCanBeConfigured() {
        ProcessConfiguration configuration = builderWithMandatoryFields()
                .withDefaultNamespace(Optional.of("de.fhlintstone.generated"))
                .build();

        assertTrue(configuration.getDefaultNamespace().isPresent());
        assertEquals(Optional.of("de.fhlintstone.generated"), configuration.getDefaultNamespace());
        assertEquals("de.fhlintstone.generated", configuration.getDefaultNamespace().get());
    }

    @Test
    public void testDefaultNamespaceCanBeResetToAnEmptyOptional() {
        ProcessConfiguration configuration = builderWithMandatoryFields()
                .withDefaultNamespace(Optional.of("de.fhlintstone.generated"))
                .withDefaultNamespace(Optional.<String>empty())
                .build();

        assertThat(configuration.getDefaultNamespace(), Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void testDefaultNamespaceSetterPassesANullLiteralThrough() {
        // Documents the generated setter: it accepts an Optional<String> and does not guard against
        // null, so the Optional contract is bypassed. equals/hashCode must still cope with it.
        ProcessConfiguration configuration = builderWithMandatoryFields()
                .withDefaultNamespace(null)
                .build();

        assertNull(configuration.getDefaultNamespace());
        assertEquals(configuration, builderWithMandatoryFields().withDefaultNamespace(null).build());
    }

    // ---------------------------------------------------------------------------------------------
    // @Singular collections
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testSingularCollectionsAreEmptyAndNotNullByDefault() {
        ProcessConfiguration configuration = builderWithMandatoryFields().build();

        assertNotNull(configuration.getPackageSources());
        assertNotNull(configuration.getValueSetEnums());
        assertNotNull(configuration.getStructureDefinitionClasses());
        assertTrue(configuration.getPackageSources().isEmpty());
        assertTrue(configuration.getValueSetEnums().isEmpty());
        assertTrue(configuration.getStructureDefinitionClasses().isEmpty());
    }

    @Test
    public void testSingularBuildersAcceptEmptyCollections() {
        ProcessConfiguration configuration = builderWithMandatoryFields()
                .packageSources(Collections.<PackageSourceConfiguration>emptyList())
                .valueSetEnums(Collections.<ValueSetEnumConfiguration>emptyList())
                .structureDefinitionClasses(Collections.<StructureDefinitionClassConfiguration>emptyList())
                .build();

        assertTrue(configuration.getPackageSources().isEmpty());
        assertTrue(configuration.getValueSetEnums().isEmpty());
        assertTrue(configuration.getStructureDefinitionClasses().isEmpty());
    }

    @Test
    public void testClearingSingularCollectionsKeepsThemEmpty() {
        ProcessConfiguration.ProcessConfigurationBuilder builder = builderWithMandatoryFields();
        builder.clearPackageSources();
        builder.clearValueSetEnums();
        builder.clearStructureDefinitionClasses();

        ProcessConfiguration configuration = builder.build();

        assertTrue(configuration.getPackageSources().isEmpty());
        assertTrue(configuration.getValueSetEnums().isEmpty());
        assertTrue(configuration.getStructureDefinitionClasses().isEmpty());
    }

    @Test
    public void testReturnedCollectionsAreImmutable() {
        final ProcessConfiguration configuration = sampleConfiguration();

        assertUnsupported(() -> configuration.getPackageSources().clear());
        assertUnsupported(() -> configuration.getValueSetEnums().clear());
        assertUnsupported(() -> configuration.getStructureDefinitionClasses().clear());
    }

    @Test
    public void testRepeatedGetterCallsReturnStableResults() {
        ProcessConfiguration configuration = sampleConfiguration();

        assertEquals(configuration.getPackageSources(), configuration.getPackageSources());
        assertEquals(configuration.getValueSetEnums(), configuration.getValueSetEnums());
        assertEquals(configuration.getStructureDefinitionClasses(), configuration.getStructureDefinitionClasses());
        assertEquals(sampleConfiguration(), configuration);
    }

    // ---------------------------------------------------------------------------------------------
    // getStructureDefinition(URI)
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testGetStructureDefinitionReturnsAnEmptyOptionalWhenNothingIsConfigured() {
        ProcessConfiguration configuration = sampleConfiguration();

        Optional<StructureDefinitionClassConfiguration> result =
                configuration.getStructureDefinition(KNOWN_STRUCTURE_DEFINITION_URI);

        assertNotNull("The lookup must always return an Optional, never null.", result);
        assertFalse(result.isPresent());
        assertThat(result, Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void testGetStructureDefinitionIgnoresUnrelatedUris() throws Exception {
        ProcessConfiguration configuration = sampleConfiguration();

        assertFalse(configuration.getStructureDefinition(UNKNOWN_STRUCTURE_DEFINITION_URI).isPresent());
        assertFalse(configuration.getStructureDefinition(URI.create("patient")).isPresent());
        assertFalse(configuration.getStructureDefinition(URI.create("urn:oid:1.2.3.4")).isPresent());
        assertFalse(configuration.getStructureDefinition(
                new URI("http://hl7.org/fhir/StructureDefinition/patient#fragment")).isPresent());
    }

    @Test
    public void testGetStructureDefinitionAcceptsANullUriWhenNothingIsConfigured() {
        // The stream is empty, therefore the filter predicate is never evaluated and a null URI
        // cannot trigger a NullPointerException.
        ProcessConfiguration configuration = sampleConfiguration();

        Optional<StructureDefinitionClassConfiguration> result = configuration.getStructureDefinition(null);

        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetStructureDefinitionDoesNotChangeTheConfiguration() {
        ProcessConfiguration configuration = sampleConfiguration();

        configuration.getStructureDefinition(KNOWN_STRUCTURE_DEFINITION_URI);
        configuration.getStructureDefinition(KNOWN_STRUCTURE_DEFINITION_URI);

        assertTrue(configuration.getStructureDefinitionClasses().isEmpty());
        assertEquals(sampleConfiguration(), configuration);
    }

    // ---------------------------------------------------------------------------------------------
    // equals()/hashCode() generated by @EqualsAndHashCode
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        ProcessConfiguration configuration = sampleConfiguration();

        assertEquals(configuration, configuration);
    }

    @Test
    public void testEqualConfigurationsCompareEqualAndShareTheirHashCode() {
        ProcessConfiguration first = sampleConfiguration();
        ProcessConfiguration second = sampleConfiguration();

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testHashCodeIsStableAcrossCalls() {
        ProcessConfiguration configuration = sampleConfiguration();

        assertEquals(configuration.hashCode(), configuration.hashCode());
    }

    @Test
    public void testConfigurationIsNotEqualToNullOrForeignTypes() {
        ProcessConfiguration configuration = sampleConfiguration();

        assertFalse(configuration.equals(null));
        assertNotEquals(configuration, null);
        assertFalse(configuration.equals("de.fhlintstone"));
        assertFalse(configuration.equals(ProcessConfiguration.builder().build()));
    }

    @Test
    public void testADifferentFhirVersionMakesConfigurationsUnequal() {
        ProcessConfiguration r4 = builderWithMandatoryFields()
                .withFhirVersion(FhirVersionEnum.R4)
                .build();
        ProcessConfiguration other = builderWithMandatoryFields()
                .withFhirVersion(otherFhirVersionThan(FhirVersionEnum.R4))
                .build();

        assertNotEquals(r4, other);
        assertNotEquals(other, r4);
    }

    @Test
    public void testADifferentOutputPathMakesConfigurationsUnequal() {
        ProcessConfiguration first = builderWithMandatoryFields().withOutputPath("/first").build();
        ProcessConfiguration second = builderWithMandatoryFields().withOutputPath("/second").build();

        assertNotEquals(first, second);
    }

    @Test
    public void testADifferentDefaultNamespaceMakesConfigurationsUnequal() {
        ProcessConfiguration first = builderWithMandatoryFields()
                .withDefaultNamespace(Optional.of("de.first"))
                .build();
        ProcessConfiguration second = builderWithMandatoryFields()
                .withDefaultNamespace(Optional.of("de.second"))
                .build();

        assertNotEquals(first, second);
    }

    // ---------------------------------------------------------------------------------------------
    // helpers
    // ---------------------------------------------------------------------------------------------

    private static ProcessConfiguration.ProcessConfigurationBuilder builderWithMandatoryFields() {
        return ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("target/generated-sources");
    }

    private static ProcessConfiguration sampleConfiguration() {
        return builderWithMandatoryFields()
                .withDefaultNamespace(Optional.of("de.fhlintstone.generated"))
                .packageSources(Collections.<PackageSourceConfiguration>emptyList())
                .valueSetEnums(Collections.<ValueSetEnumConfiguration>emptyList())
                .structureDefinitionClasses(Collections.<StructureDefinitionClassConfiguration>emptyList())
                .build();
    }

    /**
     * Picks a FHIR version that is guaranteed to differ from the given one, so the tests do not
     * depend on which enum constants a particular HAPI FHIR release provides.
     */
    private static FhirVersionEnum otherFhirVersionThan(final FhirVersionEnum excluded) {
        for (final FhirVersionEnum candidate : FhirVersionEnum.values()) {
            if (candidate != excluded) {
                return candidate;
            }
        }
        throw new AssertionError("FhirVersionEnum must provide more than one constant.");
    }

    private static void assertUnsupported(final Runnable action) {
        try {
            action.run();
            fail("Expected an UnsupportedOperationException for an immutable collection.");
        } catch (final UnsupportedOperationException expected) {
            // expected outcome
        }
    }
}
