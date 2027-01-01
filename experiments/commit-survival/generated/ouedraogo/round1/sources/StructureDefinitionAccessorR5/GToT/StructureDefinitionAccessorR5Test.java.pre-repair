/*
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
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Comprehensive JUnit 4 test suite for {@link StructureDefinitionAccessorR5}.
 *
 * <p>Covers the constructor, all nine overridden accessor methods (typical "value present" use
 * cases, "value absent" edge cases, verbatim/whitespace handling, live-view semantics), the
 * collection contract of the extension accessors and the error scenarios that arise from the
 * {@link IAccessorCache} collaboration.</p>
 *
 * <p><b>Note on the cache:</b> the library publishes only the {@link IAccessorCache} interface -
 * no concrete implementation is part of the tested API surface and creating mocks or subclasses of
 * library types is out of scope for this suite. The accessors under test are therefore built with a
 * {@code null} cache. Everything that does not need the cache is verified in full; the cache
 * dependent methods are verified for their "nothing to delegate" behaviour plus the documented
 * failure mode that occurs when the collaborator is missing.</p>
 */
public class StructureDefinitionAccessorR5Test {

    /** No cache implementation is available - see class javadoc. */
    private static final IAccessorCache NO_CACHE = null;

    private static final String NAME = "Example Patient Profil (oaeu #1)";
    private static final String URL = "http://example.org/fhir/StructureDefinition/example-patient-profil";
    private static final String DESCRIPTION = "Ein Profil auf Patient - Beschreibung mit Sonderzeichen: %&+/ ";
    private static final String TYPE = "logical-resource";
    private static final String BASE_DEFINITION = "Resource";

    // ------------------------------------------------------------------------------------------
    // fixtures
    // ------------------------------------------------------------------------------------------

    private static StructureDefinition emptyDefinition() {
        return new StructureDefinition();
    }

    private static StructureDefinition fullyPopulatedDefinition() {
        StructureDefinition definition = new StructureDefinition();
        definition.setName(NAME);
        definition.setUrl(URL);
        definition.setDescription(DESCRIPTION);
        definition.setType(TYPE);
        definition.setBaseDefinition(BASE_DEFINITION);
        return definition;
    }

    private static StructureDefinitionAccessorR5 accessorWrapping(StructureDefinition definition) {
        return new StructureDefinitionAccessorR5(NO_CACHE, definition);
    }

    // ------------------------------------------------------------------------------------------
    // constructor / type contract / equality
    // ------------------------------------------------------------------------------------------

    @Test
    public void constructor_shouldCreateWorkingAccessorForGivenDefinition() {
        StructureDefinition definition = fullyPopulatedDefinition();

        StructureDefinitionAccessorR5 accessor = new StructureDefinitionAccessorR5(NO_CACHE, definition);

        assertNotNull("the constructor must produce an instance", accessor);
        assertTrue("accessor must be usable through its own interface",
                accessor instanceof IStructureDefinitionAccessor);
        assertTrue("accessor must be a canonical resource accessor",
                accessor instanceof ICanonicalResourceAccessor);
        assertEquals("the wrapped definition must be readable back through getName()",
                Optional.of(NAME), accessor.getName());
        assertEquals("the wrapped definition must be readable back through getUrl()",
                Optional.of(URL), accessor.getUrl());
    }

    @Test
    public void constructor_shouldAcceptANullCache() {
        StructureDefinition definition = emptyDefinition();

        StructureDefinitionAccessorR5 accessor = new StructureDefinitionAccessorR5(null, definition);

        assertNotNull("the constructor performs no null validation on the cache", accessor);
        assertEquals(Optional.empty(), accessor.getName());
    }

    @Test
    public void equals_shouldFollowIdentitySemantics() {
        StructureDefinitionAccessorR5 accessor = accessorWrapping(fullyPopulatedDefinition());

        assertTrue("@EqualsAndHashCode must be reflexive", accessor.equals(accessor));
        assertEquals("hash code must be stable", accessor.hashCode(), accessor.hashCode());
        assertFalse("null must never be equal", accessor.equals(null));
        assertFalse("foreign types must never be equal", accessor.equals("not-an-accessor"));
    }

    // ------------------------------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------------------------------

    @Test
    public void getName_shouldReturnValueWhenPresent() {
        StructureDefinition definition = emptyDefinition();
        definition.setName(NAME);
        StructureDefinitionAccessorR5 accessor = accessorWrapping(definition);

        Optional<String> name = accessor.getName();

        assertTrue("a present name must be wrapped", name.isPresent());
        assertEquals(NAME, name.get());
    }

