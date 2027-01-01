package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.*;

import static org.junit.Assert.*;

public class StructureDefinitionDifferentialComponentAccessorR5Test {

    /**
     * A very small {@link IAccessorCache} implementation that records whether
     * {@code getAccessor(Object,Class)} has been invoked and returns a proxy
     * instance of the requested accessor type.
     */
    private static class RecordingAccessorCache implements IAccessorCache {
        private final List<Object> accessedModelObjects = new ArrayList<>();
        private final Class<?> expectedAccessorType;
        private final Object proxyInstance;

        RecordingAccessorCache(Class<?> expectedAccessorType) {
            this.expectedAccessorType = expectedAccessorType;
            this.proxyInstance = Proxy.newProxyInstance(
                    expectedAccessorType.getClassLoader(),
                    new Class<?>[]{expectedAccessorType},
                    new DefaultInvocationHandler());
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the class under test
            throw new UnsupportedOperationException("Unexpected call");
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // Record the call
            accessedModelObjects.add(modelObject);
            // Verify that the requested type matches what the test expects
            assertEquals("Requested accessor type does not match expectation",
                    expectedAccessorType, accessorType);
            return (T) proxyInstance;
        }

        List<Object> getAccessedModelObjects() {
            return accessedModelObjects;
        }

        /** Simple handler that returns sensible defaults for the methods used in tests. */
        private static class DefaultInvocationHandler implements InvocationHandler {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                // Return empty optionals, empty lists or nulls as appropriate.
                Class<?> returnType = method.getReturnType();
                if (returnType.equals(Optional.class)) {
                    return Optional.empty();
                }
                if (returnType.equals(ImmutableList.class)) {
                    return ImmutableList.of();
                }
                if (returnType.isPrimitive()) {
                    // primitives are never expected here; return default value
                    if (returnType.equals(boolean.class)) return false;
                    if (returnType.equals(int.class)) return 0;
                }
                return null;
            }
        }
    }

    /**
     * A minimal concrete subclass of {@link StructureDefinitionDifferentialComponent}
     * that allows us to control {@code hasElement()} and {@code getElement()} behaviour
     * without relying on the full FHIR builder APIs.
     */
    private static class TestDifferentialComponent extends StructureDefinitionDifferentialComponent {
        private final List<ElementDefinition> elements;

        TestDifferentialComponent(List<ElementDefinition> elements) {
            this.elements = Objects.requireNonNull(elements);
        }

        @Override
        public boolean hasElement() {
            return !elements.isEmpty();
        }

        @Override
        public List<ElementDefinition> getElement() {
            return elements;
        }
    }

    @Test
    public void getElement_returnsEmptyListWhenNoElementsPresent_andDoesNotCallCache() {
        // Arrange ------------------------------------------------------------
        // Create a differential component with an empty element list.
        TestDifferentialComponent emptyComponent = new TestDifferentialComponent(Collections.emptyList());

        // The cache will fail the test if its getAccessor method is ever called.
        IAccessorCache strictCache = new IAccessorCache() {
            @Override
            public IAccessor getAccessor(Object modelObject) {
                throw new AssertionError("Unexpected call to getAccessor(Object)");
            }

            @Override
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                throw new AssertionError("Cache should not be consulted when there are no elements");
            }
        };

        StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(strictCache, emptyComponent);

        // Act -----------------------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert ---------------------------------------------------------------
        assertNotNull("Result must never be null", result);
        assertTrue("Result should be empty when the underlying component has no elements", result.isEmpty());
    }

    @Test
    public void getElement_wrapsAllElementsUsingCache_andPreservesOrder() {
        // Arrange ------------------------------------------------------------
        // Create a few dummy ElementDefinition instances.
        ElementDefinition el1 = new ElementDefinition();
        ElementDefinition el2 = new ElementDefinition();
        ElementDefinition el3 = new ElementDefinition();

        List<ElementDefinition> elementList = Arrays.asList(el1, el2, el3);
        TestDifferentialComponent component = new TestDifferentialComponent(elementList);

        // The cache records which model objects it receives.
        RecordingAccessorCache cache = new RecordingAccessorCache(IElementDefinitionAccessor.class);

        StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, component);

        // Act -----------------------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert ---------------------------------------------------------------
        // Verify the size matches the number of underlying elements.
        assertEquals("Returned list size must match underlying element count", elementList.size(), result.size());

        // Verify that each element was passed to the cache in the correct order.
        List<Object> accessed = cache.getAccessedModelObjects();
        assertEquals("Cache should be called once per element", elementList.size(), accessed.size());
        assertEquals("First element passed to cache", el1, accessed.get(0));
        assertEquals("Second element passed to cache", el2, accessed.get(1));
        assertEquals("Third element passed to cache", el3, accessed.get(2));

        // Verify that the list contains the proxy instances returned by the cache.
        for (IElementDefinitionAccessor accessorItem : result) {
            assertNotNull("Accessor items must not be null", accessorItem);
            // The proxy class name contains "$Proxy", which is a simple way to confirm it's a dynamic proxy.
            assertTrue("Returned accessor should be a dynamic proxy",
                    Proxy.isProxyClass(accessorItem.getClass()));
        }
    }

    @Test
    public void getElement_handlesSingleElementCorrectly() {
        // Arrange ------------------------------------------------------------
        ElementDefinition single = new ElementDefinition();
        TestDifferentialComponent component = new TestDifferentialComponent(Collections.singletonList(single));

        RecordingAccessorCache cache = new RecordingAccessorCache(IElementDefinitionAccessor.class);
        StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, component);

        // Act -----------------------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert ---------------------------------------------------------------
        assertEquals("Expected exactly one accessor in the result", 1, result.size());
        assertEquals("Cache should have been called exactly once", 1, cache.getAccessedModelObjects().size());
        assertSame("The model object passed to cache must be the single element", single,
                cache.getAccessedModelObjects().get(0));
    }

    @Test
    public void constructor_storesDifferentialComponent_andCacheCorrectly() {
        // Arrange ------------------------------------------------------------
        TestDifferentialComponent component = new TestDifferentialComponent(Collections.emptyList());
        IAccessorCache dummyCache = new IAccessorCache() {
            @Override public IAccessor getAccessor(Object modelObject) { return null; }
            @Override public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) { return null; }
        };

        // Act -----------------------------------------------------------------
        StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(dummyCache, component);

        // Assert ---------------------------------------------------------------
        // The accessor class does not expose the wrapped component directly,
        // but we can indirectly verify behaviour through getElement().
        // With an empty component, getElement must return an empty list.
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        assertTrue("With an empty component the accessor should return an empty list", result.isEmpty());
    }
}
