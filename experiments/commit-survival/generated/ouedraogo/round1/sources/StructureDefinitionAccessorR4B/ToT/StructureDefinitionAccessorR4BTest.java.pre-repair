package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CanonicalResourceAccessorR4B;
import de.fhlintstone.accessors.model.ICanonicalResourceAccessor;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

/**
 * JUnit 4 tests for {@link StructureDefinitionAccessorR4B}.
 *
 * <p>No type of the library under test is mocked or extended: the collaborator
 * {@link IAccessorCache} is implemented by a small hand written stub inside this test and the
 * accessors handed out by it are plain {@link Proxy} instances. All FHIR model objects are real
 * objects created through their public constructors / setters.</p>
 */
public class StructureDefinitionAccessorR4BTest {

    private static final String NAME = "Patient";
    private static final String URL = "http://hl7.org/fhir/StructureDefinition/patient";
    private static final String DESCRIPTION = "Definition of the Patient resource";
    private static final String TYPE = "Patient";
    private static final String BASE_DEFINITION = "http://hl7.org/fhir/StructureDefinition/DomainResource";

    private StubAccessorCache cache;
    private StructureDefinition structureDefinition;
    private StructureDefinitionAccessorR4B accessor;

    @Before
    public void setUp() {
        cache = new StubAccessorCache();
        structureDefinition = new StructureDefinition();
        accessor = new StructureDefinitionAccessorR4B(cache, structureDefinition);
        // Whatever the constructor chain may have requested is irrelevant for the tests below.
        cache.resetRequests();
    }

    // ------------------------------------------------------------------
    // Contract
    // ------------------------------------------------------------------

