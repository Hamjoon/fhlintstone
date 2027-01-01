/*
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
 */
package de.fhlintstone.fhir.elements;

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
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

/**
 * Tests for {@link ElementTreeBuilder}.
 *
 * <p>All concrete library types ({@link ElementTree}, {@link ElementTreeNode},
 * {@link ElementBaseRelationship}) are created by the code under test and asserted upon directly.
 * Only the input SPI interfaces are supplied as test doubles, because the public API offers no
 * constructor or factory for real implementations.</p>
 */
public class ElementTreeBuilderTest {

    private static final String CURRENT_URL = "http://example.org/fhir/StructureDefinition/test-model";
    private static final String BASE_URL = "http://example.org/fhir/StructureDefinition/base-model";
    private static final String DOMAIN_RESOURCE_URL = "http://hl7.org/fhir/StructureDefinition/DomainResource";
    private static final String HUMAN_NAME_URL = "http://hl7.org/fhir/StructureDefinition/humanname";
    private static final URI HUMAN_NAME_URI = URI.create(HUMAN_NAME_URL);
    private static final URI DOMAIN_RESOURCE_URI = URI.create(DOMAIN_RESOURCE_URL);

    // ---------------------------------------------------------------------------------------------
    // fixtures
    // ---------------------------------------------------------------------------------------------

