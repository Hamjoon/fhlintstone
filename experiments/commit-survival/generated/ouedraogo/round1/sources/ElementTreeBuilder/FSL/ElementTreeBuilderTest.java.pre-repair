package de.fhlintstone.fhir.elements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Optional;

import org.junit.Before;
import org.junit.Test;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.TypeLocatorException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import org.mockito.Mockito;

/**
 * Tests for {@link ElementTreeBuilder}.
 */
public class ElementTreeBuilderTest {

    private static final String BASE_URL = "http://hl7.org/fhir/StructureDefinition/Patient";

    private IAccessorProvider accessorProvider;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private ElementTreeBuilder builder;

    @Before
    public void setUp() {
        this.accessorProvider = Mockito.mock(IAccessorProvider.class);
        this.frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        this.builder = new ElementTreeBuilder(this.accessorProvider, this.frameworkTypeLocator);
    }

    // ------------------------------------------------------------------------------------------------
    // Building a tree without a base structure
    // ------------------------------------------------------------------------------------------------

    @Test
    public void testBuildElementTreeWithoutBaseStructure() throws Exception {
        final IElementDefinitionAccessor patient = element("Patient");
        final IElementDefinitionAccessor name = element("Patient.name");
        final IElementDefinitionAccessor family = element("Patient.name.family");
        final IElementDefinitionAccessor use = element("Patient.name.family.use");
        final IElementDefinitionAccessor officialSlice = element("Patient.name:official");
        final IElementDefinitionAccessor usualSlice = element("Patient.name:usual");
        final IElementDefinitionAccessor gender = element("Patient.gender");

        final IStructureDefinitionAccessor structureDefinition = structure(
                "http://example.org/StructureDefinition/my-patient",
                "my-patient",
                List.of(patient, name, family, use, officialSlice, usualSlice, gender),
                null,
                Optional.empty());

        final IElementTree tree = this.builder.buildElementTree(structureDefinition);

        assertSame(structureDefinition, tree.getStructureDefinition());
        assertFalse(tree.getBaseStructureDefinition().isPresent());

        final IElementTreeNode rootNode = tree.getRootNode();
        assertNotNull(rootNode);
        assertEquals("Patient", rootNode.getId());
        assertEquals("Patient", rootNode.getLocalName());
        assertSame(tree, rootNode.getTree());
        assertFalse(rootNode.getParent().isPresent());
        assertSame(patient, rootNode.getSnapshotElement());
        assertFalse(rootNode.getDifferentialElement().isPresent());
        assertFalse(rootNode.getBaseElement().isPresent());
        assertEquals(ElementBaseRelationship.NO_BASE, rootNode.getBaseRelationship());
        assertFalse(rootNode.hasSlices());

        // two children: name and gender
        assertEquals(2, rootNode.getChildren().size());
        assertTrue(rootNode.getChild("name").isPresent());
        assertTrue(rootNode.getChild("gender").isPresent());
        assertFalse(rootNode.getChild("birthDate").isPresent());

        final IElementTreeNode nameNode = rootNode.getChild("name").orElseThrow();
        assertEquals("name", nameNode.getLocalName());
        assertSame(rootNode, nameNode.getParent().orElseThrow());
        assertEquals(ElementBaseRelationship.NO_BASE, nameNode.getBaseRelationship());
        assertTrue(nameNode.hasSlices());
        assertEquals(2, nameNode.getSlices().size());
        assertEquals(1, nameNode.getChildren().size());

        final Optional<IElementTreeNode> official = nameNode.getSlice("official");
        assertTrue(official.isPresent());
        assertEquals("official", official.orElseThrow().getSliceName().orElseThrow());
        assertEquals("name", official.orElseThrow().getLocalName());
        assertSame(nameNode, official.orElseThrow().getParent().orElseThrow());
        assertTrue(nameNode.getSlice("does-not-exist").isPresent() == false);

        final IElementTreeNode familyNode = nameNode.getChild("family").orElseThrow();
        assertEquals("family", familyNode.getLocalName());
        assertEquals(1, familyNode.getChildren().size());

        final IElementTreeNode useNode = familyNode.getChild("use").orElseThrow();
        assertEquals("use", useNode.getLocalName());
        assertFalse(useNode.hasChildren());
        assertFalse(useNode.hasSlices());

        // tree lookups
        assertTrue(tree.getNode("Patient.name.family.use").isPresent());
        assertSame(use, tree.getNode("Patient.name.family.use").orElseThrow().getSnapshotElement());
        assertFalse(tree.getNode("Patient.doesNotExist").isPresent());
        assertSame(nameNode, tree.getNode(name).orElseThrow());
    }

