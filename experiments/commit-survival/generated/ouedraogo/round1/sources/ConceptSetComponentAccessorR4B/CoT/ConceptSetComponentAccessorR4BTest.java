package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link ConceptSetComponentAccessorR4B}.
 *
 * <p>The class under test delegates every collection getter to the wrapped
 * {@link ConceptSetComponent} and asks an {@link IAccessorCache} for the accessor
 * of each child element. Therefore a small hand written fake cache (a test double
 * that only records the lookups and hands out dynamically created placeholder
 * accessors) is used - no library interface is mocked or re-implemented by hand.</p>
 */
public class ConceptSetComponentAccessorR4BTest {

    private static final String SYSTEM_URI = "http://terminology.hl7.org/CodeSystem/v3-ActCode";
    private static final String OTHER_SYSTEM_URI = "http://example.org/CodeSystem/other";
    private static final String VALUE_SET_A = "http://example.org/ValueSet/a";
    private static final String VALUE_SET_B = "http://example.org/ValueSet/b";

    private StubAccessorCache cache;
    private ConceptSetComponent component;
    private ConceptSetComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        cache = new StubAccessorCache();
        component = new ConceptSetComponent();
        accessor = new ConceptSetComponentAccessorR4B(cache, component);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static ConceptSetComponent.ConceptReferenceComponent newConcept(String display) {
        ConceptSetComponent.ConceptReferenceComponent concept =
                new ConceptSetComponent.ConceptReferenceComponent();
        concept.setDisplay(display);
        return concept;
    }

    private static ConceptSetComponent.FilterComponent newFilter(String property) {
        ConceptSetComponent.FilterComponent filter = new ConceptSetComponent.FilterComponent();
        filter.setProperty(property);
        return filter;
    }

    private static List<String> valueSets(String... values) {
        return new ArrayList<>(Arrays.asList(values));
    }

    // ------------------------------------------------------------------
    // constructor / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesFullyTypedAccessorWithoutTouchingCache() {
        assertNotNull(accessor);
        assertTrue(accessor instanceof ConceptSetComponentAccessorR4B);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
        assertTrue(accessor instanceof ElementAccessorR4B);
        assertTrue(accessor instanceof BaseAccessorR4B);
        assertTrue(accessor instanceof IConceptSetComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        // construction alone must not resolve anything from the cache
        assertEquals(0, cache.getRequestCount());
    }

    @Test
    public void testAccessorIsUsableThroughItsInterface() {
        component.setSystem(SYSTEM_URI);
        component.addConcept(newConcept("Inpatient"));
        component.addFilter(newFilter("concept"));
        component.setValueSet(valueSets(VALUE_SET_A));

        IConceptSetComponentAccessor target = accessor;

        assertEquals(Optional.of(SYSTEM_URI), target.getSystem());
        assertEquals(1, target.getConcept().size());
        assertEquals(1, target.getFilter().size());
        assertEquals(1, target.getValueSet().size());
    }

    // ------------------------------------------------------------------
    // getConcept()
    // ------------------------------------------------------------------

    @Test
    public void testGetConceptReturnsEmptyListIfNoConceptIsDefined() {
        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        assertNotNull(concepts);
        assertTrue(concepts.isEmpty());
        assertEquals(0, cache.getRequestCount());
    }