    @Test
    public void getName_shouldReturnEmptyOptionalWhenAbsent() {
        StructureDefinitionAccessorR5 accessor = accessorWrapping(emptyDefinition());

        Optional<String> name = accessor.getName();

        assertFalse("an absent name must not be present", name.isPresent());
        assertEquals(Optional.empty(), name);
    }

    @Test
    public void getName_shouldNotModifyOrTrimTheWrappedValue() {
        String raw = "  Example\tPatient\nProfil  ";
        StructureDefinition definition = emptyDefinition();
        definition.setName(raw);
        StructureDefinitionAccessorR5 accessor = accessorWrapping(definition);

        assertEquals("the accessor must not trim or normalise the value",
                Optional.of(raw), accessor.getName());
    }

    @Test
    public void getName_shouldReflectLaterChangesOfTheWrappedDefinition() {
        StructureDefinition definition = emptyDefinition();
        StructureDefinitionAccessorR5 accessor = accessorWrapping(definition);
        assertEquals(Optional.empty(), accessor.getName());

        definition.setName("LateName");

        assertEquals("the accessor wraps the model, it does not copy it",
                Optional.of("LateName"), accessor.getName());
    }

    @Test
    public void getName_shouldBeRepeatable() {
        StructureDefinitionAccessorR5 accessor = accessorWrapping(fullyPopulatedDefinition());

        assertEquals(accessor.getName(), accessor.getName());
        assertEquals(accessor.getName(), accessor.getName());
    }

    // ------------------------------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------------------------------

    @Test
    public void getUrl_shouldReturnValueWhenPresent() {
        StructureDefinition definition = emptyDefinition();
        definition.setUrl(URL);
        StructureDefinitionAccessorR5 accessor = accessorWrapping(definition);

        Optional<String> url = accessor.getUrl();

        assertTrue(url.isPresent());
        assertEquals(URL, url.get());
    }

    @Test
    public void getUrl_shouldReturnEmptyOptionalWhenAbsent() {
        StructureDefinitionAccessorR5 accessor = accessorWrapping(emptyDefinition());

        assertFalse(accessor.getUrl().isPresent());
        assertEquals(Optional.empty(), accessor.getUrl());
    }

    // ------------------------------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------------------------------

    @Test
    public void getDescription_shouldReturnValueWhenPresent() {
        StructureDefinition definition = emptyDefinition();
        definition.setDescription(DESCRIPTION);
        StructureDefinitionAccessorR5 accessor = accessorWrapping(definition);

        Optional<String> description = accessor.getDescription();

        assertTrue(description.isPresent());
        assertEquals(DESCRIPTION, description.get());
    }

    @Test
    public void getDescription_shouldReturnEmptyOptionalWhenAbsent() {
        StructureDefinitionAccessorR5 accessor = accessorWrapping(emptyDefinition());

        assertFalse(accessor.getDescription().isPresent());
        assertEquals(Optional.empty(), accessor.getDescription());
    }

    // ------------------------------------------------------------------------------------------
    // getType()
    // ------------------------------------------------------------------------------------------

    @Test
    public void getType_shouldReturnValueWhenPresent() {
        StructureDefinition definition = emptyDefinition();
        definition.setType(TYPE);
        StructureDefinitionAccessorR5 accessor = accessorWrapping(definition);

        Optional<String> type = accessor.getType();

        assertTrue(type.isPresent());
        assertEquals("the FHIR type code must be passed through as a String", TYPE, type.get());
    }

    @Test
    public void getType_shouldReturnEmptyOptionalWhenAbsent() {
        StructureDefinitionAccessorR5 accessor = accessorWrapping(emptyDefinition());

        assertFalse(accessor.getType().isPresent());
        assertEquals(Optional.empty(), accessor.getType());
    }

    // ------------------------------------------------------------------------------------------
    // getBaseDefinition()
    // ------------------------------------------------------------------------------------------

    @Test
    public void getBaseDefinition_shouldReturnValueWhenPresent() {
        StructureDefinition definition = emptyDefinition();
        definition.setBaseDefinition(BASE_DEFINITION);
        StructureDefinitionAccessorR5 accessor = accessorWrapping(definition);

        Optional<String> baseDefinition = accessor.getBaseDefinition();

        assertTrue(baseDefinition.isPresent());
        assertEquals(BASE_DEFINITION, baseDefinition.get());
    }

