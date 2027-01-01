package de.fhlintstone.fhir.elements;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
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
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableCollection;
import org.junit.Test;

import java.lang.reflect.Method;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;

import static org.junit.Assert.*;

public class ElementTreeBuilderTest {

    /* ----------------------------------------------------------------------
     * Simple stub implementations for the various accessor interfaces.
     * ---------------------------------------------------------------------- */

    /** Minimal {@link IElementDefinitionAccessor} that only stores an id. */
    private static class StubElementDefinition implements IElementDefinitionAccessor {
        private final String id;

        StubElementDefinition(String id) {
            this.id = Objects.requireNonNull(id);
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
        // methods from IBackboneTypeAccessor (super‑interface) – all empty
        @Override public Optional<String> getExtension() { return Optional.empty(); }
        @Override public Optional<String> getIdElement() { return Optional.empty(); }
        @Override public Optional<String> getModifierExtension() { return Optional.empty(); }
        @Override public Optional<String> getValue() { return Optional.empty(); }
        @Override public Optional<String> getUrl() { return Optional.empty(); }
    }

    /** Minimal snapshot component that just returns a list of element definitions. */
    private static class StubSnapshot implements IStructureDefinitionSnapshotComponentAccessor {
        private final ImmutableList<IElementDefinitionAccessor> elements;

        StubSnapshot(List<IElementDefinitionAccessor> elements) {
            this.elements = ImmutableList.copyOf(elements);
        }

        @Override public ImmutableList<IElementDefinitionAccessor> getElement() { return elements; }
    }

    /** Minimal differential component – behaves exactly like the snapshot for the tests. */
    private static class StubDifferential implements IStructureDefinitionDifferentialComponentAccessor {
        private final ImmutableList<IElementDefinitionAccessor> elements;

        StubDifferential(List<IElementDefinitionAccessor> elements) {
            this.elements = ImmutableList.copyOf(elements);
        }

        @Override public ImmutableList<IElementDefinitionAccessor> getElement() { return elements; }
    }

    /** Minimal structure definition accessor. */
    private static class StubStructureDefinition implements IStructureDefinitionAccessor {
        private final String url;
        private final String name;
        private final Optional<String> baseDefinition;
        private final Optional<StubSnapshot> snapshot;
        private final Optional<StubDifferential> differential;

        StubStructureDefinition(String url,
                                String name,
                                Optional<String> baseDefinition,
                                Optional<StubSnapshot> snapshot,
                                Optional<StubDifferential> differential) {
            this.url = url;
            this.name = name;
            this.baseDefinition = baseDefinition;
            this.snapshot = snapshot;
            this.differential = differential;
        }

        @Override public Optional<String> getName() { return Optional.ofNullable(name); }
        @Override public Optional<String> getUrl() { return Optional.ofNullable(url); }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public Optional<String> getType() { return Optional.empty(); }
        @Override public Optional<String> getBaseDefinition() { return baseDefinition; }
        @Override public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot() { return snapshot.map(s -> s); }
        @Override public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential() { return differential.map(d -> d); }
        @Override public ImmutableList<IExtensionAccessor> getExtensions() { return ImmutableList.of(); }
        @Override public ImmutableList<IExtensionAccessor> getModifierExtensions() { return ImmutableList.of(); }
        // methods from IMetadataResourceAccessor – all empty
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getMeta() { return Optional.empty(); }
        @Override public Optional<String> getImplicitRules() { return Optional.empty(); }
        @Override public Optional<String> getLanguage() { return Optional.empty(); }
    }

    /** Stub {@link IFrameworkTypeLocator}. Returns an empty collection for model types and
     * simply returns the supplied URI for {@code makeAbsoluteStructureDefinitionReference}. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        @Override public Optional<TypeName> determineType(URI resourceURI) { return Optional.empty(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element) { return ImmutableList.of(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element, java.util.function.Function<URI, Optional<TypeName>> preferredTypeMapper) { return ImmutableList.of(); }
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
        @Override public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException {
            return new URI(reference);
        }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { return Optional.empty(); }
    }

    /** Stub {@link IAccessorProvider}. Only supports {@code provideStructureDefinitionAccessor(URI)}. */
    private static class StubAccessorProvider implements IAccessorProvider {
        private final Map<URI, IStructureDefinitionAccessor> map = new HashMap<>();

        void register(URI uri, IStructureDefinitionAccessor accessor) {
            map.put(uri, accessor);
        }

        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws UnresolvableURIException {
            IStructureDefinitionAccessor acc = map.get(uri);
            if (acc == null) {
                throw new UnresolvableURIException("URI not known: " + uri);
            }
            return acc;
        }
        @Override public IValueSetAccessor provideValueSetAccessor(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public IValueSetAccessor provideValueSetAccessor(URI uri) throws UnresolvableURIException { throw new UnsupportedOperationException(); }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws UnresolvableURIException { throw new UnsupportedOperationException(); }
    }

