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
package de.fhlintstone.fhir.elements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.TypeLocatorException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ElementTreeBuilder}.
 */
public class ElementTreeBuilderTest {

    private static final String PATIENT_URL = "http://hl7.org/fhir/StructureDefinition/Patient";
    private static final URI HUMAN_NAME_URI = URI.create("http://hl7.org/fhir/StructureDefinition/HumanName");

    private IAccessorProvider accessorProvider;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private ElementTreeBuilder elementTreeBuilder;

    @Before
    public void setUp() throws Exception {
        this.accessorProvider = Mockito.mock(IAccessorProvider.class);
        this.frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        // by default, no types can be determined for any element
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(Mockito.<IElementDefinitionAccessor>any()))
                .thenReturn(ImmutableList.of());
        this.elementTreeBuilder = new ElementTreeBuilder(this.accessorProvider, this.frameworkTypeLocator);
    }

    // ------------------------------------------------------------------------------------------------
    // building a tree without a base structure
    // ------------------------------------------------------------------------------------------------

    @Test
    public void testBuildElementTreeWithoutBaseStructure() {
        final var patient = newStructure(PATIENT_URL, "Patient", null,
                List.of("Patient", "Patient.id", "Patient.name", "Patient.name.family"), null);

        final IElementTree tree = this.elementTreeBuilder.buildElementTree(patient.getAccessor());

        assertTrue(tree instanceof ElementTree);
        assertSame(patient.getAccessor(), tree.getStructureDefinition());
        assertFalse(tree.getBaseStructureDefinition().isPresent());

        final IElementTreeNode rootNode = tree.getRootNode();
        assertNotNull(rootNode);
        assertEquals("Patient", rootNode.getId());
        assertEquals("Patient", rootNode.getLocalName());
        assertFalse(rootNode.getParent().isPresent());
        assertEquals(ElementBaseRelationship.NO_BASE, rootNode.getBaseRelationship());
        assertSame(patient.getElement("Patient"), rootNode.getSnapshotElement());
        assertFalse(rootNode.getDifferentialElement().isPresent());
        assertFalse(rootNode.getBaseElement().isPresent());
        assertTrue(rootNode.hasChildren());
        assertFalse(rootNode.hasSlices());
        assertEquals(2, rootNode.getChildren().size());

        final IElementTreeNode nameNode = rootNode.getChild("name").orElseThrow();
        assertEquals("name", nameNode.getLocalName());
        assertEquals(rootNode, nameNode.getParent().orElseThrow());
        assertEquals(ElementBaseRelationship.NO_BASE, nameNode.getBaseRelationship());
        assertFalse(nameNode.getSliceName().isPresent());

        final IElementTreeNode familyNode = nameNode.getChild("family").orElseThrow();
        assertEquals("family", familyNode.getLocalName());
        assertEquals(nameNode, familyNode.getParent().orElseThrow());
        assertEquals(ElementBaseRelationship.NO_BASE, familyNode.getBaseRelationship());

        // tree lookup by ID
        assertTrue(tree.getNode("Patient.name.family").isPresent());
        assertEquals(familyNode, tree.getNode("Patient.name.family").orElseThrow());
        assertFalse(tree.getNode("Patient.name.given").isPresent());

        // the tree is iterable
        final List<String> visitedIds = new ArrayList<>();
        for (final IElementTreeNode node : tree) {
            visitedIds.add(node.getId());
        }
        assertTrue(visitedIds.containsAll(
                List.of("Patient", "Patient.id", "Patient.name", "Patient.name.family")));
    }

    @Test
    public void testBuildElementTreeCreatesSliceNodes() {
        final var patient = newStructure(PATIENT_URL, "Patient", null,
                List.of(
                        "Patient",
                        "Patient.telecom",
                        "Patient.telecom:home",
                        "Patient.telecom:home.system",
                        "Patient.telecom:home.value"),
                null);

        final IElementTree tree = this.elementTreeBuilder.buildElementTree(patient.getAccessor());

        final IElementTreeNode rootNode = tree.getRootNode();
        final IElementTreeNode telecomNode = rootNode.getChild("telecom").orElseThrow();
        assertEquals("telecom", telecomNode.getLocalName());
        assertFalse(telecomNode.hasChildren());
        assertTrue(telecomNode.hasSlices());
        assertEquals(1, telecomNode.getSlices().size());

        final IElementTreeNode homeSlice = telecomNode.getSlice("home").orElseThrow();
        assertEquals("home", homeSlice.getSliceName().orElseThrow());
        // the local name of a slice is inherited from its parent
        assertEquals("telecom", homeSlice.getLocalName());
        assertEquals(telecomNode, homeSlice.getParent().orElseThrow());
        assertEquals("Patient.telecom:home", homeSlice.getId());
        assertEquals(ElementBaseRelationship.NO_BASE, homeSlice.getBaseRelationship());
        assertTrue(homeSlice.hasChildren());
        assertFalse(homeSlice.hasSlices());

        final IElementTreeNode systemNode = homeSlice.getChild("system").orElseThrow();
        assertEquals("system", systemNode.getLocalName());
        assertFalse(systemNode.getSliceName().isPresent());
        assertEquals(homeSlice, systemNode.getParent().orElseThrow());

        final IElementTreeNode valueNode = homeSlice.getChild("value").orElseThrow();
        assertEquals("value", valueNode.getLocalName());

        assertTrue(tree.getNode("Patient.telecom:home.value").isPresent());
    }

    @Test
    public void testBuildElementTreeIgnoresDifferentialWithoutBaseStructure() {
        final var patient = newStructure(PATIENT_URL, "Patient", null,
                List.of("Patient", "Patient.name"), List.of("Patient.name"));

        final IElementTree tree = this.elementTreeBuilder.buildElementTree(patient.getAccessor());

        final IElementTreeNode rootNode = tree.getRootNode();
        assertEquals(ElementBaseRelationship.NO_BASE, rootNode.getBaseRelationship());
        assertFalse(rootNode.getDifferentialElement().isPresent());
        assertFalse(rootNode.getBaseElement().isPresent());

        final IElementTreeNode nameNode = rootNode.getChild("name").orElseThrow();
        assertEquals(ElementBaseRelationship.NO_BASE, nameNode.getBaseRelationship());
        assertFalse(nameNode.getDifferentialElement().isPresent());
        assertFalse(nameNode.getBaseElement().isPresent());
    }

    // ------------------------------------------------------------------------------------------------
    // validation
    // ------------------------------------------------------------------------------------------------

    @Test
    public void testBuildElementTreeRequiresSnapshotOfCurrentStructure() {
        final IStructureDefinitionAccessor structure = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(structure.getUrl()).thenReturn(Optional.of("http://example.org/StructureDefinition/Foo"));
        Mockito.when(structure.getName()).thenReturn(Optional.of("Foo"));
        Mockito.when(structure.getSnapshot()).thenReturn(Optional.empty());

        try {
            this.elementTreeBuilder.buildElementTree(structure);
            fail("Expected an IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            MatcherAssert.assertThat(
                    e.getMessage(),
                    Matchers.containsString("No snapshot is provided for StructureDefinition "
                            + "http://example.org/StructureDefinition/Foo"));
        }
    }

    @Test
    public void testBuildElementTreeFallsBackToNameInValidationMessage() {
        final IStructureDefinitionAccessor structure = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(structure.getUrl()).thenReturn(Optional.empty());
        Mockito.when(structure.getName()).thenReturn(Optional.of("MyResource"));
        Mockito.when(structure.getSnapshot()).thenReturn(Optional.empty());

        try {
            this.elementTreeBuilder.buildElementTree(structure);
            fail("Expected an IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            MatcherAssert.assertThat(
                    e.getMessage(),
                    Matchers.containsString("No snapshot is provided for StructureDefinition MyResource"));
        }
    }

    @Test
    public void testBuildElementTreeFallsBackToQuestionMarksInValidationMessage() {
        final IStructureDefinitionAccessor structure = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(structure.getUrl()).thenReturn(Optional.empty());
        Mockito.when(structure.getName()).thenReturn(Optional.empty());
        Mockito.when(structure.getSnapshot()).thenReturn(Optional.empty());

        try {
            this.elementTreeBuilder.buildElementTree(structure);
            fail("Expected an IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            MatcherAssert.assertThat(
                    e.getMessage(),
                    Matchers.containsString("No snapshot is provided for StructureDefinition ???"));
        }
    }

    @Test
    public void testBuildElementTreeRequiresSnapshotOfBaseStructure() {
        final var current = newStructure("http://example.org/StructureDefinition/MyPatient", "MyPatient", null,
                List.of("Patient"), List.of("Patient"));
        final IStructureDefinitionAccessor base = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(base.getUrl()).thenReturn(Optional.of(PATIENT_URL));
        Mockito.when(base.getName()).thenReturn(Optional.of("Patient"));
        Mockito.when(base.getSnapshot()).thenReturn(Optional.empty());

        try {
            this.elementTreeBuilder.buildElementTree(current.getAccessor(), base);
            fail("Expected an IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            MatcherAssert.assertThat(
                    e.getMessage(),
                    Matchers.containsString("No snapshot is provided for base StructureDefinition " + PATIENT_URL));
        }
    }

    @Test
    public void testBuildElementTreeRequiresDifferentialWhenBaseStructureIsGiven() {
        final var base = newStructure(PATIENT_URL, "Patient", null, List.of("Patient"), null);
        final var current = newStructure("http://example.org/StructureDefinition/MyPatient", "MyPatient", null,
                List.of("Patient"), null);

        try {
            this.elementTreeBuilder.buildElementTree(current.getAccessor(), base.getAccessor());
            fail("Expected an IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            MatcherAssert.assertThat(
                    e.getMessage(),
                    Matchers.containsString("No differential is provided for StructureDefinition "
                            + "http://example.org/StructureDefinition/MyPatient"));
        }
    }

    // ------------------------------------------------------------------------------------------------
    // invalid element paths
    // ------------------------------------------------------------------------------------------------

    @Test
    public void testBuildElementTreeRejectsCompletelyDifferentPath() {
        final var structure = newStructure(PATIENT_URL, "Patient", null,
                List.of("Patient", "Observation"), null);

        try {
            this.elementTreeBuilder.buildElementTree(structure.getAccessor());
            fail("Expected an IllegalStateException");
        } catch (final IllegalStateException e) {
            MatcherAssert.assertThat(
                    e.getMessage(),
                    Matchers.containsString("Element with id Observation arrived at id Patient with completely "
                            + "different path - don't know how to handle this."));
        }
    }

    @Test
    public void testBuildElementTreeRejectsUnknownSeparator() {
        final var structure = newStructure(PATIENT_URL, "Patient", null,
                List.of("Patient", "PatientFoo"), null);

        try {
            this.elementTreeBuilder.buildElementTree(structure.getAccessor());
            fail("Expected an IllegalStateException");
        } catch (final IllegalStateException e) {
            MatcherAssert.assertThat(
                    e.getMessage(),
                    Matchers.containsString("Element with id PatientFoo arrived at id Patient, but can not be "
                            + "identified as either slice or child (unknown separator)"));
        }
    }

    // ------------------------------------------------------------------------------------------------
    // building a tree with a base structure
    // ------------------------------------------------------------------------------------------------

    @Test
    public void testBuildElementTreeWithBaseStructureDeterminesRelationships() throws Exception {
        final var base = newStructure(PATIENT_URL, "Patient", null,
                List.of("Patient", "Patient.id", "Patient.name", "Patient.name.family"), null);
        final var profile = newStructure(
                "http://example.org/StructureDefinition/MyPatient",
                "MyPatient",
                null,
                List.of(
                        "Patient",
                        "Patient.id",
                        "Patient.name",
                        "Patient.name.family",
                        "Patient.name.given",
                        "Patient.name.middle"),
                List.of("Patient.id", "Patient.name.given"));

        final var humanName = newStructure("http://hl7.org/fhir/StructureDefinition/HumanName", "HumanName", null,
                List.of("HumanName", "HumanName.family", "HumanName.given"), null);
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(HUMAN_NAME_URI))
                .thenReturn(humanName.getAccessor());
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(profile.getElement("Patient.name")))
                .thenReturn(ImmutableList.of(newMappedType(null, null, "HumanName", HUMAN_NAME_URI)));

        final IElementTree tree =
                this.elementTreeBuilder.buildElementTree(profile.getAccessor(), base.getAccessor());

        assertTrue(tree.getBaseStructureDefinition().isPresent());
        assertSame(base.getAccessor(), tree.getBaseStructureDefinition().orElseThrow());

        final IElementTreeNode rootNode = tree.getRootNode();
        // unchanged: present in base, not in differential
        assertEquals(ElementBaseRelationship.UNCHANGED, rootNode.getBaseRelationship());
        assertSame(base.getElement("Patient"), rootNode.getBaseElement());

        // changed: present in base and in differential
        final IElementTreeNode idNode = rootNode.getChild("id").orElseThrow();
        assertEquals(ElementBaseRelationship.CHANGED, idNode.getBaseRelationship());
        assertSame(profile.getElement("Patient.id"), idNode.getDifferentialElement().orElseThrow());
        assertSame(base.getElement("Patient.id"), idNode.getBaseElement().orElseThrow());

        // unchanged
        final IElementTreeNode nameNode = rootNode.getChild("name").orElseThrow();
        assertEquals(ElementBaseRelationship.UNCHANGED, nameNode.getBaseRelationship());
        final IElementTreeNode familyNode = nameNode.getChild("family").orElseThrow();
        assertEquals(ElementBaseRelationship.UNCHANGED, familyNode.getBaseRelationship());

        // changed: new field, but known within the parent's type (HumanName)
        final IElementTreeNode givenNode = nameNode.getChild("given").orElseThrow();
        assertEquals(ElementBaseRelationship.CHANGED, givenNode.getBaseRelationship());
        assertFalse(givenNode.getBaseElement().isPresent());
        assertSame(profile.getElement("Patient.name.given"), givenNode.getDifferentialElement().orElseThrow());

        // added: new field, unknown within the parent's type (HumanName)
        final IElementTreeNode middleNode = nameNode.getChild("middle").orElseThrow();
        assertEquals(ElementBaseRelationship.ADDED, middleNode.getBaseRelationship());
        assertFalse(middleNode.getBaseElement().isPresent());
        assertFalse(middleNode.getDifferentialElement().isPresent());
    }

    @Test
    public void testBuildElementTreeWithBaseStructureMarksNewSlicesAsAdded() {
        final var base = newStructure(PATIENT_URL, "Patient", null,
                List.of("Patient", "Patient.telecom"), null);
        final var profile = newStructure("http://example.org/StructureDefinition/MyPatient", "MyPatient", null,
                List.of("Patient", "Patient.telecom", "Patient.telecom:work"),
                List.of("Patient.telecom:work"));

        final IElementTree tree =
                this.elementTreeBuilder.buildElementTree(profile.getAccessor(), base.getAccessor());

        final IElementTreeNode rootNode = tree.getRootNode();
        assertEquals(ElementBaseRelationship.UNCHANGED, rootNode.getBaseRelationship());

        final IElementTreeNode telecomNode = rootNode.getChild("telecom").orElseThrow();
        assertEquals(ElementBaseRelationship.UNCHANGED, telecomNode.getBaseRelationship());

        final IElementTreeNode workSlice = telecomNode.getSlice("work").orElseThrow();
        assertEquals(ElementBaseRelationship.ADDED, workSlice.getBaseRelationship());
        assertEquals("work", workSlice.getSliceName().orElseThrow());
        assertSame(profile.getElement("Patient.telecom:work"), workSlice.getDifferentialElement().orElseThrow());
    }

    @Test
    public void testBuildElementTreeUsesBaseDefinitionWhenNoTypeIsDetermined() throws Exception {
        final var base = newStructure(PATIENT_URL, "Patient", null, List.of("Patient"), null);
        final var profile = newStructure(
                "http://example.org/StructureDefinition/ConstrainedPatient",
                "ConstrainedPatient",
                PATIENT_URL,
                List.of("Patient", "Patient.id"),
                List.of("Patient.id"));
        final var baseTypeDef = newStructure(PATIENT_URL, "Patient", null,
                List.of("Patient", "Patient.id"), null);

        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(PATIENT_URL))
                .thenReturn(URI.create(PATIENT_URL));
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(URI.create(PATIENT_URL)))
                .thenReturn(baseTypeDef.getAccessor());

        final IElementTree tree =
                this.elementTreeBuilder.buildElementTree(profile.getAccessor(), base.getAccessor());

        final IElementTreeNode idNode = tree.getRootNode().getChild("id").orElseThrow();
        assertEquals(ElementBaseRelationship.CHANGED, idNode.getBaseRelationship());
    }

    @Test
    public void testBuildElementTreeFallsBackToOwnStructureWhenBaseDefinitionIsUnresolvable() throws Exception {
        final var base = newStructure(PATIENT_URL, "Patient", null, List.of("Patient"), null);
        final var profile = newStructure(
                "http://example.org/StructureDefinition/ConstrainedPatient",
                "ConstrainedPatient",
                "relative/Patient",
                List.of("Patient", "Patient.id"),
                List.of());

        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("relative/Patient"))
                .thenThrow(new URISyntaxException("not a valid URI", "not a valid URI"));

        final IElementTree tree =
                this.elementTreeBuilder.buildElementTree(profile.getAccessor(), base.getAccessor());

        // the element is found within the (fallback) index of the structure itself, but is not part of
        // the differential, hence it is considered unchanged
        final IElementTreeNode idNode = tree.getRootNode().getChild("id").orElseThrow();
        assertEquals(ElementBaseRelationship.UNCHANGED, idNode.getBaseRelationship());
    }

    @Test
    public void testBuildElementTreeMarksElementAsAddedWhenTypesCannotBeDetermined() throws Exception {
        final var base = newStructure(PATIENT_URL, "Patient", null,
                List.of("Patient", "Patient.name"), null);
        final var profile = newStructure("http://example.org/StructureDefinition/MyPatient", "MyPatient", null,
                List.of("Patient", "Patient.name", "Patient.name.given"),
                List.of("Patient.name.given"));

        Mockito.when(this.frameworkTypeLocator.determineModelTypes(profile.getElement("Patient.name")))
                .thenThrow(new TypeLocatorException("Unable to determine types"));

        final IElementTree tree =
                this.elementTreeBuilder.buildElementTree(profile.getAccessor(), base.getAccessor());

        final IElementTreeNode givenNode = tree.getRootNode()
                .getChild("name")
                .orElseThrow()
                .getChild("given")
                .orElseThrow();
        assertEquals(ElementBaseRelationship.ADDED, givenNode.getBaseRelationship());
    }

    @Test
    public void testBuildElementTreeResolvesProfileOfType() throws Exception {
        final URI profileURI = URI.create("http://example.org/StructureDefinition/MyHumanName");
        final var base = newStructure(PATIENT_URL, "Patient", null,
                List.of("Patient", "Patient.name"), null);
        final var profile = newStructure("http://example.org/StructureDefinition/MyPatient", "MyPatient", null,
                List.of("Patient", "Patient.name", "Patient.name.given"),
                List.of("Patient.name.given"));
        final var customName = newStructure("http://example.org/StructureDefinition/MyHumanName", "MyHumanName", null,
                List.of("MyHumanName", "MyHumanName.given"), null);

        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(profileURI))
                .thenReturn(customName.getAccessor());
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(profile.getElement("Patient.name")))
                .thenReturn(ImmutableList.of(newMappedType("http://example.org/StructureDefinition/MyHumanName",
                        profileURI, null, null)));

        final IElementTree tree =
                this.elementTreeBuilder.buildElementTree(profile.getAccessor(), base.getAccessor());

        final IElementTreeNode givenNode = tree.getRootNode()
                .getChild("name")
                .orElseThrow()
                .getChild("given")
                .orElseThrow();
        assertEquals(ElementBaseRelationship.CHANGED, givenNode.getBaseRelationship());
    }

    @Test
    public void testBuildElementTreeSkipsUnusableTypes() throws Exception {
        final URI badProfileURI = URI.create("http://example.org/StructureDefinition/Unknown");
        final var base = newStructure(PATIENT_URL, "Patient", null,
                List.of("Patient", "Patient.name"), null);
        final var profile = newStructure("http://example.org/StructureDefinition/MyPatient", "MyPatient", null,
                List.of("Patient", "Patient.name", "Patient.name.given"),
                List.of("Patient.name.given"));
        final var humanName = newStructure("http://hl7.org/fhir/StructureDefinition/HumanName", "HumanName", null,
                List.of("HumanName", "HumanName.given"), null);

        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(badProfileURI))
                .thenThrow(new IllegalArgumentException("Unknown Structure Definition"));
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(HUMAN_NAME_URI))
                .thenReturn(humanName.getAccessor());
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(profile.getElement("Patient.name")))
                .thenReturn(ImmutableList.of(
                        // profile can not be loaded -> skipped
                        newMappedType("http://example.org/StructureDefinition/Unknown", badProfileURI, null, null),
                        // no profile and no type code -> skipped
                        newMappedType(null, null, null, null),
                        // usable type code
                        newMappedType(null, null, "HumanName", HUMAN_NAME_URI)));

        final IElementTree tree =
                this.elementTreeBuilder.buildElementTree(profile.getAccessor(), base.getAccessor());

        final IElementTreeNode givenNode = tree.getRootNode()
                .getChild("name")
                .orElseThrow()
                .getChild("given")
                .orElseThrow();
        assertEquals(ElementBaseRelationship.CHANGED, givenNode.getBaseRelationship());
    }

    @Test
    public void testBuildElementTreeMarksElementAsAddedWhenAllTypesAreUnusable() throws Exception {
        final URI badProfileURI = URI.create("http://example.org/StructureDefinition/Unknown");
        final var base = newStructure(PATIENT_URL, "Patient", null,
                List.of("Patient", "Patient.name"), null);
        final var profile = newStructure("http://example.org/StructureDefinition/MyPatient", "MyPatient", null,
                List.of("Patient", "Patient.name", "Patient.name.given"),
                List.of("Patient.name.given"));

        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(badProfileURI))
                .thenThrow(new IllegalArgumentException("Unknown Structure Definition"));
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(profile.getElement("Patient.name")))
                .thenReturn(ImmutableList.of(
                        newMappedType("http://example.org/StructureDefinition/Unknown", badProfileURI, null, null)));

        final IElementTree tree =
                this.elementTreeBuilder.buildElementTree(profile.getAccessor(), base.getAccessor());

        final IElementTreeNode givenNode = tree.getRootNode()
                .getChild("name")
                .orElseThrow()
                .getChild("given")
                .orElseThrow();
        assertEquals(ElementBaseRelationship.ADDED, givenNode.getBaseRelationship());
    }

    // ------------------------------------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------------------------------------

    /**
     * Wrapper around a mocked {@link IStructureDefinitionAccessor} together with the mocked element
     * definitions it provides.
     */
    private static final class TestStructure {

        private final IStructureDefinitionAccessor accessor;
        private final Map<String, IElementDefinitionAccessor> elements = new LinkedHashMap<>();

        private TestStructure(final IStructureDefinitionAccessor accessor) {
            this.accessor = accessor;
        }

        private IStructureDefinitionAccessor getAccessor() {
            return this.accessor;
        }

        private IElementDefinitionAccessor getElement(final String elementId) {
            return this.elements.get(elementId);
        }
    }

    private TestStructure newStructure(
            final String url,
            final String name,
            final String baseDefinition,
            final List<String> snapshotElementIds,
            final List<String> differentialElementIds) {

        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        final TestStructure structure = new TestStructure(accessor);

        Mockito.when(accessor.getUrl()).thenReturn(Optional.ofNullable(url));
        Mockito.when(accessor.getName()).thenReturn(Optional.ofNullable(name));
        Mockito.when(accessor.getBaseDefinition()).thenReturn(Optional.ofNullable(baseDefinition));

        final IStructureDefinitionSnapshotComponentAccessor snapshot =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        final List<IElementDefinitionAccessor> snapshotElements = new ArrayList<>();
        for (final String elementId : snapshotElementIds) {
            final IElementDefinitionAccessor element = newElement(elementId);
            structure.elements.put(elementId, element);
            snapshotElements.add(element);
        }
        Mockito.doReturn(ImmutableList.copyOf(snapshotElements)).when(snapshot).getElement();
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(snapshot));

        if (differentialElementIds != null) {
            final IStructureDefinitionDifferentialComponentAccessor differential =
                    Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
            final List<IElementDefinitionAccessor> differentialElements = new ArrayList<>();
            for (final String elementId : differentialElementIds) {
                differentialElements.add(structure.elements.computeIfAbsent(elementId, id -> newElement(id)));
            }
            Mockito.doReturn(ImmutableList.copyOf(differentialElements)).when(differential).getElement();
            Mockito.when(accessor.getDifferential()).thenReturn(Optional.of(differential));
        } else {
            Mockito.when(accessor.getDifferential()).thenReturn(Optional.empty());
        }

        return structure;
    }

    private static IElementDefinitionAccessor newElement(final String elementId) {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.of(elementId));
        return element;
    }

    private static IMappedType newMappedType(
            final String profile, final URI profileURI, final String typeCode, final URI typeCodeURI) {
        final IMappedType mappedType = Mockito.mock(IMappedType.class);
        Mockito.when(mappedType.getProfile()).thenReturn(Optional.ofNullable(profile));
        Mockito.when(mappedType.getProfileURI()).thenReturn(Optional.ofNullable(profileURI));
        Mockito.when(mappedType.getTypeCode()).thenReturn(Optional.ofNullable(typeCode));
        Mockito.when(mappedType.getTypeCodeURI()).thenReturn(Optional.ofNullable(typeCodeURI));
        Mockito.when(mappedType.getPreferredType()).thenReturn(Optional.empty());
        Mockito.when(mappedType.getFrameworkType()).thenReturn(Optional.empty());
        Mockito.when(mappedType.getType()).thenReturn(Optional.empty());
        return mappedType;
    }
}