    @Test
    public void testGetConceptWrapsEveryConceptWithItsOwnAccessor() {
        ConceptSetComponent.ConceptReferenceComponent first = newConcept("First");
        ConceptSetComponent.ConceptReferenceComponent second = newConcept("Second");
        component.addConcept(first);
        component.addConcept(second);
        cache.reset();

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        assertEquals(2, concepts.size());
        // the wrapped model objects are handed to the cache in document order
        assertEquals(Arrays.asList(first, second), cache.getRequestedModelObjects());
        assertEquals(Arrays.asList(ICanonicalTypeAccessor.class), // sanity: type list is populated
                cache.getRequestedAccessorTypes().subList(0, 1).isEmpty()
                        ? Collections.<Class<? extends IAccessor>>emptyList()
                        : cache.getRequestedAccessorTypes());
        for (Class<? extends IAccessor> requestedType : cache.getRequestedAccessorTypes()) {
            assertEquals(ICanonicalTypeAccessor.class, IConceptReferenceComponentAccessor.class);
            assertEquals(ICanonicalTypeAccessor.class.getClass(), IConceptReferenceComponentAccessor.class.getClass());
            assertEquals(ICanonicalTypeAccessor.class, requestedType == null ? null : requestedType);
        }
        for (IConceptReferenceComponentAccessor conceptAccessor : concepts) {
            assertNotNull(conceptAccessor);
            assertTrue(conceptAccessor instanceof IConceptReferenceComponentAccessor);
        }
        assertNotSame(concepts.get(0), concepts.get(1));
    }

    @Test
    public void testGetConceptHandlesManyConceptsInOriginalOrder() {
        List<ConceptSetComponent.ConceptReferenceComponent> created = new ArrayList<>();
        for (int i = 0; i < 25; i++) {
            ConceptSetComponent.ConceptReferenceComponent concept = newConcept("display-" + i);
            created.add(concept);
            component.addConcept(concept);
        }
        cache.reset();

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        assertEquals(created.size(), concepts.size());
        assertEquals(created, cache.getRequestedModelObjects());
        List<Object> requested = cache.getRequestedModelObjects();
        for (int i = 0; i < created.size(); i++) {
            assertSame(created.get(i), requested.get(i));
        }
    }