    /* ----------------------------------------------------------------------
     * Helper to invoke private methods via reflection.
     * ---------------------------------------------------------------------- */
    private static Object invokePrivate(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /* ----------------------------------------------------------------------
     * 1. Basic tree building – root only
     * ---------------------------------------------------------------------- */
    @Test
    public void testBuildTreeRootOnly() {
        // structure with a single element "Patient"
        StubElementDefinition rootEl = new StubElementDefinition("Patient");
        StubSnapshot snapshot = new StubSnapshot(Collections.singletonList(rootEl));
        StubStructureDefinition struct = new StubStructureDefinition(
                "http://example.org/fhir/StructureDefinition/Patient",
                "Patient",
                Optional.empty(),
                Optional.of(snapshot),
                Optional.empty());

        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(),
                new StubFrameworkTypeLocator());

        IElementTree tree = builder.buildElementTree(struct);
        IElementTreeNode root = tree.getRootNode();

        assertNotNull(root);
        assertEquals("Patient", root.getId());
        assertEquals("Patient", root.getLocalName());
        assertFalse(root.getSliceName().isPresent());
        // No base – relationship must be NO_BASE
        assertEquals(ElementBaseRelationship.NO_BASE, root.getBaseRelationship());
        // No children
        assertFalse(root.hasChildren());
    }

    /* ----------------------------------------------------------------------
     * 2. Tree with a child element (".")
     * ---------------------------------------------------------------------- */
    @Test
    public void testBuildTreeWithChild() {
        StubElementDefinition rootEl = new StubElementDefinition("Patient");
        StubElementDefinition childEl = new StubElementDefinition("Patient.name");
        StubSnapshot snapshot = new StubSnapshot(Arrays.asList(rootEl, childEl));
        StubStructureDefinition struct = new StubStructureDefinition(
                "http://example.org/fhir/StructureDefinition/Patient",
                "Patient",
                Optional.empty(),
                Optional.of(snapshot),
                Optional.empty());

        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(),
                new StubFrameworkTypeLocator());

        IElementTree tree = builder.buildElementTree(struct);
        IElementTreeNode root = tree.getRootNode();
        IElementTreeNode child = root.getChild("name").orElse(null);

        assertNotNull(child);
        assertEquals("Patient.name", child.getId());
        assertEquals("name", child.getLocalName());
        assertEquals(root, child.getParent().orElse(null));
        assertEquals(ElementBaseRelationship.NO_BASE, child.getBaseRelationship());
    }

    /* ----------------------------------------------------------------------
     * 3. Tree with a slice element (":")
     * ---------------------------------------------------------------------- */
    @Test
    public void testBuildTreeWithSlice() {
        // Patient -> name -> slice :given
        StubElementDefinition root = new StubElementDefinition("Patient");
        StubElementDefinition name = new StubElementDefinition("Patient.name");
        StubElementDefinition slice = new StubElementDefinition("Patient.name:given");
        StubSnapshot snapshot = new StubSnapshot(Arrays.asList(root, name, slice));
        StubStructureDefinition struct = new StubStructureDefinition(
                "http://example.org/fhir/StructureDefinition/Patient",
                "Patient",
                Optional.empty(),
                Optional.of(snapshot),
                Optional.empty());

        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(),
                new StubFrameworkTypeLocator());

        IElementTree tree = builder.buildElementTree(struct);
        IElementTreeNode nameNode = tree.getRootNode().getChild("name").orElse(null);
        assertNotNull(nameNode);
        IElementTreeNode sliceNode = nameNode.getSlice("given").orElse(null);
        assertNotNull(sliceNode);
        // Slice nodes keep the parent's local name but expose a slice name
        assertEquals("Patient.name:given", sliceNode.getId());
        assertEquals("name", sliceNode.getLocalName());
        assertTrue(sliceNode.getSliceName().isPresent());
        assertEquals("given", sliceNode.getSliceName().get());
    }

    /* ----------------------------------------------------------------------
     * 4. determineLeadingIdFragment – private method
     * ---------------------------------------------------------------------- */
    @Test
    public void testDetermineLeadingIdFragment() throws Exception {
        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(),
                new StubFrameworkTypeLocator());