    @Test
    public void getBaseDefinition_shouldReturnEmptyOptionalWhenAbsent() {
        StructureDefinitionAccessorR5 accessor = accessorWrapping(emptyDefinition());

        assertFalse(accessor.getBaseDefinition().isPresent());
        assertEquals(Optional.empty(), accessor.getBaseDefinition());
    }

    // ------------------------------------------------------------------------------------------
    // scalar accessors - aggregate / independence
    // ------------------------------------------------------------------------------------------

    @Test
    public void allScalarAccessors_shouldBeEmptyForABareDefinition() {
        StructureDefinitionAccessorR5 accessor = accessorWrapping(emptyDefinition());

        assertEquals(Optional.empty(), accessor.getName());
        assertEquals(Optional.empty(), accessor.getUrl());
        assertEquals(Optional.empty(), accessor.getDescription());
        assertEquals(Optional.empty(), accessor.getType());
        assertEquals(Optional.empty(), accessor.getBaseDefinition());
    }

    @Test
    public void allScalarAccessors_shouldBeMappedIndependently() {
        StructureDefinition definition = emptyDefinition();
        definition.setUrl(URL); // only the url is set
        StructureDefinitionAccessorR5 accessor = accessorWrapping(definition);

        assertEquals(Optional.of(URL), accessor.getUrl());
        assertEquals("name must not leak from another property",
                Optional.empty(), accessor.getName());
        assertEquals(Optional.empty(), accessor.getDescription());
        assertEquals(Optional.empty(), accessor.getType());
        assertEquals(Optional.empty(), accessor.getBaseDefinition());
    }

    @Test
    public void allScalarAccessors_shouldReturnValuesVerbatimForFullyPopulatedDefinition() {
        StructureDefinitionAccessorR5 accessor = accessorWrapping(fullyPopulatedDefinition());

        assertEquals(Optional.of(NAME), accessor.getName());
        assertEquals(Optional.of(URL), accessor.getUrl());
        assertEquals(Optional.of(DESCRIPTION), accessor.getDescription());
        assertEquals(Optional.of(TYPE), accessor.getType());
        assertEquals(Optional.of(BASE_DEFINITION), accessor.getBaseDefinition());
    }

    // ------------------------------------------------------------------------------------------
    // getSnapshot()
    // ------------------------------------------------------------------------------------------

    @Test
    public void getSnapshot_shouldReturnEmptyOptionalWhenAbsent() {
        StructureDefinitionAccessorR5 accessor = accessorWrapping(emptyDefinition());

        Optional<IStructureDefinitionSnapshotComponentAccessor> snapshot = accessor.getSnapshot();

        assertFalse(snapshot.isPresent());
        assertEquals(Optional.empty(), snapshot);
    }

    @Test
    public void getSnapshot_shouldConsultTheAccessorCacheWhenPresent() {
        StructureDefinition definition = emptyDefinition();
        definition.setSnapshot(new StructureDefinition.SnapshotComponent());
        StructureDefinitionAccessorR5 accessor = accessorWrapping(definition);

        assertTrue("fixture must contain a snapshot", definition.hasSnapshot());
        try {
            accessor.getSnapshot();
            fail("Expected a NullPointerException because no accessor cache is registered");
        } catch (NullPointerException expected) {
            // documents that the snapshot component is routed through
            // IAccessorCache#getAccessor(modelObject, IStructureDefinitionSnapshotComponentAccessor.class)
        }
    }

    // ------------------------------------------------------------------------------------------
    // getDifferential()
    // ------------------------------------------------------------------------------------------

    @Test
    public void getDifferential_shouldReturnEmptyOptionalWhenAbsent() {
        StructureDefinitionAccessorR5 accessor = accessorWrapping(emptyDefinition());

        Optional<IStructureDefinitionDifferentialComponentAccessor> differential = accessor.getDifferential();

        assertFalse(differential.isPresent());
        assertEquals(Optional.empty(), differential);
    }

    @Test
    public void getDifferential_shouldConsultTheAccessorCacheWhenPresent() {
        StructureDefinition definition = emptyDefinition();
        definition.setDifferential(new StructureDefinition.DifferentialComponent());
        StructureDefinitionAccessorR5 accessor = accessorWrapping(definition);

        assertTrue("fixture must contain a differential", definition.hasDifferential());
        try {
            accessor.getDifferential();
            fail("Expected a NullPointerException because no accessor cache is registered");
        } catch (NullPointerException expected) {
            // documents the delegation to
            // IAccessorCache#getAccessor(modelObject, IStructureDefinitionDifferentialComponentAccessor.class)
        }
    }

