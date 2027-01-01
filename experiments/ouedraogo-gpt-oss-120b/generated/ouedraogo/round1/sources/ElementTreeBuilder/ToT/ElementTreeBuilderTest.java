package de.fhlintstone.fhir.elements;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;


import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableCollection;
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
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import org.junit.Test;

import java.lang.reflect.Method;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;

import static org.junit.Assert.*;

public class ElementTreeBuilderTest {

    /* -------------------------------------------------------------
     * Helper stub implementations – they implement only the methods
     * required for the tests.
     * ------------------------------------------------------------- */

    /** Minimal {@link IElementDefinitionAccessor} implementation */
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

        // IBackboneTypeAccessor methods (no‑op defaults)
        @Override public Optional<String> getExtensionUrl() { return Optional.empty(); }
        @Override public ImmutableList<IExtensionAccessor> getExtension() { return ImmutableList.of(); }
        @Override public ImmutableList<IExtensionAccessor> getModifierExtension() { return ImmutableList.of(); }
    }

    /** Minimal {@link IStructureDefinitionSnapshotComponentAccessor} implementation */
    private static class StubSnapshot implements IStructureDefinitionSnapshotComponentAccessor {
        private final List<IElementDefinitionAccessor> elements;

        StubSnapshot(List<IElementDefinitionAccessor> elements) {
            this.elements = elements;
        }

        @Override public List<IElementDefinitionAccessor> getElement() { return elements; }
    }

    /** Minimal {@link IStructureDefinitionDifferentialComponentAccessor} implementation */
    private static class StubDifferential implements IStructureDefinitionDifferentialComponentAccessor {
        private final List<IElementDefinitionAccessor> elements;

        StubDifferential(List<IElementDefinitionAccessor> elements) {
            this.elements = elements;
        }

        @Override public List<IElementDefinitionAccessor> getElement() { return elements; }
    }

    /** Minimal {@link IStructureDefinitionAccessor} implementation */
    private static class StubStructureDefinition implements IStructureDefinitionAccessor {
        private final String name;
        private final String url;
        private final Optional<String> baseDefinition;
        private final Optional<StubSnapshot> snapshot;
        private final Optional<StubDifferential> differential;

        StubStructureDefinition(String name,
                                String url,
                                Optional<String> baseDefinition,
                                Optional<StubSnapshot> snapshot,
                                Optional<StubDifferential> differential) {
            this.name = name;
            this.url = url;
            this.baseDefinition = baseDefinition;
            this.snapshot = snapshot;
            this.differential = differential;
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

        // IMetadataResourceAccessor methods (no‑op defaults)
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getVersion() { return Optional.empty(); }
        @Override public Optional<String> getStatus() { return Optional.empty(); }
        @Override public Optional<String> getExperimental() { return Optional.empty(); }
        @Override public Optional<String> getDate() { return Optional.empty(); }
        @Override public Optional<String> getPublisher() { return Optional.empty(); }
        @Override public ImmutableList<IExtensionAccessor> getExtension() { return ImmutableList.of(); }
        @Override public ImmutableList<IExtensionAccessor> getModifierExtension() { return ImmutableList.of(); }
    }

    /** Stub for {@link IFrameworkTypeLocator}. Returns empty type collections and
     * a trivial implementation of {@code makeAbsoluteStructureDefinitionReference}. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        @Override public Optional<TypeName> determineType(URI resourceURI) { return Optional.empty(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element) {
            return ImmutableList.of();
        }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element,
                                                                            java.util.function.Function<URI, Optional<TypeName>> preferredTypeMapper) {
            return ImmutableList.of();
        }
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
            return new URI(reference);
        }
        @Override public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException { return new URI(reference); }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { return Optional.empty(); }
    }

    /** Stub for {@link IAccessorProvider}. It simply returns the structure definition
     * supplied to the builder when asked for a URI that matches its {@code url}. */
    private static class StubAccessorProvider implements IAccessorProvider {
        private final Map<String, IStructureDefinitionAccessor> registry = new HashMap<>();

        void register(IStructureDefinitionAccessor sd) {
            sd.getUrl().ifPresent(u -> registry.put(u, sd));
        }

        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) {
            throw new UnsupportedOperationException("Not needed for tests");
        }

        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws UnresolvableURIException {
            IStructureDefinitionAccessor sd = registry.get(uri.toString());
            if (sd == null) throw new UnresolvableURIException("Unknown URI: " + uri);
            return sd;
        }

        @Override public IValueSetAccessor provideValueSetAccessor(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public IValueSetAccessor provideValueSetAccessor(URI uri) throws UnresolvableURIException { throw new UnsupportedOperationException(); }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws UnresolvableURIException { throw new UnsupportedOperationException(); }
    }

    /* -------------------------------------------------------------
     * 1. Simple tree without a base structure
     * ------------------------------------------------------------- */
    @Test
    public void testBuildElementTreeWithoutBase() {
        // snapshot: Patient (root) + Patient.name (child)
        StubElementDefinition root = new StubElementDefinition("Patient");
        StubElementDefinition child = new StubElementDefinition("Patient.name");
        StubSnapshot snapshot = new StubSnapshot(List.of(root, child));

        StubStructureDefinition structure = new StubStructureDefinition(
                "Patient", "http://example.org/fhir/StructureDefinition/Patient",
                Optional.empty(),
                Optional.of(snapshot),
                Optional.empty() // no differential
        );

        StubAccessorProvider accessorProvider = new StubAccessorProvider();
        accessorProvider.register(structure);
        StubFrameworkTypeLocator typeLocator = new StubFrameworkTypeLocator();

        ElementTreeBuilder builder = new ElementTreeBuilder(accessorProvider, typeLocator);
        IElementTree tree = builder.buildElementTree(structure);

        // root assertions
        IElementTreeNode rootNode = tree.getRootNode();
        assertEquals("Patient", rootNode.getId());
        assertEquals(ElementBaseRelationship.NO_BASE, rootNode.getBaseRelationship());

        // child assertions
        Optional<IElementTreeNode> optChild = rootNode.getChild("name");
        assertTrue(optChild.isPresent());
        IElementTreeNode childNode = optChild.get();
        assertEquals("Patient.name", childNode.getId());
        assertEquals(ElementBaseRelationship.NO_BASE, childNode.getBaseRelationship());
    }

    /* -------------------------------------------------------------
     * 2. Tree with a base structure and a differential (added,
     *    changed, unchanged elements)
     * ------------------------------------------------------------- */
    @Test
    public void testBuildElementTreeWithBaseAndDifferential() {
        // ----- Base definition (snapshot only) -----
        StubElementDefinition baseRoot = new StubElementDefinition("Patient");
        StubElementDefinition baseName = new StubElementDefinition("Patient.name");
        StubSnapshot baseSnapshot = new StubSnapshot(List.of(baseRoot, baseName));

        StubStructureDefinition baseStructure = new StubStructureDefinition(
                "PatientBase",
                "http://example.org/fhir/StructureDefinition/PatientBase",
                Optional.empty(),
                Optional.of(baseSnapshot),
                Optional.empty()
        );

        // ----- Current definition (snapshot) -----
        // root, name (changed), address (added)
        StubElementDefinition curRoot = new StubElementDefinition("Patient");
        StubElementDefinition curName = new StubElementDefinition("Patient.name");
        StubElementDefinition curAddress = new StubElementDefinition("Patient.address");
        StubSnapshot curSnapshot = new StubSnapshot(List.of(curRoot, curName, curAddress));

        // differential: name (changed) and address (added)
        StubDifferential curDifferential = new StubDifferential(List.of(curName, curAddress));

        StubStructureDefinition curStructure = new StubStructureDefinition(
                "PatientDerived",
                "http://example.org/fhir/StructureDefinition/PatientDerived",
                Optional.of("http://example.org/fhir/StructureDefinition/PatientBase"),
                Optional.of(curSnapshot),
                Optional.of(curDifferential)
        );

        // Register both structures so that the builder can resolve the base definition URI
        StubAccessorProvider accessorProvider = new StubAccessorProvider();
        accessorProvider.register(baseStructure);
        accessorProvider.register(curStructure);
        StubFrameworkTypeLocator typeLocator = new StubFrameworkTypeLocator();

        ElementTreeBuilder builder = new ElementTreeBuilder(accessorProvider, typeLocator);
        IElementTree tree = builder.buildElementTree(curStructure, baseStructure);

        // root node – present in base and not in differential → UNCHANGED
        IElementTreeNode rootNode = tree.getRootNode();
        assertEquals("Patient", rootNode.getId());
        assertEquals(ElementBaseRelationship.UNCHANGED, rootNode.getBaseRelationship());

        // name node – present in base and also in differential → CHANGED
        Optional<IElementTreeNode> optName = rootNode.getChild("name");
        assertTrue(optName.isPresent());
        IElementTreeNode nameNode = optName.get();
        assertEquals("Patient.name", nameNode.getId());
        assertEquals(ElementBaseRelationship.CHANGED, nameNode.getBaseRelationship());

        // address node – not present in base → ADDED
        Optional<IElementTreeNode> optAddr = rootNode.getChild("address");
        assertTrue(optAddr.isPresent());
        IElementTreeNode addrNode = optAddr.get();
        assertEquals("Patient.address", addrNode.getId());
        assertEquals(ElementBaseRelationship.ADDED, addrNode.getBaseRelationship());
    }

    /* -------------------------------------------------------------
     * 3. Validation – missing snapshot in the primary structure
     * ------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testValidateStructuresMissingSnapshotThrows() {
        StubStructureDefinition broken = new StubStructureDefinition(
                "Broken", "http://example.org/fhir/StructureDefinition/Broken",
                Optional.empty(),
                Optional.empty(), // missing snapshot
                Optional.empty()
        );

        StubAccessorProvider accessorProvider = new StubAccessorProvider();
        StubFrameworkTypeLocator typeLocator = new StubFrameworkTypeLocator();
        ElementTreeBuilder builder = new ElementTreeBuilder(accessorProvider, typeLocator);

        // Directly invoke the private validateStructures method via reflection
        invokeValidateStructures(builder, broken, Optional.empty());
    }

    /* -------------------------------------------------------------
     * 4. Validation – missing snapshot in the base structure
     * ------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testValidateStructuresMissingBaseSnapshotThrows() {
        // primary structure (valid snapshot)
        StubElementDefinition root = new StubElementDefinition("Patient");
        StubSnapshot primarySnap = new StubSnapshot(List.of(root));
        StubStructureDefinition primary = new StubStructureDefinition(
                "Patient", "http://example.org/fhir/StructureDefinition/Patient",
                Optional.empty(),
                Optional.of(primarySnap),
                Optional.empty()
        );

        // base structure without snapshot
        StubStructureDefinition base = new StubStructureDefinition(
                "Base", "http://example.org/fhir/StructureDefinition/Base",
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );

        StubAccessorProvider accessorProvider = new StubAccessorProvider();
        StubFrameworkTypeLocator typeLocator = new StubFrameworkTypeLocator();
        ElementTreeBuilder builder = new ElementTreeBuilder(accessorProvider, typeLocator);

        invokeValidateStructures(builder, primary, Optional.of(base));
    }

    /* -------------------------------------------------------------
     * 5. Validation – base present but differential missing
     * ------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testValidateStructuresMissingDifferentialThrows() {
        // base structure (has snapshot)
        StubElementDefinition baseRoot = new StubElementDefinition("Base");
        StubSnapshot baseSnap = new StubSnapshot(List.of(baseRoot));
        StubStructureDefinition base = new StubStructureDefinition(
                "Base", "http://example.org/fhir/StructureDefinition/Base",
                Optional.empty(),
                Optional.of(baseSnap),
                Optional.empty()
        );

        // primary structure (snapshot only, no differential)
        StubElementDefinition curRoot = new StubElementDefinition("Patient");
        StubSnapshot curSnap = new StubSnapshot(List.of(curRoot));
        StubStructureDefinition cur = new StubStructureDefinition(
                "Patient", "http://example.org/fhir/StructureDefinition/Patient",
                Optional.of("http://example.org/fhir/StructureDefinition/Base"),
                Optional.of(curSnap),
                Optional.empty() // missing differential
        );

        StubAccessorProvider accessorProvider = new StubAccessorProvider();
        StubFrameworkTypeLocator typeLocator = new StubFrameworkTypeLocator();
        ElementTreeBuilder builder = new ElementTreeBuilder(accessorProvider, typeLocator);

        invokeValidateStructures(builder, cur, Optional.of(base));
    }

    /* -------------------------------------------------------------
     * 6. Private helper: determineLeadingIdFragment
     * ------------------------------------------------------------- */
    @Test
    public void testDetermineLeadingIdFragmentVarious() throws Exception {
        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(),
                                                            new StubFrameworkTypeLocator());

        Method m = ElementTreeBuilder.class.getDeclaredMethod("determineLeadingIdFragment", String.class);
        m.setAccessible(true);

        assertEquals("name", m.invoke(builder, "name"));
        assertEquals("name", m.invoke(builder, "name.first"));
        assertEquals("name", m.invoke(builder, "name:first"));
        assertEquals("name", m.invoke(builder, "name.first:sub"));
        assertEquals("name", m.invoke(builder, "name:first.second"));
    }

    /* -------------------------------------------------------------
     * 7. Slice handling – ensure a slice node is created correctly
     * ------------------------------------------------------------- */
    @Test
    public void testSliceInsertionCreatesSliceNode() {
        // root element
        StubElementDefinition root = new StubElementDefinition("Patient");
        // slice element (uses colon)
        StubElementDefinition slice = new StubElementDefinition("Patient:active");
        // child after slice
        StubElementDefinition child = new StubElementDefinition("Patient.name");

        StubSnapshot snapshot = new StubSnapshot(List.of(root, slice, child));

        StubStructureDefinition structure = new StubStructureDefinition(
                "Patient", "http://example.org/fhir/StructureDefinition/Patient",
                Optional.empty(),
                Optional.of(snapshot),
                Optional.empty()
        );

        StubAccessorProvider accessorProvider = new StubAccessorProvider();
        accessorProvider.register(structure);
        StubFrameworkTypeLocator typeLocator = new StubFrameworkTypeLocator();

        ElementTreeBuilder builder = new ElementTreeBuilder(accessorProvider, typeLocator);
        IElementTree tree = builder.buildElementTree(structure);

        IElementTreeNode rootNode = tree.getRootNode();
        // slice should be present
        Optional<IElementTreeNode> optSlice = rootNode.getSlice("active");
        assertTrue("Slice node should have been created", optSlice.isPresent());
        IElementTreeNode sliceNode = optSlice.get();
        assertEquals("Patient:active", sliceNode.getId());

        // child after slice should still be a child of the root (not of the slice)
        Optional<IElementTreeNode> optChild = rootNode.getChild("name");
        assertTrue(optChild.isPresent());
        assertEquals("Patient.name", optChild.get().getId());
    }

    /* -------------------------------------------------------------
     * Utility: invoke private validateStructures via reflection.
     * ------------------------------------------------------------- */
    private void invokeValidateStructures(ElementTreeBuilder builder,
                                           IStructureDefinitionAccessor sd,
                                           Optional<IStructureDefinitionAccessor> base) {
        try {
            Method m = ElementTreeBuilder.class.getDeclaredMethod(
                    "validateStructures",
                    IStructureDefinitionAccessor.class,
                    Optional.class);
            m.setAccessible(true);
            m.invoke(builder, sd, base);
        } catch (Exception e) {
            // unwrap InvocationTargetException to rethrow the original IllegalArgumentException
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            } else {
                throw new RuntimeException(e);
            }
        }
    }
}