    @Test
    public void testBuildElementTreeWithoutBaseStructureWithSingleElement() throws Exception {
        final IElementDefinitionAccessor patient = element("Patient");
        final IStructureDefinitionAccessor structureDefinition = structure(
                "http://example.org/StructureDefinition/single",
                "single",
                List.of(patient),
                null,
                Optional.empty());

        final IElementTree tree = this.builder.buildElementTree(structureDefinition);

        final IElementTreeNode rootNode = tree.getRootNode();
        assertEquals("Patient", rootNode.getId());
        assertFalse(rootNode.hasChildren());
        assertEquals(ElementBaseRelationship.NO_BASE, rootNode.getBaseRelationship());
    }

    // ------------------------------------------------------------------------------------------------
    // Validation of input structures
    // ------------------------------------------------------------------------------------------------

    @Test
    public void testBuildElementTreeFailsWithoutSnapshot() {
        final IStructureDefinitionAccessor withUrl =
                structure("http://example.org/sd/x", "x", null, null, Optional.empty());
        try {
            this.builder.buildElementTree(withUrl);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertTrue(e.getMessage(), e.getMessage()
                    .contains("No snapshot is provided for StructureDefinition http://example.org/sd/x"));
        }

        final IStructureDefinitionAccessor withNameOnly =
                structure(null, "x", null, null, Optional.empty());
        try {
            this.builder.buildElementTree(withNameOnly);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("No snapshot is provided for StructureDefinition x"));
        }

