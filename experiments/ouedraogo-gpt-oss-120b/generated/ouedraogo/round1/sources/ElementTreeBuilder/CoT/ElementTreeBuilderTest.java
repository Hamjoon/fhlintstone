package de.fhlintstone.fhir.elements;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;


import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.UnresolvableURIException;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.TypeLocatorException;
import de.fhlintstone.accessors.model.IBackboneTypeAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IMetadataResourceAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.TypeName;
import com.google.common.collect.ImmutableList;
import org.junit.Test;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.function.Function;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ElementTreeBuilderTest {

    /* ----------------------------------------------------------------------
     * Helper stub implementations (real objects, no mocking)
     * ---------------------------------------------------------------------- */

    /** Very small stub for {@link IElementDefinitionAccessor}. */
    private static class StubElementDefinition implements IElementDefinitionAccessor {
        private final String id;

        StubElementDefinition(String id) {
            this.id = id;
        }

        @Override public Optional<String> getId() { return Optional.of(id); }
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.of(); }

        // methods from IBackboneTypeAccessor (a super‑interface of IElementDefinitionAccessor)
        @Override public Optional<String> getExtensionUrl() { return Optional.empty(); }
        @Override public List<IExtensionAccessor> getExtension() { return Collections.emptyList(); }
        @Override public List<IExtensionAccessor> getModifierExtension() { return Collections.emptyList(); }
        @Override public Optional<String> getIdElement() { return Optional.empty(); }
    }

    /** Stub for {@link IStructureDefinitionSnapshotComponentAccessor}. */
    private static class StubSnapshot implements IStructureDefinitionSnapshotComponentAccessor {
        private final List<IElementDefinitionAccessor> elements;

        StubSnapshot(List<IElementDefinitionAccessor> elements) {
            this.elements = elements;
        }

        @Override public List<IElementDefinitionAccessor> getElement() { return elements; }
    }

    /** Stub for {@link IStructureDefinitionDifferentialComponentAccessor}. */
    private static class StubDifferential implements IStructureDefinitionDifferentialComponentAccessor {
        private final List<IElementDefinitionAccessor> elements;

        StubDifferential(List<IElementDefinitionAccessor> elements) {
            this.elements = elements;
        }

        @Override public List<IElementDefinitionAccessor> getElement() { return elements; }
    }

    /** Stub for {@link IStructureDefinitionAccessor}. */
    private static class StubStructureDefinition implements IStructureDefinitionAccessor {
        private final String url;
        private final String name;
        private final Optional<StubSnapshot> snapshot;
        private final Optional<StubDifferential> differential;
        private final Optional<String> baseDefinition;

        StubStructureDefinition(String url,
                                 String name,
                                 Optional<StubSnapshot> snapshot,
                                 Optional<StubDifferential> differential,
                                 Optional<String> baseDefinition) {
            this.url = url;
            this.name = name;
            this.snapshot = snapshot;
            this.differential = differential;
            this.baseDefinition = baseDefinition;
        }

        @Override public Optional<String> getName() { return Optional.ofNullable(name); }
        @Override public Optional<String> getUrl() { return Optional.ofNullable(url); }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public Optional<String> getType() { return Optional.empty(); }
        @Override public Optional<String> getBaseDefinition() { return baseDefinition; }
        @Override public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot() {
            return snapshot.map(s -> s);
        }
        @Override public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential() {
            return differential.map(d -> d);
        }
        @Override public ImmutableList<IExtensionAccessor> getExtensions() { return ImmutableList.of(); }
        @Override public ImmutableList<IExtensionAccessor> getModifierExtensions() { return ImmutableList.of(); }

        // methods from IMetadataResourceAccessor (super‑interface)
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getVersion() { return Optional.empty(); }
        @Override public Optional<String> getStatus() { return Optional.empty(); }
        @Override public Optional<String> getExperimental() { return Optional.empty(); }
        @Override public Optional<String> getDate() { return Optional.empty(); }
        @Override public Optional<String> getPublisher() { return Optional.empty(); }
        @Override public Optional<String> getContact() { return Optional.empty(); }
        @Override public Optional<String> getCopyright() { return Optional.empty(); }
        @Override public Optional<String> getKind() { return Optional.empty(); }
        @Override public Optional<String> getAbstract() { return Optional.empty(); }
        @Override public Optional<String> getContext() { return Optional.empty(); }
        @Override public Optional<String> getContextInvariant() { return Optional.empty(); }
        @Override public Optional<String> getJurisdiction() { return Optional.empty(); }
        @Override public Optional<String> getPurpose() { return Optional.empty(); }
        @Override public Optional<String> getCopyright() { return Optional.empty(); }
        @Override public Optional<String> getFhirVersion() { return Optional.empty(); }
        @Override public Optional<String> getMapping() { return Optional.empty(); }
        @Override public Optional<String> getDerivation() { return Optional.empty(); }
    }

    /** Stub for {@link IFrameworkTypeLocator}. Only the methods that are exercised in our tests are implemented. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        @Override public Optional<TypeName> determineType(URI resourceURI) { return Optional.empty(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element) { return ImmutableList.of(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element, Function<URI, Optional<TypeName>> preferredTypeMapper) { return ImmutableList.of(); }
        @Override public TypeName getPrimitiveType(PrimitiveDatatype type) { return null; }
        @Override public TypeName getConfigurationType() { return null; }
        @Override public TypeName getBackboneElementType() { return null; }
        @Override public TypeName getExtensionType() { return null; }
        @Override public TypeName getBaseType() { return null; }
        @Override public TypeName getGenericType() { return null; }
        @Override public TypeName getCodingType() { return null; }
        @Override public TypeName getPropertyType() { return null; }
        @Override public boolean isDerivedFromPrimitiveType(TypeName type) { return false; }
        @Override public Optional<String> getBaseCastingMethod(TypeName targetType) { return Optional.empty(); }
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException { return new URI(reference); }
        @Override public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException { return new URI(reference); }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { return Optional.empty(); }
    }

    /** Stub for {@link IAccessorProvider}. Only the method used by the builder is required. */
    private static class StubAccessorProvider implements IAccessorProvider {
        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) { return null; }
        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws UnresolvableURIException { return null; }
        @Override public IValueSetAccessor provideValueSetAccessor(IBaseResource resource) { return null; }
        @Override public IValueSetAccessor provideValueSetAccessor(URI uri) throws UnresolvableURIException { return null; }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) { return null; }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws UnresolvableURIException { return null; }
    }

    /* ----------------------------------------------------------------------
     * 1. Public method signatures
     * ---------------------------------------------------------------------- */
    // The class under test has two public methods:
    //   IElementTree buildElementTree(IStructureDefinitionAccessor structureDefinition)
    //   IElementTree buildElementTree(IStructureDefinitionAccessor structureDefinition,
    //                                 IStructureDefinitionAccessor baseStructure)

    /* ----------------------------------------------------------------------
     * 2. Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testBuildElementTree_SimpleRootOnly() {
        // root element only: id = "Patient"
        StubElementDefinition root = new StubElementDefinition("Patient");
        StubSnapshot snapshot = new StubSnapshot(List.of(root));
        StubStructureDefinition struct = new StubStructureDefinition(
                "http://example.org/fhir/StructureDefinition/Patient",
                "Patient",
                Optional.of(snapshot),
                Optional.empty(),
                Optional.empty());

        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(), new StubFrameworkTypeLocator());

        IElementTree tree = builder.buildElementTree(struct);
        assertNotNull("Tree must not be null", tree);
        IElementTreeNode rootNode = tree.getRootNode();
        assertNotNull("Root node must exist", rootNode);
        assertEquals("Root node id must match", "Patient", rootNode.getId());
    }

    @Test
    public void testBuildElementTree_WithChildElement() {
        // root + child: "Patient" and "Patient.name"
        StubElementDefinition root = new StubElementDefinition("Patient");
        StubElementDefinition child = new StubElementDefinition("Patient.name");
        StubSnapshot snapshot = new StubSnapshot(List.of(root, child));
        StubStructureDefinition struct = new StubStructureDefinition(
                "http://example.org/fhir/StructureDefinition/Patient",
                "Patient",
                Optional.of(snapshot),
                Optional.empty(),
                Optional.empty());

        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(), new StubFrameworkTypeLocator());

        IElementTree tree = builder.buildElementTree(struct);
        IElementTreeNode rootNode = tree.getRootNode();

        Optional<IElementTreeNode> optChild = rootNode.getChild("name");
        assertTrue("Child node 'name' must be present", optChild.isPresent());
        IElementTreeNode childNode = optChild.get();
        assertEquals("Child node id must be 'Patient.name'", "Patient.name", childNode.getId());
    }

    /* ----------------------------------------------------------------------
     * 3. Edge‑case & exception handling tests
     * ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testBuildElementTree_NoSnapshot_Throws() {
        // StructureDefinition without a snapshot should cause IllegalArgumentException
        StubStructureDefinition struct = new StubStructureDefinition(
                "http://example.org/fhir/StructureDefinition/NoSnapshot",
                "NoSnapshot",
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(), new StubFrameworkTypeLocator());
        builder.buildElementTree(struct); // should throw
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuildElementTree_WithBase_NoBaseSnapshot_Throws() {
        // base structure missing snapshot
        StubElementDefinition root = new StubElementDefinition("Patient");
        StubSnapshot snapshot = new StubSnapshot(List.of(root));

        StubStructureDefinition main = new StubStructureDefinition(
                "http://example.org/fhir/StructureDefinition/Patient",
                "Patient",
                Optional.of(snapshot),
                Optional.empty(),
                Optional.empty());

        StubStructureDefinition baseMissingSnapshot = new StubStructureDefinition(
                "http://example.org/fhir/StructureDefinition/BaseMissing",
                "BaseMissing",
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(), new StubFrameworkTypeLocator());
        builder.buildElementTree(main, baseMissingSnapshot); // should throw
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuildElementTree_WithBase_NoDifferential_Throws() {
        // base present but main structure lacks differential
        StubElementDefinition root = new StubElementDefinition("Patient");
        StubSnapshot snapshot = new StubSnapshot(List.of(root));

        StubStructureDefinition main = new StubStructureDefinition(
                "http://example.org/fhir/StructureDefinition/Patient",
                "Patient",
                Optional.of(snapshot),
                Optional.empty(),               // <-- differential missing
                Optional.empty());

        // base structure *does* have a snapshot (required)
        StubStructureDefinition base = new StubStructureDefinition(
                "http://example.org/fhir/StructureDefinition/Base",
                "Base",
                Optional.of(snapshot),
                Optional.of(new StubDifferential(List.of(root))),
                Optional.empty());

        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(), new StubFrameworkTypeLocator());
        builder.buildElementTree(main, base); // should throw
    }

    /* ----------------------------------------------------------------------
     * 4. Private‑method specific edge cases (accessed via reflection)
     * ---------------------------------------------------------------------- */

    @Test
    public void testDetermineLeadingIdFragment_VariousInputs() throws Exception {
        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(), new StubFrameworkTypeLocator());

        // Use reflection to obtain the private method
        java.lang.reflect.Method method = ElementTreeBuilder.class.getDeclaredMethod("determineLeadingIdFragment", String.class);
        method.setAccessible(true);

        // No separator
        assertEquals("name", method.invoke(builder, "name"));
        // Dot separator
        assertEquals("name", method.invoke(builder, "name.suffix"));
        // Colon separator
        assertEquals("name", method.invoke(builder, "name:slice"));
        // Both separators – the earliest one wins
        assertEquals("name", method.invoke(builder, "name.suffix:slice"));
        // Leading dot (should keep empty prefix then cut – result empty string)
        assertEquals("", method.invoke(builder, ".name"));
    }

    @Test
    public void testDetermineInsertionPoint_InvalidPath_Throws() throws Exception {
        // Build a minimal tree with root id "Patient"
        StubElementDefinition root = new StubElementDefinition("Patient");
        StubSnapshot snapshot = new StubSnapshot(List.of(root));
        StubStructureDefinition struct = new StubStructureDefinition(
                "http://example.org/fhir/StructureDefinition/Patient",
                "Patient",
                Optional.of(snapshot),
                Optional.empty(),
                Optional.empty());

        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(), new StubFrameworkTypeLocator());

        // Build the internal tree to obtain the root ElementTreeNode
        java.lang.reflect.Method internalMethod = ElementTreeBuilder.class.getDeclaredMethod(
                "buildTreeInternal",
                ElementTree.class,
                IStructureDefinitionAccessor.class,
                Optional.class);
        internalMethod.setAccessible(true);
        ElementTree tree = new ElementTree(struct);
        ElementTreeNode rootNode = (ElementTreeNode) internalMethod.invoke(builder, tree, struct, Optional.empty());

        // Create a snapshot element whose id does NOT start with the root id -> should cause IllegalStateException
        StubElementDefinition badElement = new StubElementDefinition("Observation.value");
        java.lang.reflect.Method insertionMethod = ElementTreeBuilder.class.getDeclaredMethod(
                "determineInsertionPoint",
                ElementTreeNode.class,
                IElementDefinitionAccessor.class);
        insertionMethod.setAccessible(true);
        try {
            insertionMethod.invoke(builder, rootNode, badElement);
            fail("Expected IllegalStateException due to mismatching path");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof IllegalStateException);
        }
    }

    /* ----------------------------------------------------------------------
     * 5. Full‑tree build with a base structure (covers determineBaseRelationship)
     * ---------------------------------------------------------------------- */

    @Test
    public void testBuildElementTree_WithBase_AddsChangedAndUnchangedNodes() {
        // Main structure: Patient with child name (changed) and child birthDate (unchanged)
        StubElementDefinition root = new StubElementDefinition("Patient");
        StubElementDefinition childName = new StubElementDefinition("Patient.name");
        StubElementDefinition childBirth = new StubElementDefinition("Patient.birthDate");

        // Snapshot for main structure includes all three
        StubSnapshot mainSnapshot = new StubSnapshot(List.of(root, childName, childBirth));

        // Differential for main structure only contains the changed element (name)
        StubDifferential mainDifferential = new StubDifferential(List.of(childName));

        StubStructureDefinition main = new StubStructureDefinition(
                "http://example.org/fhir/StructureDefinition/Patient",
                "Patient",
                Optional.of(mainSnapshot),
                Optional.of(mainDifferential),
                Optional.of("http://hl7.org/fhir/StructureDefinition/DomainResource")); // baseDefinition present

        // Base structure: only root and birthDate (no name)
        StubElementDefinition baseRoot = new StubElementDefinition("Patient");
        StubElementDefinition baseBirth = new StubElementDefinition("Patient.birthDate");
        StubSnapshot baseSnapshot = new StubSnapshot(List.of(baseRoot, baseBirth));
        StubDifferential baseDifferential = new StubDifferential(Collections.emptyList());

        StubStructureDefinition base = new StubStructureDefinition(
                "http://hl7.org/fhir/StructureDefinition/DomainResource",
                "DomainResource",
                Optional.of(baseSnapshot),
                Optional.of(baseDifferential),
                Optional.empty());

        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(), new StubFrameworkTypeLocator());

        IElementTree tree = builder.buildElementTree(main, base);
        IElementTreeNode rootNode = tree.getRootNode();

        // name should be marked as CHANGED because it appears in differential and not in base
        IElementTreeNode nameNode = rootNode.getChild("name").orElseThrow();
        assertEquals(ElementBaseRelationship.CHANGED, nameNode.getBaseRelationship());

        // birthDate should be UNCHANGED (present in base, not in differential)
        IElementTreeNode birthNode = rootNode.getChild("birthDate").orElseThrow();
        assertEquals(ElementBaseRelationship.UNCHANGED, birthNode.getBaseRelationship());
    }
}
