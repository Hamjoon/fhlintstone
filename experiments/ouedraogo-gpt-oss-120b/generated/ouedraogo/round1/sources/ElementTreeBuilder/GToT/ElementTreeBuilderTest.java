package de.fhlintstone.fhir.elements;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;


import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.UnresolvableURIException;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.TypeLocatorException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IBackboneTypeAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IMetadataResourceAccessor;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableCollection;
import org.junit.Test;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.function.Function;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class ElementTreeBuilderTest {

    /* ----------------------------------------------------------------------
     *  Stub implementations – these are tiny concrete classes that implement
     *  the required interfaces without any external library support.  They are
     *  sufficient for exercising the logic inside ElementTreeBuilder.
     * ---------------------------------------------------------------------- */

    /** Minimal IElementDefinitionAccessor implementation. */
    private static class StubElementDefinition implements IElementDefinitionAccessor {
        private final String id;

        StubElementDefinition(String id) {
            this.id = id;
        }

        @Override public Optional<String> getId() { return Optional.ofNullable(id); }
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.of(); }

        // Methods from IBackboneTypeAccessor (empty implementations)
        @Override public Optional<String> getIdBase() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
        @Override public Optional<String> getModifierExtension() { return Optional.empty(); }
    }

    /** Minimal snapshot component accessor. */
    private static class StubSnapshot implements IStructureDefinitionSnapshotComponentAccessor {
        private final List<IElementDefinitionAccessor> elements;

        StubSnapshot(List<IElementDefinitionAccessor> elements) {
            this.elements = elements;
        }

        @Override public List<IElementDefinitionAccessor> getElement() { return elements; }
    }

    /** Minimal differential component accessor. */
    private static class StubDifferential implements IStructureDefinitionDifferentialComponentAccessor {
        private final List<IElementDefinitionAccessor> elements;

        StubDifferential(List<IElementDefinitionAccessor> elements) {
            this.elements = elements;
        }

        @Override public List<IElementDefinitionAccessor> getElement() { return elements; }
    }

    /** Minimal IStructureDefinitionAccessor implementation. */
    private static class StubStructureDefinition implements IStructureDefinitionAccessor {
        private final String url;
        private final String name;
        private final String baseDefinition;
        private final List<IElementDefinitionAccessor> snapshotElements;
        private final List<IElementDefinitionAccessor> differentialElements;

        StubStructureDefinition(String url,
                                String name,
                                String baseDefinition,
                                List<IElementDefinitionAccessor> snapshotElements,
                                List<IElementDefinitionAccessor> differentialElements) {
            this.url = url;
            this.name = name;
            this.baseDefinition = baseDefinition;
            this.snapshotElements = snapshotElements;
            this.differentialElements = differentialElements;
        }

        @Override public Optional<String> getName() { return Optional.ofNullable(name); }
        @Override public Optional<String> getUrl() { return Optional.ofNullable(url); }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public Optional<String> getType() { return Optional.empty(); }
        @Override public Optional<String> getBaseDefinition() { return Optional.ofNullable(baseDefinition); }
        @Override public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot() {
            return snapshotElements == null ? Optional.empty()
                                            : Optional.of(new StubSnapshot(snapshotElements));
        }
        @Override public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential() {
            return differentialElements == null ? Optional.empty()
                                                : Optional.of(new StubDifferential(differentialElements));
        }
        @Override public ImmutableList<IExtensionAccessor> getExtensions() { return ImmutableList.of(); }
        @Override public ImmutableList<IExtensionAccessor> getModifierExtensions() { return ImmutableList.of(); }

        // Methods from IMetadataResourceAccessor (empty implementations)
        @Override public Optional<String> getIdBase() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
        @Override public Optional<String> getModifierExtension() { return Optional.empty(); }
    }

    /** Stub IFrameworkTypeLocator – returns empty type collections and a dummy URI. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        @Override public Optional<TypeName> determineType(URI resourceURI) { return Optional.empty(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element) { return ImmutableList.of(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element,
                                                                              Function<URI, Optional<TypeName>> preferredTypeMapper) { return ImmutableList.of(); }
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
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException {
            return new URI("http://example.org/" + reference);
        }
        @Override public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException { return new URI("http://example.org/" + reference); }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { return Optional.empty(); }
    }

    /** Stub IAccessorProvider – only the methods required by ElementTreeBuilder are implemented. */
    private static class StubAccessorProvider implements IAccessorProvider {
        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws UnresolvableURIException {
            // For the purposes of the tests we never resolve a URI, so throw if called.
            throw new UnresolvableURIException("URI resolution not supported in stub");
        }
        @Override public IValueSetAccessor provideValueSetAccessor(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public IValueSetAccessor provideValueSetAccessor(URI uri) throws UnresolvableURIException { throw new UnresolvableURIException("URI resolution not supported in stub"); }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws UnresolvableURIException { throw new UnresolvableURIException("URI resolution not supported in stub"); }
    }

    /* ----------------------------------------------------------------------
     *  Helper to obtain a fresh ElementTreeBuilder instance for each test.
     * ---------------------------------------------------------------------- */
    private ElementTreeBuilder createBuilder() {
        return new ElementTreeBuilder(new StubAccessorProvider(), new StubFrameworkTypeLocator());
    }

    /* ----------------------------------------------------------------------
     *  1. Public method: buildElementTree(IStructureDefinitionAccessor)
     * ---------------------------------------------------------------------- */
    @Test
    public void testBuildElementTree_SimpleRootOnly() {
        // StructureDefinition with a single root element "Patient"
        IElementDefinitionAccessor root = new StubElementDefinition("Patient");
        StubStructureDefinition sd = new StubStructureDefinition(
                "http://hl7.org/fhir/StructureDefinition/Patient",
                "Patient",
                null,
                List.of(root),          // snapshot
                null                    // differential (null because no base)
        );

        ElementTreeBuilder builder = createBuilder();
        IElementTree tree = builder.buildElementTree(sd);

        assertNotNull("Tree must not be null", tree);
        IElementTreeNode rootNode = tree.getRootNode();
        assertNotNull("Root node must not be null", rootNode);
        assertEquals("Root node id must match element id", "Patient", rootNode.getId());
        assertEquals("Root node should have no children", 0, rootNode.getChildren().size());
        assertEquals("Base relationship for a structure without a base should be NO_BASE",
                ElementBaseRelationship.NO_BASE, rootNode.getBaseRelationship());
    }

    /* ----------------------------------------------------------------------
     *  2. Public method: buildElementTree(IStructureDefinitionAccessor, IStructureDefinitionAccessor)
     * ---------------------------------------------------------------------- */
    @Test
    public void testBuildElementTree_WithBaseAndDifferential() {
        // Base definition "DomainResource" with element "DomainResource.id"
        IElementDefinitionAccessor baseRoot = new StubElementDefinition("DomainResource");
        IElementDefinitionAccessor baseId = new StubElementDefinition("DomainResource.id");
        StubStructureDefinition baseDef = new StubStructureDefinition(
                "http://hl7.org/fhir/StructureDefinition/DomainResource",
                "DomainResource",
                null,
                List.of(baseRoot, baseId),
                null
        );

        // Current definition "Patient" that derives from DomainResource and adds "Patient.birthDate"
        IElementDefinitionAccessor curRoot = new StubElementDefinition("Patient");
        IElementDefinitionAccessor curId = new StubElementDefinition("Patient.id"); // inherited from base
        IElementDefinitionAccessor curBirthDate = new StubElementDefinition("Patient.birthDate"); // new element
        // Differential contains only the added element
        StubStructureDefinition curDef = new StubStructureDefinition(
                "http://hl7.org/fhir/StructureDefinition/Patient",
                "Patient",
                "http://hl7.org/fhir/StructureDefinition/DomainResource",
                List.of(curRoot, curId, curBirthDate), // snapshot includes everything
                List.of(curBirthDate)                  // differential includes only the added element
        );

        ElementTreeBuilder builder = createBuilder();
        IElementTree tree = builder.buildElementTree(curDef, baseDef);

        // Verify root
        IElementTreeNode rootNode = tree.getRootNode();
        assertEquals("Root node id should be Patient", "Patient", rootNode.getId());
        assertEquals("Root relationship should be UNCHANGED (present in base, not changed)",
                ElementBaseRelationship.UNCHANGED, rootNode.getBaseRelationship());

        // Verify child "id"
        Optional<IElementTreeNode> idNodeOpt = rootNode.getChild("id");
        assertTrue("Child 'id' must exist", idNodeOpt.isPresent());
        IElementTreeNode idNode = idNodeOpt.get();
        assertEquals(ElementBaseRelationship.UNCHANGED, idNode.getBaseRelationship());

        // Verify added child "birthDate"
        Optional<IElementTreeNode> bdNodeOpt = rootNode.getChild("birthDate");
        assertTrue("Child 'birthDate' must exist", bdNodeOpt.isPresent());
        IElementTreeNode bdNode = bdNodeOpt.get();
        assertEquals(ElementBaseRelationship.ADDED, bdNode.getBaseRelationship());
    }

    /* ----------------------------------------------------------------------
     *  3. Private method: validateStructures – missing snapshot should throw
     * ---------------------------------------------------------------------- */
    @Test
    public void testValidateStructures_NoSnapshot_Throws() throws Exception {
        // Structure without snapshot
        StubStructureDefinition sdNoSnapshot = new StubStructureDefinition(
                "http://example.org/NoSnapshot",
                "NoSnapshot",
                null,
                null, // snapshot == null
                null
        );

        ElementTreeBuilder builder = createBuilder();

        // Use reflection to access private method
        java.lang.reflect.Method method = ElementTreeBuilder.class.getDeclaredMethod(
                "validateStructures", IStructureDefinitionAccessor.class, Optional.class);
        method.setAccessible(true);

        try {
            method.invoke(builder, sdNoSnapshot, Optional.empty());
            fail("Expected IllegalArgumentException due to missing snapshot");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof IllegalArgumentException);
            assertThat(e.getCause().getMessage(), org.hamcrest.Matchers.containsString("No snapshot is provided"));
        }
    }

    /* ----------------------------------------------------------------------
     *  4. Private method: determineLeadingIdFragment – various separator scenarios
     * ---------------------------------------------------------------------- */
    @Test
    public void testDetermineLeadingIdFragment_VariousInputs() throws Exception {
        ElementTreeBuilder builder = createBuilder();
        java.lang.reflect.Method method = ElementTreeBuilder.class.getDeclaredMethod(
                "determineLeadingIdFragment", String.class);
        method.setAccessible(true);

        // No separator
        assertEquals("simple", method.invoke(builder, "simple"));

        // Dot only
        assertEquals("first", method.invoke(builder, "first.second"));

        // Colon only
        assertEquals("first", method.invoke(builder, "first:second"));

        // Both dot and colon – dot first
        assertEquals("first", method.invoke(builder, "first.second:third"));

        // Both dot and colon – colon first
        assertEquals("first", method.invoke(builder, "first:second.third"));
    }

    /* ----------------------------------------------------------------------
     *  5. Private method: determineInsertionPoint – child and slice handling
     * ---------------------------------------------------------------------- */
    @Test
    public void testDetermineInsertionPoint_ChildAndSlice() throws Exception {
        // Build a minimal tree with root "Observation"
        IElementDefinitionAccessor rootDef = new StubElementDefinition("Observation");
        StubStructureDefinition sd = new StubStructureDefinition(
                "http://hl7.org/fhir/StructureDefinition/Observation",
                "Observation",
                null,
                List.of(rootDef),
                null
        );

        ElementTreeBuilder builder = createBuilder();

        // Use reflection to call the private helper that builds the internal tree and returns the root node.
        java.lang.reflect.Method internalMethod = ElementTreeBuilder.class.getDeclaredMethod(
                "buildTreeInternal", ElementTree.class, IStructureDefinitionAccessor.class, Optional.class);
        internalMethod.setAccessible(true);
        ElementTree tree = new ElementTree(sd);
        ElementTreeNode rootNode = (ElementTreeNode) internalMethod.invoke(builder, tree, sd, Optional.empty());

        // Now test insertion point for a child "Observation.status"
        IElementDefinitionAccessor childDef = new StubElementDefinition("Observation.status");
        java.lang.reflect.Method insertionMethod = ElementTreeBuilder.class.getDeclaredMethod(
                "determineInsertionPoint", ElementTreeNode.class, IElementDefinitionAccessor.class);
        insertionMethod.setAccessible(true);
        Object childInsertion = insertionMethod.invoke(builder, rootNode, childDef);
        // InsertionPoint is a private record – we can inspect its components via reflection
        java.lang.reflect.Method modeGetter = childInsertion.getClass().getDeclaredMethod("mode");
        java.lang.reflect.Method subIdGetter = childInsertion.getClass().getDeclaredMethod("subId");
        java.lang.reflect.Method parentGetter = childInsertion.getClass().getDeclaredMethod("parent");
        modeGetter.setAccessible(true);
        subIdGetter.setAccessible(true);
        parentGetter.setAccessible(true);
        assertEquals("InsertionMode should be CHILD", ElementTreeBuilder.InsertionMode.CHILD, modeGetter.invoke(childInsertion));
        assertEquals("subId should be 'status'", "status", subIdGetter.invoke(childInsertion));
        assertEquals("parent should be root node", rootNode, parentGetter.invoke(childInsertion));

        // Test insertion point for a slice "Observation.value:codeableConcept"
        IElementDefinitionAccessor sliceDef = new StubElementDefinition("Observation.value:codeableConcept");
        Object sliceInsertion = insertionMethod.invoke(builder, rootNode, sliceDef);
        assertEquals("InsertionMode should be SLICE", ElementTreeBuilder.InsertionMode.SLICE, modeGetter.invoke(sliceInsertion));
        assertEquals("subId should be 'codeableConcept'", "codeableConcept", subIdGetter.invoke(sliceInsertion));
        assertEquals("parent should be root node", rootNode, parentGetter.invoke(sliceInsertion));
    }

    /* ----------------------------------------------------------------------
     *  6. Private method: determineInsertionPoint – mismatched path should throw
     * ---------------------------------------------------------------------- */
    @Test
    public void testDetermineInsertionPoint_MismatchedPath_Throws() throws Exception {
        // Root element "Patient"
        IElementDefinitionAccessor rootDef = new StubElementDefinition("Patient");
        StubStructureDefinition sd = new StubStructureDefinition(
                "http://hl7.org/fhir/StructureDefinition/Patient",
                "Patient",
                null,
                List.of(rootDef),
                null
        );

        ElementTreeBuilder builder = createBuilder();

        java.lang.reflect.Method internalMethod = ElementTreeBuilder.class.getDeclaredMethod(
                "buildTreeInternal", ElementTree.class, IStructureDefinitionAccessor.class, Optional.class);
        internalMethod.setAccessible(true);
        ElementTree tree = new ElementTree(sd);
        ElementTreeNode rootNode = (ElementTreeNode) internalMethod.invoke(builder, tree, sd, Optional.empty());

        // Attempt to insert an element whose id does not start with the current root id
        IElementDefinitionAccessor unrelated = new StubElementDefinition("Observation.status");

        java.lang.reflect.Method insertionMethod = ElementTreeBuilder.class.getDeclaredMethod(
                "determineInsertionPoint", ElementTreeNode.class, IElementDefinitionAccessor.class);
        insertionMethod.setAccessible(true);

        try {
            insertionMethod.invoke(builder, rootNode, unrelated);
            fail("Expected IllegalStateException due to mismatched path");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof IllegalStateException);
            assertThat(e.getCause().getMessage(),
                    org.hamcrest.Matchers.containsString("completely different path"));
        }
    }
}