        final IStructureDefinitionAccessor anonymous = structure(null, null, null, null, Optional.empty());
        try {
            this.builder.buildElementTree(anonymous);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("No snapshot is provided for StructureDefinition ???"));
        }
    }

    @Test
    public void testBuildElementTreeFailsWhenBaseStructureHasNoSnapshot() {
        final IElementDefinitionAccessor patient = element("Patient");
        final IStructureDefinitionAccessor current = structure(
                "http://example.org/sd/current", "current", List.of(patient), null, Optional.empty());
        final IStructureDefinitionAccessor base = structure(
                "http://example.org/sd/base", "base", null, null, Optional.empty());

        try {
            this.builder.buildElementTree(current, base);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertTrue(e.getMessage(), e.getMessage()
                    .contains("No snapshot is provided for base StructureDefinition http://example.org/sd/base"));
        }
    }

    @Test
    public void testBuildElementTreeFailsWhenDifferentialIsMissing() {
        final IElementDefinitionAccessor patient = element("Patient");
        final IStructureDefinitionAccessor current = structure(
                "http://example.org/sd/current", "current", List.of(patient), null, Optional.empty());
        final IStructureDefinitionAccessor base = structure(
                BASE_URL, "Patient", List.of(patient), null, Optional.empty());

        try {
            this.builder.buildElementTree(current, base);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertTrue(e.getMessage(), e.getMessage()
                    .contains("No differential is provided for StructureDefinition http://example.org/sd/current"));
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Broken element paths
    // ------------------------------------------------------------------------------------------------

    @Test
    public void testBuildElementTreeFailsOnCompletelyDifferentPath() throws Exception {
        final IElementDefinitionAccessor patient = element("Patient");
        final IElementDefinitionAccessor observationCode = element("Observation.code");
        final IStructureDefinitionAccessor structureDefinition = structure(
                "http://example.org/sd/broken", "broken",
                List.of(patient, observationCode), null, Optional.empty());

        try {
            this.builder.buildElementTree(structureDefinition);
            fail("Expected IllegalStateException");
        } catch (final IllegalStateException e) {
            assertTrue(e.getMessage(), e.getMessage()
                    .contains("Element with id Observation.code arrived at id Patient with completely different path"));
        }
    }

    @Test
    public void testBuildElementTreeFailsOnUnknownSeparator() throws Exception {
        final IElementDefinitionAccessor patient = element("Patient");
        final IElementDefinitionAccessor strange = element("PatientXYZ");
        final IStructureDefinitionAccessor structureDefinition = structure(
                "http://example.org/sd/strange", "strange",
                List.of(patient, strange), null, Optional.empty());

        try {
            this.builder.buildElementTree(structureDefinition);
            fail("Expected IllegalStateException");
        } catch (final IllegalStateException e) {
            assertTrue(e.getMessage(), e.getMessage().contains(
                    "Element with id PatientXYZ arrived at id Patient, but can not be identified as either slice or child (unknown separator)"));
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Base relationships using a base structure
    // ------------------------------------------------------------------------------------------------

    @Test
    public void testBuildElementTreeWithBaseStructureDetectsAddedElements() throws Exception {
        final IStructureDefinitionAccessor base = baseStructure(
                element("Patient"), element("Patient.name"),
                element("Patient.name.family"), element("Patient.gender"));

        final IElementDefinitionAccessor name = element("Patient.name");
        final IElementDefinitionAccessor given = element("Patient.name.given");
        final IStructureDefinitionAccessor current = structure(
                "http://example.org/sd/current", "current",
                List.of(element("Patient"), name, element("Patient.name.family"), given,
                        element("Patient.telecom")),
                List.of(name, given),
                Optional.empty());

        final IMappedType mappedType = Mockito.mock(IMappedType.class);
        Mockito.when(mappedType.getProfile()).thenReturn(Optional.of(BASE_URL));
        Mockito.when(mappedType.getProfileURI()).thenReturn(Optional.of(URI.create(BASE_URL)));
        stubModelTypes(List.of(mappedType));
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(URI.create(BASE_URL)))
                .thenReturn(base);

        final IElementTree tree = this.builder.buildElementTree(current, base);

        assertTrue(tree.getBaseStructureDefinition().isPresent());
        assertSame(base, tree.getBaseStructureDefinition().orElseThrow());

        final IElementTreeNode rootNode = tree.getRootNode();
        assertEquals(ElementBaseRelationship.UNCHANGED, rootNode.getBaseRelationship());
        assertFalse(rootNode.getDifferentialElement().isPresent());

        final IElementTreeNode nameNode = rootNode.getChild("name").orElseThrow();
        assertEquals(ElementBaseRelationship.CHANGED, nameNode.getBaseRelationship());
        assertSame(name, nameNode.getDifferentialElement().orElseThrow());

        final IElementTreeNode familyNode = nameNode.getChild("family").orElseThrow();
        assertEquals(ElementBaseRelationship.UNCHANGED, familyNode.getBaseRelationship());
        assertTrue(familyNode.getBaseElement().isPresent());
        assertFalse(familyNode.getDifferentialElement().isPresent());

        final IElementTreeNode givenNode = nameNode.getChild("given").orElseThrow();
        assertEquals(ElementBaseRelationship.ADDED, givenNode.getBaseRelationship());
        assertFalse(givenNode.getBaseElement().isPresent());
        assertSame(given, givenNode.getDifferentialElement().orElseThrow());

        final IElementTreeNode telecomNode = rootNode.getChild("telecom").orElseThrow();
        assertEquals(ElementBaseRelationship.ADDED, telecomNode.getBaseRelationship());
        assertFalse(telecomNode.getBaseElement().isPresent());
    }

    @Test
    public void testBuildElementTreeFallsBackToOwnStructureWhenTypesAreEmpty() throws Exception {
        final IStructureDefinitionAccessor base = baseStructure(
                element("Patient"), element("Patient.name"));

        final IElementDefinitionAccessor given = element("Patient.name.given");
        final IStructureDefinitionAccessor current = structure(
                "http://example.org/sd/current", "current",
                List.of(element("Patient"), element("Patient.name"), element("Patient.name.family"), given,
                        element("Patient.telecom")),
                List.of(given),
                Optional.empty());

        stubModelTypes(List.of());

        final IElementTree tree = this.builder.buildElementTree(current, base);

        final IElementTreeNode rootNode = tree.getRootNode();
        assertEquals(ElementBaseRelationship.UNCHANGED, rootNode.getBaseRelationship());

        final IElementTreeNode nameNode = rootNode.getChild("name").orElseThrow();
        assertEquals(ElementBaseRelationship.UNCHANGED, nameNode.getBaseRelationship());

        final IElementTreeNode familyNode = nameNode.getChild("family").orElseThrow();
        assertEquals(ElementBaseRelationship.UNCHANGED, familyNode.getBaseRelationship());

        final IElementTreeNode givenNode = nameNode.getChild("given").orElseThrow();
        assertEquals(ElementBaseRelationship.CHANGED, givenNode.getBaseRelationship());

        final IElementTreeNode telecomNode = rootNode.getChild("telecom").orElseThrow();
        assertEquals(ElementBaseRelationship.UNCHANGED, telecomNode.getBaseRelationship());
    }

    @Test
    public void testBuildElementTreeAddsElementWhenTypesCannotBeDetermined() throws Exception {
        final IStructureDefinitionAccessor base = baseStructure(
                element("Patient"), element("Patient.name"));

        final IElementDefinitionAccessor given = element("Patient.name.given");
        final IStructureDefinitionAccessor current = structure(
                "http://example.org/sd/current", "current",
                List.of(element("Patient"), element("Patient.name"), given),
                List.of(given),
                Optional.empty());

        Mockito.when(this.frameworkTypeLocator.determineModelTypes(Mockito.any(IElementDefinitionAccessor.class)))
                .thenThrow(new TypeLocatorException("cannot determine types"));

        final IElementTree tree = this.builder.buildElementTree(current, base);

        final IElementTreeNode nameNode = tree.getRootNode().getChild("name").orElseThrow();
        final IElementTreeNode givenNode = nameNode.getChild("given").orElseThrow();
        assertEquals(ElementBaseRelationship.ADDED, givenNode.getBaseRelationship());
    }

    @Test
    public void testBuildElementTreeUsesBaseDefinitionForUntypedElements() throws Exception {
        final URI absoluteUri = URI.create(BASE_URL);
        final IStructureDefinitionAccessor base = baseStructure(
                element("Patient"), element("Patient.name"), element("Patient.name.family"));

        final IElementDefinitionAccessor given = element("Patient.name.given");
        final IStructureDefinitionAccessor current = structure(
                "http://example.org/sd/current", "current",
                List.of(element("Patient"), element("Patient.name"), given),
                List.of(given),
                Optional.of("Patient"));

        stubModelTypes(List.of());
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("Patient"))
                .thenReturn(absoluteUri);
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(absoluteUri)).thenReturn(base);

        final IElementTree tree = this.builder.buildElementTree(current, base);

        final IElementTreeNode nameNode = tree.getRootNode().getChild("name").orElseThrow();
        final IElementTreeNode givenNode = nameNode.getChild("given").orElseThrow();
        assertEquals(ElementBaseRelationship.ADDED, givenNode.getBaseRelationship());
    }

    @Test
    public void testBuildElementTreeFallsBackToOwnStructureWhenBaseDefinitionIsUnresolvable() throws Exception {
        final IStructureDefinitionAccessor base = baseStructure(
                element("Patient"), element("Patient.name"));

        final IElementDefinitionAccessor given = element("Patient.name.given");
        final IStructureDefinitionAccessor current = structure(
                "http://example.org/sd/current", "current",
                List.of(element("Patient"), element("Patient.name"), given),
                List.of(given),
                Optional.of("urn:broken-reference"));

        stubModelTypes(List.of());
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("urn:broken-reference"))
                .thenThrow(new URISyntaxException("broken", "test"));

        final IElementTree tree = this.builder.buildElementTree(current, base);

        final IElementTreeNode nameNode = tree.getRootNode().getChild("name").orElseThrow();
        final IElementTreeNode givenNode = nameNode.getChild("given").orElseThrow();
        assertEquals(ElementBaseRelationship.CHANGED, givenNode.getBaseRelationship());
    }

    @Test
    public void testBuildElementTreeLoadsStructureDefinitionForTypeCode() throws Exception {
        final URI typeUri = URI.create(BASE_URL);
        final IStructureDefinitionAccessor base = baseStructure(
                element("Patient"), element("Patient.name"));

        final IElementDefinitionAccessor given = element("Patient.name.given");
        final IStructureDefinitionAccessor current = structure(
                "http://example.org/sd/current", "current",
                List.of(element("Patient"), element("Patient.name"), given),
                List.of(given),
                Optional.empty());

        final IMappedType mappedType = Mockito.mock(IMappedType.class);
        Mockito.when(mappedType.getProfile()).thenReturn(Optional.empty());
        Mockito.when(mappedType.getTypeCode()).thenReturn(Optional.of("Patient"));
        Mockito.when(mappedType.getTypeCodeURI()).thenReturn(Optional.of(typeUri));
        stubModelTypes(List.of(mappedType));
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(typeUri)).thenReturn(base);

        final IElementTree tree = this.builder.buildElementTree(current, base);

        final IElementTreeNode nameNode = tree.getRootNode().getChild("name").orElseThrow();
        assertEquals(ElementBaseRelationship.ADDED, nameNode.getChild("given").orElseThrow()
                .getBaseRelationship());
    }

    @Test
    public void testBuildElementTreeSkipsInvalidTypes() throws Exception {
        final URI profileUri = URI.create(BASE_URL);
        final IStructureDefinitionAccessor base = baseStructure(
                element("Patient"), element("Patient.name"));

        final IElementDefinitionAccessor given = element("Patient.name.given");
        final IStructureDefinitionAccessor current = structure(
                "http://example.org/sd/current", "current",
                List.of(element("Patient"), element("Patient.name"), given),
                List.of(given),
                Optional.empty());

        // a type whose profile cannot be resolved to a Structure Definition ...
        final IMappedType brokenType = Mockito.mock(IMappedType.class);
        Mockito.when(brokenType.getProfile()).thenReturn(Optional.of("broken-profile"));
        Mockito.when(brokenType.getProfileURI()).thenReturn(Optional.of(profileUri));
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(profileUri))
                .thenThrow(new IllegalArgumentException("unknown resource"));

        // ... and a type which contains neither profile nor type code
        final IMappedType emptyType = Mockito.mock(IMappedType.class);
        Mockito.when(emptyType.getProfile()).thenReturn(Optional.empty());
        Mockito.when(emptyType.getTypeCode()).thenReturn(Optional.empty());

        stubModelTypes(List.of(brokenType, emptyType));

        final IElementTree tree = this.builder.buildElementTree(current, base);

        final IElementTreeNode nameNode = tree.getRootNode().getChild("name").orElseThrow();
        assertEquals(ElementBaseRelationship.ADDED, nameNode.getChild("given").orElseThrow()
                .getBaseRelationship());
    }

    @Test
    public void testBuildElementTreeWithBaseStructureHandlesSlicesAsAdded() throws Exception {
        final IStructureDefinitionAccessor base = baseStructure(
                element("Patient"), element("Patient.name"), element("Patient.name.family"));

        final IElementDefinitionAccessor officialSlice = element("Patient.name:official");
        final IStructureDefinitionAccessor current = structure(
                "http://example.org/sd/current", "current",
                List.of(element("Patient"), element("Patient.name"), officialSlice),
                List.of(officialSlice),
                Optional.empty());

        stubModelTypes(List.of());

        final IElementTree tree = this.builder.buildElementTree(current, base);

        final IElementTreeNode nameNode = tree.getRootNode().getChild("name").orElseThrow();
        assertTrue(nameNode.hasSlices());
        final Optional<IElementTreeNode> slice = nameNode.getSlice("official");
        assertTrue(slice.isPresent());
        assertEquals(ElementBaseRelationship.ADDED, slice.orElseThrow().getBaseRelationship());
        assertSame(officialSlice, slice.orElseThrow().getSnapshotElement());
        assertTrue(slice.orElseThrow().getDifferentialElement().isPresent());
        assertFalse(slice.orElseThrow().getBaseElement().isPresent());
    }

    // ------------------------------------------------------------------------------------------------
    // Auxiliary methods
    // ------------------------------------------------------------------------------------------------

    private void stubModelTypes(final List<IMappedType> types) throws TypeLocatorException {
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(Mockito.any(IElementDefinitionAccessor.class)))
                .thenReturn(ImmutableList.copyOf(types));
    }

    private static IElementDefinitionAccessor element(final String id) {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.of(id));
        return element;
    }

    private static IStructureDefinitionSnapshotComponentAccessor snapshotOf(
            final List<IElementDefinitionAccessor> elements) {
        final IStructureDefinitionSnapshotComponentAccessor snapshot =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        Mockito.when(snapshot.getElement()).thenReturn(ImmutableList.copyOf(elements));
        return snapshot;
    }

    private static IStructureDefinitionDifferentialComponentAccessor differentialOf(
            final List<IElementDefinitionAccessor> elements) {
        final IStructureDefinitionDifferentialComponentAccessor differential =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
        Mockito.when(differential.getElement()).thenReturn(ImmutableList.copyOf(elements));
        return differential;
    }

    private static IStructureDefinitionAccessor structure(
            final String url,
            final String name,
            final List<IElementDefinitionAccessor> snapshotElements,
            final List<IElementDefinitionAccessor> differentialElements,
            final Optional<String> baseDefinition) {
        final IStructureDefinitionAccessor structureDefinition =
                Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(structureDefinition.getUrl()).thenReturn(Optional.ofNullable(url));
        Mockito.when(structureDefinition.getName()).thenReturn(Optional.ofNullable(name));
        Mockito.when(structureDefinition.getBaseDefinition()).thenReturn(baseDefinition);

        if (snapshotElements == null) {
            Mockito.when(structureDefinition.getSnapshot()).thenReturn(Optional.empty());
        } else {
            Mockito.when(structureDefinition.getSnapshot())
                    .thenReturn(Optional.of(snapshotOf(snapshotElements)));
        }

        if (differentialElements == null) {
            Mockito.when(structureDefinition.getDifferential()).thenReturn(Optional.empty());
        } else {
            Mockito.when(structureDefinition.getDifferential())
                    .thenReturn(Optional.of(differentialOf(differentialElements)));
        }

        return structureDefinition;
    }

    private static IStructureDefinitionAccessor baseStructure(
            final IElementDefinitionAccessor... elements) {
        return structure(BASE_URL, "Patient", List.of(elements), null, Optional.empty());
    }
}
