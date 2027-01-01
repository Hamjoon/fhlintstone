/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.generator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import de.fhlintstone.process.config.ProcessConfiguration;
import java.net.URI;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.lang.reflect.Field;
import java.net.URISyntaxException;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GeneratedTypeNameRegistry_getClassName_Test {

    private static final URI STRUCTURE_DEFINITION_URI = URI.create("http://some.uri/of/a/StructureDefinition");

    private static final URI OTHER_STRUCTURE_DEFINITION_URI = URI.create("http://some.other.uri/of/another/StructureDefinition");

    private GeneratedTypeNameRegistry registry;

    private ProcessConfiguration processConfiguration;

    /**
     * Package used for the {@link ClassName} instances injected into the registry.
     */
    private static final String GENERATED_PACKAGE = "de.fhlintstone.generated.fhir";

    private static final URI FHIR_PATIENT_URI = URI.create("http://hl7.org/fhir/StructureDefinition/patient");

    private static final URI TRAILING_SLASH_VARIANT_URI = URI.create("http://hl7.org/fhir/StructureDefinition/patient/");

    private static final URI CASE_VARIED_URI = URI.create("http://HL7.ORG/FHIR/StructureDefinition/PATIENT");

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN a freshly created registry (its internal name map is empty) ...
        this.registry = new GeneratedTypeNameRegistry();
        // ... and a mocked process configuration without any registered elements.
        this.processConfiguration = mock(ProcessConfiguration.class);
        when(this.processConfiguration.getDefaultNamespace()).thenReturn(Optional.empty());
        when(this.processConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(this.processConfiguration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
    }

    @AfterEach
    void teardownAfterEach() {
        this.registry = null;
        this.processConfiguration = null;
    }

    /**
     * All URIs used by {@link #testGetClassNameOnFreshRegistry(URI)}.
     */
    private static Stream<URI> unknownStructureDefinitionUris() {
        return Stream.of(// Absolute hierarchical FHIR canonical URL.
        URI.create("http://hl7.org/fhir/StructureDefinition/patient"), // Non-hierarchical URN style canonical URI.
        URI.create("urn:oid:1.2.3.4.5"), // Relative (opaque/relative) URI - still a perfectly valid HashMap key.
        URI.create("relative/path/element"));
    }

    /**
     * Trailing-slash variant and case-varied spelling of the patient canonical URL.
     */
    private static Stream<URI> nearMissUris() {
        return Stream.of(TRAILING_SLASH_VARIANT_URI, CASE_VARIED_URI);
    }

    /**
     * Puts a mapping into the registry's private backing map to simulate prior registration.
     */
    private void registerClassName(final URI uri, final ClassName className) throws ReflectiveOperationException {
        readClassNames().put(uri, className);
    }

    @Test
    void test_GetClassName_WithoutAnyConfiguration() {
        // GIVEN / WHEN
        final Optional<ClassName> className = this.registry.getClassName(STRUCTURE_DEFINITION_URI);
        // THEN
        assertThat(className).isEmpty();
    }

    @Test
    void test_GetClassName_WithEmptyConfiguration() throws GeneratorException {
        // GIVEN
        this.registry.setConfiguration(this.processConfiguration);
        // WHEN
        final Optional<ClassName> className = this.registry.getClassName(STRUCTURE_DEFINITION_URI);
        // THEN
        assertThat(className).isEmpty();
    }

    @Test
    void test_GetClassName_IsStableAcrossRepeatedLookups() throws GeneratorException {
        // GIVEN
        this.registry.setConfiguration(this.processConfiguration);
        // WHEN
        final Optional<ClassName> first = this.registry.getClassName(STRUCTURE_DEFINITION_URI);
        final Optional<ClassName> second = this.registry.getClassName(STRUCTURE_DEFINITION_URI);
        // THEN
        assertThat(first).isEmpty();
        assertThat(second).isEmpty();
        assertThat(first).isEqualTo(second);
    }

    @Test
    void test_GetClassName_ForMultipleUnknownUris() {
        // GIVEN / WHEN / THEN
        assertThat(this.registry.getClassName(STRUCTURE_DEFINITION_URI)).isEmpty();
        assertThat(this.registry.getClassName(OTHER_STRUCTURE_DEFINITION_URI)).isEmpty();
        assertThat(this.registry.getClassName(URI.create("urn:oid:1.2.3.4.5"))).isEmpty();
    }

    @Test
    void test_GetClassName_WithNullUri() {
        // GIVEN / WHEN
        final Optional<ClassName> className = this.registry.getClassName(null);
        // THEN
        assertThat(className).isEmpty();
    }

    /**
     * A newly constructed registry owns an empty internal map, therefore every well-formed absolute
     * FHIR StructureDefinition URL must resolve to {@link Optional#empty()} - including the
     * canonical {@code Patient} URL - and {@link Optional#get()} must fail explicitly.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unknownStructureDefinitionUris")
    void testGetClassNameOnFreshRegistry(final URI structureDefinitionURI) {
        // WHEN
        final Optional<ClassName> className = this.registry.getClassName(structureDefinitionURI);
        // THEN
        assertThat(className).isNotNull().isEmpty();
        assertThat(className.isPresent()).isFalse();
        assertThatThrownBy(className::get).isInstanceOf(NoSuchElementException.class);
    }

    /**
     * Baseline sanity check: the very first call on a brand-new singleton instance is empty.
     */
    @Test
    void test_GetClassName_OnBrandNewInstanceReturnsEmpty() {
        // GIVEN a registry that has never been configured ...
        final GeneratedTypeNameRegistry freshRegistry = new GeneratedTypeNameRegistry();
        // WHEN
        final Optional<ClassName> className = freshRegistry.getClassName(FHIR_PATIENT_URI);
        // THEN
        assertThat(className).isEmpty();
    }

    /**
     * Null-safety probe: {@code HashMap.containsKey(null)} is legal and the XSlf4j {@code entry}
     * logging helper tolerates a {@code null} argument, hence a null URI must degrade gracefully
     * into an empty {@link Optional} instead of raising a {@link NullPointerException}.
     */
    @Test
    void test_GetClassName_WithNullUriReturnsEmptyOptional() {
        // GIVEN / WHEN
        final Optional<ClassName> className = this.registry.getClassName(null);
        // THEN
        assertThat(className).isNotNull().isEmpty();
        assertThat(className.isPresent()).isFalse();
    }

    /**
     * Repeated null lookups stay side-effect free and consistently return an empty Optional.
     */
    @Test
    void test_GetClassName_WithNullUriTwiceIsSideEffectFree() throws ReflectiveOperationException {
        // GIVEN access to the backing map in order to prove immutability
        final Map<URI, ClassName> backingMap = readClassNames();
        final int sizeBeforeInvocation = backingMap.size();
        // WHEN the same null key is queried twice in a row
        final Optional<ClassName> first = this.registry.getClassName(null);
        final Optional<ClassName> second = this.registry.getClassName(null);
        // THEN both invocations yield an empty Optional ...
        assertThat(first).isEmpty();
        assertThat(second).isEmpty();
        assertThat(first).isEqualTo(second);
        // ... and nothing has been inserted into (or removed from) the backing map.
        assertThat(backingMap).hasSize(sizeBeforeInvocation);
    }

    /**
     * Caller-side precondition: a canonical FHIR URL containing a raw space cannot even be turned
     * into a {@link URI}, so the failure surfaces as {@link IllegalArgumentException} before
     * {@code getClassName} is ever entered.
     */
    @Test
    void test_GetClassName_WithUnencodedSpaceInUriTextRejectedByUriParser() {
        // EXPECT: URI.create fails while building the argument ...
        assertThatThrownBy(() -> URI.create("http://hl7.org/fhir/StructureDefinition/patient name")).isInstanceOf(IllegalArgumentException.class);
        // ... and consequently the registry is untouched and still reports "unknown".
        assertThat(this.registry.getClassName(FHIR_PATIENT_URI)).isEmpty();
    }

    /**
     * Syntactically invalid URI text carrying an unencoded non-ASCII character is rejected by the
     * URI parser with a checked {@link URISyntaxException} rather than silently producing a bogus
     * empty {@link Optional}.
     */
    @Test
    void test_GetClassName_WithIllegalCharacterRejectedByUriParser() {
        // EXPECT: the URI constructor refuses the illegal, unencoded non-ASCII character.
        assertThatThrownBy(() -> new URI("http://hl7.org/fhir/SD/p\u00e4th")).isInstanceOf(URISyntaxException.class);
        // The registry itself was never invoked with such a value.
        assertThat(this.registry.getClassName(FHIR_PATIENT_URI)).isEmpty();
    }

    /**
     * Boundary check on URI syntax: truncated authority / IPv6 literals are structurally invalid.
     */
    @Test
    void test_GetClassName_WithMalformedIpv6LiteralRejectedByUriParser() {
        // EXPECT: a truncated IPv6 literal cannot be parsed.
        assertThatThrownBy(() -> URI.create("http://[")).isInstanceOf(IllegalArgumentException.class);
        // Documenting that getClassName only ever receives well-formed URIs.
        assertThat(this.registry.getClassName(FHIR_PATIENT_URI)).isEmpty();
    }

    /**
     * Confirms that the map lookup is driven by {@link URI} value equality (not reference identity):
     * two independently created URI objects describing the same canonical URL resolve identically
     * (both absent) on an unpopulated registry.
     */
    @Test
    void test_GetClassName_LookupIsValueBasedNotIdentityBased() {
        // GIVEN two distinct URI instances with identical textual content
        final URI firstInstance = URI.create("http://hl7.org/fhir/StructureDefinition/patient");
        final URI secondInstance = URI.create("http://hl7.org/fhir/StructureDefinition/patient");
        assertThat(firstInstance).isNotSameAs(secondInstance);
        assertThat(firstInstance).isEqualTo(secondInstance).hasSameHashCodeAs(secondInstance);
        // WHEN / THEN both instances resolve to an empty Optional on a fresh registry
        assertThat(this.registry.getClassName(firstInstance)).isEmpty();
        assertThat(this.registry.getClassName(secondInstance)).isEmpty();
    }

    /**
     * Near-miss keys (trailing slash / different casing) must not match anything unexpectedly.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nearMissUris")
    void test_GetClassName_ForNearMissUrisReturnsEmpty(final URI structureDefinitionURI) {
        // GIVEN / WHEN
        final Optional<ClassName> className = this.registry.getClassName(structureDefinitionURI);
        // THEN: no normalization or case folding happens inside getClassName
        assertThat(className).isNotNull().isEmpty();
    }

    /**
     * Contract/idempotency check: always a non-null Optional, never mutating registry state.
     */
    @Test
    void test_GetClassName_IsIdempotentAndNeverReturnsNull() throws ReflectiveOperationException {
        // GIVEN
        final Map<URI, ClassName> backingMap = readClassNames();
        // WHEN the same URI is queried several times in a row
        final Optional<ClassName> first = this.registry.getClassName(STRUCTURE_DEFINITION_URI);
        final Optional<ClassName> second = this.registry.getClassName(STRUCTURE_DEFINITION_URI);
        final Optional<ClassName> third = this.registry.getClassName(STRUCTURE_DEFINITION_URI);
        // THEN the method is a pure lookup: non-null, equal results, unchanged backing map
        assertThat(first).isNotNull();
        assertThat(second).isNotNull();
        assertThat(third).isNotNull();
        assertThat(first).isEqualTo(second).isEqualTo(third);
        assertThat(backingMap).isEmpty();
    }

    /**
     * A registered entry is returned wrapped in a present {@link Optional}.
     */
    @Test
    void test_GetClassName_ReturnsRegisteredClassName() throws ReflectiveOperationException {
        // GIVEN a registry that already knows the mapping for the patient canonical URL
        final ClassName expected = ClassName.get(GENERATED_PACKAGE, "Patient");
        registerClassName(FHIR_PATIENT_URI, expected);
        // WHEN
        final Optional<ClassName> className = this.registry.getClassName(FHIR_PATIENT_URI);
        // THEN
        assertThat(className).isPresent().contains(expected);
    }

    /**
     * Registered entries are found through value equality of the URI key, not identity.
     */
    @Test
    void test_GetClassName_ResolvesRegisteredEntryViaEquivalentUriInstance() throws ReflectiveOperationException {
        // GIVEN
        final ClassName expected = ClassName.get(GENERATED_PACKAGE, "Patient");
        registerClassName(FHIR_PATIENT_URI, expected);
        final URI equivalentCopy = URI.create("http://hl7.org/fhir/StructureDefinition/patient");
        assertThat(equivalentCopy).isEqualTo(FHIR_PATIENT_URI).isNotSameAs(FHIR_PATIENT_URI);
        // WHEN / THEN
        assertThat(this.registry.getClassName(equivalentCopy)).contains(expected);
    }

    /**
     * Known and unknown keys coexist: only the registered key resolves.
     */
    @Test
    void test_GetClassName_DistinguishesBetweenKnownAndUnknownKeys() throws ReflectiveOperationException {
        // GIVEN
        final ClassName expected = ClassName.get(GENERATED_PACKAGE, "Observation");
        registerClassName(OTHER_STRUCTURE_DEFINITION_URI, expected);
        // WHEN / THEN
        assertThat(this.registry.getClassName(OTHER_STRUCTURE_DEFINITION_URI)).contains(expected);
        assertThat(this.registry.getClassName(STRUCTURE_DEFINITION_URI)).isEmpty();
        assertThat(this.registry.getClassName(FHIR_PATIENT_URI)).isEmpty();
        assertThat(this.registry.getClassName(TRAILING_SLASH_VARIANT_URI)).isEmpty();
        assertThat(this.registry.getClassName(CASE_VARIED_URI)).isEmpty();
    }

    /**
     * Repeated lookups of a known key always deliver the same instance.
     */
    @Test
    void test_GetClassName_ForKnownKeyIsRepeatable() throws ReflectiveOperationException {
        // GIVEN
        final ClassName expected = ClassName.get(GENERATED_PACKAGE, "Patient");
        registerClassName(FHIR_PATIENT_URI, expected);
        // WHEN
        final Optional<ClassName> first = this.registry.getClassName(FHIR_PATIENT_URI);
        final Optional<ClassName> second = this.registry.getClassName(FHIR_PATIENT_URI);
        // THEN
        assertThat(first).contains(expected);
        assertThat(second).contains(expected);
        assertThat(first).isEqualTo(second);
    }

    /**
     * Reads the private backing map of the registry currently under test.
     */
    @SuppressWarnings("unchecked")
    private Map<URI, ClassName> readClassNames() throws ReflectiveOperationException {
        final Field field = GeneratedTypeNameRegistry.class.getDeclaredField("classNames");
        field.setAccessible(true);
        return (Map<URI, ClassName>) field.get(this.registry);
    }
}
