package de.fhlintstone.packages;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class PackageRegistry_getResources_Test {

    private static final String UNREGISTERED_PACKAGE_NAME = "de.fhlintstone.not.registered";

    @Mock
    private IContextProvider contextProvider;

    @Mock
    private IResourceUtilities resourceUtilities;

    @Mock
    private IFhirPackage fhirPackage;

    private PackageRegistry packageRegistry;

    @BeforeEach
    void setupBeforeEach() {
        packageRegistry = new PackageRegistry(contextProvider, resourceUtilities);
    }

    @AfterEach
    void teardownAfterEach() {
        if (packageRegistry != null) {
            packageRegistry.clear();
            packageRegistry = null;
        }
    }

    /**
     * Puts the given resources into the package visible registry of the target object,
     * which is exactly what a successful {@code register(..)} call would accomplish.
     */
    private void register(IFhirPackage targetPackage, IBaseResource... resources) throws Exception {
        for (IBaseResource resource : resources) {
            packageRegistry.resourcesByPackage.put(targetPackage, newResourceInformation(resource));
        }
    }

    /**
     * Creates a resource information holder carrying the given resource. The holder is built
     * reflectively so that no private member of any class has to be accessed directly.
     */
//     private static ResourceInformation newResourceInformation(IBaseResource resource) throws Exception {
//         Constructor<?> constructor = ResourceInformation.class.getDeclaredConstructors()[0];
//         constructor.setAccessible(true);
//         Class<?>[] parameterTypes = constructor.getParameterTypes();
//         Object[] arguments = new Object[parameterTypes.length];
//         for (int i = 0; i < parameterTypes.length; i++) {
//             arguments[i] = defaultValue(parameterTypes[i]);
//         }
//         ResourceInformation information = (ResourceInformation) constructor.newInstance(arguments);
//         Field resourceField = ResourceInformation.class.getDeclaredField("resource");
//         resourceField.setAccessible(true);
//         resourceField.set(information, resource);
//         return information;
//     }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0f;
        }
        return (double) 0;
    }

    /**
     * Creates an {@link IFhirPackage} stub reporting the given name. The stubbing is lenient
     * because {@code getName()} is only evaluated on the error path of the focal method.
     */
    private IFhirPackage newPackageStub(String name) {
        IFhirPackage stub = mock(IFhirPackage.class);
        lenient().when(stub.getName()).thenReturn(name);
        return stub;
    }

    @Test
    void getResources_whenPackageIsNotRegistered_thenThrowIllegalArgumentException() {
        // given - fresh registry, package stub reporting a well known name
        when(fhirPackage.getName()).thenReturn(UNREGISTERED_PACKAGE_NAME);
        // when
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> packageRegistry.getResources(fhirPackage));
        // then
        assertNotNull(exception.getMessage());
        assertEquals("Package " + UNREGISTERED_PACKAGE_NAME + " has not been registered", exception.getMessage());
        assertTrue(exception.getMessage().contains(UNREGISTERED_PACKAGE_NAME), "Expected the exception message to contain the package name, but was: " + exception.getMessage());
        verify(fhirPackage).getName();
        verifyNoInteractions(contextProvider, resourceUtilities);
    }

    @Test
    void getResources_whenPackageIsRegistered_thenReturnAllResourcesOfThatPackage() throws Exception {
        // given
        IBaseResource firstResource = mock(IBaseResource.class);
        IBaseResource secondResource = mock(IBaseResource.class);
        register(fhirPackage, firstResource, secondResource);
        // when
        ImmutableList<IBaseResource> resources = packageRegistry.getResources(fhirPackage);
        // then
        assertNotNull(resources);
        assertEquals(2, resources.size());
        assertSame(firstResource, resources.get(0));
        assertSame(secondResource, resources.get(1));
        verifyNoInteractions(contextProvider, resourceUtilities);
    }

    @Test
    void getResources_whenPackageIsRegistered_thenReturnImmutableList() throws Exception {
        // given
        register(fhirPackage, mock(IBaseResource.class));
        // when
        ImmutableList<IBaseResource> resources = packageRegistry.getResources(fhirPackage);
        // then
        assertThrows(UnsupportedOperationException.class, () -> resources.add(mock(IBaseResource.class)));
    }

    @Test
    void getResources_calledRepeatedly_forSamePackage_thenReturnConsistentResults() throws Exception {
        // given
        IBaseResource resource = mock(IBaseResource.class);
        register(fhirPackage, resource);
        // when
        ImmutableList<IBaseResource> firstCall = packageRegistry.getResources(fhirPackage);
        ImmutableList<IBaseResource> secondCall = packageRegistry.getResources(fhirPackage);
        // then
        assertEquals(firstCall, secondCall);
        assertEquals(1, firstCall.size());
        assertSame(resource, firstCall.get(0));
    }

    @Test
    void getResources_whenPackageWasCleared_thenThrowIllegalArgumentException() throws Exception {
        // given
        IBaseResource resource = mock(IBaseResource.class);
        register(fhirPackage, resource);
        ImmutableList<IBaseResource> beforeClear = packageRegistry.getResources(fhirPackage);
        packageRegistry.clear();
        when(fhirPackage.getName()).thenReturn(UNREGISTERED_PACKAGE_NAME);
        // then - the old snapshot is still valid ...
        assertEquals(1, beforeClear.size());
        assertSame(resource, beforeClear.get(0));
        // ... but further queries hit the error branch
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> packageRegistry.getResources(fhirPackage));
        assertEquals("Package " + UNREGISTERED_PACKAGE_NAME + " has not been registered", exception.getMessage());
    }

    /**
     * Case 2 of the "unregistered package" group: the registry is <em>not</em> empty, but the
     * queried package is a different key than the registered one. Registering another package
     * must not satisfy the containment check.
     */
    @Test
    void getResources_whenOnlyAnotherPackageIsRegistered_thenThrowIllegalArgumentException() throws Exception {
        // given
        IFhirPackage registeredPackage = newPackageStub("de.example.p1");
        register(registeredPackage, mock(IBaseResource.class));
        IFhirPackage queriedPackage = newPackageStub("de.example.p2");
        // when
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> packageRegistry.getResources(queriedPackage));
        // then
        assertEquals("Package de.example.p2 has not been registered", exception.getMessage());
        verify(queriedPackage).getName();
        verify(registeredPackage, never()).getName();
    }

    /**
     * Case 3 of the "unregistered package" group: a structurally similar (same name) but
     * non-equal package object. Since the lookup relies on the key's equals()/hashCode()
     * contract (mocks compare by identity), the error branch is taken.
     */
    @Test
    void getResources_whenLookAlikePackageWithSameNameIsQueried_thenThrowIllegalArgumentException() throws Exception {
        // given
        IFhirPackage registeredPackage = newPackageStub("de.example.p1");
        register(registeredPackage, mock(IBaseResource.class));
        // same name, different instance
        IFhirPackage lookAlike = newPackageStub("de.example.p1");
        // when
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> packageRegistry.getResources(lookAlike));
        // then
        assertEquals("Package de.example.p1 has not been registered", exception.getMessage());
        verify(lookAlike).getName();
    }

    /**
     * Main success path: three resources registered for the queried package are unwrapped and
     * returned in registration order.
     */
    @Test
    void getResources_whenPackageIsRegistered_thenReturnAllResourcesOfThatPackageInOrder() throws Exception {
        // given
        IBaseResource firstResource = mock(IBaseResource.class);
        IBaseResource secondResource = mock(IBaseResource.class);
        IBaseResource thirdResource = mock(IBaseResource.class);
        register(fhirPackage, firstResource, secondResource, thirdResource);
        // when
        ImmutableList<IBaseResource> resources = packageRegistry.getResources(fhirPackage);
        // then
        assertNotNull(resources);
        assertEquals(3, resources.size());
        assertSame(firstResource, resources.get(0));
        assertSame(secondResource, resources.get(1));
        assertSame(thirdResource, resources.get(2));
        verifyNoInteractions(contextProvider, resourceUtilities);
    }

    /**
     * Boundary case of the success path with exactly one resource – no off-by-one loss.
     */
    @Test
    void getResources_whenPackageHoldsASingleResource_thenReturnSingletonList() throws Exception {
        // given
        IBaseResource resource = mock(IBaseResource.class);
        register(fhirPackage, resource);
        // when
        ImmutableList<IBaseResource> resources = packageRegistry.getResources(fhirPackage);
        // then
        assertEquals(1, resources.size());
        assertSame(resource, resources.get(0));
    }

    /**
     * Documents the behaviour of a package that is known to the registry but owns no
     * {@code ResourceInformation} entry at all. Guava's {@code Multimap.containsKey(..)} only
     * reports {@code true} for keys owning at least one value, hence such a package is treated
     * as "not registered" and the error branch is executed (no empty list is returned).
     */
    @Test
    void getResources_whenPackageContributesNoResourceEntries_thenTreatAsUnregistered() throws Exception {
        // given - the package exists in the registry's package collection ...
        packageRegistry.packages.add(fhirPackage);
        // ... but no multimap bucket was populated for it
        when(fhirPackage.getName()).thenReturn("de.example.empty");
        // when
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> packageRegistry.getResources(fhirPackage));
        // then
        assertEquals("Package de.example.empty has not been registered", exception.getMessage());
    }

    /**
     * Verifies correct filtering by multimap key when several packages are registered: only the
     * resources belonging to the requested package are returned.
     */
    @Test
    void getResources_whenSeveralPackagesAreRegistered_thenOnlyMatchingResourcesAreReturned() throws Exception {
        // given
        IFhirPackage otherPackage = newPackageStub("de.example.p2");
        IBaseResource r1 = mock(IBaseResource.class);
        IBaseResource r2 = mock(IBaseResource.class);
        IBaseResource r3 = mock(IBaseResource.class);
        register(fhirPackage, r1, r2);
        register(otherPackage, r3);
        // when
        ImmutableList<IBaseResource> resources = packageRegistry.getResources(fhirPackage);
        // then
        assertEquals(2, resources.size());
        assertSame(r1, resources.get(0));
        assertSame(r2, resources.get(1));
        assertFalse(resources.contains(r3), "Resources of another package must not leak into the result");
    }

    /**
     * Verifies the immutability guarantee of {@code ImmutableList.copyOf(result)}: callers cannot
     * mutate the registry contents through the returned view, and the internal state stays intact.
     */
    @Test
    void getResources_whenResultIsMutated_thenUnsupportedOperationExceptionAndStateUnchanged() throws Exception {
        // given
        IBaseResource r1 = mock(IBaseResource.class);
        IBaseResource r2 = mock(IBaseResource.class);
        register(fhirPackage, r1, r2);
        // when
        ImmutableList<IBaseResource> resources = packageRegistry.getResources(fhirPackage);
        // then
        assertThrows(UnsupportedOperationException.class, () -> resources.add(mock(IBaseResource.class)));
        assertThrows(UnsupportedOperationException.class, () -> resources.set(0, mock(IBaseResource.class)));
        assertThrows(UnsupportedOperationException.class, resources::remove);
        // the registry still holds both original resources
        ImmutableList<IBaseResource> again = packageRegistry.getResources(fhirPackage);
        assertEquals(2, again.size());
        assertSame(r1, again.get(0));
        assertSame(r2, again.get(1));
    }

    /**
     * Edge case documenting the behaviour for a {@code null} package argument: the method performs
     * no explicit null validation, so the underlying Guava multimap key constraint decides the
     * outcome (NPE for null-hostile maps, otherwise the graceful IllegalArgumentException).
     */
    @Test
    void getResources_whenPackageIsNull_thenFailWithoutReturningResources() throws Exception {
        // given
        register(fhirPackage, mock(IBaseResource.class));
        // when
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> packageRegistry.getResources((IFhirPackage) null));
        // then
        assertTrue(thrown instanceof NullPointerException || thrown instanceof IllegalArgumentException, "Expected a NullPointerException or IllegalArgumentException but got: " + thrown);
        // the registry itself is untouched
        assertEquals(1, packageRegistry.getResources(fhirPackage).size());
    }

    /**
     * Probes the lazily built error message: {@code getName()} is only dereferenced on the error
     * path, therefore a registered package must never trigger it (an exploding getName() stays
     * invisible).
     */
    @Test
    void getResources_whenPackageIsRegistered_thenGetNameIsNeverEvaluated() throws Exception {
        // given
        IBaseResource resource = mock(IBaseResource.class);
        register(fhirPackage, resource);
        // deliberately no stubbing: any call to getName() would return null on the mock
        // when
        ImmutableList<IBaseResource> resources = packageRegistry.getResources(fhirPackage);
        // then
        assertEquals(1, resources.size());
        assertSame(resource, resources.get(0));
        verify(fhirPackage, never()).getName();
    }

    /**
     * Complementary case: for an unregistered package the error message construction dereferences
     * {@code getName()}, so an exception raised there propagates verbatim to the caller.
     */
    @Test
    void getResources_whenUnregisteredPackageNameLookupFails_thenPropagateOriginalException() {
        // given
        when(fhirPackage.getName()).thenThrow(new IllegalStateException("boom"));
        // when
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> packageRegistry.getResources(fhirPackage));
        // then
        assertEquals("boom", thrown.getMessage());
        verify(fhirPackage).getName();
    }

    /**
     * A corrupted entry whose {@code resource} field is null passes the guard clause, but
     * {@code ImmutableList.copyOf(..)} rejects null elements – the failure surfaces at the copy
     * step rather than in the guard clause.
     */
    @Test
    void getResources_whenRegisteredResourceIsNull_thenThrowNullPointerException() throws Exception {
        // given
        packageRegistry.resourcesByPackage.put(fhirPackage, newResourceInformation(null));
        // when / then
        assertThrows(NullPointerException.class, () -> packageRegistry.getResources(fhirPackage));
    }

    /**
     * Boundary variant where valid entries surround the offending null: the whole call fails
     * atomically, no truncated list of the valid resources is leaked.
     */
    @Test
    void getResources_whenNullResourceIsSurroundedByValidOnes_thenThrowNullPointerExceptionAtomically() throws Exception {
        // given
        IBaseResource r1 = mock(IBaseResource.class);
        IBaseResource r2 = mock(IBaseResource.class);
        packageRegistry.resourcesByPackage.put(fhirPackage, newResourceInformation(r1));
        packageRegistry.resourcesByPackage.put(fhirPackage, newResourceInformation(null));
        packageRegistry.resourcesByPackage.put(fhirPackage, newResourceInformation(r2));
        // when / then
        assertThrows(NullPointerException.class, () -> packageRegistry.getResources(fhirPackage));
    }

    /**
     * Multiplicity is preserved: registering the very same resource instance twice yields two
     * elements (no de-duplication).
     */
    @Test
    void getResources_whenSameResourceIsRegisteredTwice_thenDuplicatesArePreserved() throws Exception {
        // given
        IBaseResource shared = mock(IBaseResource.class);
        register(fhirPackage, shared, shared);
        // when
        ImmutableList<IBaseResource> resources = packageRegistry.getResources(fhirPackage);
        // then
        assertEquals(2, resources.size());
        assertSame(shared, resources.get(0));
        assertSame(shared, resources.get(1));
    }

    /**
     * Sharing a resource instance across packages does not corrupt the per-package views: each
     * lookup is strictly scoped to its own multimap key bucket.
     */
    @Test
    void getResources_whenResourceIsSharedBetweenPackages_thenEachLookupIsScopedToItsPackage() throws Exception {
        // given
        IFhirPackage otherPackage = newPackageStub("de.example.p2");
        IBaseResource shared = mock(IBaseResource.class);
        IBaseResource onlyFirst = mock(IBaseResource.class);
        register(fhirPackage, shared, onlyFirst);
        register(otherPackage, shared);
        // when
        ImmutableList<IBaseResource> firstPackageResources = packageRegistry.getResources(fhirPackage);
        ImmutableList<IBaseResource> secondPackageResources = packageRegistry.getResources(otherPackage);
        // then
        assertEquals(2, firstPackageResources.size());
        assertSame(shared, firstPackageResources.get(0));
        assertSame(onlyFirst, firstPackageResources.get(1));
        assertEquals(1, secondPackageResources.size());
        assertSame(shared, secondPackageResources.get(0));
        // independent collections
        assertNotSame(firstPackageResources, secondPackageResources);
    }

    /**
     * Documents that the containment check is driven exclusively by the {@code resourcesByPackage}
     * multimap and not by the {@code packages} collection: a package known to the registry but
     * without a multimap bucket is rejected.
     */
    @Test
    void getResources_whenPackageIsOnlyPresentInThePackagesCollection_thenThrowIllegalArgumentException() throws Exception {
        // given
        packageRegistry.packages.add(fhirPackage);
        when(fhirPackage.getName()).thenReturn("de.example.p1");
        // when
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> packageRegistry.getResources(fhirPackage));
        // then
        assertEquals("Package de.example.p1 has not been registered", exception.getMessage());
    }

    /**
     * Boundary case for the String.format template: a package without a name still produces a
     * deterministic message ("null" rendered literally) instead of an NPE.
     */
    @Test
    void getResources_whenPackageNameIsNull_thenRenderNullLiterally() {
        // given
        when(fhirPackage.getName()).thenReturn(null);
        // when
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> packageRegistry.getResources(fhirPackage));
        // then
        assertEquals("Package null has not been registered", exception.getMessage());
    }

    /**
     * Empty-name boundary of the error message formatting: no trimming/validation is applied.
     */
    @Test
    void getResources_whenPackageNameIsEmpty_thenRenderEmptySlot() {
        // given
        when(fhirPackage.getName()).thenReturn("");
        // when
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> packageRegistry.getResources(fhirPackage));
        // then
        assertEquals("Package  has not been registered", exception.getMessage());
    }

    /**
     * Robustness check that the user supplied name is passed as an argument (never as the format
     * pattern), so '%' / '{}' / unicode content cannot break or inject into the message.
     */
    @Test
    void getResources_whenPackageNameContainsFormatLikeCharacters_thenMessageContainsItVerbatim() {
        // given
        StringBuilder longName = new StringBuilder();
        for (int i = 0; i < 200; i++) {
            longName.append("\u00e4\u00f6%1$s{}\\%d%n");
        }
        String exoticName = longName.toString();
        when(fhirPackage.getName()).thenReturn(exoticName);
        // when
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> packageRegistry.getResources(fhirPackage));
        // then
        assertTrue(exception.getMessage().contains(exoticName), "The exotic package name must appear verbatim in the message");
        assertEquals("Package " + exoticName + " has not been registered", exception.getMessage());
    }

    /**
     * Verifies that {@code ImmutableList.copyOf(..)} produces a true detached snapshot: later
     * additions to the multimap must not retroactively change a list already handed out.
     */
    @Test
    void getResources_whenRegistryIsExtendedAfterwards_thenPreviouslyReturnedSnapshotStaysUnchanged() throws Exception {
        // given
        IBaseResource r1 = mock(IBaseResource.class);
        IBaseResource r2 = mock(IBaseResource.class);
        IBaseResource r3 = mock(IBaseResource.class);
        register(fhirPackage, r1, r2);
        ImmutableList<IBaseResource> snapshot = packageRegistry.getResources(fhirPackage);
        // when - the registry grows afterwards
        packageRegistry.resourcesByPackage.put(fhirPackage, newResourceInformation(r3));
        ImmutableList<IBaseResource> extended = packageRegistry.getResources(fhirPackage);
        // then
        assertEquals(2, snapshot.size());
        assertSame(r1, snapshot.get(0));
        assertSame(r2, snapshot.get(1));
        assertEquals(3, extended.size());
        assertSame(r3, extended.get(2));
    }

    /**
     * Ensures {@code clear()} fully resets the multimap so that re-registering a package does not
     * resurrect previously removed resources.
     */
    @Test
    void getResources_afterClearAndReRegistration_thenOnlyNewResourcesAreReturned() throws Exception {
        // given
        IBaseResource stale = mock(IBaseResource.class);
        register(fhirPackage, stale);
        packageRegistry.clear();
        IBaseResource fresh = mock(IBaseResource.class);
        register(fhirPackage, fresh);
        // when
        ImmutableList<IBaseResource> resources = packageRegistry.getResources(fhirPackage);
        // then
        assertEquals(1, resources.size());
        assertSame(fresh, resources.get(0));
        assertFalse(resources.contains(stale), "Stale resources must not survive a clear()");
    }

    /**
     * Scale/ordering boundary for the stream pipeline: 1000 sequentially inserted entries are
     * returned in exact insertion order without dropping anything.
     */
    @Test
    void getResources_whenThousandResourcesAreRegistered_thenAllAreReturnedInInsertionOrder() throws Exception {
        // given
        int size = 1000;
        IBaseResource[] resources = new IBaseResource[size];
        for (int i = 0; i < size; i++) {
            resources[i] = mock(IBaseResource.class);
            packageRegistry.resourcesByPackage.put(fhirPackage, newResourceInformation(resources[i]));
        }
        // when
        ImmutableList<IBaseResource> result = packageRegistry.getResources(fhirPackage);
        // then
        assertEquals(size, result.size());
        for (int i = 0; i < size; i++) {
            assertSame(resources[i], result.get(i), "Element at index " + i + " differs");
        }
    }

    /**
     * Confirms per-key ordering independence when insertions of different packages interleave.
     */
    @Test
    void getResources_whenInsertionsOfDifferentPackagesInterleave_thenPerKeyOrderIsPreserved() throws Exception {
        // given
        IFhirPackage otherPackage = newPackageStub("de.example.p2");
        IBaseResource r1 = mock(IBaseResource.class);
        IBaseResource r2 = mock(IBaseResource.class);
        IBaseResource r3 = mock(IBaseResource.class);
        IBaseResource r4 = mock(IBaseResource.class);
        IBaseResource r5 = mock(IBaseResource.class);
        packageRegistry.resourcesByPackage.put(fhirPackage, newResourceInformation(r1));
        packageRegistry.resourcesByPackage.put(otherPackage, newResourceInformation(r3));
        packageRegistry.resourcesByPackage.put(fhirPackage, newResourceInformation(r2));
        packageRegistry.resourcesByPackage.put(otherPackage, newResourceInformation(r4));
        packageRegistry.resourcesByPackage.put(otherPackage, newResourceInformation(r5));
        // when
        ImmutableList<IBaseResource> result = packageRegistry.getResources(fhirPackage);
        // then
        assertEquals(Arrays.asList(r1, r2), result);
    }

    /**
     * Checks the contract details of the success path: no defensive copying of the resources
     * themselves, concrete immutable-list type and standard List equality behaviour.
     */
    @Test
    void getResources_whenSuccessPath_thenElementsAreIdenticalAndListContractIsStandard() throws Exception {
        // given
        IBaseResource r1 = mock(IBaseResource.class);
        IBaseResource r2 = mock(IBaseResource.class);
        register(fhirPackage, r1, r2);
        // when
        ImmutableList<IBaseResource> resources = packageRegistry.getResources(fhirPackage);
        // then
        assertInstanceOf(ImmutableList.class, resources);
        assertSame(r1, resources.get(0));
        assertSame(r2, resources.get(1));
        assertEquals(new ArrayList<>(Arrays.asList(r1, r2)), resources);
        assertEquals(resources.hashCode(), new ArrayList<>(Arrays.asList(r1, r2)).hashCode());
    }
}