        // No separator
        assertEquals("foo", invokePrivate(builder, "determineLeadingIdFragment",
                new Class[]{String.class}, "foo"));
        // Dot only
        assertEquals("foo", invokePrivate(builder, "determineLeadingIdFragment",
                new Class[]{String.class}, "foo.bar"));
        // Colon only
        assertEquals("foo", invokePrivate(builder, "determineLeadingIdFragment",
                new Class[]{String.class}, "foo:bar"));
        // Both – pick the earlier position
        assertEquals("foo", invokePrivate(builder, "determineLeadingIdFragment",
                new Class[]{String.class}, "foo.bar:baz"));
    }

    /* ----------------------------------------------------------------------
     * 5. validateStructures – missing snapshot should throw
     * ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testValidateStructuresMissingSnapshot() {
        StubStructureDefinition struct = new StubStructureDefinition(
                "http://example.org/fhir/StructureDefinition/NoSnapshot",
                "NoSnapshot",
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(),
                new StubFrameworkTypeLocator());

        // invoke the private method directly; it will throw IllegalArgumentException
        try {
            invokePrivate(builder, "validateStructures",
                    new Class[]{IStructureDefinitionAccessor.class, Optional.class},
                    struct, Optional.empty());
        } catch (Exception e) {
            // unwrap the reflection‑wrapped exception
            throw (RuntimeException) e.getCause();
        }
    }

    /* ----------------------------------------------------------------------
     * 6. Base relationship handling (ADDED, UNCHANGED, CHANGED, NO_BASE)
     * ---------------------------------------------------------------------- */
    @Test
    public void testBaseRelationshipScenarios() throws Exception {
        // ----- Base structure -----
        StubElementDefinition baseRoot = new StubElementDefinition("Patient");
        StubElementDefinition baseName = new StubElementDefinition("Patient.name");
        StubSnapshot baseSnap = new StubSnapshot(Arrays.asList(baseRoot, baseName));
        StubStructureDefinition baseStruct = new StubStructureDefinition(
                "http://example.org/fhir/StructureDefinition/PatientBase",
                "PatientBase",
                Optional.empty(),
                Optional.of(baseSnap),
                Optional.empty());

        // ----- Derived structure -----
        // Contains root, name (unchanged), and a new child birthDate (added)
        // Differential contains only the new element to mark it as CHANGED when present
        StubElementDefinition derivedRoot = new StubElementDefinition("Patient");
        StubElementDefinition derivedName = new StubElementDefinition("Patient.name");
        StubElementDefinition derivedBirth = new StubElementDefinition("Patient.birthDate");
        StubSnapshot derivedSnap = new StubSnapshot(Arrays.asList(derivedRoot, derivedName, derivedBirth));
        StubDifferential derivedDiff = new StubDifferential(Collections.singletonList(derivedBirth));
        StubStructureDefinition derivedStruct = new StubStructureDefinition(
                "http://example.org/fhir/StructureDefinition/PatientDerived",
                "PatientDerived",
                Optional.of("http://example.org/fhir/StructureDefinition/PatientBase"),
                Optional.of(derivedSnap),
                Optional.of(derivedDiff));

        // Register both structures in the stub accessor provider so that the builder can resolve the base URI
        StubAccessorProvider accessorProvider = new StubAccessorProvider();
        accessorProvider.register(new URI("http://example.org/fhir/StructureDefinition/PatientBase"), baseStruct);
        accessorProvider.register(new URI("http://example.org/fhir/StructureDefinition/PatientDerived"), derivedStruct);

        ElementTreeBuilder builder = new ElementTreeBuilder(accessorProvider, new StubFrameworkTypeLocator());

        // Build the tree with a base structure – this exercises the full base‑relationship logic
        IElementTree tree = builder.buildElementTree(derivedStruct, baseStruct);
        IElementTreeNode root = tree.getRootNode();
        IElementTreeNode nameNode = root.getChild("name").orElse(null);
        IElementTreeNode birthNode = root.getChild("birthDate").orElse(null);

        // Root – present in base, not in differential → UNCHANGED
        assertEquals(ElementBaseRelationship.UNCHANGED, root.getBaseRelationship());

        // Name – present in base, not in differential → UNCHANGED
        assertNotNull(nameNode);
        assertEquals(ElementBaseRelationship.UNCHANGED, nameNode.getBaseRelationship());

        // BirthDate – not present in base, present in differential → ADDED (because insertion mode is CHILD)
        assertNotNull(birthNode);
        assertEquals(ElementBaseRelationship.ADDED, birthNode.getBaseRelationship());
    }

    /* ----------------------------------------------------------------------
     * 7. determineInsertionPoint error handling – mismatching path
     * ---------------------------------------------------------------------- */
    @Test(expected = IllegalStateException.class)
    public void testDetermineInsertionPointMismatchedPath() throws Exception {
        // Build a minimal root node manually
        StubElementDefinition rootEl = new StubElementDefinition("Patient");
        StubSnapshot snapshot = new StubSnapshot(Collections.singletonList(rootEl));
        StubStructureDefinition struct = new StubStructureDefinition(
                "http://example.org/fhir/StructureDefinition/Patient",
                "Patient",
                Optional.empty(),
                Optional.of(snapshot),
                Optional.empty());

        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(),
                new StubFrameworkTypeLocator());

        // Need a real ElementTree instance for the builder's node builder
        ElementTree tree = new ElementTree(struct);
        ElementTreeNode rootNode = ElementTreeNode.builder()
                .withTree(tree)
                .withSnapshotElement(rootEl)
                .withLocalName("Patient")
                .withDifferentialElement(Optional.empty())
                .withBaseElement(Optional.empty())
                .withBaseRelationship(ElementBaseRelationship.NO_BASE)
                .build();

        // Create a snapshot element whose id does NOT start with the current node's id
        StubElementDefinition unrelated = new StubElementDefinition("Observation.status");

        // invoke private method
        invokePrivate(builder, "determineInsertionPoint",
                new Class[]{ElementTreeNode.class, IElementDefinitionAccessor.class},
                rootNode, unrelated);
    }
}