    @Test
    public void accessorImplementsTheStructureDefinitionContracts() {
        assertThat(accessor, Matchers.instanceOf(StructureDefinitionAccessorR4B.class));
        assertThat(accessor, Matchers.instanceOf(IStructureDefinitionAccessor.class));
        assertThat(accessor, Matchers.instanceOf(ICanonicalResourceAccessor.class));
        assertThat(accessor, Matchers.instanceOf(CanonicalResourceAccessorR4B.class));
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void getNameReturnsValueWhenPresent() {
        structureDefinition.setName(NAME);

        Optional<String> result = accessor.getName();

        assertTrue(result.isPresent());
        assertEquals(NAME, result.get());
    }

    @Test
    public void getNameReturnsEmptyWhenAbsent() {
        Optional<String> result = accessor.getName();

        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void blankButPresentNameIsStillReturned() {
        structureDefinition.setName("");

        assertEquals(Optional.of(""), accessor.getName());
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void getUrlReturnsValueWhenPresent() {
        structureDefinition.setUrl(URL);

        Optional<String> result = accessor.getUrl();

        assertTrue(result.isPresent());
        assertEquals(URL, result.get());
    }

    @Test
    public void getUrlReturnsEmptyWhenAbsent() {
        Optional<String> result = accessor.getUrl();

        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void blankButPresentUrlIsStillReturned() {
        structureDefinition.setUrl("");

        assertEquals(Optional.of(""), accessor.getUrl());
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void getDescriptionReturnsValueWhenPresent() {
        structureDefinition.setDescription(DESCRIPTION);

        Optional<String> result = accessor.getDescription();

        assertTrue(result.isPresent());
        assertEquals(DESCRIPTION, result.get());
    }

    @Test
    public void getDescriptionReturnsEmptyWhenAbsent() {
        Optional<String> result = accessor.getDescription();

        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    // ------------------------------------------------------------------
    // getType()
    // ------------------------------------------------------------------

    @Test
    public void getTypeReturnsValueWhenPresent() {
        structureDefinition.setType(TYPE);

        Optional<String> result = accessor.getType();

        assertTrue(result.isPresent());
        assertEquals(TYPE, result.get());
    }

    @Test
    public void getTypeReturnsEmptyWhenAbsent() {
        Optional<String> result = accessor.getType();

        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    // ------------------------------------------------------------------
    // getBaseDefinition()
    // ------------------------------------------------------------------

    @Test
    public void getBaseDefinitionReturnsValueWhenPresent() {
        structureDefinition.setBaseDefinition(BASE_DEFINITION);

        Optional<String> result = accessor.getBaseDefinition();

        assertTrue(result.isPresent());
        assertEquals(BASE_DEFINITION, result.get());
    }

    @Test
    public void getBaseDefinitionReturnsEmptyWhenAbsent() {
        Optional<String> result = accessor.getBaseDefinition();

        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    // ------------------------------------------------------------------
    // Combination / bare object
    // ------------------------------------------------------------------

    @Test
    public void allOptionalPropertiesAreEmptyForABareStructureDefinition() {
        assertEquals(Optional.empty(), accessor.getName());
        assertEquals(Optional.empty(), accessor.getUrl());
        assertEquals(Optional.empty(), accessor.getDescription());
        assertEquals(Optional.empty(), accessor.getType());
        assertEquals(Optional.empty(), accessor.getBaseDefinition());
        assertFalse(accessor.getSnapshot().isPresent());
        assertFalse(accessor.getDifferential().isPresent());
        assertTrue(accessor.getExtensions().isEmpty());
        assertTrue(accessor.getModifierExtensions().isEmpty());
    }

    @Test
    public void allPropertiesAreReadIndependentlyOfEachOther() {
        structureDefinition.setName(NAME);
        structureDefinition.setUrl(URL);
        structureDefinition.setDescription(DESCRIPTION);
        structureDefinition.setType(TYPE);
        structureDefinition.setBaseDefinition(BASE_DEFINITION);

        assertEquals(Optional.of(NAME), accessor.getName());
        assertEquals(Optional.of(URL), accessor.getUrl());
        assertEquals(Optional.of(DESCRIPTION), accessor.getDescription());
        assertEquals(Optional.of(TYPE), accessor.getType());
        assertEquals(Optional.of(BASE_DEFINITION), accessor.getBaseDefinition());
    }

    // ------------------------------------------------------------------
    // getSnapshot()
    // ------------------------------------------------------------------

    @Test
    public void getSnapshotReturnsCachedAccessorWhenPresent() {
        StructureDefinition.SnapshotComponent snapshot = new StructureDefinition.SnapshotComponent();
        structureDefinition.setSnapshot(snapshot);

        Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();

        assertTrue(result.isPresent());
        assertThat(result.get(), Matchers.instanceOf(IStructureDefinitionSnapshotComponentAccessor.class));
        assertSame(cache.accessorFor(snapshot), result.get());

        List<Object> requestedObjects = cache.requestedObjects();
        assertEquals(1, requestedObjects.size());
        assertSame(snapshot, requestedObjects.get(0));
        assertEquals(IStructureDefinitionSnapshotComponentAccessor.class, cache.requestedTypes().get(0));
    }

    @Test
    public void getSnapshotReturnsEmptyWhenAbsent() {
        Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();

        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
        assertTrue("No cache interaction expected", cache.requestedObjects().isEmpty());
        assertTrue("No cache interaction expected", cache.requestedTypes().isEmpty());
    }

    @Test
    public void getSnapshotDelegatesToTheCacheOnEveryCall() {
        StructureDefinition.SnapshotComponent snapshot = new StructureDefinition.SnapshotComponent();
        structureDefinition.setSnapshot(snapshot);

        Optional<IStructureDefinitionSnapshotComponentAccessor> first = accessor.getSnapshot();
        Optional<IStructureDefinitionSnapshotComponentAccessor> second = accessor.getSnapshot();

        assertEquals(2, cache.requestedObjects().size());
        assertSame(snapshot, cache.requestedObjects().get(0));
        assertSame(snapshot, cache.requestedObjects().get(1));
        assertSame(first.get(), second.get());
    }

    // ------------------------------------------------------------------
    // getDifferential()
    // ------------------------------------------------------------------

    @Test
    public void getDifferentialReturnsCachedAccessorWhenPresent() {
        StructureDefinition.DifferentialComponent differential = new StructureDefinition.DifferentialComponent();
        structureDefinition.setDifferential(differential);

        Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();

        assertTrue(result.isPresent());
        assertThat(result.get(), Matchers.instanceOf(IStructureDefinitionDifferentialComponentAccessor.class));
        assertSame(cache.accessorFor(differential), result.get());

        List<Object> requestedObjects = cache.requestedObjects();
        assertEquals(1, requestedObjects.size());
        assertSame(differential, requestedObjects.get(0));
        assertEquals(IStructureDefinitionDifferentialComponentAccessor.class, cache.requestedTypes().get(0));
    }

    @Test
    public void getDifferentialReturnsEmptyWhenAbsent() {
        Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();

        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
        assertTrue("No cache interaction expected", cache.requestedObjects().isEmpty());
        assertTrue("No cache interaction expected", cache.requestedTypes().isEmpty());
    }

    // ------------------------------------------------------------------
    // getExtensions()
    // ------------------------------------------------------------------

    @Test
    public void getExtensionsMapsEveryExtensionInOriginalOrder() {
        Extension first = new Extension();
        Extension second = new Extension();
        Extension third = new Extension();
        structureDefinition.addExtension(first);
        structureDefinition.addExtension(second);
        structureDefinition.addExtension(third);

        ImmutableList<IExtensionAccessor> result = accessor.getExtensions();

        assertThat(result, Matchers.hasSize(3));
        assertSame(cache.accessorFor(first), result.get(0));
        assertSame(cache.accessorFor(second), result.get(1));
        assertSame(cache.accessorFor(third), result.get(2));

        List<Object> requestedObjects = cache.requestedObjects();
        assertThat(requestedObjects, Matchers.hasSize(3));
        assertSame(first, requestedObjects.get(0));
        assertSame(second, requestedObjects.get(1));
        assertSame(third, requestedObjects.get(2));
        for (Class<?> requestedType : cache.requestedTypes()) {
            assertEquals(IExtensionAccessor.class, requestedType);
        }
    }

    @Test
    public void getExtensionsReturnsEmptyListWhenNonePresent() {
        ImmutableList<IExtensionAccessor> result = accessor.getExtensions();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertTrue("No cache interaction expected", cache.requestedObjects().isEmpty());
    }

    @Test
    public void extensionListsAreImmutable() {
        structureDefinition.addExtension(new Extension());

        ImmutableList<IExtensionAccessor> populated = accessor.getExtensions();
        try {
            populated.add(null);
            fail("Expected an UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ImmutableList must not be modifiable
        }

        ImmutableList<IExtensionAccessor> empty = new StructureDefinitionAccessorR4B(cache, new StructureDefinition())
                .getExtensions();
        try {
            empty.add(null);
            fail("Expected an UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ImmutableList must not be modifiable
        }
    }

    // ------------------------------------------------------------------
    // getModifierExtensions()
    // ------------------------------------------------------------------

    @Test
    public void getModifierExtensionsMapsEveryModifierExtensionInOriginalOrder() {
        Extension first = new Extension();
        Extension second = new Extension();
        structureDefinition.addModifierExtension(first);
        structureDefinition.addModifierExtension(second);

        ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();

        assertThat(result, Matchers.hasSize(2));
        assertSame(cache.accessorFor(first), result.get(0));
        assertSame(cache.accessorFor(second), result.get(1));

        List<Object> requestedObjects = cache.requestedObjects();
        assertThat(requestedObjects, Matchers.hasSize(2));
        assertSame(first, requestedObjects.get(0));
        assertSame(second, requestedObjects.get(1));
        for (Class<?> requestedType : cache.requestedTypes()) {
            assertEquals(IExtensionAccessor.class, requestedType);
        }
    }

    @Test
    public void getModifierExtensionsReturnsEmptyListWhenNonePresent() {
        ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertTrue("No cache interaction expected", cache.requestedObjects().isEmpty());
    }

    @Test
    public void extensionsAndModifierExtensionsAreIndependent() {
        Extension extension = new Extension();
        Extension modifierExtension = new Extension();
        structureDefinition.addExtension(extension);
        structureDefinition.addModifierExtension(modifierExtension);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        assertThat(extensions, Matchers.hasSize(1));
        assertThat(modifierExtensions, Matchers.hasSize(1));
        assertSame(cache.accessorFor(extension), extensions.get(0));
        assertSame(cache.accessorFor(modifierExtension), modifierExtensions.get(0));
        assertNotSame(extensions.get(0), modifierExtensions.get(0));
    }

    // ------------------------------------------------------------------
    // Error scenarios – a cache that cannot resolve a model object
    // ------------------------------------------------------------------

    @Test
    public void snapshotLookupFailsFastWhenTheCacheCannotResolveTheComponent() {
        StructureDefinition withSnapshot = new StructureDefinition();
        withSnapshot.setSnapshot(new StructureDefinition.SnapshotComponent());

        try {
            StructureDefinitionAccessorR4B brokenAccessor =
                    new StructureDefinitionAccessorR4B(new NullAccessorCache(), withSnapshot);
            brokenAccessor.getSnapshot();
            fail("Expected a NullPointerException, because Optional.of(null) is not allowed.");
        } catch (NullPointerException expected) {
            // The accessor does not guard against an unresolvable model object.
        }
    }

    @Test
    public void differentialLookupFailsFastWhenTheCacheCannotResolveTheComponent() {
        StructureDefinition withDifferential = new StructureDefinition();
        withDifferential.setDifferential(new StructureDefinition.DifferentialComponent());

        try {
            StructureDefinitionAccessorR4B brokenAccessor =
                    new StructureDefinitionAccessorR4B(new NullAccessorCache(), withDifferential);
            brokenAccessor.getDifferential();
            fail("Expected a NullPointerException, because Optional.of(null) is not allowed.");
        } catch (NullPointerException expected) {
            // The accessor does not guard against an unresolvable model object.
        }
    }

    @Test
    public void extensionMappingFailsFastWhenTheCacheCannotResolveAComponent() {
        StructureDefinition withExtension = new StructureDefinition();
        withExtension.addExtension(new Extension());

        try {
            new StructureDefinitionAccessorR4B(new NullAccessorCache(), withExtension).getExtensions();
            fail("Expected a NullPointerException, because ImmutableList rejects null elements.");
        } catch (NullPointerException expected) {
            // The accessor does not guard against an unresolvable model object.
        }
    }

    // ------------------------------------------------------------------
    // Test doubles (hand written – nothing of the library is mocked)
    // ------------------------------------------------------------------

    /**
     * Records every request and hands out one stable {@link Proxy} per model object, so the tests
     * can verify <em>which</em> object was requested and <em>which</em> accessor type was asked for.
     */
    private static final class StubAccessorCache implements IAccessorCache {

        private final Map<Object, IAccessor> handedOut = new IdentityHashMap<>();
        private final List<Object> requestedObjects = new ArrayList<>();
        private final List<Class<?>> requestedTypes = new ArrayList<>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            requestedObjects.add(modelObject);
            return register(modelObject, IAccessor.class);
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            requestedObjects.add(modelObject);
            requestedTypes.add(accessorType);
            return accessorType.cast(register(modelObject, accessorType));
        }

        private IAccessor register(Object modelObject, Class<?> accessorType) {
            IAccessor existing = handedOut.get(modelObject);
            if (existing != null) {
                return existing;
            }
            IAccessor created = newAccessor(modelObject, accessorType);
            handedOut.put(modelObject, created);
            return created;
        }

        private static IAccessor newAccessor(final Object modelObject, final Class<?> accessorType) {
            InvocationHandler handler = new InvocationHandler() {
                @Override
                public Object invoke(Object proxy, java.lang.reflect.Method method, Object[] args) {
                    switch (method.getName()) {
                        case "toString":
                            return "stub[" + accessorType.getName() + " for " + modelObject + "]";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == (args == null ? null : args[0]);
                        default:
                            return null;
                    }
                }
            };
            return (IAccessor) Proxy.newProxyInstance(
                    StubAccessorCache.class.getClassLoader(),
                    new Class<?>[] {accessorType},
                    handler);
        }

        private IAccessor accessorFor(Object modelObject) {
            return handedOut.get(modelObject);
        }

        private List<Object> requestedObjects() {
            return new ArrayList<>(requestedObjects);
        }

        private List<Class<?>> requestedTypes() {
            return new ArrayList<>(requestedTypes);
        }

        private void resetRequests() {
            requestedObjects.clear();
            requestedTypes.clear();
        }
    }

    /** Cache that is unable to resolve anything – used for the error scenarios. */
    private static final class NullAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }
}
