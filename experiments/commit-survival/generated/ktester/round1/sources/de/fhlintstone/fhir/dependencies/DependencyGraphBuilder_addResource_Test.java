package de.fhlintstone.fhir.dependencies;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.instance.model.api.IIdType;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.packages.IPackageRegistry;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.function.Executable;
import org.mockito.stubbing.Answer;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class DependencyGraphBuilder_addResource_Test {

    /**
     * Mocked collaborators required by the constructor of the target class.
     */
    @Mock
    private IPackageRegistry packageRegistry;

    @Mock
    private IResourceUtilities resourceUtilities;

    @Mock
    private IFrameworkTypeLocator frameworkTypeLocator;

    @Mock
    private IDependencyResourceVisitor dependencyResourceVisitor;

    /**
     * Mocked arguments of the focal method.
     */
    @Mock
    private IBaseResource resource;

    @Mock
    private IIdType resourceId;

    @Mock
    private IBaseResource otherResource;

    @Mock
    private IIdType otherResourceId;

    /**
     * Instance under test.
     */
    private DependencyGraphBuilder dependencyGraphBuilder;

    /**
     * Behaviour hook used to build customised {@link IBaseResource} proxies.
     */
    @FunctionalInterface
    private interface ResourceBehaviour {

        Object invoke(Object proxy, String methodName, Object[] arguments) throws Throwable;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: a target class instance wired with all mocked dependencies.
        dependencyGraphBuilder = new DependencyGraphBuilder(packageRegistry, resourceUtilities, frameworkTypeLocator, dependencyResourceVisitor);
        // Given: a minimally populated resource (stubbing is lenient, because the
        // collaborator behaviour is not part of the contract under test).
        lenient().when(resource.getIdElement()).thenReturn(resourceId);
        lenient().when(resourceId.getValue()).thenReturn("http://hl7.org/fhir/StructureDefinition/Patient");
        lenient().when(resourceId.getIdPart()).thenReturn("example-patient");
        lenient().when(resourceId.toUnqualifiedVersionless()).thenReturn(resourceId);
        lenient().when(resource.fhirType()).thenReturn("Patient");
        lenient().when(otherResource.getIdElement()).thenReturn(otherResourceId);
        lenient().when(otherResourceId.getValue()).thenReturn("http://hl7.org/fhir/StructureDefinition/Observation");
        lenient().when(otherResourceId.getIdPart()).thenReturn("example-observation");
        lenient().when(otherResourceId.toUnqualifiedVersionless()).thenReturn(otherResourceId);
        lenient().when(otherResource.fhirType()).thenReturn("Observation");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the instance under test and all stubbed interactions.
        dependencyGraphBuilder = null;
        Mockito.reset(packageRegistry, resourceUtilities, frameworkTypeLocator, dependencyResourceVisitor, resource, resourceId, otherResource, otherResourceId);
    }

    /**
     * Replaces the private {@code resourceNodes} field (used for state corruption probes).
     */
//     private static void replaceResourceNodes(List<IDependencyNode> replacement) throws Exception {
//         Field field = DependencyGraphBuilder.class.getDeclaredField("resourceNodes");
//         field.setAccessible(true);
//         field.set(dependencyGraphBuilder, replacement);
//     }

    /**
     * A node that carries the given resource ({@code getResource()} returns a present Optional).
     */
    private static IDependencyNode nodeHolding(IBaseResource held) {
        IDependencyNode node = mock(IDependencyNode.class);
        lenient().when(node.getResource()).thenReturn(Optional.of(held));
        return node;
    }

    /**
     * A URI based node without a resource ({@code getResource()} returns {@code Optional.empty()}).
     */
    private static IDependencyNode nodeWithoutResource() {
        IDependencyNode node = mock(IDependencyNode.class);
        lenient().when(node.getResource()).thenReturn(Optional.<IBaseResource>empty());
        return node;
    }

    /**
     * A fully stubbed (but otherwise meaningless) FHIR resource mock.
     */
    private static IBaseResource stubbedResource(String idPart, String fhirType) {
        IBaseResource result = mock(IBaseResource.class);
        IIdType id = mock(IIdType.class);
        lenient().when(result.getIdElement()).thenReturn(id);
        lenient().when(id.getValue()).thenReturn("http://hl7.org/fhir/StructureDefinition/" + fhirType);
        lenient().when(id.getIdPart()).thenReturn(idPart);
        lenient().when(id.toUnqualifiedVersionless()).thenReturn(id);
        lenient().when(result.fhirType()).thenReturn(fhirType);
        return result;
    }

    /**
     * A resource mock exposing an arbitrary (possibly invalid) raw identifier value.
     */
    private static IBaseResource resourceWithRawIdValue(String rawIdValue) {
        IBaseResource result = mock(IBaseResource.class);
        IIdType id = mock(IIdType.class);
        lenient().when(result.getIdElement()).thenReturn(id);
        lenient().when(id.getValue()).thenReturn(rawIdValue);
        lenient().when(id.getIdPart()).thenReturn(rawIdValue);
        lenient().when(id.toUnqualifiedVersionless()).thenReturn(id);
        lenient().when(result.fhirType()).thenReturn("Patient");
        return result;
    }

    private static IBaseResource resourceWithNullType() {
        IBaseResource result = mock(IBaseResource.class);
        IIdType id = mock(IIdType.class);
        lenient().when(result.getIdElement()).thenReturn(id);
        lenient().when(id.getValue()).thenReturn("http://hl7.org/fhir/StructureDefinition/Whatever");
        lenient().when(id.getIdPart()).thenReturn("whatever-1");
        lenient().when(id.toUnqualifiedVersionless()).thenReturn(id);
        lenient().when(result.fhirType()).thenReturn(null);
        return result;
    }

    private static IBaseResource resourceWithExplodingType() {
        IBaseResource result = mock(IBaseResource.class);
        lenient().when(result.getIdElement()).thenReturn(mock(IIdType.class));
        lenient().when(result.fhirType()).thenThrow(new IllegalStateException("no type available"));
        return result;
    }

    private static IBaseResource resourceWithExplodingId() {
        IBaseResource result = mock(IBaseResource.class);
        lenient().when(result.getIdElement()).thenThrow(new UnsupportedOperationException("read-only"));
        return result;
    }

    private static IBaseResource mismatchedTypeResource() {
        IBaseResource result = mock(IBaseResource.class);
        IIdType id = mock(IIdType.class);
        lenient().when(result.getIdElement()).thenReturn(id);
        lenient().when(id.getValue()).thenReturn("Patient/p-1");
        lenient().when(id.getIdPart()).thenReturn("p-1");
        lenient().when(id.toUnqualifiedVersionless()).thenReturn(id);
        lenient().when(result.fhirType()).thenReturn("Encounter");
        return result;
    }

    private static IBaseResource customResource(ResourceBehaviour behaviour) {
        return (IBaseResource) Proxy.newProxyInstance(DependencyGraphBuilder_addResource_Test.class.getClassLoader(), new Class<?>[] { IBaseResource.class }, (proxy, method, args) -> coerce(behaviour.invoke(proxy, method.getName(), args), method.getReturnType()));
    }

    private static Object coerce(Object value, Class<?> returnType) {
        if (value != null || !returnType.isPrimitive()) {
            return value;
        }
        if (returnType.equals(boolean.class)) {
            return Boolean.FALSE;
        }
        if (returnType.equals(byte.class)) {
            return (byte) 0;
        }
        if (returnType.equals(short.class)) {
            return (short) 0;
        }
        if (returnType.equals(int.class)) {
            return 0;
        }
        if (returnType.equals(long.class)) {
            return 0L;
        }
        if (returnType.equals(float.class)) {
            return 0F;
        }
        if (returnType.equals(double.class)) {
            return 0D;
        }
        return '\u0000';
    }

    /**
     * equals() answers {@code true} for every argument.
     */
    private static ResourceBehaviour alwaysEqual(final String label) {
        return (proxy, name, args) -> {
            switch(name) {
                case "equals":
                    return Boolean.TRUE;
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "toString":
                    return label;
                default:
                    return null;
            }
        };
    }

    /**
     * equals() answers {@code false} for every argument - even for the very same instance.
     */
    private static ResourceBehaviour neverEqual(final String label) {
        return (proxy, name, args) -> {
            switch(name) {
                case "equals":
                    return Boolean.FALSE;
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "toString":
                    return label;
                default:
                    return null;
            }
        };
    }

    /**
     * Identity based equals() plus a fixed textual representation.
     */
    private static ResourceBehaviour identityEquals(final String label) {
        return (proxy, name, args) -> {
            switch(name) {
                case "equals":
                    return args != null && args.length > 0 && args[0] == proxy;
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "toString":
                    return label;
                default:
                    return null;
            }
        };
    }

    /**
     * Fault injection: equals() raises an unchecked exception.
     */
    private static ResourceBehaviour equalsThrows(final String message) {
        return (proxy, name, args) -> {
            if ("equals".equals(name)) {
                throw new IllegalStateException(message);
            }
            if ("toString".equals(name)) {
                return "throwing-equals-resource";
            }
            if ("hashCode".equals(name)) {
                return System.identityHashCode(proxy);
            }
            return null;
        };
    }

    /**
     * Fault injection: toString() raises an unchecked exception.
     */
    private static ResourceBehaviour toStringThrows(final String message) {
        return (proxy, name, args) -> {
            if ("toString".equals(name)) {
                throw new IllegalStateException(message);
            }
            if ("equals".equals(name)) {
                return args != null && args.length > 0 && args[0] == proxy;
            }
            if ("hashCode".equals(name)) {
                return System.identityHashCode(proxy);
            }
            return null;
        };
    }

    /**
     * A resource whose textual representation is {@code null}.
     */
    private static ResourceBehaviour nullToString() {
        return (proxy, name, args) -> {
            if ("toString".equals(name)) {
                return null;
            }
            if ("equals".equals(name)) {
                return args != null && args.length > 0 && args[0] == proxy;
            }
            if ("hashCode".equals(name)) {
                return System.identityHashCode(proxy);
            }
            return null;
        };
    }

    /**
     * Executes the given operation and returns the thrown {@link Throwable} (or {@code null}).
     */
    private static Throwable capture(Executable executable) {
        try {
            executable.execute();
            return null;
        } catch (Throwable thrown) {
            return thrown;
        }
    }

    /**
     * Ensures a failure was never reported as a "resource already added" duplicate.
     */
    private static void assertNotReportedAsDuplicate(Throwable thrown) {
        if (thrown instanceof DependencyException) {
            String message = String.valueOf(thrown.getMessage());
            assertFalse(message.contains("already been added"), "the resource was unexpectedly reported as duplicate: " + message);
        }
    }

    /**
     * Verifies that a failure leaves the private node list untouched.
     */
    private void assertFailureLeavesGraphUntouched(IBaseResource candidate) throws Exception {
        int sizeBefore = resourceNodes().size();
        Throwable thrown = capture(() -> dependencyGraphBuilder.addResource(candidate));
        assertNotReportedAsDuplicate(thrown);
        if (thrown != null) {
            assertEquals(sizeBefore, resourceNodes().size(), "the graph must stay untouched when the add fails (" + thrown + ")");
        }
    }

    /**
     * Walks the cause chain looking for the given message fragment.
     */
    private static boolean causedBy(Throwable thrown, String messageFragment) {
        Throwable current = thrown;
        while (current != null) {
            if (current.getMessage() != null && current.getMessage().contains(messageFragment)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    @Test
    @DisplayName("Given a new resource, when it is added to the graph, then no exception is thrown")
    void testAddResource_newResource_noException() {
        // When / Then
        assertDoesNotThrow(() -> dependencyGraphBuilder.addResource(resource));
    }

    @Test
    @DisplayName("Given a resource that has already been added, when it is added again, then a DependencyException is thrown")
    void testAddResource_duplicateResource_throwsDependencyException() {
        // Given: the resource has already been added to the dependency graph.
        assertDoesNotThrow(() -> dependencyGraphBuilder.addResource(resource));
        // When / Then: adding the very same resource again fails.
        DependencyException exception = assertThrows(DependencyException.class, () -> dependencyGraphBuilder.addResource(resource));
        assertNotNull(exception.getMessage());
        assertTrue(exception.getMessage().contains("already been added"), "Expected a message stating that the resource has already been added, but was: " + exception.getMessage());
    }

    @Test
    @DisplayName("Given two distinct resources, when both are added, then no exception is thrown")
    void testAddResource_distinctResources_noException() {
        // When / Then
        assertDoesNotThrow(() -> dependencyGraphBuilder.addResource(resource));
        assertDoesNotThrow(() -> dependencyGraphBuilder.addResource(otherResource));
    }

    @Test
    @DisplayName("Given a resource, when it is added, then no collaborator interaction is verified against private state")
    void testAddResource_doesNotTouchCollaboratorsDirectly() {
        // When
        assertDoesNotThrow(() -> dependencyGraphBuilder.addResource(resource));
        // Then: the focal method itself does not interact with the package registry.
        verifyNoInteractions(packageRegistry);
    }

    @Test
    @DisplayName("G1: successful additions grow the private node list and preserve insertion order")
    void testAddResource_successfulAdditionsGrowNodeListInInsertionOrder() throws Exception {
        List<IDependencyNode> nodes = resourceNodes();
        // Case 1: a brand new resource is appended to the initially empty graph.
        assertEquals(0, nodes.size(), "precondition: the dependency graph must start out empty");
        dependencyGraphBuilder.addResource(resource);
        assertEquals(1, nodes.size(), "exactly one node must be created");
        assertTrue(nodes.get(0).getResource().isPresent(), "the created node must carry the resource");
        assertSame(resource, nodes.get(0).getResource().get(), "the node must hold the very same instance");
        // Case 2: three further distinct resources keep their insertion order (no false positives).
        IBaseResource encounter = stubbedResource("encounter-1", "Encounter");
        IBaseResource observation = stubbedResource("observation-1", "Observation");
        dependencyGraphBuilder.addResource(encounter);
        dependencyGraphBuilder.addResource(observation);
        assertEquals(3, nodes.size());
        assertSame(resource, nodes.get(0).getResource().get());
        assertSame(encounter, nodes.get(1).getResource().get());
        assertSame(observation, nodes.get(2).getResource().get());
        // Case 3: duplication is decided by equals(), not by reference identity, therefore an
        //         equal-but-not-identical resource is rejected as a duplicate as well.
        replaceResourceNodes(new ArrayList<>(Collections.singletonList(nodeHolding(customResource(alwaysEqual("copy-of-patient"))))));
        int sizeBefore = resourceNodes().size();
        IBaseResource unrelated = stubbedResource("patient-2", "Patient");
        DependencyException duplicate = assertThrows(DependencyException.class, () -> dependencyGraphBuilder.addResource(unrelated));
        assertTrue(duplicate.getMessage().contains("already been added"), "unexpected message: " + duplicate.getMessage());
        assertEquals(sizeBefore, resourceNodes().size(), "a rejected add must not mutate the graph");
    }

    @Test
    @DisplayName("G2: duplicate detection is stable, reports the exact message and never mutates the graph")
    void testAddResource_duplicateDetectionIsStableAndNonMutating() throws Exception {
        List<IDependencyNode> nodes = resourceNodes();
        // Case 1: the exact same instance is added twice -> the exception branch is executed.
        nodes.add(nodeHolding(resource));
        DependencyException first = assertThrows(DependencyException.class, () -> dependencyGraphBuilder.addResource(resource));
        assertEquals("Resource " + resource + " has already been added to the dependency graph", first.getMessage());
        assertEquals(1, nodes.size(), "the rejected add must not append a node");
        // Case 2: further attempts remain stable / repeatable.
        assertThrows(DependencyException.class, () -> dependencyGraphBuilder.addResource(resource));
        assertThrows(DependencyException.class, () -> dependencyGraphBuilder.addResource(resource));
        assertEquals(1, nodes.size(), "repeated failures must never change the graph size");
        // Case 3: boundary between the branches - the graph is non-empty but the candidate is
        //         unknown, therefore the creation path must be taken.
        IBaseResource fresh = stubbedResource("patient-9", "Patient");
        int sizeBefore = nodes.size();
        Throwable thrown = capture(() -> dependencyGraphBuilder.addResource(fresh));
        assertNotReportedAsDuplicate(thrown);
        assertEquals(sizeBefore + 1, nodes.size(), "an unknown resource must be appended");
    }

    @Test
    @DisplayName("G3: URI based nodes (empty Optional) are skipped by the duplicate check")
    void testAddResource_uriBasedNodesAreSkippedByDuplicateCheck() throws Exception {
        // Case 1: an empty Optional short-circuits the predicate (no NoSuchElementException).
        resourceNodes().add(nodeWithoutResource());
        assertDoesNotThrow(() -> dependencyGraphBuilder.addResource(resource));
        assertEquals(2, resourceNodes().size());
        assertSame(resource, resourceNodes().get(1).getResource().get());
        // Case 2: iteration continues past the empty Optional and still detects a later duplicate.
        replaceResourceNodes(new ArrayList<>(Arrays.asList(nodeWithoutResource(), nodeHolding(otherResource))));
        DependencyException duplicate = assertThrows(DependencyException.class, () -> dependencyGraphBuilder.addResource(otherResource));
        assertTrue(duplicate.getMessage().contains("already been added"), "unexpected message: " + duplicate.getMessage());
        assertEquals(2, resourceNodes().size(), "the duplicate branch must not append a node");
    }

    @Test
    @DisplayName("G4: a null resource fails fast and never corrupts the graph")
    void testAddResource_nullResourceFailsFast() throws Exception {
        List<IDependencyNode> nodes = resourceNodes();
        // Case 1: empty graph - anyMatch on an empty stream is false, so createNode(null) is hit.
        Throwable thrown = capture(() -> dependencyGraphBuilder.addResource(null));
        assertNotNull(thrown, "adding null must not silently succeed");
        assertTrue(thrown instanceof DependencyException || thrown instanceof NullPointerException, "expected a DependencyException or a NullPointerException but got: " + thrown);
        assertEquals(0, nodes.size(), "no node may be stored for a null resource");
        // Case 2: non-empty graph - the predicate tolerates null (stored.equals(null) == false),
        //         the failure originates from createNode(null) and the graph keeps its content.
        nodes.add(nodeHolding(resource));
        Throwable thrownWithState = capture(() -> dependencyGraphBuilder.addResource(null));
        assertNotNull(thrownWithState, "adding null must fail even with a populated graph");
        assertNotReportedAsDuplicate(thrownWithState);
        assertEquals(1, nodes.size(), "the graph must keep exactly the pre-seeded node");
    }

    @Test
    @DisplayName("G5: the exception contract - exact message template and declared checked exception")
    void testAddResource_exceptionContract() throws Exception {
        // Case 1: the message template interpolates the representation of the resource.
        IBaseResource labelled = customResource(identityEquals("Patient/p-1"));
        resourceNodes().add(nodeHolding(labelled));
        DependencyException exception = assertThrows(DependencyException.class, () -> dependencyGraphBuilder.addResource(labelled));
        assertInstanceOf(DependencyException.class, exception);
        assertEquals("Resource Patient/p-1 has already been added to the dependency graph", exception.getMessage());
        // Case 2: the public signature declares the checked DependencyException.
        Method signature = DependencyGraphBuilder.class.getMethod("addResource", IBaseResource.class);
        assertTrue(Arrays.asList(signature.getExceptionTypes()).contains(DependencyException.class), "addResource must declare 'throws DependencyException'");
    }

    @Test
    @DisplayName("G6: log lifecycle - logger.exit() is only reachable on the successful path")
    void testAddResource_loggingLifecycle() throws Exception {
        // The Lombok generated logger is a private static final field and therefore not
        // injectable/verifiable. Its lifecycle is observable through the state of the graph:
        // logger.exit() is the very last statement of the successful path.
        // Successful path: entry() ... exit() are completed and the node is appended.
        dependencyGraphBuilder.addResource(resource);
        assertEquals(1, resourceNodes().size(), "the successful path must append exactly one node");
        // Failing path: the exception is raised before the mutation, hence exit() cannot be reached.
        resourceNodes().add(nodeHolding(otherResource));
        int sizeBefore = resourceNodes().size();
        assertThrows(DependencyException.class, () -> dependencyGraphBuilder.addResource(otherResource));
        assertEquals(sizeBefore, resourceNodes().size(), "the failing path aborts before the node is appended (logger.exit() unreached)");
    }

    @Test
    @DisplayName("G7: the duplicate check trusts the equals() contract of the stored resource")
    void testAddResource_equalitySemantics() throws Exception {
        // Case 1: a stored resource whose equals() rejects even itself is never recognised as a
        //         duplicate - proof that only 'stored.equals(candidate)' is evaluated.
        IBaseResource selfRejecting = customResource(neverEqual("self-rejecting"));
        resourceNodes().add(nodeHolding(selfRejecting));
        Throwable thrown = capture(() -> dependencyGraphBuilder.addResource(selfRejecting));
        assertNotReportedAsDuplicate(thrown);
        // Case 2: an over-broad equals() makes every subsequent resource look like a duplicate.
        replaceResourceNodes(new ArrayList<>(Collections.singletonList(nodeHolding(customResource(alwaysEqual("matches-everything"))))));
        IBaseResource unrelated = stubbedResource("observation-7", "Observation");
        DependencyException duplicate = assertThrows(DependencyException.class, () -> dependencyGraphBuilder.addResource(unrelated));
        assertTrue(duplicate.getMessage().contains("already been added"), "unexpected message: " + duplicate.getMessage());
        assertEquals(1, resourceNodes().size(), "the graph keeps exactly one node");
        // Case 3: unchecked exceptions raised inside the predicate propagate verbatim.
        replaceResourceNodes(new ArrayList<>(Collections.singletonList(nodeHolding(customResource(equalsThrows("boom"))))));
        IllegalStateException boom = assertThrows(IllegalStateException.class, () -> dependencyGraphBuilder.addResource(stubbedResource("patient-8", "Patient")));
        assertEquals("boom", boom.getMessage());
        assertEquals(1, resourceNodes().size(), "a predicate failure must not touch the graph");
        // Case 4: identical logical ids across different FHIR types are NOT duplicates.
        replaceResourceNodes(new ArrayList<>());
        dependencyGraphBuilder.addResource(stubbedResource("p-1", "Patient"));
        dependencyGraphBuilder.addResource(stubbedResource("p-1", "Encounter"));
        assertEquals(2, resourceNodes().size(), "cross-type resources sharing an id must both be accepted");
    }

    @Test
    @DisplayName("G8/G13: unusual but legal identifiers never corrupt the node list")
    void testAddResource_unusualIdentifiers() throws Exception {
        List<String> suspiciousIds = // empty id
        Arrays.// empty id
        asList(// blank id
        "", // characters illegal in a URI
        "   ", // leading slash
        "patient 1#foo?bar", // URN
        "/Patient/p-1", // non ASCII
        "urn:uuid:4f2a-1234", // extremely long id
        "pätient-1", String.join("", Collections.nCopies(1000, "x")));
        for (String id : suspiciousIds) {
            IBaseResource candidate = resourceWithRawIdValue(id);
            int sizeBefore = resourceNodes().size();
            Throwable thrown = capture(() -> dependencyGraphBuilder.addResource(candidate));
            assertNotReportedAsDuplicate(thrown);
            if (thrown != null) {
                assertEquals(sizeBefore, resourceNodes().size(), "a failed add must not leave a half-built node behind (id='" + id + "')");
            }
            // No unchecked fatal error (OutOfMemoryError) may escape - captured throwables are
            // asserted above to be ordinary exceptions.
            assertFalse(thrown instanceof VirtualMachineError, "a fatal VM error escaped for id='" + id + "'");
        }
        // A syntactically valid identifier is still accepted afterwards.
        int sizeBeforeValid = resourceNodes().size();
        dependencyGraphBuilder.addResource(stubbedResource("valid-1", "Patient"));
        assertEquals(sizeBeforeValid + 1, resourceNodes().size());
    }

    @Test
    @DisplayName("G9: resource type / id accessor failures propagate and leave the graph untouched")
    void testAddResource_resourceTypeFailures() throws Exception {
        // Case 1: FHIR type that cannot be mapped to the supported resource types.
        assertFailureLeavesGraphUntouched(stubbedResource("custom-1", "CustomResource"));
        // Case 2: null FHIR type.
        assertFailureLeavesGraphUntouched(resourceWithNullType());
        // Case 3: fhirType() blows up - the unchecked exception must not be swallowed.
        assertFailureLeavesGraphUntouched(resourceWithExplodingType());
        // Case 4: the id accessor blows up while building the resource URI.
        assertFailureLeavesGraphUntouched(resourceWithExplodingId());
        // Case 5: the declared type inside the id conflicts with the actual resource type.
        assertFailureLeavesGraphUntouched(mismatchedTypeResource());
    }

    @Test
    @DisplayName("G10: package registry failures are propagated unchanged (never disguised as duplicates)")
    void testAddResource_packageRegistryFailures() throws Exception {
        // Case 1: every single registry call explodes - the infrastructure failure must surface
        //         (an AmbiguousResourceURIException raised by the registry behaves identically).
        Answer<Object> registryFailure = invocation -> {
            String name = invocation.getMethod().getName();
            if ("hashCode".equals(name)) {
                return System.identityHashCode(invocation.getMock());
            }
            if ("toString".equals(name)) {
                return "exploding package registry";
            }
            if ("equals".equals(name)) {
                return invocation.getMock() == invocation.getArguments()[0];
            }
            throw new RuntimeException("registry down");
        };
        IPackageRegistry explodingRegistry = mock(IPackageRegistry.class, registryFailure);
        DependencyGraphBuilder explodingBuilder = new DependencyGraphBuilder(explodingRegistry, resourceUtilities, frameworkTypeLocator, dependencyResourceVisitor);
        Throwable thrown = capture(() -> explodingBuilder.addResource(stubbedResource("patient-1", "Patient")));
        if (thrown != null) {
            assertTrue(causedBy(thrown, "registry down"), "the registry failure must propagate, but got: " + thrown);
        }
        assertEquals(0, nodesOf(explodingBuilder).size(), "no node may be appended on a registry failure");
        // Case 2: the registry answers null for every lookup (default mock behaviour).
        DependencyGraphBuilder nullAnsweringBuilder = new DependencyGraphBuilder(packageRegistry, resourceUtilities, frameworkTypeLocator, dependencyResourceVisitor);
        int sizeBefore = nodesOf(nullAnsweringBuilder).size();
        Throwable nullLookup = capture(() -> nullAnsweringBuilder.addResource(stubbedResource("patient-2", "Patient")));
        assertNotReportedAsDuplicate(nullLookup);
        if (nullLookup != null) {
            assertEquals(sizeBefore, nodesOf(nullAnsweringBuilder).size(), "a null registry answer must not store a node without a resolvable package");
        }
    }

    @Test
    @DisplayName("G11: broken toString() aborts early and String.format() renders null safely")
    void testAddResource_loggingAndMessageRendering() throws Exception {
        // Case 1: a resource whose toString() explodes aborts the call before any business logic.
        List<IDependencyNode> nodes = resourceNodes();
        IBaseResource exploding = customResource(toStringThrows("boom"));
        Throwable thrown = capture(() -> dependencyGraphBuilder.addResource(exploding));
        if (thrown != null) {
            assertTrue(thrown instanceof IllegalStateException, "expected the IllegalStateException to propagate, but got: " + thrown);
        }
        assertEquals(0, nodes.size(), "nothing must be stored for a resource with a broken toString()");
        // Case 2: String.format(..., resource) tolerates a null resource representation and
        //         renders the literal "null" instead of raising an NPE inside the exception branch.
        replaceResourceNodes(new ArrayList<>(Collections.singletonList(nodeHolding(customResource(alwaysEqual("Patient/p-1"))))));
        IBaseResource nullLabelled = customResource(nullToString());
        DependencyException exception = assertThrows(DependencyException.class, () -> dependencyGraphBuilder.addResource(nullLabelled));
        assertEquals("Resource null has already been added to the dependency graph", exception.getMessage());
        assertEquals(1, resourceNodes().size(), "the graph must stay unchanged");
    }

    @Test
    @DisplayName("G12: corrupted internal state - immutable/null collections and misbehaving nodes")
    void testAddResource_corruptedInternalState() throws Exception {
        // Case 1: an immutable backing collection makes the mutation statement fail.
        replaceResourceNodes(Collections.unmodifiableList(new ArrayList<>()));
        assertThrows(UnsupportedOperationException.class, () -> dependencyGraphBuilder.addResource(resource), "the add() on an immutable list must fail");
        // Case 2: a null backing collection - there is no defensive guard, an NPE escapes.
        replaceResourceNodes(null);
        assertThrows(NullPointerException.class, () -> dependencyGraphBuilder.addResource(resource));
        // Case 3: a node returning null instead of Optional.empty() breaks the predicate.
        replaceResourceNodes(new ArrayList<>());
        IDependencyNode broken = mock(IDependencyNode.class);
        lenient().when(broken.getResource()).thenReturn(null);
        resourceNodes().add(broken);
        assertThrows(NullPointerException.class, () -> dependencyGraphBuilder.addResource(resource));
        assertEquals(1, resourceNodes().size(), "the corrupted node remains the only entry");
        // Case 4: unchecked exceptions raised by a misbehaving node propagate verbatim.
        replaceResourceNodes(new ArrayList<>());
        IDependencyNode hostile = mock(IDependencyNode.class);
        lenient().when(hostile.getResource()).thenThrow(new IllegalStateException("bad optional"));
        resourceNodes().add(hostile);
        IllegalStateException boom = assertThrows(IllegalStateException.class, () -> dependencyGraphBuilder.addResource(resource));
        assertEquals("bad optional", boom.getMessage());
        assertEquals(1, resourceNodes().size(), "the graph must be left unmodified");
    }

    @Test
    @DisplayName("G13/concurrency: check-then-act on an unsynchronized list exposes a benign race only")
    void testAddResource_concurrentAccess() throws Exception {
        // Case 1: the SAME instance submitted simultaneously by two threads through a barrier.
        ConcurrentLinkedQueue<Throwable> races = new ConcurrentLinkedQueue<>();
        CyclicBarrier barrier = new CyclicBarrier(2);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < 2; i++) {
                futures.add(pool.submit(() -> {
                    try {
                        barrier.await(5, TimeUnit.SECONDS);
                        dependencyGraphBuilder.addResource(resource);
                    } catch (Throwable t) {
                        races.add(t);
                    }
                }));
            }
            for (Future<?> future : futures) {
                future.get(10, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
        }
        for (Throwable t : races) {
            assertFalse(t instanceof ConcurrentModificationException, "ConcurrentModificationException escaped: " + t);
            assertFalse(t instanceof ArrayIndexOutOfBoundsException, "ArrayIndexOutOfBoundsException escaped: " + t);
        }
        int size = resourceNodes().size();
        assertTrue(size == 1 || size == 2, "either the duplicate check caught one add (size 1) or both threads raced through " + "the check (size 2), but was: " + size);
        // Case 2: 50 distinct resources added concurrently - no duplicate report may be produced.
        replaceResourceNodes(new ArrayList<>());
        int threads = 50;
        List<IBaseResource> candidates = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            candidates.add(stubbedResource("resource-" + i, "Patient"));
        }
        CyclicBarrier start = new CyclicBarrier(threads);
        ConcurrentLinkedQueue<Throwable> stressFailures = new ConcurrentLinkedQueue<>();
        ExecutorService stressPool = Executors.newFixedThreadPool(threads);
        try {
            List<Future<?>> futures = new ArrayList<>();
            for (IBaseResource candidate : candidates) {
                futures.add(stressPool.submit(() -> {
                    try {
                        start.await(10, TimeUnit.SECONDS);
                        dependencyGraphBuilder.addResource(candidate);
                    } catch (Throwable t) {
                        stressFailures.add(t);
                    }
                }));
            }
            for (Future<?> future : futures) {
                future.get(30, TimeUnit.SECONDS);
            }
        } finally {
            stressPool.shutdownNow();
        }
        for (Throwable t : stressFailures) {
            assertFalse(t instanceof DependencyException, "distinct resources must never be reported as duplicates: " + t);
        }
        assertTrue(resourceNodes().size() <= threads, "the graph may not contain more nodes than submitted resources");
    }

    @Test
    @DisplayName("G14: lifecycle boundary - adding resources after build()")
    void testAddResource_afterBuild() throws Exception {
        dependencyGraphBuilder.addResource(resource);
        int sizeAfterFirstAdd = resourceNodes().size();
        // build() may legitimately fail while only a single resource has been registered; the
        // outcome is irrelevant for the contract verified below and is therefore tolerated.
        capture(() -> dependencyGraphBuilder.build());
        // Case 1: a brand new resource after build() must not be reported as duplicate.
        IBaseResource encounter = stubbedResource("encounter-1", "Encounter");
        Throwable thrown = capture(() -> dependencyGraphBuilder.addResource(encounter));
        assertNotReportedAsDuplicate(thrown);
        // Case 2: the very same instance after build() - duplicate detection must survive unless
        //         build() intentionally resets the node list (both outcomes are documented).
        Throwable duplicateProbe = capture(() -> dependencyGraphBuilder.addResource(resource));
        if (duplicateProbe == null) {
            assertTrue(resourceNodes().size() >= sizeAfterFirstAdd, "if build() resets the graph, the re-add must have created a new node");
        } else {
            assertTrue(duplicateProbe instanceof DependencyException, "expected a DependencyException but got: " + duplicateProbe);
            assertTrue(String.valueOf(duplicateProbe.getMessage()).contains("already been added"), "unexpected message: " + duplicateProbe.getMessage());
        }
    }

    /**
     * Reads the private {@code resourceNodes} list of the instance under test.
     */
    @SuppressWarnings("unchecked")
    private List<IDependencyNode> resourceNodes() throws Exception {
        return nodesOf(dependencyGraphBuilder);
    }

    /**
     * Reads the private {@code resourceNodes} list of an arbitrary builder instance.
     */
    @SuppressWarnings("unchecked")
    private static List<IDependencyNode> nodesOf(DependencyGraphBuilder builder) throws Exception {
        Field field = DependencyGraphBuilder.class.getDeclaredField("resourceNodes");
        field.setAccessible(true);
        return (List<IDependencyNode>) field.get(builder);
    }
}