    private static IElementDefinitionAccessor element(final String id) {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.of(id));
        Mockito.when(element.getPath()).thenReturn(Optional.of(id.replace('.', '-')));
        return element;
    }

    private static IElementDefinitionAccessor elementWithoutId() {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.empty());
        return element;
    }

    private static IStructureDefinitionAccessor structureDefinition(
            final String url,
            final String name,
            final List<IElementDefinitionAccessor> snapshotElements,
            final List<IElementDefinitionAccessor> differentialElements) {

        final IStructureDefinitionAccessor structure = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(structure.getUrl()).thenReturn(Optional.ofNullable(url));
        Mockito.when(structure.getName()).thenReturn(Optional.ofNullable(name));
        Mockito.when(structure.getBaseDefinition()).thenReturn(Optional.empty());

        final IStructureDefinitionSnapshotComponentAccessor snapshot =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        Mockito.when(snapshot.getElement()).thenReturn(ImmutableList.copyOf(snapshotElements));
        Mockito.when(structure.getSnapshot()).thenReturn(Optional.of(snapshot));

        if (differentialElements == null) {
            Mockito.when(structure.getDifferential()).thenReturn(Optional.empty());
        } else {
            final IStructureDefinitionDifferentialComponentAccessor differential =
                    Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
            Mockito.when(differential.getElement()).thenReturn(ImmutableList.copyOf(differentialElements));
            Mockito.when(structure.getDifferential()).thenReturn(Optional.of(differential));
        }
        return structure;
    }

    private static IStructureDefinitionAccessor structureDefinitionWithoutSnapshot(
            final String url, final String name) {
        final IStructureDefinitionAccessor structure = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(structure.getUrl()).thenReturn(Optional.ofNullable(url));
        Mockito.when(structure.getName()).thenReturn(Optional.ofNullable(name));
        Mockito.when(structure.getSnapshot()).thenReturn(Optional.empty());
        Mockito.when(structure.getDifferential()).thenReturn(Optional.empty());
        return structure;
    }

    private static IMappedType mappedType(
            final String profile,
            final URI profileURI,
            final String typeCode,
            final URI typeCodeURI) {
        final IMappedType type = Mockito.mock(IMappedType.class);
        Mockito.when(type.getProfile()).thenReturn(Optional.ofNullable(profile));
        Mockito.when(type.getProfileURI()).thenReturn(Optional.ofNullable(profileURI));
        Mockito.when(type.getTypeCode()).thenReturn(Optional.ofNullable(typeCode));
        Mockito.when(type.getTypeCodeURI()).thenReturn(Optional.ofNullable(typeCodeURI));
        return type;
    }

    private static ElementTreeBuilder builder(final IAccessorProvider accessorProvider,
            final IFrameworkTypeLocator typeLocator) {
        return new ElementTreeBuilder(accessorProvider, typeLocator);
    }

    private static List<String> collectIds(final IElementTree tree) {
        final List<String> ids = new ArrayList<String>();
        for (final IElementTreeNode node : tree) {
            ids.add(node.getId());
        }
        return ids;
    }

    // ---------------------------------------------------------------------------------------------
    // constructor / basic tree building
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testConstructorAcceptsInjectedCollaborators() throws Exception {
        final IAccessorProvider accessorProvider = Mockito.mock(IAccessorProvider.class);
        final IFrameworkTypeLocator typeLocator = Mockito.mock(IFrameworkTypeLocator.class);

        final ElementTreeBuilder builder = builder(accessorProvider, typeLocator);
        assertNotNull(builder);

        final IStructureDefinitionAccessor current =
                structureDefinition(CURRENT_URL, "TestModel", List.of(element("Patient")), null);
        final IElementTree tree = builder.buildElementTree(current);

        assertEquals("Patient", tree.getRootNode().getId());
    }

    @Test
    public void testBuildElementTreeWithoutBaseStructureProducesNoBaseRelationships() throws Exception {
        final IElementDefinitionAccessor patient = element("Patient");
        final IElementDefinitionAccessor name = element("Patient.name");
        final IElementDefinitionAccessor family = element("Patient.name.family");
        final IStructureDefinitionAccessor current =
                structureDefinition(CURRENT_URL, "TestModel", List.of(patient, name, family), null);

        final IElementTree tree = builder(Mockito.mock(IAccessorProvider.class),
                Mockito.mock(IFrameworkTypeLocator.class)).buildElementTree(current);

        assertSame(current, tree.getStructureDefinition());
        assertFalse(tree.getBaseStructureDefinition().isPresent());

        final IElementTreeNode root = tree.getRootNode();
        assertNotNull(root);
        assertEquals("Patient", root.getId());
        assertEquals("Patient", root.getLocalName());
        assertFalse(root.getSliceName().isPresent());
        assertFalse(root.getParent().isPresent());
        assertEquals(ElementBaseRelationship.NO_BASE, root.getBaseRelationship());
        assertFalse(root.getDifferentialElement().isPresent());
        assertFalse(root.getBaseElement().isPresent());
        assertTrue(root.hasChildren());
        assertFalse(root.hasSlices());

        final IElementTreeNode nameNode = root.getChild("name").orElseThrow();
        assertEquals("Patient.name", nameNode.getId());
        assertEquals("name", nameNode.getLocalName());
        assertEquals(ElementBaseRelationship.NO_BASE, nameNode.getBaseRelationship());

        final IElementTreeNode familyNode = nameNode.getChild("family").orElseThrow();
        assertEquals("Patient.name.family", familyNode.getId());
        assertEquals("family", familyNode.getLocalName());
        assertEquals("Patient.name", familyNode.getParent().orElseThrow().getId());
        assertEquals(ElementBaseRelationship.NO_BASE, familyNode.getBaseRelationship());

        assertThat(collectIds(tree), containsInAnyOrder("Patient", "Patient.name", "Patient.name.family"));
        assertTrue(tree.getNode("Patient.name.family").isPresent());
    }

    @Test
    public void testBuildElementTreeWithBaseStructureDetectsUnchangedChangedAndAddedElements()
            throws Exception {

        final IElementDefinitionAccessor patient = element("Patient");
        final IElementDefinitionAccessor name = element("Patient.name");
        final IElementDefinitionAccessor family = element("Patient.name.family");
        final IElementDefinitionAccessor telecom = element("Patient.telecom");

        final IStructureDefinitionAccessor base =
                structureDefinition(BASE_URL, "BaseModel", List.of(patient, name, family), null);
        final IStructureDefinitionAccessor current = structureDefinition(CURRENT_URL, "TestModel",
                List.of(patient, name, family, telecom), List.of(name));

        final IStructureDefinitionAccessor humanName = structureDefinition(HUMAN_NAME_URL, "HumanName",
                List.of(element("HumanName"), element("HumanName.family")), null);

        final IFrameworkTypeLocator typeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        Mockito.when(typeLocator.determineModelTypes(name))
                .thenReturn(ImmutableList.<IMappedType>of(mappedType("HumanName", HUMAN_NAME_URI, null, null)));

        final IAccessorProvider accessorProvider = Mockito.mock(IAccessorProvider.class);
        Mockito.when(accessorProvider.provideStructureDefinitionAccessor(HUMAN_NAME_URI)).thenReturn(humanName);

        final IElementTree tree = builder(accessorProvider, typeLocator).buildElementTree(current, base);

        assertTrue(tree.getBaseStructureDefinition().isPresent());
        assertSame(base, tree.getBaseStructureDefinition().orElseThrow());

        final IElementTreeNode root = tree.getRootNode();
        assertEquals(ElementBaseRelationship.UNCHANGED, root.getBaseRelationship());
        assertTrue(root.getBaseElement().isPresent());
        assertFalse(root.getDifferentialElement().isPresent());

        final IElementTreeNode nameNode = root.getChild("name").orElseThrow();
        assertEquals(ElementBaseRelationship.CHANGED, nameNode.getBaseRelationship());
        assertTrue(nameNode.getBaseElement().isPresent());
        assertTrue(nameNode.getDifferentialElement().isPresent());
        assertEquals("Patient.name", nameNode.getDifferentialElement().orElseThrow().getId().orElseThrow());

        final IElementTreeNode familyNode = nameNode.getChild("family").orElseThrow();
        assertEquals(ElementBaseRelationship.UNCHANGED, familyNode.getBaseRelationship());
        assertTrue(familyNode.getBaseElement().isPresent());
        assertFalse(familyNode.getDifferentialElement().isPresent());

        final IElementTreeNode telecomNode = root.getChild("telecom").orElseThrow();
        assertEquals(ElementBaseRelationship.ADDED, telecomNode.getBaseRelationship());
        assertFalse(telecomNode.getBaseElement().isPresent());
        assertFalse(telecomNode.getDifferentialElement().isPresent());

        Mockito.verify(accessorProvider).provideStructureDefinitionAccessor(HUMAN_NAME_URI);
    }

    // ---------------------------------------------------------------------------------------------
    // slices
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testBuildElementTreeHandlesSlicesAndElementsBelowSlices() throws Exception {
        final IStructureDefinitionAccessor current = structureDefinition(CURRENT_URL, "TestModel",
                List.of(element("Patient"),
                        element("Patient.name"),
                        element("Patient.name:official"),
                        element("Patient.name:official.family"),
                        element("Patient.name:nickname")),
                null);

        final IElementTree tree = builder(Mockito.mock(IAccessorProvider.class),
                Mockito.mock(IFrameworkTypeLocator.class)).buildElementTree(current);

        final IElementTreeNode root = tree.getRootNode();
        final IElementTreeNode nameNode = root.getChild("name").orElseThrow();

        assertTrue(nameNode.hasSlices());
        assertEquals(2, nameNode.getSlices().size());
        assertFalse(nameNode.hasChildren());

        final IElementTreeNode official = nameNode.getSlice("official").orElseThrow();
        assertEquals("Patient.name:official", official.getId());
        // slices inherit the local name of their parent element
        assertEquals("name", official.getLocalName());
        assertEquals("official", official.getSliceName().orElseThrow());
        assertTrue(official.hasChildren());

        final IElementTreeNode family = official.getChild("family").orElseThrow();
        assertEquals("Patient.name:official.family", family.getId());
        assertEquals("family", family.getLocalName());
        assertFalse(family.getSliceName().isPresent());

        final IElementTreeNode nickname = nameNode.getSlice("nickname").orElseThrow();
        assertEquals("nickname", nickname.getSliceName().orElseThrow());
        assertFalse(nickname.hasChildren());
        assertFalse(nickname.hasSlices());

        assertThat(collectIds(tree), containsInAnyOrder("Patient", "Patient.name", "Patient.name:official",
                "Patient.name:official.family", "Patient.name:nickname"));
    }

    // ---------------------------------------------------------------------------------------------
    // validation errors
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testBuildElementTreeRejectsStructureDefinitionWithoutSnapshot() throws Exception {
        final IStructureDefinitionAccessor current = structureDefinitionWithoutSnapshot(CURRENT_URL, "TestModel");

        try {
            builder(Mockito.mock(IAccessorProvider.class), Mockito.mock(IFrameworkTypeLocator.class))
                    .buildElementTree(current);
            fail("expected an IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("No snapshot is provided for StructureDefinition"));
            assertThat(e.getMessage(), containsString(CURRENT_URL));
        }
    }

    @Test
    public void testBuildElementTreeRejectsBaseStructureDefinitionWithoutSnapshot() throws Exception {
        final IStructureDefinitionAccessor base = structureDefinitionWithoutSnapshot(BASE_URL, "BaseModel");
        final IStructureDefinitionAccessor current = structureDefinition(CURRENT_URL, "TestModel",
                List.of(element("Patient")), List.of(element("Patient")));

        try {
            builder(Mockito.mock(IAccessorProvider.class), Mockito.mock(IFrameworkTypeLocator.class))
                    .buildElementTree(current, base);
            fail("expected an IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("No snapshot is provided for base StructureDefinition"));
            assertThat(e.getMessage(), containsString(BASE_URL));
        }
    }

    @Test
    public void testBuildElementTreeRejectsCurrentStructureDefinitionWithoutDifferential() throws Exception {
        final IStructureDefinitionAccessor base =
                structureDefinition(BASE_URL, "BaseModel", List.of(element("Patient")), null);
        final IStructureDefinitionAccessor current =
                structureDefinition(CURRENT_URL, "TestModel", List.of(element("Patient")), null);

        try {
            builder(Mockito.mock(IAccessorProvider.class), Mockito.mock(IFrameworkTypeLocator.class))
                    .buildElementTree(current, base);
            fail("expected an IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("No differential is provided for StructureDefinition"));
            assertThat(e.getMessage(), containsString(CURRENT_URL));
        }
    }

    @Test
    public void testValidationErrorMessageFallsBackToNameAndPlaceholder() throws Exception {
        final IStructureDefinitionAccessor current = structureDefinitionWithoutSnapshot(null, null);

        try {
            builder(Mockito.mock(IAccessorProvider.class), Mockito.mock(IFrameworkTypeLocator.class))
                    .buildElementTree(current);
            fail("expected an IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("No snapshot is provided for StructureDefinition ???"));
        }
    }

    @Test
    public void testValidationPrefersUrlOverNameInErrorMessage() throws Exception {
        final IStructureDefinitionAccessor current = structureDefinitionWithoutSnapshot(CURRENT_URL, "TestModel");

        try {
            builder(Mockito.mock(IAccessorProvider.class), Mockito.mock(IFrameworkTypeLocator.class))
                    .buildElementTree(current);
            fail("expected an IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString(CURRENT_URL));
            assertThat(e.getMessage(), not(containsString("TestModel")));
        }
    }

    // ---------------------------------------------------------------------------------------------
    // malformed element identifiers
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testBuildElementTreeRejectsElementWithUnrelatedPath() throws Exception {
        final IStructureDefinitionAccessor current = structureDefinition(CURRENT_URL, "TestModel",
                List.of(element("Patient"), element("Observation.subject")), null);

        try {
            builder(Mockito.mock(IAccessorProvider.class), Mockito.mock(IFrameworkTypeLocator.class))
                    .buildElementTree(current);
            fail("expected an IllegalStateException");
        } catch (final IllegalStateException e) {
            assertThat(e.getMessage(), containsString("completely different path"));
            assertThat(e.getMessage(), containsString("Observation.subject"));
        }
    }

    @Test
    public void testBuildElementTreeRejectsElementWithUnknownSeparator() throws Exception {
        // "PatientX" starts with the current id "Patient" but the remainder has neither '.' nor ':'
        final IStructureDefinitionAccessor current = structureDefinition(CURRENT_URL, "TestModel",
                List.of(element("Patient"), element("PatientX")), null);

        try {
            builder(Mockito.mock(IAccessorProvider.class), Mockito.mock(IFrameworkTypeLocator.class))
                    .buildElementTree(current);
            fail("expected an IllegalStateException");
        } catch (final IllegalStateException e) {
            assertThat(e.getMessage(), containsString("unknown separator"));
            assertThat(e.getMessage(), containsString("PatientX"));
        }
    }

    @Test
    public void testBuildElementTreeFailsWhenSnapshotElementHasNoId() throws Exception {
        final IStructureDefinitionAccessor current = structureDefinition(CURRENT_URL, "TestModel",
                List.of(elementWithoutId(), element("Patient.name")), null);

        try {
            builder(Mockito.mock(IAccessorProvider.class), Mockito.mock(IFrameworkTypeLocator.class))
                    .buildElementTree(current);
            fail("expected a NoSuchElementException");
        } catch (final NoSuchElementException e) {
            // the builder insists on every snapshot element carrying an identifier
        }
    }

    // ---------------------------------------------------------------------------------------------
    // base relationship determination against the type of the parent element
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testNewChildIsComparedAgainstProfiledTypeOfItsParent() throws Exception {
        final IElementDefinitionAccessor patient = element("Patient");
        final IElementDefinitionAccessor name = element("Patient.name");
        final IElementDefinitionAccessor family = element("Patient.name.family");

        final IStructureDefinitionAccessor base =
                structureDefinition(BASE_URL, "BaseModel", List.of(patient, name), null);
        final IStructureDefinitionAccessor current = structureDefinition(CURRENT_URL, "TestModel",
                List.of(patient, name, family), List.of(family));
        final IStructureDefinitionAccessor humanName = structureDefinition(HUMAN_NAME_URL, "HumanName",
                List.of(element("HumanName"), element("HumanName.family")), null);

        final IFrameworkTypeLocator typeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        Mockito.when(typeLocator.determineModelTypes(name))
                .thenReturn(ImmutableList.<IMappedType>of(mappedType("HumanName", HUMAN_NAME_URI, null, null)));
        final IAccessorProvider accessorProvider = Mockito.mock(IAccessorProvider.class);
        Mockito.when(accessorProvider.provideStructureDefinitionAccessor(HUMAN_NAME_URI)).thenReturn(humanName);

        final IElementTree tree = builder(accessorProvider, typeLocator).buildElementTree(current, base);

        assertEquals(ElementBaseRelationship.UNCHANGED, tree.getRootNode().getBaseRelationship());
        assertEquals(ElementBaseRelationship.UNCHANGED,
                tree.getRootNode().getChild("name").orElseThrow().getBaseRelationship());
        assertEquals(ElementBaseRelationship.CHANGED,
                tree.getRootNode().getChild("name").orElseThrow().getChild("family").orElseThrow()
                        .getBaseRelationship());
    }

    @Test
    public void testTypeCodeIsUsedWhenProfileIsAbsent() throws Exception {
        final IElementDefinitionAccessor patient = element("Patient");
        final IElementDefinitionAccessor name = element("Patient.name");
        final IElementDefinitionAccessor family = element("Patient.name.family");

        final IStructureDefinitionAccessor base =
                structureDefinition(BASE_URL, "BaseModel", List.of(patient, name), null);
        final IStructureDefinitionAccessor current = structureDefinition(CURRENT_URL, "TestModel",
                List.of(patient, name, family), List.of(family));
        final IStructureDefinitionAccessor humanName = structureDefinition(HUMAN_NAME_URL, "HumanName",
                List.of(element("HumanName"), element("HumanName.family")), null);

        final IFrameworkTypeLocator typeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        Mockito.when(typeLocator.determineModelTypes(name)).thenReturn(
                ImmutableList.<IMappedType>of(mappedType(null, null, "humanname", HUMAN_NAME_URI)));
        final IAccessorProvider accessorProvider = Mockito.mock(IAccessorProvider.class);
        Mockito.when(accessorProvider.provideStructureDefinitionAccessor(HUMAN_NAME_URI)).thenReturn(humanName);

        final IElementTree tree = builder(accessorProvider, typeLocator).buildElementTree(current, base);

        assertEquals(ElementBaseRelationship.CHANGED,
                tree.getRootNode().getChild("name").orElseThrow().getChild("family").orElseThrow()
                        .getBaseRelationship());
        Mockito.verify(accessorProvider).provideStructureDefinitionAccessor(HUMAN_NAME_URI);
    }

    @Test
    public void testNewChildIsAddedWhenProfileCannotBeResolved() throws Exception {
        final IElementDefinitionAccessor patient = element("Patient");
        final IElementDefinitionAccessor name = element("Patient.name");
        final IElementDefinitionAccessor family = element("Patient.name.family");

        final IStructureDefinitionAccessor base =
                structureDefinition(BASE_URL, "BaseModel", List.of(patient, name), null);
        final IStructureDefinitionAccessor current = structureDefinition(CURRENT_URL, "TestModel",
                List.of(patient, name, family), List.of(family));

        final IFrameworkTypeLocator typeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        Mockito.when(typeLocator.determineModelTypes(name))
                .thenReturn(ImmutableList.<IMappedType>of(mappedType("HumanName", HUMAN_NAME_URI, null, null)));
        final IAccessorProvider accessorProvider = Mockito.mock(IAccessorProvider.class);
        Mockito.when(accessorProvider.provideStructureDefinitionAccessor(HUMAN_NAME_URI))
                .thenThrow(new IllegalArgumentException("Could not resolve Structure Definition"));

        final IElementTree tree = builder(accessorProvider, typeLocator).buildElementTree(current, base);

        assertEquals(ElementBaseRelationship.ADDED,
                tree.getRootNode().getChild("name").orElseThrow().getChild("family").orElseThrow()
                        .getBaseRelationship());
    }

    @Test
    public void testNewChildIsAddedWhenTypeLocatorFails() throws Exception {
        final IElementDefinitionAccessor patient = element("Patient");
        final IElementDefinitionAccessor name = element("Patient.name");
        final IElementDefinitionAccessor family = element("Patient.name.family");

        final IStructureDefinitionAccessor base =
                structureDefinition(BASE_URL, "BaseModel", List.of(patient, name), null);
        final IStructureDefinitionAccessor current = structureDefinition(CURRENT_URL, "TestModel",
                List.of(patient, name, family), List.of(family));

        final IFrameworkTypeLocator typeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        Mockito.when(typeLocator.determineModelTypes(name))
                .thenThrow(new TypeLocatorException("unable to determine model types"));

        final IElementTree tree = builder(Mockito.mock(IAccessorProvider.class), typeLocator)
                .buildElementTree(current, base);

        assertEquals(ElementBaseRelationship.ADDED,
                tree.getRootNode().getChild("name").orElseThrow().getChild("family").orElseThrow()
                        .getBaseRelationship());
    }

    @Test
    public void testNewChildIsAddedWhenTypeCarriesNeitherProfileNorTypeCode() throws Exception {
        final IElementDefinitionAccessor patient = element("Patient");
        final IElementDefinitionAccessor name = element("Patient.name");
        final IElementDefinitionAccessor family = element("Patient.name.family");

        final IStructureDefinitionAccessor base =
                structureDefinition(BASE_URL, "BaseModel", List.of(patient, name), null);
        final IStructureDefinitionAccessor current = structureDefinition(CURRENT_URL, "TestModel",
                List.of(patient, name, family), List.of(family));

        final IFrameworkTypeLocator typeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        Mockito.when(typeLocator.determineModelTypes(name))
                .thenReturn(ImmutableList.<IMappedType>of(mappedType(null, null, null, null)));

        final IElementTree tree = builder(Mockito.mock(IAccessorProvider.class), typeLocator)
                .buildElementTree(current, base);

        assertEquals(ElementBaseRelationship.CHANGED,
                tree.getRootNode().getChild("name").orElseThrow().getChild("family").orElseThrow()
                        .getBaseRelationship());
    }

    // ---------------------------------------------------------------------------------------------
    // fallbacks for elements without a type
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testFallsBackToBaseDefinitionWhenElementTypeIsBlank() throws Exception {
        final IElementDefinitionAccessor resource = element("MyResource");
        final IElementDefinitionAccessor id = element("MyResource.id");

        final IStructureDefinitionAccessor base =
                structureDefinition(BASE_URL, "BaseModel", List.of(resource), null);
        final IStructureDefinitionAccessor current = structureDefinition(CURRENT_URL, "TestModel",
                List.of(resource, id), List.of(id));
        Mockito.when(current.getBaseDefinition()).thenReturn(Optional.of(DOMAIN_RESOURCE_URL));
        final IStructureDefinitionAccessor domainResource = structureDefinition(DOMAIN_RESOURCE_URL,
                "DomainResource", List.of(element("DomainResource"), element("DomainResource.id")), null);

        final IFrameworkTypeLocator typeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        Mockito.when(typeLocator.determineModelTypes(resource)).thenReturn(ImmutableList.<IMappedType>of());
        Mockito.when(typeLocator.makeAbsoluteStructureDefinitionReference(DOMAIN_RESOURCE_URL))
                .thenReturn(DOMAIN_RESOURCE_URI);

        final IAccessorProvider accessorProvider = Mockito.mock(IAccessorProvider.class);
        Mockito.when(accessorProvider.provideStructureDefinitionAccessor(DOMAIN_RESOURCE_URI))
                .thenReturn(domainResource);

        final IElementTree tree = builder(accessorProvider, typeLocator).buildElementTree(current, base);

        assertEquals(ElementBaseRelationship.CHANGED,
                tree.getRootNode().getChild("id").orElseThrow().getBaseRelationship());
        Mockito.verify(typeLocator).makeAbsoluteStructureDefinitionReference(DOMAIN_RESOURCE_URL);
    }

    @Test
    public void testFallsBackToOwnStructureWhenBaseDefinitionReferenceIsInvalid() throws Exception {
        final IElementDefinitionAccessor resource = element("MyResource");
        final IElementDefinitionAccessor id = element("MyResource.id");

        final IStructureDefinitionAccessor base =
                structureDefinition(BASE_URL, "BaseModel", List.of(resource), null);
        final IStructureDefinitionAccessor current = structureDefinition(CURRENT_URL, "TestModel",
                List.of(resource, id), List.of(id));
        Mockito.when(current.getBaseDefinition()).thenReturn(Optional.of(DOMAIN_RESOURCE_URL));

        final IFrameworkTypeLocator typeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        Mockito.when(typeLocator.determineModelTypes(resource)).thenReturn(ImmutableList.<IMappedType>of());
        Mockito.when(typeLocator.makeAbsoluteStructureDefinitionReference(DOMAIN_RESOURCE_URL))
                .thenThrow(new URISyntaxException(DOMAIN_RESOURCE_URL, "URI is not absolute"));

        final IElementTree tree = builder(Mockito.mock(IAccessorProvider.class), typeLocator)
                .buildElementTree(current, base);

        // the builder falls back to indexing its own snapshot, which contains "MyResource.id"
        assertEquals(ElementBaseRelationship.CHANGED,
                tree.getRootNode().getChild("id").orElseThrow().getBaseRelationship());
    }

    @Test
    public void testFallsBackToOwnStructureWhenNoTypeAndNoBaseDefinitionArePresent() throws Exception {
        final IElementDefinitionAccessor resource = element("MyResource");
        final IElementDefinitionAccessor id = element("MyResource.id");

        final IStructureDefinitionAccessor base =
                structureDefinition(BASE_URL, "BaseModel", List.of(resource), null);
        final IStructureDefinitionAccessor current = structureDefinition(CURRENT_URL, "TestModel",
                List.of(resource, id), List.of(id));

        final IFrameworkTypeLocator typeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        Mockito.when(typeLocator.determineModelTypes(resource)).thenReturn(ImmutableList.<IMappedType>of());

        final IElementTree tree = builder(Mockito.mock(IAccessorProvider.class), typeLocator)
                .buildElementTree(current, base);

        assertEquals(ElementBaseRelationship.CHANGED,
                tree.getRootNode().getChild("id").orElseThrow().getBaseRelationship());
        Mockito.verifyZeroInteractionsUnusedGuard();
    }
}
