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
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableCollection;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Unit tests for {@link ElementTreeBuilder}.  The tests use tiny handwritten stub
 * implementations of the accessor interfaces – no external mocking frameworks are
 * required and no production code is altered.
 */
public class ElementTreeBuilderTest {

    /* --------------------------------------------------------------------- *
     *  Simple stub implementations                                          *
     * --------------------------------------------------------------------- */

    /** Minimal {@link IElementDefinitionAccessor} that only supplies an {@code id}. */
    private static class StubElementDefinition implements IElementDefinitionAccessor {
        private final String id;

        StubElementDefinition(String id) { this.id = id; }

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

        // Methods from IBackboneTypeAccessor (super‑interface)
        @Override public Optional<String> getIdElement() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
        @Override public Optional<String> getModifierExtension() { return Optional.empty(); }
    }

    /** Minimal snapshot component that returns a fixed list of element definitions. */
    private static class StubSnapshotComponent implements IStructureDefinitionSnapshotComponentAccessor {
        private final List<IElementDefinitionAccessor> elements;

        StubSnapshotComponent(List<IElementDefinitionAccessor> elements) {
            this.elements = new ArrayList<>(elements);
        }

        @Override public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.copyOf(elements);
        }
    }

    /** Minimal differential component – behaves like a snapshot for the tests. */
    private static class StubDifferentialComponent implements IStructureDefinitionDifferentialComponentAccessor {
        private final List<IElementDefinitionAccessor> elements;

        StubDifferentialComponent(List<IElementDefinitionAccessor> elements) {
            this.elements = new ArrayList<>(elements);
        }

        @Override public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.copyOf(elements);
        }
    }

    /** Minimal structure definition accessor. */
    private static class StubStructureDefinition implements IStructureDefinitionAccessor {
        private final String url;
        private final String name;
        private final Optional<String> baseDefinition;
        private final Optional<StubSnapshotComponent> snapshot;
        private final Optional<StubDifferentialComponent> differential;

        StubStructureDefinition(String url,
                                String name,
                                Optional<String> baseDefinition,
                                Optional<StubSnapshotComponent> snapshot,
                                Optional<StubDifferentialComponent> differential) {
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
        @Override public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot() {
            return snapshot.map(s -> s);
        }
        @Override public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential() {
            return differential.map(d -> d);
        }
        @Override public ImmutableList<IExtensionAccessor> getExtensions() { return ImmutableList.of(); }
        @Override public ImmutableList<IExtensionAccessor> getModifierExtensions() { return ImmutableList.of(); }
    }

    /** Stub {@link IAccessorProvider} – only the methods used by the builder are needed. */
    private static class StubAccessorProvider implements IAccessorProvider {
        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) {
            throw new UnsupportedOperationException("Not needed in these tests");
        }
        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws UnresolvableURIException {
            throw new UnresolvableURIException("URI resolution not required for tests");
        }
        @Override public IValueSetAccessor provideValueSetAccessor(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public IValueSetAccessor provideValueSetAccessor(URI uri) throws UnresolvableURIException { throw new UnsupportedOperationException(); }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws UnresolvableURIException { throw new UnsupportedOperationException(); }
    }

    /** Stub {@link IFrameworkTypeLocator}.  All type‑resolution calls return empty collections. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        @Override public Optional<TypeName> determineType(URI resourceURI) { return Optional.empty(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element) { return ImmutableList.of(); }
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
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) throws java.net.URISyntaxException {
            return new URI(reference);
        }
        @Override public URI makeAbsoluteValueSetReference(String reference) throws java.net.URISyntaxException {
            return new URI(reference);
        }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { return Optional.empty(); }
    }

    /* --------------------------------------------------------------------- *
     *  Helper to build a simple StructureDefinition with the given ids.     *
     * --------------------------------------------------------------------- */
    private static StubStructureDefinition makeStructure(String url,
                                                         List<String> elementIds,
                                                         boolean includeDifferential,
                                                         Optional<String> baseDef) {
        List<IElementDefinitionAccessor> elements = elementIds.stream()
                .map(StubElementDefinition::new)
                .collect(Collectors.toList());

        StubSnapshotComponent snapshot = new StubSnapshotComponent(elements);
        Optional<StubDifferentialComponent> diff = includeDifferential
                ? Optional.of(new StubDifferentialComponent(elements))
                : Optional.empty();

        return new StubStructureDefinition(url, "TestStructure", baseDef, Optional.of(snapshot), diff);
    }

    /* --------------------------------------------------------------------- *
     *  Tests                                                               *
     * --------------------------------------------------------------------- */

    @Test
    public void testBuildElementTreeSimpleHierarchy() {
        // Structure: Patient -> Patient.name -> Patient.name.given
        List<String> ids = List.of("Patient", "Patient.name", "Patient.name.given");
        StubStructureDefinition struct = makeStructure("http://example.org/fhir/StructureDefinition/Patient",
                ids, true, Optional.empty());

        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(),
                                                            new StubFrameworkTypeLocator());

        IElementTree tree = builder.buildElementTree(struct);
        IElementTreeNode root = tree.getRootNode();

        assertNotNull("Root node must exist", root);
        assertEquals("Root id must be 'Patient'", "Patient", root.getId());
        assertEquals("Root base relationship must be NO_BASE", ElementBaseRelationship.NO_BASE, root.getBaseRelationship());

        // Verify child chain
        Optional<IElementTreeNode> nameNodeOpt = root.getChild("name");
        assertTrue("Patient should have a child named 'name'", nameNodeOpt.isPresent());
        IElementTreeNode nameNode = nameNodeOpt.get();
        assertEquals("Child id", "Patient.name", nameNode.getId());

        Optional<IElementTreeNode> givenNodeOpt = nameNode.getChild("given");
        assertTrue("Patient.name should have a child named 'given'", givenNodeOpt.isPresent());
        IElementTreeNode givenNode = givenNodeOpt.get();
        assertEquals("Grand‑child id", "Patient.name.given", givenNode.getId());

        // No slices anywhere in this simple model
        assertFalse(root.hasSlices());
        assertFalse(nameNode.hasSlices());
        assertFalse(givenNode.hasSlices());
    }

    @Test
    public void testDetermineLeadingIdFragment() throws Exception {
        // Use reflection to access the private method
        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(),
                                                            new StubFrameworkTypeLocator());
        Method method = ElementTreeBuilder.class.getDeclaredMethod("determineLeadingIdFragment", String.class);
        method.setAccessible(true);

        // No separator
        assertEquals("noSeparator", method.invoke(builder, "noSeparator"));

        // Dot only
        assertEquals("beforeDot", method.invoke(builder, "beforeDot.after"));

        // Colon only
        assertEquals("beforeColon", method.invoke(builder, "beforeColon:after"));

        // Both – dot comes first
        assertEquals("firstPart", method.invoke(builder, "firstPart.second:third"));

        // Both – colon comes first
        assertEquals("firstPart", method.invoke(builder, "firstPart:second.third"));
    }

    @Test
    public void testValidateStructuresMissingSnapshot() {
        // Structure without a snapshot – should trigger IllegalArgumentException
        StubStructureDefinition struct = new StubStructureDefinition(
                "http://example.org/fhir/StructureDefinition/Bad",
                "BadStructure",
                Optional.empty(),
                Optional.empty(),               // <-- no snapshot
                Optional.empty());

        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(),
                                                            new StubFrameworkTypeLocator());

        try {
            builder.buildElementTree(struct);
            fail("Expected IllegalArgumentException due to missing snapshot");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("No snapshot"));
        }
    }

    @Test
    public void testValidateStructuresMissingDifferentialWhenBaseProvided() {
        // Base structure with a snapshot (required)
        StubStructureDefinition base = makeStructure(
                "http://example.org/fhir/Base",
                List.of("Base", "Base.id"),
                false,
                Optional.empty());

        // Main structure with snapshot but *no* differential – illegal when a base is supplied
        StubStructureDefinition main = makeStructure(
                "http://example.org/fhir/Main",
                List.of("Main", "Main.id"),
                false,                     // <-- no differential
                Optional.empty());

        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(),
                                                            new StubFrameworkTypeLocator());

        try {
            builder.buildElementTree(main, base);
            fail("Expected IllegalArgumentException because differential is missing while base is provided");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("No differential"));
        }
    }

    @Test
    public void testBaseRelationshipWithoutBaseStructureIsNoBase() {
        // Simple single‑element structure
        StubStructureDefinition struct = makeStructure(
                "http://example.org/fhir/Single",
                List.of("Single"),
                true,
                Optional.empty());

        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(),
                                                            new StubFrameworkTypeLocator());

        IElementTree tree = builder.buildElementTree(struct);
        IElementTreeNode root = tree.getRootNode();

        assertEquals("Root node must have NO_BASE relationship when no base structure is supplied",
                     ElementBaseRelationship.NO_BASE,
                     root.getBaseRelationship());
    }

    @Test
    public void testSliceInsertionAndBaseRelationshipAdded() {
        // Create a structure that contains a slice: Patient.address:home, Patient.address:work
        List<String> ids = List.of(
                "Patient",
                "Patient.address",
                "Patient.address:home",
                "Patient.address:work"
        );
        StubStructureDefinition struct = makeStructure(
                "http://example.org/fhir/PatientWithSlices",
                ids,
                true,
                Optional.empty());

        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(),
                                                            new StubFrameworkTypeLocator());

        IElementTree tree = builder.buildElementTree(struct);
        IElementTreeNode root = tree.getRootNode();

        // Verify that "address" is a child of the root
        Optional<IElementTreeNode> addressNodeOpt = root.getChild("address");
        assertTrue("Address node must exist as a child", addressNodeOpt.isPresent());
        IElementTreeNode addressNode = addressNodeOpt.get();

        // Verify that two slices are attached to the address node
        assertTrue("Address node must have slices", addressNode.hasSlices());
        assertEquals("Two slices expected", 2, addressNode.getSlices().size());

        // The first slice should be ':home' with relationship ADDED (no base)
        IElementTreeNode homeSlice = addressNode.getSlice("home").orElseThrow();
        assertEquals("Slice id", "Patient.address:home", homeSlice.getId());
        assertEquals("Slice relationship should be ADDED", ElementBaseRelationship.ADDED, homeSlice.getBaseRelationship());

        // The second slice ':work' likewise
        IElementTreeNode workSlice = addressNode.getSlice("work").orElseThrow();
        assertEquals("Slice id", "Patient.address:work", workSlice.getId());
        assertEquals("Slice relationship should be ADDED", ElementBaseRelationship.ADDED, workSlice.getBaseRelationship());
    }

    @Test
    public void testDetermineInsertionPointThrowsOnMismatchedPath() throws Exception {
        // Build a tiny tree manually to provoke the IllegalStateException path.
        StubStructureDefinition struct = makeStructure(
                "http://example.org/fhir/BadPath",
                List.of("Root", "Root.child"),
                true,
                Optional.empty());

        ElementTreeBuilder builder = new ElementTreeBuilder(new StubAccessorProvider(),
                                                            new StubFrameworkTypeLocator());

        // Build the tree – it will succeed because the IDs are consistent.
        IElementTree tree = builder.buildElementTree(struct);
        IElementTreeNode root = tree.getRootNode();

        // Now create an element whose id does NOT start with the root id.
        IElementDefinitionAccessor rogueElement = new StubElementDefinition("OtherRoot.something");

        // Use reflection to invoke the private determineInsertionPoint method.
        Method method = ElementTreeBuilder.class.getDeclaredMethod(
                "determineInsertionPoint", ElementTreeNode.class, IElementDefinitionAccessor.class);
        method.setAccessible(true);

        try {
            method.invoke(builder, (ElementTreeNode) root, rogueElement);
            fail("Expected IllegalStateException because the new id does not start with the current node id");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            assertTrue(ite.getCause() instanceof IllegalStateException);
            assertTrue(ite.getCause().getMessage().contains("completely different path"));
        }
    }
}
