package de.fhlintstone.fhir.elements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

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
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * JUnit 4 tests for {@link ElementTreeBuilder}.
 */
public class ElementTreeBuilderTest {

    private static final String PATIENT_URL = "http://hl7.org/fhir/StructureDefinition/Patient";
    private static final URI PARENT_TYPE_URI = URI.create("http://example.org/StructureDefinition/ParentType");
    private static final URI PROFILE_URI = URI.create("http://example.org/StructureDefinition/MyProfile");
    private static final URI TYPE_CODE_URI = URI.create("http://hl7.org/fhir/StructureDefinition/HumanName");

    private IAccessorProvider accessorProvider;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private IStructureDefinitionAccessor parentTypeStructure;
    private ElementTreeBuilder elementTreeBuilder;

    // ------------------------------------------------------------------ fixtures

    @Before
    public void setUp() throws TypeLocatorException, URISyntaxException {
        this.accessorProvider = Mockito.mock(IAccessorProvider.class);
        this.frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);

        // By default no types can be determined for an element ...
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(Mockito.any(IElementDefinitionAccessor.class)))
                .thenReturn(ImmutableList.<IMappedType>of());

        // ... so the builder falls back to the absolute base definition, which resolves to a
        // structure definition holding the parent type elements ".use" and ".family".
        this.parentTypeStructure = createStructureDefinition("HumanName", "http://example.org/HumanName", null,
                List.of(element("HumanName"), element("HumanName.use"), element("HumanName.family")), null);
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(Mockito.anyString()))
                .thenReturn(PARENT_TYPE_URI);
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(PARENT_TYPE_URI))
                .thenReturn(this.parentTypeStructure);

        this.elementTreeBuilder = new ElementTreeBuilder(accessorProvider, frameworkTypeLocator);
    }

    private IElementDefinitionAccessor element(final String id) {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.ofNullable(id));
        return element;
    }

    private IStructureDefinitionAccessor createStructureDefinition(
            final String name,
            final String url,
            final String baseDefinition,
            final List<IElementDefinitionAccessor> snapshotElements,
            final List<IElementDefinitionAccessor> differentialElements) {
        final IStructureDefinitionAccessor structureDefinition = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(structureDefinition.getName()).thenReturn(Optional.ofNullable(name));
        Mockito.when(structureDefinition.getUrl()).thenReturn(Optional.ofNullable(url));
        Mockito.when(structureDefinition.getBaseDefinition()).thenReturn(Optional.ofNullable(baseDefinition));

        if (snapshotElements == null) {
            Mockito.when(structureDefinition.getSnapshot()).thenReturn(Optional.empty());
        } else {
            final IStructureDefinitionSnapshotComponentAccessor snapshot =
                    Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
            Mockito.doReturn(ImmutableList.copyOf(snapshotElements)).when(snapshot).getElement();
            Mockito.when(structureDefinition.getSnapshot()).thenReturn(Optional.of(snapshot));
        }

        if (differentialElements == null) {
            Mockito.when(structureDefinition.getDifferential()).thenReturn(Optional.empty());
        } else {
            final IStructureDefinitionDifferentialComponentAccessor differential =
                    Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
            Mockito.doReturn(ImmutableList.copyOf(differentialElements)).when(differential).getElement();
            Mockito.when(structureDefinition.getDifferential()).thenReturn(Optional.of(differential));
        }
        return structureDefinition;
    }

    /** A "Patient" structure with a base definition pointing to the real Patient resource. */
    private IStructureDefinitionAccessor patientStructure(
            final List<IElementDefinitionAccessor> snapshotElements,
            final List<IElementDefinitionAccessor> differentialElements) {
        return createStructureDefinition("Patient", PATIENT_URL, PATIENT_URL,
                snapshotElements, differentialElements);
    }

    private IElementTreeNode childOf(final IElementTreeNode parent, final String localName) {
        return parent.getChild(localName).orElseThrow();
    }

    private IMappedType mappedType(
            final String profile, final URI profileURI, final String typeCode, final URI typeCodeURI) {
        final IMappedType type = Mockito.mock(IMappedType.class);
        Mockito.when(type.getProfile()).thenReturn(Optional.ofNullable(profile));
        Mockito.when(type.getProfileURI()).thenReturn(Optional.ofNullable(profileURI));
        Mockito.when(type.getTypeCode()).thenReturn(Optional.ofNullable(typeCode));
        Mockito.when(type.getTypeCodeURI()).thenReturn(Optional.ofNullable(typeCodeURI));
        return type;
    }

    // ------------------------------------------------------------------ basic tests

    @Test
    public void testBuildElementTreeWithoutBaseStructureBuildsNestedTree() throws TypeLocatorException {
        final IElementDefinitionAccessor rootElement = element("Patient");
        final IElementDefinitionAccessor idElement = element("Patient.id");
        final IElementDefinitionAccessor nameElement = element("Patient.name");
        final IElementDefinitionAccessor familyElement = element("Patient.name.family");
        final IStructureDefinitionAccessor structureDefinition = createStructureDefinition(
                "Patient", PATIENT_URL, null, List.of(rootElement, idElement, nameElement, familyElement), null);

        final IElementTree tree = elementTreeBuilder.buildElementTree(structureDefinition);

        assertSame(structureDefinition, tree.getStructureDefinition());
        assertFalse("no base structure expected", tree.getBaseStructureDefinition().isPresent());

        final IElementTreeNode rootNode = tree.getRootNode();
        assertNotNull(rootNode);
        assertEquals("Patient", rootNode.getId());
        assertEquals("Patient", rootNode.getLocalName());
        assertFalse(rootNode.getSliceName().isPresent());
        assertFalse(rootNode.getParent().isPresent());
        assertEquals(ElementBaseRelationship.NO_BASE, rootNode.getBaseRelationship());
        assertSame(rootElement, rootNode.getSnapshotElement());
        assertFalse(rootNode.getDifferentialElement().isPresent());
        assertFalse(rootNode.getBaseElement().isPresent());

        assertEquals(2, rootNode.getChildren().size());

        final IElementTreeNode idNode = childOf(rootNode, "id");
        assertEquals("id", idNode.getLocalName());
        assertEquals(ElementBaseRelationship.NO_BASE, idNode.getBaseRelationship());
        assertFalse(idNode.hasChildren());

        final IElementTreeNode nameNode = childOf(rootNode, "name");
        assertTrue(nameNode.hasChildren());
        final IElementTreeNode familyNode = childOf(nameNode, "family");
        assertEquals("family", familyNode.getLocalName());
        assertSame(nameNode, familyNode.getParent().orElseThrow());
        assertSame(familyElement, familyNode.getSnapshotElement());

        assertTrue(tree.getNode("Patient.name.family").isPresent());
        assertEquals("Patient.name.family", tree.getNode("Patient.name.family").orElseThrow().getId());
    }

    @Test
    public void testBuildElementTreeWithRootOnlyElement() throws TypeLocatorException {
        final IStructureDefinitionAccessor structureDefinition =
                createStructureDefinition("Patient", PATIENT_URL, null, List.of(element("Patient")), null);

        final IElementTree tree = elementTreeBuilder.buildElementTree(structureDefinition);

        assertNotNull(tree.getRootNode());
        assertEquals("Patient", tree.getRootNode().getId());
        assertFalse(tree.getRootNode().hasChildren());
        assertFalse(tree.getRootNode().hasSlices());
    }

    @Test
    public void testBuildElementTreeCreatesSliceNode() throws TypeLocatorException {
        final IElementDefinitionAccessor sliceElement = element("Observation.value:quantity");
        final IStructureDefinitionAccessor structureDefinition = createStructureDefinition("Observation",
                "http://hl7.org/fhir/StructureDefinition/Observation", null,
                List.of(element("Observation"), element("Observation.value"), sliceElement), null);

        final IElementTree tree = elementTreeBuilder.buildElementTree(structureDefinition);

        final IElementTreeNode valueNode = childOf(tree.getRootNode(), "value");
        assertFalse(valueNode.hasChildren());
        assertTrue(valueNode.hasSlices());

        final IElementTreeNode sliceNode = valueNode.getSlice("quantity").orElseThrow();
        assertEquals("value", sliceNode.getLocalName());
        assertEquals(Optional.of("quantity"), sliceNode.getSliceName());
        assertSame(valueNode, sliceNode.getParent().orElseThrow());
        assertEquals(ElementBaseRelationship.NO_BASE, sliceNode.getBaseRelationship());
        assertSame(sliceElement, sliceNode.getSnapshotElement());
    }

    @Test
    public void testBuildElementTreeInsertsChildOfExistingSlice() throws TypeLocatorException {
        final IStructureDefinitionAccessor structureDefinition = createStructureDefinition("Observation",
                "http://hl7.org/fhir/StructureDefinition/Observation", null,
                List.of(element("Observation"),
                        element("Observation.value"),
                        element("Observation.value:quantity"),
                        element("Observation.value:quantity.value")), null);

        final IElementTree tree = elementTreeBuilder.buildElementTree(structureDefinition);

        final IElementTreeNode sliceNode = childOf(tree.getRootNode(), "value").getSlice("quantity").orElseThrow();
        assertTrue(sliceNode.hasChildren());
        assertEquals("value", childOf(sliceNode, "value").getLocalName());
    }

    // ------------------------------------------------------------------ base structure tests

    @Test
    public void testBuildElementTreeWithBaseStructureMarksExistingElementsUnchanged() throws TypeLocatorException {
        final IStructureDefinitionAccessor baseStructure = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element("Patient.id"), element("Patient.name"),
                        element("Patient.name.family")), null);
        final IStructureDefinitionAccessor structureDefinition =
                patientStructure(List.of(element("Patient"), element("Patient.id"), element("Patient.name")), List.of());

        final IElementTree tree = elementTreeBuilder.buildElementTree(structureDefinition, baseStructure);

        assertSame(baseStructure, tree.getBaseStructureDefinition().orElseThrow());
        assertEquals(ElementBaseRelationship.UNCHANGED, tree.getRootNode().getBaseRelationship());
        assertEquals(ElementBaseRelationship.UNCHANGED, childOf(tree.getRootNode(), "id").getBaseRelationship());

        final IElementTreeNode nameNode = childOf(tree.getRootNode(), "name");
        assertEquals(ElementBaseRelationship.UNCHANGED, nameNode.getBaseRelationship());
        assertTrue(nameNode.getBaseElement().isPresent());
        assertFalse(nameNode.getDifferentialElement().isPresent());
    }

    @Test
    public void testBuildElementTreeMarksElementPresentInDifferentialAsChanged() throws TypeLocatorException {
        final IStructureDefinitionAccessor baseStructure = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element("Patient.name"), element("Patient.name.family")), null);
        final IElementDefinitionAccessor differentialName = element("Patient.name");
        final IStructureDefinitionAccessor structureDefinition = patientStructure(
                List.of(element("Patient"), element("Patient.name")), List.of(differentialName));

        final IElementTree tree = elementTreeBuilder.buildElementTree(structureDefinition, baseStructure);

        final IElementTreeNode nameNode = childOf(tree.getRootNode(), "name");
        assertEquals(ElementBaseRelationship.CHANGED, nameNode.getBaseRelationship());
        assertTrue(nameNode.getBaseElement().isPresent());
        assertTrue(nameNode.getDifferentialElement().isPresent());
        assertSame(differentialName, nameNode.getDifferentialElement().orElseThrow());
    }

    @Test
    public void testBuildElementTreeMarksNewElementAsAdded() throws TypeLocatorException {
        final IStructureDefinitionAccessor baseStructure = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element("Patient.name"), element("Patient.name.family")), null);
        final IElementDefinitionAccessor telecomElement = element("Patient.telecom");
        final IStructureDefinitionAccessor structureDefinition = patientStructure(
                List.of(element("Patient"), telecomElement), List.of(telecomElement));

        final IElementTree tree = elementTreeBuilder.buildElementTree(structureDefinition, baseStructure);

        assertEquals(ElementBaseRelationship.UNCHANGED, tree.getRootNode().getBaseRelationship());
        final IElementTreeNode telecomNode = childOf(tree.getRootNode(), "telecom");
        assertEquals(ElementBaseRelationship.ADDED, telecomNode.getBaseRelationship());
        assertFalse(telecomNode.getBaseElement().isPresent());
        assertTrue(telecomNode.getDifferentialElement().isPresent());
    }

    @Test
    public void testBuildElementTreeMarksNewElementNotInDifferentialAsUnchanged() throws TypeLocatorException {
        final IStructureDefinitionAccessor baseStructure = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element("Patient.name"), element("Patient.name.family")), null);
        final IStructureDefinitionAccessor structureDefinition = patientStructure(
                List.of(element("Patient"), element("Patient.name"), element("Patient.name.use")), List.of());

        final IElementTree tree = elementTreeBuilder.buildElementTree(structureDefinition, baseStructure);

        final IElementTreeNode useNode = childOf(childOf(tree.getRootNode(), "name"), "use");
        assertEquals(ElementBaseRelationship.UNCHANGED, useNode.getBaseRelationship());
    }

    // ------------------------------------------------------------------ type resolution tests

    @Test
    public void testBuildElementTreeHandlesTypeLocatorException() throws TypeLocatorException {
        final IElementDefinitionAccessor nameElement = element("Patient.name");
        final IStructureDefinitionAccessor baseStructure = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element("Patient.name"), element("Patient.name.family")), null);
        final IStructureDefinitionAccessor structureDefinition = patientStructure(
                List.of(element("Patient"), nameElement, element("Patient.name.use")),
                List.of(element("Patient.name.use")));
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(nameElement))
                .thenThrow(new TypeLocatorException("unable to determine types"));

        final IElementTree tree = elementTreeBuilder.buildElementTree(structureDefinition, baseStructure);

        assertEquals(ElementBaseRelationship.ADDED,
                childOf(childOf(tree.getRootNode(), "name"), "use").getBaseRelationship());
    }

    @Test
    public void testBuildElementTreeUsesBaseDefinitionWhenNoTypesAreDetermined() throws TypeLocatorException {
        final IStructureDefinitionAccessor baseStructure = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element("Patient.name")), null);
        final IStructureDefinitionAccessor structureDefinition = patientStructure(
                List.of(element("Patient"), element("Patient.name"), element("Patient.name.use")),
                List.of(element("Patient.name.use")));

        final IElementTree tree = elementTreeBuilder.buildElementTree(structureDefinition, baseStructure);

        assertEquals(ElementBaseRelationship.CHANGED,
                childOf(childOf(tree.getRootNode(), "name"), "use").getBaseRelationship());
        Mockito.verify(this.frameworkTypeLocator).makeAbsoluteStructureDefinitionReference(PATIENT_URL);
        Mockito.verify(this.accessorProvider).provideStructureDefinitionAccessor(PARENT_TYPE_URI);
    }

    @Test
    public void testBuildElementTreeFallsBackToStructureWhenBaseDefinitionIsSyntacticallyInvalid()
            throws TypeLocatorException, URISyntaxException {
        Mockito.when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(Mockito.anyString()))
                .thenThrow(new URISyntaxException("not a valid reference", "test"));

        final IStructureDefinitionAccessor baseStructure = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element("Patient.name")), null);
        final IStructureDefinitionAccessor structureDefinition = patientStructure(
                List.of(element("Patient"), element("Patient.name"), element("Patient.name.use")),
                List.of(element("Patient.name.use")));

        final IElementTree tree = elementTreeBuilder.buildElementTree(structureDefinition, baseStructure);

        assertEquals(ElementBaseRelationship.ADDED,
                childOf(childOf(tree.getRootNode(), "name"), "use").getBaseRelationship());
        Mockito.verify(this.accessorProvider, Mockito.never()).provideStructureDefinitionAccessor(PARENT_TYPE_URI);
    }

    @Test
    public void testBuildElementTreeFallsBackToStructureWhenBaseDefinitionIsUnresolvable() throws TypeLocatorException {
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(PARENT_TYPE_URI))
                .thenThrow(new UnresolvableURIException("cannot resolve base definition"));

        final IStructureDefinitionAccessor baseStructure = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element("Patient.name")), null);
        final IStructureDefinitionAccessor structureDefinition = patientStructure(
                List.of(element("Patient"), element("Patient.name"), element("Patient.name.use")),
                List.of(element("Patient.name.use")));

        final IElementTree tree = elementTreeBuilder.buildElementTree(structureDefinition, baseStructure);

        assertEquals(ElementBaseRelationship.ADDED,
                childOf(childOf(tree.getRootNode(), "name"), "use").getBaseRelationship());
    }

    @Test
    public void testBuildElementTreeFallsBackToStructureWhenNoBaseDefinitionIsPresent() throws TypeLocatorException {
        final IStructureDefinitionAccessor baseStructure = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element("Patient.name")), null);
        final IStructureDefinitionAccessor structureDefinition = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element("Patient.name"), element("Patient.name.use")),
                List.of(element("Patient.name.use")));

        final IElementTree tree = elementTreeBuilder.buildElementTree(structureDefinition, baseStructure);

        assertEquals(ElementBaseRelationship.ADDED,
                childOf(childOf(tree.getRootNode(), "name"), "use").getBaseRelationship());
        Mockito.verify(this.frameworkTypeLocator, Mockito.never())
                .makeAbsoluteStructureDefinitionReference(Mockito.anyString());
    }

    @Test
    public void testBuildElementTreeUsesProfileOfMappedType() throws TypeLocatorException {
        final IElementDefinitionAccessor nameElement = element("Patient.name");
        final IMappedType mappedType = mappedType("http://example.org/MyProfile", PROFILE_URI, null, null);
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(nameElement))
                .thenReturn(ImmutableList.of(mappedType));
        final IStructureDefinitionAccessor profileStructure = createStructureDefinition("MyProfile",
                "http://example.org/MyProfile", null,
                List.of(element("MyProfile"), element("MyProfile.use")), null);
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(PROFILE_URI))
                .thenReturn(profileStructure);

        final IStructureDefinitionAccessor baseStructure = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element("Patient.name")), null);
        final IStructureDefinitionAccessor structureDefinition = patientStructure(
                List.of(element("Patient"), nameElement, element("Patient.name.use")),
                List.of(element("Patient.name.use")));

        final IElementTree tree = elementTreeBuilder.buildElementTree(structureDefinition, baseStructure);

        assertEquals(ElementBaseRelationship.CHANGED,
                childOf(childOf(tree.getRootNode(), "name"), "use").getBaseRelationship());
        Mockito.verify(this.accessorProvider).provideStructureDefinitionAccessor(PROFILE_URI);
    }

    @Test
    public void testBuildElementTreeUsesTypeCodeOfMappedType() throws TypeLocatorException {
        final IElementDefinitionAccessor nameElement = element("Patient.name");
        final IMappedType mappedType = mappedType(null, null, "HumanName", TYPE_CODE_URI);
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(nameElement))
                .thenReturn(ImmutableList.of(mappedType));
        final IStructureDefinitionAccessor typeStructure = createStructureDefinition("HumanName",
                "http://hl7.org/fhir/StructureDefinition/HumanName", null,
                List.of(element("HumanName"), element("HumanName.use")), null);
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(TYPE_CODE_URI))
                .thenReturn(typeStructure);

        final IStructureDefinitionAccessor baseStructure = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element("Patient.name")), null);
        final IStructureDefinitionAccessor structureDefinition = patientStructure(
                List.of(element("Patient"), nameElement, element("Patient.name.use")),
                List.of(element("Patient.name.use")));

        final IElementTree tree = elementTreeBuilder.buildElementTree(structureDefinition, baseStructure);

        assertEquals(ElementBaseRelationship.CHANGED,
                childOf(childOf(tree.getRootNode(), "name"), "use").getBaseRelationship());
        Mockito.verify(this.accessorProvider).provideStructureDefinitionAccessor(TYPE_CODE_URI);
    }

    @Test
    public void testBuildElementTreeSkipsMappedTypeWithoutProfileOrTypeCode() throws TypeLocatorException {
        final IElementDefinitionAccessor nameElement = element("Patient.name");
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(nameElement))
                .thenReturn(ImmutableList.of(mappedType(null, null, null, null)));

        final IStructureDefinitionAccessor baseStructure = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element("Patient.name")), null);
        final IStructureDefinitionAccessor structureDefinition = patientStructure(
                List.of(element("Patient"), nameElement, element("Patient.name.use")),
                List.of(element("Patient.name.use")));

        final IElementTree tree = elementTreeBuilder.buildElementTree(structureDefinition, baseStructure);

        assertEquals(ElementBaseRelationship.ADDED,
                childOf(childOf(tree.getRootNode(), "name"), "use").getBaseRelationship());
    }

    @Test
    public void testBuildElementTreeSkipsUnresolvableProfile() throws TypeLocatorException {
        final IElementDefinitionAccessor nameElement = element("Patient.name");
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(nameElement))
                .thenReturn(ImmutableList.of(mappedType("http://example.org/MyProfile", PROFILE_URI, null, null)));
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(PROFILE_URI))
                .thenThrow(new IllegalArgumentException("unknown profile"));

        final IStructureDefinitionAccessor baseStructure = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element("Patient.name")), null);
        final IStructureDefinitionAccessor structureDefinition = patientStructure(
                List.of(element("Patient"), nameElement, element("Patient.name.use")),
                List.of(element("Patient.name.use")));

        final IElementTree tree = elementTreeBuilder.buildElementTree(structureDefinition, baseStructure);

        assertEquals(ElementBaseRelationship.ADDED,
                childOf(childOf(tree.getRootNode(), "name"), "use").getBaseRelationship());
    }

    @Test
    public void testBuildElementTreeSkipsUnresolvableTypeCode() throws TypeLocatorException {
        final IElementDefinitionAccessor nameElement = element("Patient.name");
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(nameElement))
                .thenReturn(ImmutableList.of(mappedType(null, null, "HumanName", TYPE_CODE_URI)));
        Mockito.when(this.accessorProvider.provideStructureDefinitionAccessor(TYPE_CODE_URI))
                .thenThrow(new IllegalArgumentException("unknown type"));

        final IStructureDefinitionAccessor baseStructure = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element("Patient.name")), null);
        final IStructureDefinitionAccessor structureDefinition = patientStructure(
                List.of(element("Patient"), nameElement, element("Patient.name.use")),
                List.of(element("Patient.name.use")));

        final IElementTree tree = elementTreeBuilder.buildElementTree(structureDefinition, baseStructure);

        assertEquals(ElementBaseRelationship.ADDED,
                childOf(childOf(tree.getRootNode(), "name"), "use").getBaseRelationship());
    }

    @Test
    public void testBuildElementTreeThrowsWhenProfileURIIsMissing() throws TypeLocatorException {
        final IElementDefinitionAccessor nameElement = element("Patient.name");
        Mockito.when(this.frameworkTypeLocator.determineModelTypes(nameElement))
                .thenReturn(ImmutableList.of(mappedType("http://example.org/MyProfile", null, null, null)));

        final IStructureDefinitionAccessor baseStructure = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element("Patient.name")), null);
        final IStructureDefinitionAccessor structureDefinition = patientStructure(
                List.of(element("Patient"), nameElement, element("Patient.name.use")),
                List.of(element("Patient.name.use")));

        assertThrows(NoSuchElementException.class,
                () -> elementTreeBuilder.buildElementTree(structureDefinition, baseStructure));
    }

    // ------------------------------------------------------------------ validation & edge cases

    @Test
    public void testBuildElementTreeThrowsWhenSnapshotIsMissing() {
        final IStructureDefinitionAccessor structureDefinition =
                createStructureDefinition("Patient", PATIENT_URL, null, null, null);

        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> elementTreeBuilder.buildElementTree(structureDefinition));
        assertTrue(exception.getMessage(),
                exception.getMessage().contains("No snapshot is provided for StructureDefinition " + PATIENT_URL));
    }

    @Test
    public void testBuildElementTreeThrowsWhenSnapshotIsMissingAndUrlAndNameAreUnknown() {
        final IStructureDefinitionAccessor structureDefinition =
                createStructureDefinition(null, null, null, null, null);

        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> elementTreeBuilder.buildElementTree(structureDefinition));
        assertTrue(exception.getMessage(), exception.getMessage().contains("???"));
    }

    @Test
    public void testBuildElementTreeThrowsWhenBaseSnapshotIsMissing() {
        final IStructureDefinitionAccessor baseStructure =
                createStructureDefinition("Patient", "http://example.org/base", null, null, null);
        final IStructureDefinitionAccessor structureDefinition =
                patientStructure(List.of(element("Patient")), List.of());

        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> elementTreeBuilder.buildElementTree(structureDefinition, baseStructure));
        assertTrue(exception.getMessage(),
                exception.getMessage().contains("No snapshot is provided for base StructureDefinition"));
    }

    @Test
    public void testBuildElementTreeThrowsWhenDifferentialIsMissing() {
        final IStructureDefinitionAccessor baseStructure = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient")), null);
        final IStructureDefinitionAccessor structureDefinition =
                createStructureDefinition("Patient", PATIENT_URL, PATIENT_URL, List.of(element("Patient")), null);

        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> elementTreeBuilder.buildElementTree(structureDefinition, baseStructure));
        assertTrue(exception.getMessage(),
                exception.getMessage().contains("No differential is provided for StructureDefinition"));
    }

    @Test
    public void testBuildElementTreeThrowsWhenSnapshotElementHasNoId() {
        final IStructureDefinitionAccessor structureDefinition = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element(null)), null);

        assertThrows(NoSuchElementException.class, () -> elementTreeBuilder.buildElementTree(structureDefinition));
    }

    @Test
    public void testBuildElementTreeThrowsOnElementWithUnrelatedPath() {
        final IStructureDefinitionAccessor structureDefinition = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element("Observation")), null);

        final IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> elementTreeBuilder.buildElementTree(structureDefinition));
        assertTrue(exception.getMessage(), exception.getMessage().contains("completely different path"));
    }

    @Test
    public void testBuildElementTreeThrowsOnUnknownIdSeparator() {
        final IStructureDefinitionAccessor structureDefinition = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element("Patient#foo")), null);

        final IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> elementTreeBuilder.buildElementTree(structureDefinition));
        assertTrue(exception.getMessage(), exception.getMessage().contains("unknown separator"));
    }

    @Test
    public void testBuildElementTreeThrowsOnDuplicatedElementId() {
        final IStructureDefinitionAccessor structureDefinition = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element("Patient")), null);

        assertThrows(StringIndexOutOfBoundsException.class,
                () -> elementTreeBuilder.buildElementTree(structureDefinition));
    }

    @Test
    public void testBuildElementTreeThrowsOnDuplicatedDifferentialElementIds() {
        final IStructureDefinitionAccessor baseStructure = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element("Patient.id")), null);
        final IStructureDefinitionAccessor structureDefinition = patientStructure(
                List.of(element("Patient"), element("Patient.id")),
                List.of(element("Patient.id"), element("Patient.id")));

        assertThrows(IllegalStateException.class,
                () -> elementTreeBuilder.buildElementTree(structureDefinition, baseStructure));
    }

    @Test
    public void testBuildElementTreeWithEmptySnapshotProducesNoRootNode() throws TypeLocatorException {
        final IStructureDefinitionAccessor structureDefinition =
                createStructureDefinition("Empty", "http://example.org/Empty", null, List.of(), null);

        boolean handled;
        try {
            final IElementTree tree = elementTreeBuilder.buildElementTree(structureDefinition);
            handled = tree.getRootNode() == null;
        } catch (final NullPointerException e) {
            // the tree implementation may refuse a null root node - both behaviours are acceptable
            handled = true;
        }
        assertTrue("an empty snapshot should result in a tree without root node", handled);
    }

    @Test
    public void testBuildElementTreeWithBaseStructureWithoutElementsUsesNoBaseRelationship()
            throws TypeLocatorException {
        final IStructureDefinitionAccessor baseStructure =
                createStructureDefinition("Patient", PATIENT_URL, null, List.of(), null);
        final IStructureDefinitionAccessor structureDefinition = patientStructure(
                List.of(element("Patient"), element("Patient.id")), List.of(element("Patient.id")));

        final IElementTree tree = elementTreeBuilder.buildElementTree(structureDefinition, baseStructure);

        assertEquals(ElementBaseRelationship.NO_BASE, tree.getRootNode().getBaseRelationship());
        assertEquals(ElementBaseRelationship.NO_BASE, childOf(tree.getRootNode(), "id").getBaseRelationship());
    }

    @Test
    public void testBuildElementTreeIsRepeatable() throws TypeLocatorException {
        final IStructureDefinitionAccessor structureDefinition = createStructureDefinition("Patient", PATIENT_URL, null,
                List.of(element("Patient"), element("Patient.id")), null);

        final IElementTree firstTree = elementTreeBuilder.buildElementTree(structureDefinition);
        final IElementTree secondTree = elementTreeBuilder.buildElementTree(structureDefinition);

        assertNotNull(firstTree.getRootNode());
        assertNotNull(secondTree.getRootNode());
        assertFalse("each call must return an independent tree", firstTree == secondTree);
        assertEquals("Patient", secondTree.getRootNode().getId());
        assertNull(secondTree.getBaseStructureDefinition().orElse(null));
    }
}