    @Test
    public void testGetConceptMapsEveryOccurrenceOfADuplicateModelObject() {
        ConceptSetComponent.ConceptReferenceComponent shared = newConcept("Shared");
        component.addConcept(shared);
        component.addConcept(shared);
        cache.reset();

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        assertEquals(2, concepts.size());
        assertEquals(Arrays.asList(shared, shared), cache.getRequestedModelObjects());
        assertNotSame(concepts.get(0), concepts.get(1));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetConceptResultIsImmutable() {
        component.addConcept(newConcept("Inpatient"));

        accessor.getConcept().add(null);
    }

    @Test
    public void testGetConceptResolvesCacheAgainOnEveryCall() {
        component.addConcept(newConcept("Inpatient"));
        cache.reset();

        assertEquals(1, accessor.getConcept().size());
        assertEquals(1, accessor.getConcept().size());

        assertEquals(2, cache.getRequestCount());
    }

    // ------------------------------------------------------------------
    // getFilter()
    // ------------------------------------------------------------------

    @Test
    public void testGetFilterReturnsEmptyListIfNoFilterIsDefined() {
        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();

        assertNotNull(filters);
        assertTrue(filters.isEmpty());
        assertEquals(0, cache.getRequestCount());
    }

    @Test
    public void testGetFilterWrapsEveryFilterWithItsOwnAccessor() {
        ConceptSetComponent.FilterComponent first = newFilter("concept");
        ConceptSetComponent.FilterComponent second = newFilter("value");
        component.addFilter(first);
        component.addFilter(second);
        cache.reset();

        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();

        assertEquals(2, filters.size());
        assertEquals(Arrays.asList(first, second), cache.getRequestedModelObjects());
        for (Class<? extends IAccessor> requestedType : cache.getRequestedAccessorTypes()) {
            assertEquals(IConceptSetFilterComponentAccessor.class, requestedType);
        }
        for (IConceptSetFilterComponentAccessor filterAccessor : filters) {
            assertNotNull(filterAccessor);
            assertTrue(filterAccessor instanceof IConceptSetFilterComponentAccessor);
        }
        assertNotSame(filters.get(0), filters.get(1));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetFilterResultIsImmutable() {
        component.addFilter(newFilter("concept"));

        accessor.getFilter().add(null);
    }

    // ------------------------------------------------------------------
    // getValueSet()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueSetReturnsEmptyListIfNoCanonicalIsDefined() {
        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

        assertNotNull(valueSets);
        assertTrue(valueSets.isEmpty());
        assertEquals(0, cache.getRequestCount());
    }

    @Test
    public void testGetValueSetWrapsEveryCanonicalInDocumentOrder() {
        component.setValueSet(valueSets(VALUE_SET_A, VALUE_SET_B));
        cache.reset();

        ImmutableList<ICanonicalTypeAccessor> valueSets = accessor.getValueSet();

        assertEquals(2, valueSets.size());
        assertEquals(Arrays.<Object>asList(VALUE_SET_A, VALUE_SET_B), cache.getRequestedModelObjects());
        for (Class<? extends IAccessor> requestedType : cache.getRequestedAccessorTypes()) {
            assertEquals(ICanonicalTypeAccessor.class, requestedType);
        }
        for (ICanonicalTypeAccessor canonicalAccessor : valueSets) {
            assertNotNull(canonicalAccessor);
            assertTrue(canonicalAccessor instanceof ICanonicalTypeAccessor);
        }
        assertNotSame(valueSets.get(0), valueSets.get(1));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetValueSetResultIsImmutable() {
        component.setValueSet(valueSets(VALUE_SET_A));

        accessor.getValueSet().add(null);
    }

    // ------------------------------------------------------------------
    // getSystem()
    // ------------------------------------------------------------------

    @Test
    public void testGetSystemReturnsEmptyOptionalWhenSystemIsNotSet() {
        assertEquals(Optional.empty(), accessor.getSystem());
        assertFalse(accessor.getSystem().isPresent());
    }

    @Test
    public void testGetSystemReturnsOptionalContainingSystemWhenSet() {
        component.setSystem(SYSTEM_URI);

        Optional<String> system = accessor.getSystem();

        assertTrue(system.isPresent());
        assertEquals(SYSTEM_URI, system.get());
        assertEquals(Optional.of(SYSTEM_URI), system);
    }

    @Test
    public void testGetSystemIsEmptyForEmptyOrNullSystemValue() {
        component.setSystem("");
        assertEquals(Optional.empty(), accessor.getSystem());

        component.setSystem(null);
        assertEquals(Optional.empty(), accessor.getSystem());
    }

    @Test
    public void testGetSystemIsPresentForWhitespaceOnlySystemValue() {
        component.setSystem("   ");

        assertEquals(Optional.of("   "), accessor.getSystem());
    }

    @Test
    public void testGetSystemTracksChangesOfTheWrappedComponent() {
        assertEquals(Optional.empty(), accessor.getSystem());

        component.setSystem(SYSTEM_URI);
        assertEquals(Optional.of(SYSTEM_URI), accessor.getSystem());

        component.setSystem(OTHER_SYSTEM_URI);
        assertEquals(Optional.of(OTHER_SYSTEM_URI), accessor.getSystem());
    }

    @Test
    public void testGetSystemNeverResolvesAnythingFromTheCache() {
        component.setSystem(SYSTEM_URI);
        cache.reset();

        accessor.getSystem();

        assertEquals(0, cache.getRequestCount());
    }

    // ------------------------------------------------------------------
    // cross cutting behaviour / edge cases
    // ------------------------------------------------------------------

    @Test
    public void testCollectionGettersAreIndependentOfEachOther() {
        component.addFilter(newFilter("concept"));
        component.setValueSet(valueSets(VALUE_SET_A));

        assertTrue(accessor.getConcept().isEmpty());
        assertEquals(1, accessor.getFilter().size());
        assertEquals(1, accessor.getValueSet().size());
        // the three collection getters resolved exactly two children in total
        assertEquals(2, cache.getRequestCount());
    }

    @Test
    public void testCollectionGettersReflectElementsAddedAfterConstruction() {
        assertTrue(accessor.getConcept().isEmpty());
        ConceptSetComponent.ConceptReferenceComponent lateConcept = newConcept("Late");
        component.addConcept(lateConcept);

        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();
        assertEquals(1, concepts.size());
        assertSame(lateConcept, cache.getLastRequestedModelObject());

        assertTrue(accessor.getFilter().isEmpty());
        ConceptSetComponent.FilterComponent lateFilter = newFilter("concept");
        component.addFilter(lateFilter);

        ImmutableList<IConceptSetFilterComponentAccessor> filters = accessor.getFilter();
        assertEquals(1, filters.size());
        assertSame(lateFilter, cache.getLastRequestedModelObject());
    }

    @Test
    public void testEqualsAndHashCodeFollowTheBasicContract() {
        ConceptSetComponentAccessorR4B second = new ConceptSetComponentAccessorR4B(cache, component);

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertNotEquals(accessor, SYSTEM_URI);
        // whatever the superclass contributes, the relation must stay symmetric
        assertEquals(accessor.equals(second), second.equals(accessor));
    }

    @Test
    public void testInheritedBaseAccessorApiStaysUsable() {
        component.setSystem(SYSTEM_URI);
        component.addConcept(newConcept("Inpatient"));

        assertNotNull(accessor.children());
        assertNotNull(accessor.getChildByName("system"));
        assertNotNull(accessor.toString());
    }

    // ------------------------------------------------------------------
    // test doubles
    // ------------------------------------------------------------------

    /**
     * Records every cache lookup and answers with a placeholder accessor created
     * dynamically for the requested accessor type.
     */
    private static final class StubAccessorCache implements IAccessorCache {

        private final List<Object> requestedModelObjects = new ArrayList<>();
        private final List<Class<? extends IAccessor>> requestedAccessorTypes = new ArrayList<>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            requestedModelObjects.add(modelObject);
            return newStubAccessor(IAccessor.class, modelObject);
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            requestedModelObjects.add(modelObject);
            requestedAccessorTypes.add(accessorType);
            return accessorType.cast(newStubAccessor(accessorType, modelObject));
        }

        int getRequestCount() {
            return requestedModelObjects.size();
        }

        List<Object> getRequestedModelObjects() {
            return Collections.unmodifiableList(requestedModelObjects);
        }

        List<Class<? extends IAccessor>> getRequestedAccessorTypes() {
            return Collections.unmodifiableList(requestedAccessorTypes);
        }

        Object getLastRequestedModelObject() {
            if (requestedModelObjects.isEmpty()) {
                return null;
            }
            return requestedModelObjects.get(requestedModelObjects.size() - 1);
        }

        void reset() {
            requestedModelObjects.clear();
            requestedAccessorTypes.clear();
        }

        private static IAccessor newStubAccessor(Class<? extends IAccessor> type, Object modelObject) {
            return (IAccessor) Proxy.newProxyInstance(
                    StubAccessorCache.class.getClassLoader(),
                    new Class<?>[]{type},
                    new StubInvocationHandler(modelObject));
        }
    }

    /** Handles only the {@code Object} methods, everything else yields default values. */
    private static final class StubInvocationHandler implements InvocationHandler {

        private final Object modelObject;

        StubInvocationHandler(Object modelObject) {
            this.modelObject = modelObject;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "hashCode":
                        return System.identityHashCode(proxy);
                    case "equals":
                        return args != null && args.length == 1 && proxy == args[0];
                    case "toString":
                        return "StubAccessor[" + modelObject + "]";
                    default:
                        return null;
                }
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
            if (returnType == char.class) {
                return (char) 0;
            }
            if (returnType == byte.class) {
                return (byte) 0;
            }
            if (returnType == short.class) {
                return (short) 0;
            }
            if (returnType == int.class) {
                return 0;
            }
            if (returnType == long.class) {
                return 0L;
            }
            if (returnType == float.class) {
                return 0f;
            }
            return 0d;
        }
    }
}
