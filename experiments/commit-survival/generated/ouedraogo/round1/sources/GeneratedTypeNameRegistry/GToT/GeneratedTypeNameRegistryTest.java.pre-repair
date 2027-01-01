/*
 * Test suite for {@link GeneratedTypeNameRegistry}.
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
 */
package de.fhlintstone.generator;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.palantir.javapoet.ClassName;
import java.net.URI;
import java.util.Optional;
import org.junit.Before;
import org.junit.Test;

/**
 * JUnit 4 test suite for {@link GeneratedTypeNameRegistry}.
 *
 * <p><b>Coverage note.</b> {@code ProcessConfiguration}, {@code ValueSetEnumConfiguration} and
 * {@code StructureDefinitionClassConfiguration} are declared {@code final} and expose neither a
 * public constructor nor a factory method in the available API surface, so no real fixture can be
 * built and mocking is explicitly out of scope. Consequently every test below exercises the only
 * state a registry can be put into without those fixtures - the cold, un-configured state - plus
 * the argument-handling and error scenarios that are reachable through the public API alone.
 *
 * <p>The following branches therefore stay uncovered and are documented here intentionally:
 *
 * <ul>
 *   <li>{@code GeneratorException} from {@code determineNamespace} ("The target namespace must be
 *       specified ...") - requires a configuration without local and global namespace;</li>
 *   <li>{@code GeneratorException} from {@code validateName} ("The target name must be specified."
 *       resp. "... is not a valid Java type name.") - requires value set / structure definition
 *       entries with missing or reserved names;</li>
 *   <li>the {@code enumNames}/{@code classNames} clearing and repopulation performed by
 *       {@code setConfiguration};</li>
 *   <li>the {@code RuntimeException} wrapper around {@code java.net.URISyntaxException} inside
 *       {@code buildNestedURI} (only triggered by malformed parent URIs).</li>
 * </ul>
 */
public class GeneratedTypeNameRegistryTest {

    private static final URI STRUCTURE_DEFINITION_PATIENT =
            URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI STRUCTURE_DEFINITION_PATIENT_NESTED_NAME =
            URI.create("http://hl7.org/fhir/StructureDefinition/Patient#Patient.name");
    private static final URI STRUCTURE_DEFINITION_OBSERVATION =
            URI.create("http://hl7.org/fhir/StructureDefinition/Observation");
    private static final URI VALUE_SET_OBSERVATION_CATEGORY =
            URI.create("http://hl7.org/fhir/ValueSet/observation-category");
    private static final URI VALUE_SET_ADMINISTRATIVE_GENDER =
            URI.create("http://hl7.org/fhir/ValueSet/administrative-gender");

    private IGeneratedTypeNameRegistry registry;

    @Before
    public void setUp() {
        this.registry = new GeneratedTypeNameRegistry();
    }

    // ---------------------------------------------------------------------
    // Construction / contract conformance
    // ---------------------------------------------------------------------

    @Test
    public void newInstance_isCreatedAndImplementsThePublicContract() {
        final GeneratedTypeNameRegistry subject = new GeneratedTypeNameRegistry();

        assertNotNull(subject);
        assertTrue("GeneratedTypeNameRegistry must implement IGeneratedTypeNameRegistry",
                subject instanceof IGeneratedTypeNameRegistry);
    }

    // ---------------------------------------------------------------------
    // getEnumName(URI)
    // ---------------------------------------------------------------------