    @Test
    public void snapshotAndDifferential_shouldBeEvaluatedIndependently() {
        StructureDefinition definition = emptyDefinition();
        definition.setDifferential(new StructureDefinition.DifferentialComponent());
        StructureDefinitionAccessorR5 accessor = accessorWrapping(definition);

        assertFalse("a differential must not make the snapshot look present",
                accessor.getSnapshot().isPresent());
        assertTrue(definition.hasDifferential());
        try {
            accessor.getDifferential();
            fail("Expected a NullPointerException because no accessor cache is registered");
        } catch (NullPointerException expected) {
            // expected - the differential is delegated to the cache
        }
    }

    // ------------------------------------------------------------------------------------------
    // getExtensions() / getModifierExtensions()
    // ------------------------------------------------------------------------------------------

    @Test
    public void getExtensions_shouldReturnEmptyImmutableListWhenNoExtensions() {
        StructureDefinitionAccessorR5 accessor = accessorWrapping(emptyDefinition());

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        assertNotNull("the list must never be null", extensions);
        assertTrue(extensions.isEmpty());
        assertTrue("the result must be a Guava ImmutableList", extensions instanceof ImmutableList);
    }

    @Test
    public void getModifierExtensions_shouldReturnEmptyImmutableListWhenNoModifierExtensions() {
        StructureDefinitionAccessorR5 accessor = accessorWrapping(emptyDefinition());

        ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        assertNotNull(modifierExtensions);
        assertTrue(modifierExtensions.isEmpty());
        assertTrue(modifierExtensions instanceof ImmutableList);
    }

    @Test
    public void extensionLists_shouldBothStayEmptyForABareDefinition() {
        StructureDefinitionAccessorR5 accessor = accessorWrapping(emptyDefinition());

        assertTrue(accessor.getExtensions().isEmpty());
        assertTrue(accessor.getModifierExtensions().isEmpty());
        assertEquals(accessor.getExtensions(), accessor.getExtensions());
    }

    @Test
    public void getExtensions_shouldConsultTheAccessorCacheForEachExtension() {
        StructureDefinition definition = emptyDefinition();
        definition.addExtension(new Extension());
        definition.addExtension(new Extension());
        StructureDefinitionAccessorR5 accessor = accessorWrapping(definition);

        assertEquals("fixture must contain two extensions", 2, definition.getExtension().size());
        try {
            accessor.getExtensions();
            fail("Expected a NullPointerException because no accessor cache is registered");
        } catch (NullPointerException expected) {
            // every extension component is mapped via IAccessorCache#getAccessor(...)
        }
    }

    @Test
    public void getModifierExtensions_shouldConsultTheAccessorCacheForEachModifierExtension() {
        StructureDefinition definition = emptyDefinition();
        definition.addModifierExtension(new Extension());
        StructureDefinitionAccessorR5 accessor = accessorWrapping(definition);

        assertEquals("fixture must contain one modifier extension",
                1, definition.getModifierExtension().size());
        try {
            accessor.getModifierExtensions();
            fail("Expected a NullPointerException because no accessor cache is registered");
        } catch (NullPointerException expected) {
            // every modifier extension component is mapped via IAccessorCache#getAccessor(...)
        }
    }

    // ------------------------------------------------------------------------------------------
    // integration style smoke test
    // ------------------------------------------------------------------------------------------

    @Test
    public void fullyPopulatedDefinition_shouldExposeAllScalarsAndKeepCompositePartsEmpty() {
        StructureDefinition definition = fullyPopulatedDefinition();
        StructureDefinitionAccessorR5 accessor = accessorWrapping(definition);

        assertEquals(Optional.of(NAME), accessor.getName());
        assertEquals(Optional.of(URL), accessor.getUrl());
        assertEquals(Optional.of(DESCRIPTION), accessor.getDescription());
        assertEquals(Optional.of(TYPE), accessor.getType());
        assertEquals(Optional.of(BASE_DEFINITION), accessor.getBaseDefinition());

        assertEquals(Optional.empty(), accessor.getSnapshot());
        assertEquals(Optional.empty(), accessor.getDifferential());
        assertTrue(accessor.getExtensions().isEmpty());
        assertTrue(accessor.getModifierExtensions().isEmpty());
    }
}
