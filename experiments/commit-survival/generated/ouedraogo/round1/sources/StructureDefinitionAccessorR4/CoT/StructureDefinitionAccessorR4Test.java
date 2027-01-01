
package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;

/**
 * JUnit 4 tests for {@link StructureDefinitionAccessorR4}.
 */
public class StructureDefinitionAccessorR4Test {

    private static final String NAME = "PatientProfile";
    private static final String URL = "http://example.org/fhir/StructureDefinition/patient-profile";
    private static final String DESCRIPTION = "A profile for patients";
    private static final String TYPE = "Patient";
    private static final String BASE_DEFINITION = "http://hl7.org/fhir/StructureDefinition/Patient";

    private static final String EXTENSION_URL_1 = "http://example.org/fhir/StructureDefinition/ext-1";
    private static final String EXTENSION_URL_2 = "http://example.org/fhir/StructureDefinition/ext-2";
    private static final String MODIFIER_EXTENSION_URL = "http://example.org/fhir/StructureDefinition/mod-ext-1";

    private RecordingAccessorCache cache;
    private StructureDefinition structureDefinition;
    private StructureDefinitionAccessorR4 accessor;

    @Before
    public void setUp() {
        cache = new RecordingAccessorCache();
        structureDefinition = createFullyPopulatedStructureDefinition();
        accessor = new StructureDefinitionAccessorR4(cache, structureDefinition);
    }

    // ------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------

    @Test
    public void constructorCreatesAccessorForGivenStructureDefinition() {
        RecordingAccessorCache localCache = new RecordingAccessorCache();
        StructureDefinition localSd = new StructureDefinition();

        StructureDefinitionAccessorR4 localAccessor =
                new StructureDefinitionAccessorR4(localCache, localSd);

        assertNotNull(localAccessor);
        assertTrue(localAccessor instanceof StructureDefinitionAccessorR4);
        assertTrue(localAccessor instanceof MetadataResourceAccessorR4);
        assertTrue(localAccessor instanceof IStructureDefinitionAccessor);
        assertTrue(localAccessor instanceof IAccessor);
    }

    @Test
    public void constructorAcceptsStructureDefinitionWithoutAnyContent() {
        StructureDefinition empty = new StructureDefinition();
        StructureDefinitionAccessorR4 localAccessor =
                new StructureDefinitionAccessorR4(new RecordingAccessorCache(), empty);

        assertNotNull(localAccessor);
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void getNameReturnsConfiguredName() {
        Optional<String> result = accessor.getName();

        assertTrue(result.isPresent());
        assertEquals(NAME, result.get());
    }

    @Test
    public void getNameReturnsEmptyWhenNameIsNotSet() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR4 localAccessor =
                new StructureDefinitionAccessorR4(new RecordingAccessorCache(), sd);

        assertThat(localAccessor.getName(), Matchers.is(Optional.<String>empty()));
        assertFalse(localAccessor.getName().isPresent());
    }

    @Test
    public void getNameReturnsValueWhenNameIsBlank() {
        structureDefinition.setName(" ");

        assertThat(accessor.getName(), Matchers.is(Optional.of(" ")));
    }

    @Test
    public void getNameReturnsValueWithSpecialCharacters() {
        String name = "Patient \"Profile\" <test> & \u00fcnicode";
        structureDefinition.setName(name);

        assertThat(accessor.getName(), Matchers.is(Optional.of(name)));
    }