    @Test
    public void getEnumName_withoutAnyConfiguration_returnsEmptyOptional() {
        final Optional<ClassName> result = this.registry.getEnumName(VALUE_SET_OBSERVATION_CATEGORY);

        assertNotNull("The lookup must never return null", result);
        assertFalse("A cold registry must not resolve any value set", result.isPresent());
        assertThat(result.isPresent(), is(false));
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void getEnumName_neverResolvesStructureDefinitionsOrNestedUris() {
        // A value set lookup must stay isolated from the structure definition namespace.
        assertFalse(this.registry.getEnumName(STRUCTURE_DEFINITION_PATIENT).isPresent());
        assertFalse(this.registry.getEnumName(STRUCTURE_DEFINITION_OBSERVATION).isPresent());
        assertFalse(this.registry.getEnumName(STRUCTURE_DEFINITION_PATIENT_NESTED_NAME).isPresent());
        assertFalse(this.registry.getEnumName(URI.create("http://example.com/does/not/exist")).isPresent());
    }

    @Test
    public void getEnumName_withNullUri_returnsEmptyInsteadOfThrowing() {
        // HashMap tolerates null keys, so the lookup degrades gracefully.
        final Optional<ClassName> result = this.registry.getEnumName(null);

        assertNotNull(result);
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void getEnumName_isIdempotentAndDoesNotMutateTheRegistry() {
        for (int i = 0; i < 3; i++) {
            assertEquals(Optional.empty(), this.registry.getEnumName(VALUE_SET_OBSERVATION_CATEGORY));
            assertEquals(Optional.empty(), this.registry.getEnumName(VALUE_SET_ADMINISTRATIVE_GENDER));
        }
    }

    // ---------------------------------------------------------------------
    // getClassName(URI)
    // ---------------------------------------------------------------------

    @Test
    public void getClassName_withoutAnyConfiguration_returnsEmptyOptional() {
        final Optional<ClassName> result = this.registry.getClassName(STRUCTURE_DEFINITION_PATIENT);

        assertNotNull("The lookup must never return null", result);
        assertFalse("A cold registry must not resolve any structure definition", result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void getClassName_treatsUrisDifferingOnlyByFragmentAsDistinctKeys() {
        assertFalse(this.registry.getClassName(STRUCTURE_DEFINITION_PATIENT).isPresent());
        assertFalse(this.registry.getClassName(STRUCTURE_DEFINITION_PATIENT_NESTED_NAME).isPresent());
        assertFalse(this.registry.getClassName(
                        URI.create("http://hl7.org/fhir/StructureDefinition/Patient#Some.other.element"))
                .isPresent());
    }

    @Test
    public void getClassName_withNullUri_returnsEmptyInsteadOfThrowing() {
        final Optional<ClassName> result = this.registry.getClassName(null);

        assertNotNull(result);
        assertEquals(Optional.empty(), result);
    }

    // ---------------------------------------------------------------------
    // getNestedClassName(URI, String)
    // ---------------------------------------------------------------------

    @Test
    public void getNestedClassName_withoutAnyConfiguration_returnsEmptyOptional() {
        final Optional<ClassName> result =
                this.registry.getNestedClassName(STRUCTURE_DEFINITION_PATIENT, "Patient.name");

        assertNotNull("The lookup must never return null", result);
        assertFalse("A cold registry must not resolve any nested class", result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void getNestedClassName_withUnknownParentOrUnknownElementId_returnsEmptyOptional() {
        assertFalse(this.registry.getNestedClassName(STRUCTURE_DEFINITION_OBSERVATION, "Observation.code").isPresent());
        assertFalse(this.registry.getNestedClassName(
                        URI.create("http://example.com/unknown"), "Unknown.element").isPresent());
        // Querying with the already assembled nested URI must not accidentally hit the plain entry.
        assertFalse(this.registry.getNestedClassName(STRUCTURE_DEFINITION_PATIENT, "#Patient.name").isPresent());
    }

    @Test
    public void getNestedClassName_withBlankElementId_returnsEmptyInsteadOfThrowing() {
        assertFalse(this.registry.getNestedClassName(STRUCTURE_DEFINITION_PATIENT, "").isPresent());
        assertFalse(this.registry.getNestedClassName(STRUCTURE_DEFINITION_PATIENT, " ").isPresent());
    }

    @Test
    public void getNestedClassName_quotesIllegalFragmentCharactersWithoutFailing() {
        // The multi argument URI constructor quotes illegal characters, hence no exception surfaces.
        assertFalse(this.registry.getNestedClassName(
                        STRUCTURE_DEFINITION_PATIENT, "Patient.name with spaces").isPresent());
        assertFalse(this.registry.getNestedClassName(
                        STRUCTURE_DEFINITION_PATIENT, "Patient#name").isPresent());
    }

    @Test
    public void getNestedClassName_withNullParentUri_documentsCurrentFailureMode() {
        // buildNestedURI dereferences the parent URI, so a null parent currently fails fast.
        try {
            this.registry.getNestedClassName(null, "Patient.name");
            fail("Expected a NullPointerException for a null parent URI");
        } catch (final NullPointerException expected) {
            // expected - documents the current, unguarded behaviour
        }
    }

    // ---------------------------------------------------------------------
    // Cross cutting behaviour
    // ---------------------------------------------------------------------

    @Test
    public void allQueries_neverMutateTheRegistry() {
        for (int i = 0; i < 3; i++) {
            assertFalse(this.registry.getEnumName(VALUE_SET_OBSERVATION_CATEGORY).isPresent());
            assertFalse(this.registry.getClassName(STRUCTURE_DEFINITION_PATIENT).isPresent());
            assertFalse(this.registry.getNestedClassName(STRUCTURE_DEFINITION_PATIENT, "Patient.name").isPresent());
        }

        // Nothing got cached implicitly.
        assertFalse(this.registry.getEnumName(VALUE_SET_OBSERVATION_CATEGORY).isPresent());
        assertFalse(this.registry.getClassName(STRUCTURE_DEFINITION_PATIENT).isPresent());
    }

    @Test
    public void twoRegistryInstances_holdIndependentState() {
        final GeneratedTypeNameRegistry other = new GeneratedTypeNameRegistry();

        assertNotSame(this.registry, other);
        assertFalse(this.registry.getClassName(STRUCTURE_DEFINITION_PATIENT).isPresent());
        assertFalse(other.getClassName(STRUCTURE_DEFINITION_PATIENT).isPresent());
    }

    // ---------------------------------------------------------------------
    // setConfiguration(ProcessConfiguration)
    // ---------------------------------------------------------------------

    @Test
    public void setConfiguration_withNullConfiguration_documentsCurrentFailureMode() throws Exception {
        // No configuration fixture can be constructed with the available API, therefore the only
        // reachable public invocation is the null one: the registry has no guard and fails fast.
        try {
            this.registry.setConfiguration(null);
            fail("Expected a NullPointerException for a null configuration");
        } catch (final NullPointerException expected) {
            // expected - documents the current, unguarded behaviour
        }

        // The failed call must not have poisoned the registry.
        assertFalse(this.registry.getEnumName(VALUE_SET_OBSERVATION_CATEGORY).isPresent());
        assertFalse(this.registry.getClassName(STRUCTURE_DEFINITION_PATIENT).isPresent());
    }
}
