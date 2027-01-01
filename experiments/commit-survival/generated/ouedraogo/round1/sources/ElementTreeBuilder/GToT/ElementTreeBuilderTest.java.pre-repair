
/*
 * Comprehensive JUnit 4 test suite for ElementTreeBuilder.
 *
 * Covers:
 *   - the DI constructor (wiring of the collaborators)
 *   - buildElementTree(IStructureDefinitionAccessor)                     (no base tree)
 *   - buildElementTree(IStructureDefinitionAccessor, IStructureDefinitionAccessor) (with base tree)
 *   - slicing support
 *   - all validation errors thrown by validateStructures()
 *   - all structural errors thrown by determineInsertionPoint()
 *   - the type-resolution / base-relationship fallback paths
 */
package de.fhlintstone.fhir.elements;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.UnresolvableURIException;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.TypeLocatorException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementTreeBuilderTest {

    private static final String BASE_URL = "http://hl7.org/fhir/StructureDefinition/Patient";
    private static final String DERIVED_URL = "http://example.org/StructureDefinition/patient-us-core";
    private static final String BACKBONE_URL = "http://hl7.org/fhir/StructureDefinition/BackboneElement";

    private IAccessorProvider accessorProvider;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private ElementTreeBuilder builder;

    @Before
    public void setUp() {
        this.accessorProvider = Mockito.mock(IAccessorProvider.class);
        this.frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        this.builder = new ElementTreeBuilder(this.accessorProvider, this.frameworkTypeLocator);
    }

    // -----------------------------------------------------------------------------------------
    // helpers
    // -----------------------------------------------------------------------------------------

    private static IElementDefinitionAccessor element(final String id) {
        final var element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.of(id));
        return element;
    }

    private static IElementDefinitionAccessor elementWithoutId() {
        final var element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.empty());
        return element;
    }

    private static IStructureDefinitionSnapshotComponentAccessor snapshot(
            final IElementDefinitionAccessor... elements) {
        final var snapshot = Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        Mockito.doReturn(ImmutableList.copyOf(elements)).when(snapshot).getElement();
        return snapshot;
    }

    private static IStructureDefinitionDifferentialComponentAccessor differential(
            final IElementDefinitionAccessor... elements) {
        final var differential = Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
        Mockito.doReturn(ImmutableList.copyOf(elements)).when(differential).getElement();
        return differential;
    }

    private static IStructureDefinitionAccessor structureDefinition(final String url) {
        final var sd = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(sd.getUrl()).thenReturn(Optional.ofNullable(url));
        Mockito.when(sd.getName()).thenReturn(Optional.ofNullable(url));
        Mockito.when(sd.getSnapshot()).thenReturn(Optional.empty());
        Mockito.when(sd.getDifferential()).thenReturn(Optional.empty());
        Mockito.when(sd.getBaseDefinition()).thenReturn(Optional.empty());
        return sd;
    }

    private static IMappedType mappedType(
            final Optional<String> profile,
            final Optional<URI> profileURI,
            final Optional<String> typeCode,
            final Optional<URI> typeCodeURI) {
        final var type = Mockito.mock(IMappedType.class);
        Mockito.when(type.getProfile()).thenReturn(profile);
        Mockito.when(type.getProfileURI()).thenReturn(profileURI);
        Mockito.when(type.getTypeCode()).thenReturn(typeCode);
        Mockito.when(type.getTypeCodeURI()).thenReturn(typeCodeURI);
        return type;
    }

    // -----------------------------------------------------------------------------------------
    // (1) constructor / dependency injection
    // -----------------------------------------------------------------------------------------

    @Test
    public void testConstructorUsesTheInjectedCollaborators() throws Exception {
        final var provider = Mockito.mock(IAccessorProvider.class);
        final var locator = Mockito.mock(IFrameworkTypeLocator.class);
        final ElementTreeBuilder localBuilder = new ElementTreeBuilder(provider, locator);
        assertNotNull(localBuilder);

        final var baseSd = structureDefinition(BASE_URL);
        Mockito.when(baseSd.getSnapshot()).thenReturn(Optional.of(snapshot(element("Patient"))));

        final var sd = structureDefinition(DERIVED_URL);
        Mockito.when(sd.getSnapshot()).thenReturn(
                Optional.of(snapshot(element("Patient"), element("Patient.name"))));
        Mockito.when(sd.getDifferential()).thenReturn(Optional.of(differential(element("Patient.name"))));
        Mockito.when(sd.getBaseDefinition()).thenReturn(Optional.of(BASE_URL));
        Mockito.when(locator.determineModelTypes(Mockito.any(IElementDefinitionAccessor.class)))
                .thenReturn(ImmutableList.<IMappedType>of());

        localBuilder.buildElementTree(sd, baseSd);

        // proves that the very instances handed to the constructor are the ones being used
        Mockito.verify(locator).determineModelTypes(Mockito.any(IElementDefinitionAccessor.class));
    }

    // -----------------------------------------------------------------------------------------
    // (2) buildElementTree(structureDefinition) - no base structure
    // -----------------------------------------------------------------------------------------

    @Test
    public void testBuildElementTreeWithoutBaseStructure() {
        final var patient = element("Patient");
        final var name = element("Patient.name");
        final var family = element("Patient.name.family");
        final var gender = element("Patient.gender");

        final var sd = structureDefinition(DERIVED_URL);
        Mockito.when(sd.getSnapshot())
                .thenReturn(Optional.of(snapshot(patient, name, family, gender)));

        final IElementTree tree = this.builder.buildElementTree(sd);

        assertNotNull(tree);
        assertSame(sd, tree.getStructureDefinition());
        assertFalse("no base structure expected", tree.getBaseStructureDefinition().isPresent());

        final IElementTreeNode root = tree.getRootNode();
        assertNotNull(root);
        assertEquals("Patient", root.getId());
        assertEquals("Patient", root.getLocalName());
        assertFalse(root.getParent().isPresent());
        assertFalse(root.hasSlices());
        assertFalse(root.getSliceName().isPresent());
        assertFalse(root.getDifferentialElement().isPresent());
        assertFalse(root.getBaseElement().isPresent());
        assertSame(patient, root.getSnapshotElement());
        assertEquals(ElementBaseRelationship.NO_BASE, root.getBaseRelationship());

        assertTrue(root.hasChildren());
        assertThat(root.getChildren().size(), Matchers.equalTo(2));

        final IElementTreeNode nameNode = root.getChild("name").get();
        assertEquals("Patient.name", nameNode.getId());
        assertEquals("name", nameNode.getLocalName());
        assertEquals(1, nameNode.getChildren().size());
        assertEquals(ElementBaseRelationship.NO_BASE, nameNode.getBaseRelationship());

        final IElementTreeNode familyNode = nameNode.getChild("family").get();
        assertEquals("Patient.name.family", familyNode.getId());
        assertFalse(familyNode.hasChildren());

        final IElementTreeNode genderNode = root.getChild("gender").get();
        assertEquals("Patient.gender", genderNode.getId());

        // all four snapshot elements must be reachable through the tree
        int visited = 0;
        for (final IElementTreeNode ignored : tree) {
            visited++;
        }
        assertThat(visited, Matchers.equalTo(4));

        // without a base tree no type resolution is needed at all
        Mockito.verifyNoMoreInteractions(this.frameworkTypeLocator, this.accessorProvider);
    }

    // -----------------------------------------------------------------------------------------
    // (3) buildElementTree(structureDefinition, baseStructure) - with base structure
    // -----------------------------------------------------------------------------------------

    @Test
    public void testBuildElementTreeWithBaseStructureDeterminesBaseRelationships() throws Exception {
        final URI baseUri = URI.create(BASE_URL);

        final var basePatient = element("Patient");
        final var baseName = element("Patient.name");
        final var baseFamily = element("Patient.name.family");
        final var baseGender = element("Patient.gender");
        final var baseSd = structureDefinition(BASE_URL);
        Mockito.when(baseSd.getSnapshot())
                .thenReturn(Optional.of(snapshot(basePatient, baseName, baseFamily, baseGender)));

        final var patient = element("Patient");
        final var name = element("Patient.name");
        final var family = element("Patient.name.family");
        final var gender = element("Patient.gender");
        final var telecom = element("Patient.telecom");
        final var sd = structureDefinition(DERIVED_URL);
        Mockito.when(sd.getSnapshot())
                .thenReturn(Optional.of(snapshot(patient, name, family, gender, telecom)));
        Mockito.when(sd.getDifferential()).thenReturn(Optional.of(differential(gender)));
        Mockito.when(sd.getBaseDefinition()).thenReturn(Optional.of(BASE_URL));

        Mockito.when(this.frameworkTypeLocator.determineModelTypes(patient))
                .thenReturn(ImmutableList.<IMappedType>of());
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(BASE_URL))
                .thenReturn(baseUri);
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(baseUri))
                .thenReturn(baseSd);

        final IElementTree tree = this.builder.buildElementTree(sd, baseSd);

        assertTrue(tree.getBaseStructureDefinition().isPresent());
        assertSame(baseSd, tree.getBaseStructureDefinition().get());

        final IElementTreeNode root = tree.getRootNode();
        assertEquals(ElementBaseRelationship.UNCHANGED, root.getBaseRelationship());
        assertTrue(root.getBaseElement().isPresent());
        assertSame(basePatient, root.getBaseElement().get());
        assertFalse(root.getDifferentialElement().isPresent());

        final IElementTreeNode nameNode = root.getChild("name").get();
        assertEquals(ElementBaseRelationship.UNCHANGED, nameNode.getBaseRelationship());
        assertSame(baseName, nameNode.getBaseElement().get());

        final IElementTreeNode familyNode = nameNode.getChild("family").get();
        assertEquals(ElementBaseRelationship.UNCHANGED, familyNode.getBaseRelationship());

        final IElementTreeNode genderNode = root.getChild("gender").get();
        assertEquals(ElementBaseRelationship.CHANGED, genderNode.getBaseRelationship());
        assertTrue(genderNode.getDifferentialElement().isPresent());
        assertSame(gender, genderNode.getDifferentialElement().get());

        final IElementTreeNode telecomNode = root.getChild("telecom").get();
        assertEquals(ElementBaseRelationship.ADDED, telecomNode.getBaseRelationship());
        assertFalse(telecomNode.getBaseElement().isPresent());
        assertFalse(telecomNode.getDifferentialElement().isPresent());

        assertThat(root.getChildren().size(), Matchers.equalTo(3));
    }

    // -----------------------------------------------------------------------------------------
    // (4) slicing
    // -----------------------------------------------------------------------------------------

    @Test
    public void testBuildElementTreeCreatesSliceNodes() {
        final var patient = element("Patient");
        final var name = element("Patient.name");
        final var official = element("Patient.name:official");
        final var officialFamily = element("Patient.name:official.family");

        final var sd = structureDefinition(DERIVED_URL);
        Mockito.when(sd.getSnapshot())
                .thenReturn(Optional.of(snapshot(patient, name, official, officialFamily)));

        final IElementTree tree = this.builder.buildElementTree(sd);
        final IElementTreeNode root = tree.getRootNode();

        assertFalse(root.hasSlices());

        final IElementTreeNode nameNode = root.getChild("name").get();
        assertTrue(nameNode.hasSlices());
        assertThat(nameNode.getSlices().size(), Matchers.equalTo(1));

        final IElementTreeNode officialNode = nameNode.getSlice("official").get();
        assertEquals("Patient.name:official", officialNode.getId());
        assertEquals("name", officialNode.getLocalName());
        assertTrue(officialNode.getSliceName().isPresent());
        assertEquals("official", officialNode.getSliceName().get());
        assertEquals(ElementBaseRelationship.NO_BASE, officialNode.getBaseRelationship());

        assertTrue(officialNode.hasChildren());
        final IElementTreeNode familyNode = officialNode.getChild("family").get();
        assertEquals("Patient.name:official.family", familyNode.getId());
        assertEquals("family", familyNode.getLocalName());
        assertFalse(familyNode.getSliceName().isPresent());

        int visited = 0;
        for (final IElementTreeNode ignored : tree) {
            visited++;
        }
        assertThat(visited, Matchers.equalTo(4));
    }

    // -----------------------------------------------------------------------------------------
    // (5) validation errors (validateStructures)
    // -----------------------------------------------------------------------------------------

    @Test
    public void testBuildElementTreeRequiresSnapshotOfCurrentStructure() {
        final var sd = structureDefinition(DERIVED_URL); // no snapshot

        try {
            this.builder.buildElementTree(sd);
            fail("Expected an IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertEquals("No snapshot is provided for StructureDefinition " + DERIVED_URL, e.getMessage());
        }
    }

    @Test
    public void testBuildElementTreeFallsBackToQuestionMarksWithoutUrlOrName() {
        final var sd = structureDefinition(null);
        Mockito.when(sd.getUrl()).thenReturn(Optional.empty());
        Mockito.when(sd.getName()).thenReturn(Optional.empty());

        try {
            this.builder.buildElementTree(sd);
            fail("Expected an IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertEquals("No snapshot is provided for StructureDefinition ???", e.getMessage());
        }
    }

    @Test
    public void testBuildElementTreeRequiresSnapshotOfBaseStructure() {
        final var sd = structureDefinition(DERIVED_URL);
        Mockito.when(sd.getSnapshot()).thenReturn(Optional.of(snapshot(element("Patient"))));

        final var baseSd = structureDefinition(BASE_URL); // no snapshot

        try {
            this.builder.buildElementTree(sd, baseSd);
            fail("Expected an IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertEquals(
                    "No snapshot is provided for base StructureDefinition " + BASE_URL, e.getMessage());
        }
    }

    @Test
    public void testBuildElementTreeRequiresDifferentialWhenBaseStructureIsGiven() {
        final var sd = structureDefinition(DERIVED_URL);
        Mockito.when(sd.getSnapshot()).thenReturn(Optional.of(snapshot(element("Patient"))));

        final var baseSd = structureDefinition(BASE_URL);
        Mockito.when(baseSd.getSnapshot()).thenReturn(Optional.of(snapshot(element("Patient"))));

        try {
            this.builder.buildElementTree(sd, baseSd);
            fail("Expected an IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertEquals(
                    "No differential is provided for StructureDefinition " + DERIVED_URL, e.getMessage());
        }
    }

    // -----------------------------------------------------------------------------------------
    // (6) structural errors (determineInsertionPoint)
    // -----------------------------------------------------------------------------------------

    @Test
    public void testBuildElementTreeRejectsCompletelyDifferentPath() {
        final var sd = structureDefinition(DERIVED_URL);
        Mockito.when(sd.getSnapshot())
                .thenReturn(Optional.of(snapshot(element("Patient"), element("Organization.addr"))));

        try {
            this.builder.buildElementTree(sd);
            fail("Expected an IllegalStateException");
        } catch (final IllegalStateException e) {
            assertEquals(
                    "Element with id Organization.addr arrived at id Patient with completely different path"
                            + " - don't know how to handle this.",
                    e.getMessage());
        }
    }

    @Test
    public void testBuildElementTreeRejectsUnknownSeparator() {
        final var sd = structureDefinition(DERIVED_URL);
        Mockito.when(sd.getSnapshot())
                .thenReturn(Optional.of(snapshot(element("Patient"), element("PatientXYZ"))));

        try {
            this.builder.buildElementTree(sd);
            fail("Expected an IllegalStateException");
        } catch (final IllegalStateException e) {
            assertEquals(
                    "Element with id PatientXYZ arrived at id Patient, but can not be identified as either"
                            + " slice or child (unknown separator)",
                    e.getMessage());
        }
    }

    @Test(expected = NoSuchElementException.class)
    public void testBuildElementTreeRequiresElementIds() {
        final var sd = structureDefinition(DERIVED_URL);
        Mockito.when(sd.getSnapshot()).thenReturn(Optional.of(snapshot(elementWithoutId())));

        this.builder.buildElementTree(sd);
    }

    // -----------------------------------------------------------------------------------------
    // (7) type resolution / base relationship fallbacks
    // -----------------------------------------------------------------------------------------

    @Test
    public void testNewChildIsAddedWhenTypeLocatorFails() throws Exception {
        final var baseSd = structureDefinition(BASE_URL);
        Mockito.when(baseSd.getSnapshot())
                .thenReturn(Optional.of(snapshot(element("Patient"), element("Patient.gender"))));

        final var patient = element("Patient");
        final var name = element("Patient.name");
        final var sd = structureDefinition(DERIVED_URL);
        Mockito.when(sd.getSnapshot()).thenReturn(Optional.of(snapshot(patient, name)));
        Mockito.when(sd.getDifferential()).thenReturn(Optional.of(differential(name)));
        Mockito.when(sd.getBaseDefinition()).thenReturn(Optional.of(BASE_URL));

        Mockito.when(this.frameworkTypeLocator.determineModelTypes(patient))
                .thenThrow(new TypeLocatorException("unable to determine types"));

        final IElementTree tree = this.builder.buildElementTree(sd, baseSd);
        final IElementTreeNode root = tree.getRootNode();

        assertEquals(ElementBaseRelationship.UNCHANGED, root.getBaseRelationship());
        assertEquals(ElementBaseRelationship.ADDED, root.getChild("name").get().getBaseRelationship());

        // the failure aborts the type lookup before the base definition is ever resolved
        Mockito.verify(this.frameworkTypeLocator, Mockito.never())
                .makeAbsoluteStructureDefinitionReference(Mockito.anyString());
    }

    @Test
    public void testNewChildIsAddedWhenProfileStructureDefinitionCannotBeLoaded() throws Exception {
        final URI profileUri = URI.create("http://example.org/StructureDefinition/human-name");

        final var baseSd = structureDefinition(BASE_URL);
        Mockito.when(baseSd.getSnapshot()).thenReturn(Optional.of(snapshot(element("Patient"))));

        final var patient = element("Patient");
        final var name = element("Patient.name");
        final var sd = structureDefinition(DERIVED_URL);
        Mockito.when(sd.getSnapshot()).thenReturn(Optional.of(snapshot(patient, name)));
        Mockito.when(sd.getDifferential()).thenReturn(Optional.of(differential(name)));
        Mockito.when(sd.getBaseDefinition()).thenReturn(Optional.of(BASE_URL));

        final var type = mappedType(
                Optional.of("http://example.org/StructureDefinition/human-name"),
                Optional.of(profileUri),
                Optional.empty(),
                Optional.empty());
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(patient))
                .thenReturn(ImmutableList.of(type));
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(profileUri))
                .thenThrow(new IllegalArgumentException("cannot resolve profile"));

        final IElementTree tree = this.builder.buildElementTree(sd, baseSd);

        assertEquals(ElementBaseRelationship.UNCHANGED, tree.getRootNode().getBaseRelationship());
        assertEquals(ElementBaseRelationship.ADDED,
                tree.getRootNode().getChild("name").get().getBaseRelationship());
    }

    @Test
    public void testNewChildIsAddedWhenTypeContainsNeitherProfileNorTypeCode() throws Exception {
        final var baseSd = structureDefinition(BASE_URL);
        Mockito.when(baseSd.getSnapshot()).thenReturn(Optional.of(snapshot(element("Patient"))));

        final var patient = element("Patient");
        final var name = element("Patient.name");
        final var sd = structureDefinition(DERIVED_URL);
        Mockito.when(sd.getSnapshot()).thenReturn(Optional.of(snapshot(patient, name)));
        Mockito.when(sd.getDifferential()).thenReturn(Optional.of(differential(name)));
        Mockito.when(sd.getBaseDefinition()).thenReturn(Optional.of(BASE_URL));

        Mockito.when(this.frameworkTypeLocator.determineModelTypes(patient)).thenReturn(
                ImmutableList.of(mappedType(Optional.empty(), Optional.empty(),
                        Optional.empty(), Optional.empty())));

        final IElementTree tree = this.builder.buildElementTree(sd, baseSd);

        assertEquals(ElementBaseRelationship.ADDED,
                tree.getRootNode().getChild("name").get().getBaseRelationship());
        // the useless type must not trigger any structure definition lookup
        Mockito.verifyNoMoreInteractions(this.accessorProvider);
    }

    @Test
    public void testChangedElementIsDetectedThroughResolvedTypeStructure() throws Exception {
        final URI backboneUri = URI.create(BACKBONE_URL);
        final var backboneSd = structureDefinition(BACKBONE_URL);
        Mockito.when(backboneSd.getSnapshot()).thenReturn(
                Optional.of(snapshot(element("BackboneElement"), element("BackboneElement.value"))));

        final var baseSd = structureDefinition(BASE_URL);
        Mockito.when(baseSd.getSnapshot()).thenReturn(Optional.of(snapshot(element("Patient"))));

        final var patient = element("Patient");
        final var value = element("Patient.value");
        final var sd = structureDefinition(DERIVED_URL);
        Mockito.when(sd.getSnapshot()).thenReturn(Optional.of(snapshot(patient, value)));
        Mockito.when(sd.getDifferential()).thenReturn(Optional.of(differential(value)));
        Mockito.when(sd.getBaseDefinition()).thenReturn(Optional.of(BASE_URL));

        Mockito.when(this.frameworkTypeLocator.determineModelTypes(patient)).thenReturn(
                ImmutableList.of(mappedType(Optional.empty(), Optional.empty(),
                        Optional.of("BackboneElement"), Optional.of(backboneUri))));
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(backboneUri))
                .thenReturn(backboneSd);

        final IElementTree tree = this.builder.buildElementTree(sd, baseSd);

        assertEquals(ElementBaseRelationship.UNCHANGED, tree.getRootNode().getBaseRelationship());
        assertEquals(ElementBaseRelationship.CHANGED,
                tree.getRootNode().getChild("value").get().getBaseRelationship());
    }

    @Test
    public void testFallsBackToOwnStructureWhenBaseDefinitionUriIsMalformed() throws Exception {
        final var baseSd = structureDefinition(BASE_URL);
        Mockito.when(baseSd.getSnapshot()).thenReturn(
                Optional.of(snapshot(element("Patient"), element("Patient.name"))));

        final var patient = element("Patient");
        final var name = element("Patient.name");
        final var family = element("Patient.name.family");
        final var sd = structureDefinition(DERIVED_URL);
        Mockito.when(sd.getSnapshot())
                .thenReturn(Optional.of(snapshot(patient, name, family)));
        Mockito.when(sd.getDifferential()).thenReturn(Optional.of(differential(family)));
        Mockito.when(sd.getBaseDefinition()).thenReturn(Optional.of("urn:not a valid uri"));

        Mockito.when(this.frameworkTypeLocator.determineModelTypes(patient))
                .thenReturn(ImmutableList.<IMappedType>of());
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(name))
                .thenReturn(ImmutableList.<IMappedType>of());
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference("urn:not a valid uri"))
                .thenThrow(new URISyntaxException("urn:not a valid uri", "Illegal character in scheme"));

        final IElementTree tree = this.builder.buildElementTree(sd, baseSd);
        final IElementTreeNode root = tree.getRootNode();

        assertEquals(ElementBaseRelationship.UNCHANGED, root.getBaseRelationship());
        assertEquals(ElementBaseRelationship.UNCHANGED, root.getChild("name").get().getBaseRelationship());
        // falls back to the structure itself, whose snapshot contains Patient.name.family (in differential)
        assertEquals(ElementBaseRelationship.CHANGED,
                root.getChild("name").get().getChild("family").get().getBaseRelationship());

        Mockito.verify(this.accessorProvider, Mockito.never())
                .provideStructureDefinitionAccessor(Mockito.any(URI.class));
    }

    @Test
    public void testFallsBackToOwnStructureWhenBaseDefinitionIsUnresolvable() throws Exception {
        final URI baseUri = URI.create(BASE_URL);

        final var baseSd = structureDefinition(BASE_URL);
        Mockito.when(baseSd.getSnapshot()).thenReturn(
                Optional.of(snapshot(element("Patient"), element("Patient.name"))));

        final var patient = element("Patient");
        final var name = element("Patient.name");
        final var family = element("Patient.name.family");
        final var sd = structureDefinition(DERIVED_URL);
        Mockito.when(sd.getSnapshot())
                .thenReturn(Optional.of(snapshot(patient, name, family)));
        Mockito.when(sd.getDifferential()).thenReturn(Optional.of(differential(family)));
        Mockito.when(sd.getBaseDefinition()).thenReturn(Optional.of(BASE_URL));

        Mockito.when(this.frameworkTypeLocator.determineModelTypes(patient))
                .thenReturn(ImmutableList.<IMappedType>of());
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(name))
                .thenReturn(ImmutableList.<IMappedType>of());
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(BASE_URL))
                .thenReturn(baseUri);
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(baseUri))
                .thenThrow(new UnresolvableURIException("unresolvable base definition"));

        final IElementTree tree = this.builder.buildElementTree(sd, baseSd);
        final IElementTreeNode root = tree.getRootNode();

        assertEquals(ElementBaseRelationship.UNCHANGED, root.getBaseRelationship());
        assertEquals(ElementBaseRelationship.CHANGED,
                root.getChild("name").get().getChild("family").get().getBaseRelationship());
    }
}