    @Test
    public void getNameFollowsChangesOfTheWrappedModel() {
        structureDefinition.setName(NAME);
        assertTrue(accessor.getName().isPresent());

        structureDefinition.setName(null);

        assertThat(accessor.getName(), Matchers.is(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void getUrlReturnsConfiguredUrl() {
        assertThat(accessor.getUrl(), Matchers.is(Optional.of(URL)));
    }

    @Test
    public void getUrlReturnsEmptyWhenUrlIsNotSet() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR4 localAccessor =
                new StructureDefinitionAccessorR4(new RecordingAccessorCache(), sd);

        assertThat(localAccessor.getUrl(), Matchers.is(Optional.<String>empty()));
    }

    @Test
    public void getUrlReturnsEmptyWhenUrlIsResetToNull() {
        structureDefinition.setUrl(null);

        assertThat(accessor.getUrl(), Matchers.is(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void getDescriptionReturnsConfiguredDescription() {
        assertThat(accessor.getDescription(), Matchers.is(Optional.of(DESCRIPTION)));
    }

    @Test
    public void getDescriptionReturnsEmptyWhenDescriptionIsNotSet() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR4 localAccessor =
                new StructureDefinitionAccessorR4(new RecordingAccessorCache(), sd);

        assertThat(localAccessor.getDescription(), Matchers.is(Optional.<String>empty()));
    }

    @Test
    public void getDescriptionReturnsEmptyWhenDescriptionIsResetToNull() {
        structureDefinition.setDescription(null);

        assertThat(accessor.getDescription(), Matchers.is(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // getType()
    // ------------------------------------------------------------------

    @Test
    public void getTypeReturnsConfiguredType() {
        assertThat(accessor.getType(), Matchers.is(Optional.of(TYPE)));
    }

    @Test
    public void getTypeReturnsEmptyWhenTypeIsNotSet() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR4 localAccessor =
                new StructureDefinitionAccessorR4(new RecordingAccessorCache(), sd);

        assertThat(localAccessor.getType(), Matchers.is(Optional.<String>empty()));
    }

    @Test
    public void getTypeReturnsEmptyWhenTypeIsResetToNull() {
        structureDefinition.setType(null);

        assertThat(accessor.getType(), Matchers.is(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // getBaseDefinition()
    // ------------------------------------------------------------------

    @Test
    public void getBaseDefinitionReturnsConfiguredBaseDefinition() {
        assertThat(accessor.getBaseDefinition(), Matchers.is(Optional.of(BASE_DEFINITION)));
    }

    @Test
    public void getBaseDefinitionReturnsEmptyWhenBaseDefinitionIsNotSet() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR4 localAccessor =
                new StructureDefinitionAccessorR4(new RecordingAccessorCache(), sd);

        assertThat(localAccessor.getBaseDefinition(), Matchers.is(Optional.<String>empty()));
    }

    @Test
    public void getBaseDefinitionReturnsEmptyWhenBaseDefinitionIsResetToNull() {
        structureDefinition.setBaseDefinition(null);

        assertThat(accessor.getBaseDefinition(), Matchers.is(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // getSnapshot()
    // ------------------------------------------------------------------

    @Test
    public void getSnapshotReturnsAccessorWhenSnapshotIsPresent() {
        Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();

        assertTrue(result.isPresent());
        assertThat(result.get(), Matchers.instanceOf(IStructureDefinitionSnapshotComponentAccessor.class));
        assertRequested(cache, structureDefinition.getSnapshot());
    }

    @Test
    public void getSnapshotReturnsEmptyWhenSnapshotIsNotSet() {
        StructureDefinition sd = createFullyPopulatedStructureDefinition();
        sd.setSnapshot(null);
        StructureDefinitionAccessorR4 localAccessor =
                new StructureDefinitionAccessorR4(new RecordingAccessorCache(), sd);

        assertThat(localAccessor.getSnapshot(), Matchers.is(Optional.<IStructureDefinitionSnapshotComponentAccessor>empty()));
    }

    @Test
    public void getSnapshotReturnsAccessorForEmptySnapshotComponent() {
        StructureDefinition sd = new StructureDefinition();
        sd.setSnapshot(new StructureDefinition.SnapshotComponent());
        StructureDefinitionAccessorR4 localAccessor =
                new StructureDefinitionAccessorR4(new RecordingAccessorCache(), sd);

        assertTrue(localAccessor.getSnapshot().isPresent());
    }

    @Test
    public void getSnapshotReturnsStableResultOnRepeatedCalls() {
        IStructureDefinitionSnapshotComponentAccessor first = accessor.getSnapshot().get();
        IStructureDefinitionSnapshotComponentAccessor second = accessor.getSnapshot().get();

        assertSame(first, second);
    }

    @Test
    public void getSnapshotThrowsNullPointerExceptionWhenCacheReturnsNullAccessor() {
        RecordingAccessorCache nullCache = new RecordingAccessorCache();
        nullCache.setReturnNullAccessors(true);
        StructureDefinitionAccessorR4 localAccessor =
                new StructureDefinitionAccessorR4(nullCache, structureDefinition);

        try {
            localAccessor.getSnapshot();
            fail("Expected a NullPointerException because Optional.of() rejects null accessors");
        } catch (NullPointerException expected) {
            // documented fail-fast behaviour
        }
    }

    // ------------------------------------------------------------------
    // getDifferential()
    // ------------------------------------------------------------------

    @Test
    public void getDifferentialReturnsAccessorWhenDifferentialIsPresent() {
        Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();

        assertTrue(result.isPresent());
        assertThat(result.get(), Matchers.instanceOf(IStructureDefinitionDifferentialComponentAccessor.class));
        assertRequested(cache, structureDefinition.getDifferential());
    }

    @Test
    public void getDifferentialReturnsEmptyWhenDifferentialIsNotSet() {
        StructureDefinition sd = createFullyPopulatedStructureDefinition();
        sd.setDifferential(null);
        StructureDefinitionAccessorR4 localAccessor =
                new StructureDefinitionAccessorR4(new RecordingAccessorCache(), sd);

        assertThat(localAccessor.getDifferential(), Matchers.is(Optional.<IStructureDefinitionDifferentialComponentAccessor>empty()));
    }

    @Test
    public void getDifferentialReturnsAccessorForEmptyDifferentialComponent() {
        StructureDefinition sd = new StructureDefinition();
        sd.setDifferential(new StructureDefinition.DifferentialComponent());
        StructureDefinitionAccessorR4 localAccessor =
                new StructureDefinitionAccessorR4(new RecordingAccessorCache(), sd);

        assertTrue(localAccessor.getDifferential().isPresent());
    }

    @Test
    public void snapshotAndDifferentialAreIndependent() {
        StructureDefinition sd = new StructureDefinition();
        sd.setSnapshot(new StructureDefinition.SnapshotComponent());

        StructureDefinitionAccessorR4 localAccessor =
                new StructureDefinitionAccessorR4(new RecordingAccessorCache(), sd);

        assertTrue(localAccessor.getSnapshot().isPresent());
        assertFalse(localAccessor.getDifferential().isPresent());
    }

    @Test
    public void getDifferentialThrowsNullPointerExceptionWhenCacheReturnsNullAccessor() {
        RecordingAccessorCache nullCache = new RecordingAccessorCache();
        nullCache.setReturnNullAccessors(true);
        StructureDefinitionAccessorR4 localAccessor =
                new StructureDefinitionAccessorR4(nullCache, structureDefinition);

        try {
            localAccessor.getDifferential();
            fail("Expected a NullPointerException because Optional.of() rejects null accessors");
        } catch (NullPointerException expected) {
            // documented fail-fast behaviour
        }
    }

    // ------------------------------------------------------------------
    // getExtensions()
    // ------------------------------------------------------------------

    @Test
    public void getExtensionsReturnsAccessorForEveryExtension() {
        ImmutableList<IExtensionAccessor> result = accessor.getExtensions();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertThat(result.get(0), Matchers.instanceOf(IExtensionAccessor.class));
        assertThat(result.get(1), Matchers.instanceOf(IExtensionAccessor.class));
        assertNotSame(result.get(0), result.get(1));
    }

    @Test
    public void getExtensionsPreservesOrderOfExtensions() {
        Extension first = createExtension(EXTENSION_URL_1);
        Extension second = createExtension(EXTENSION_URL_2);
        StructureDefinition sd = new StructureDefinition();
        sd.addExtension(first);
        sd.addExtension(second);
        RecordingAccessorCache localCache = new RecordingAccessorCache();

        ImmutableList<IExtensionAccessor> result =
                new StructureDefinitionAccessorR4(localCache, sd).getExtensions();

        assertEquals(2, result.size());
        List<Object> requested = localCache.getRequestedModelObjects();
        assertTrue(requested.indexOf(first) < requested.indexOf(second));
    }

    @Test
    public void getExtensionsReturnsEmptyListWhenNoExtensionsArePresent() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR4 localAccessor =
                new StructureDefinitionAccessorR4(new RecordingAccessorCache(), sd);

        ImmutableList<IExtensionAccessor> result = localAccessor.getExtensions();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertThat(result, Matchers.<IExtensionAccessor>empty());
    }

    @Test
    public void getExtensionsIgnoresModifierExtensions() {
        StructureDefinition sd = new StructureDefinition();
        sd.addModifierExtension(createExtension(MODIFIER_EXTENSION_URL));
        StructureDefinitionAccessorR4 localAccessor =
                new StructureDefinitionAccessorR4(new RecordingAccessorCache(), sd);

        assertTrue(localAccessor.getExtensions().isEmpty());
        assertEquals(1, localAccessor.getModifierExtensions().size());
    }

    @Test
    public void getExtensionsHandlesExtensionWithoutUrl() {
        StructureDefinition sd = new StructureDefinition();
        sd.addExtension(new Extension());
        StructureDefinitionAccessorR4 localAccessor =
                new StructureDefinitionAccessorR4(new RecordingAccessorCache(), sd);

        ImmutableList<IExtensionAccessor> result = localAccessor.getExtensions();

        assertEquals(1, result.size());
        assertNotNull(result.get(0));
    }

    @Test
    public void getExtensionsReturnsImmutableList() {
        final ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        try {
            extensions.add(null);
            fail("Expected an UnsupportedOperationException for an ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // ImmutableList is immutable
        }
    }

    @Test
    public void getExtensionsReturnsConsistentResultOnRepeatedCalls() {
        ImmutableList<IExtensionAccessor> first = accessor.getExtensions();
        ImmutableList<IExtensionAccessor> second = accessor.getExtensions();

        assertEquals(first, second);
        assertEquals(first.size(), second.size());
    }

    @Test
    public void getExtensionsThrowsNullPointerExceptionWhenCacheReturnsNullAccessor() {
        RecordingAccessorCache nullCache = new RecordingAccessorCache();
        nullCache.setReturnNullAccessors(true);
        StructureDefinitionAccessorR4 localAccessor =
                new StructureDefinitionAccessorR4(nullCache, structureDefinition);

        try {
            localAccessor.getExtensions();
            fail("Expected a NullPointerException because ImmutableList rejects null elements");
        } catch (NullPointerException expected) {
            // documented fail-fast behaviour
        }
    }

    // ------------------------------------------------------------------
    // getModifierExtensions()
    // ------------------------------------------------------------------

    @Test
    public void getModifierExtensionsReturnsAccessorForEveryModifierExtension() {
        ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertThat(result.get(0), Matchers.instanceOf(IExtensionAccessor.class));
    }

    @Test
    public void getModifierExtensionsPreservesOrder() {
        Extension first = createExtension(MODIFIER_EXTENSION_URL);
        Extension second = createExtension("http://example.org/fhir/StructureDefinition/mod-ext-2");
        StructureDefinition sd = new StructureDefinition();
        sd.addModifierExtension(first);
        sd.addModifierExtension(second);
        RecordingAccessorCache localCache = new RecordingAccessorCache();

        ImmutableList<IExtensionAccessor> result =
                new StructureDefinitionAccessorR4(localCache, sd).getModifierExtensions();

        assertEquals(2, result.size());
        List<Object> requested = localCache.getRequestedModelObjects();
        assertTrue(requested.indexOf(first) < requested.indexOf(second));
    }

    @Test
    public void getModifierExtensionsReturnsEmptyListWhenNoneArePresent() {
        StructureDefinition sd = createFullyPopulatedStructureDefinition();
        sd.setModifierExtension(new ArrayList<Extension>());
        StructureDefinitionAccessorR4 localAccessor =
                new StructureDefinitionAccessorR4(new RecordingAccessorCache(), sd);

        ImmutableList<IExtensionAccessor> result = localAccessor.getModifierExtensions();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void getModifierExtensionsReturnsImmutableList() {
        final ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        try {
            modifierExtensions.add(null);
            fail("Expected an UnsupportedOperationException for an ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // ImmutableList is immutable
        }
    }

    @Test
    public void getModifierExtensionsThrowsNullPointerExceptionWhenCacheReturnsNullAccessor() {
        RecordingAccessorCache nullCache = new RecordingAccessorCache();
        nullCache.setReturnNullAccessors(true);
        StructureDefinitionAccessorR4 localAccessor =
                new StructureDefinitionAccessorR4(nullCache, structureDefinition);

        try {
            localAccessor.getModifierExtensions();
            fail("Expected a NullPointerException because ImmutableList rejects null elements");
        } catch (NullPointerException expected) {
            // documented fail-fast behaviour
        }
    }

    // ------------------------------------------------------------------
    // All accessors on an empty resource
    // ------------------------------------------------------------------

    @Test
    public void allAccessorsAreEmptyForEmptyStructureDefinition() {
        StructureDefinition empty = new StructureDefinition();
        StructureDefinitionAccessorR4 localAccessor =
                new StructureDefinitionAccessorR4(new RecordingAccessorCache(), empty);

        assertThat(localAccessor.getName(), Matchers.is(Optional.<String>empty()));
        assertThat(localAccessor.getUrl(), Matchers.is(Optional.<String>empty()));
        assertThat(localAccessor.getDescription(), Matchers.is(Optional.<String>empty()));
        assertThat(localAccessor.getType(), Matchers.is(Optional.<String>empty()));
        assertThat(localAccessor.getBaseDefinition(), Matchers.is(Optional.<String>empty()));
        assertThat(localAccessor.getSnapshot(),
                Matchers.is(Optional.<IStructureDefinitionSnapshotComponentAccessor>empty()));
        assertThat(localAccessor.getDifferential(),
                Matchers.is(Optional.<IStructureDefinitionDifferentialComponentAccessor>empty()));
        assertTrue(localAccessor.getExtensions().isEmpty());
        assertTrue(localAccessor.getModifierExtensions().isEmpty());
    }

    // ------------------------------------------------------------------
    // Value object semantics (lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void accessorIsEqualToItselfAndHasStableHashCode() {
        assertEquals(accessor, accessor);
        assertThat(accessor, Matchers.sameInstance(accessor));
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    @Test
    public void accessorIsNotEqualToNull() {
        assertFalse(accessor.equals(null));
        assertNotEquals(accessor, (Object) null);
    }

    @Test
    public void accessorIsNotEqualToForeignObject() {
        assertFalse(accessor.equals(new Object()));
        assertFalse(accessor.equals("StructureDefinitionAccessorR4"));
        assertNotEquals(accessor, (Object) new Object());
    }

    @Test
    public void differentStructureDefinitionsProduceDifferentAccessors() {
        StructureDefinitionAccessorR4 other =
                new StructureDefinitionAccessorR4(cache, new StructureDefinition());

        assertNotNull(other);
        assertFalse(accessor.equals(other));
        assertNotSame(accessor, other);
    }

    // ------------------------------------------------------------------
    // Helpers / test doubles
    // ------------------------------------------------------------------

    private static StructureDefinition createFullyPopulatedStructureDefinition() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName(NAME);
        sd.setUrl(URL);
        sd.setDescription(DESCRIPTION);
        sd.setType(TYPE);
        sd.setBaseDefinition(BASE_DEFINITION);
        sd.setSnapshot(new StructureDefinition.SnapshotComponent());
        sd.setDifferential(new StructureDefinition.DifferentialComponent());
        sd.addExtension(createExtension(EXTENSION_URL_1));
        sd.addExtension(createExtension(EXTENSION_URL_2));
        sd.addModifierExtension(createExtension(MODIFIER_EXTENSION_URL));
        return sd;
    }

    private static Extension createExtension(String url) {
        Extension extension = new Extension();
        extension.setUrl(url);
        return extension;
    }

    private static void assertRequested(RecordingAccessorCache cache, Object modelObject) {
        assertTrue("Expected the cache to be asked for " + modelObject,
                cache.getRequestedModelObjects().contains(modelObject));
    }

    /**
     * Hand written {@link IAccessorCache} that records the requested model objects and hands out JDK
     * dynamic proxies for the requested accessor interfaces (no mocking framework involved).
     */
    private static final class RecordingAccessorCache implements IAccessorCache {

        private final List<Object> requestedModelObjects = new ArrayList<Object>();
        private final IdentityHashMap<Object, Object> proxiesByModelObject =
                new IdentityHashMap<Object, Object>();
        private boolean returnNullAccessors;

        @Override
        public IAccessor getAccessor(Object modelObject) {
            requestedModelObjects.add(modelObject);
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            requestedModelObjects.add(modelObject);
            if (accessorType == null) {
                throw new IllegalArgumentException("accessorType must not be null");
            }
            if (returnNullAccessors) {
                return null;
            }
            return accessorType.cast(proxyFor(modelObject, accessorType));
        }

        void setReturnNullAccessors(boolean returnNullAccessors) {
            this.returnNullAccessors = returnNullAccessors;
        }

        List<Object> getRequestedModelObjects() {
            return Collections.unmodifiableList(new ArrayList<Object>(requestedModelObjects));
        }

        @SuppressWarnings("unchecked")
        private <T> T proxyFor(Object modelObject, Class<T> accessorType) {
            if (modelObject != null) {
                Object known = proxiesByModelObject.get(modelObject);
                if (known != null && accessorType.isInstance(known)) {
                    return (T) known;
                }
            }
            ClassLoader classLoader = accessorType.getClassLoader();
            if (classLoader == null) {
                classLoader = RecordingAccessorCache.class.getClassLoader();
            }
            T proxy = (T) Proxy.newProxyInstance(classLoader, new Class<?>[] {accessorType},
                    new AccessorInvocationHandler());
            if (modelObject != null) {
                proxiesByModelObject.put(modelObject, proxy);
            }
            return proxy;
        }
    }

    private static final class AccessorInvocationHandler implements InvocationHandler {

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("toString".equals(name) && (args == null || args.length == 0)) {
                return "stub accessor for " + proxy.getClass().getName();
            }
            if ("hashCode".equals(name) && (args == null || args.length == 0)) {
                return Integer.valueOf(System.identityHashCode(proxy));
            }
            if ("equals".equals(name) && args != null && args.length == 1) {
                return Boolean.valueOf(proxy == args[0]);
            }
            return defaultValue(method.getReturnType());
        }

        private static Object defaultValue(Class<?> returnType) {
            if (!returnType.isPrimitive()) {
                return null;
            }
            if (returnType == boolean.class) {
                return Boolean.FALSE;
            }
            if (returnType == byte.class) {
                return Byte.valueOf((byte) 0);
            }
            if (returnType == short.class) {
                return Short.valueOf((short) 0);
            }
            if (returnType == char.class) {
                return Character.valueOf((char) 0);
            }
            if (returnType == int.class) {
                return Integer.valueOf(0);
            }
            if (returnType == long.class) {
                return Long.valueOf(0L);
            }
            if (returnType == float.class) {
                return Float.valueOf(0f);
            }
            return Double.valueOf(0d);
        }
    }
}

