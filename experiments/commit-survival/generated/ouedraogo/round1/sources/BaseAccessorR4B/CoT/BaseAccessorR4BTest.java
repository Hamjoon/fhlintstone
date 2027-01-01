package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.r4b.model.Base;
import org.hl7.fhir.r4b.model.IntegerType;
import org.hl7.fhir.r4b.model.Observation;
import org.hl7.fhir.r4b.model.Patient;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for {@link BaseAccessorR4B}.
 *
 * <p>The class under test delegates all work to the wrapped
 * {@link Base} and to the {@link IAccessorCache} handed in via the constructor.
 * Therefore a small, hand written (identity based) cache implementation is used
 * instead of a mock: it records every cache request so that the interaction can
 * be verified, and it hands out stable accessor instances per model object.</p>
 */
public class BaseAccessorR4BTest {

    private RecordingAccessorCache cache;
    private Patient patient;
    private BaseAccessorR4B accessor;

    @Before
    public void setUp() {
        cache = new RecordingAccessorCache();
        patient = new Patient();
        patient.setId("patient-1");
        patient.addName().setFamily("Doe");
        accessor = new BaseAccessorR4B(cache, patient);
    }

    // --------------------------------------------------------------------------------------------
    // Constructor: BaseAccessorR4B(IAccessorCache cache, Base base)
    // --------------------------------------------------------------------------------------------

    @Test
    public void constructor_createsAccessorForTheGivenBase() {
        final Patient base = new Patient();
        base.setId("patient-42");

        final BaseAccessorR4B created = new BaseAccessorR4B(cache, base);

        assertNotNull(created);
        assertTrue("must be a BaseAccessorR4B", created instanceof BaseAccessorR4B);
        assertTrue("must implement IBaseAccessor", created instanceof IBaseAccessor);
        assertTrue("must implement IAccessor", created instanceof IAccessor);
        assertTrue("must be an Accessor", created instanceof Accessor);
    }

    @Test
    public void constructor_acceptsAnyBaseImplementation() {
        final Base stringType = new StringType("hello");
        final Base integerType = new IntegerType(42);
        final Base observation = new Observation();

        assertNotNull(new BaseAccessorR4B(cache, stringType));
        assertNotNull(new BaseAccessorR4B(cache, integerType));
        assertNotNull(new BaseAccessorR4B(cache, observation));
    }

    // --------------------------------------------------------------------------------------------
    // String toString()
    // --------------------------------------------------------------------------------------------

    @Test
    public void toString_returnsTheStringRepresentationOfTheWrappedBase() {
        final String result = accessor.toString();

        assertThat(result, notNullValue());
        assertThat(result, equalTo(patient.toString()));
    }

    @Test
    public void toString_isStableAcrossMultipleCalls() {
        assertEquals(accessor.toString(), accessor.toString());
        assertEquals(patient.toString(), accessor.toString());
    }

    @Test
    public void toString_forResourceWithoutContent() {
        final Base emptyResource = new Patient();
        final BaseAccessorR4B emptyAccessor = new BaseAccessorR4B(cache, emptyResource);

        assertThat(emptyAccessor.toString(), notNullValue());
        assertThat(emptyAccessor.toString(), equalTo(emptyResource.toString()));
    }

    @Test
    public void toString_forPrimitiveType() {
        final StringType stringType = new StringType("some value");
        final BaseAccessorR4B stringAccessor = new BaseAccessorR4B(cache, stringType);

        assertThat(stringAccessor.toString(), equalTo(stringType.toString()));
    }

    @Test
    public void toString_withNullBase_throwsNullPointerException() {
        final BaseAccessorR4B nullBaseAccessor = new BaseAccessorR4B(cache, null);

        try {
            nullBaseAccessor.toString();
            fail("Expected a NullPointerException for a null base");
        } catch (final NullPointerException expected) {
            // documented behaviour: toString() is delegated to the (null) base
        }
    }

    // --------------------------------------------------------------------------------------------
    // ImmutableList<IPropertyAccessor> children()
    // --------------------------------------------------------------------------------------------

    @Test
    public void children_returnsOneAccessorPerChildOfTheBase() {
        final List<Base> baseChildren = patient.children();
        assertFalse("the test fixture must provide children", baseChildren.isEmpty());

        final ImmutableList<IPropertyAccessor> children = accessor.children();

        assertNotNull(children);
        assertEquals(baseChildren.size(), children.size());
        for (int i = 0; i < baseChildren.size(); i++) {
            final IPropertyAccessor child = children.get(i);
            assertNotNull("child accessor at index " + i + " must not be null", child);
            assertSame("child accessor at index " + i + " must wrap " + baseChildren.get(i),
                    cache.accessorFor(baseChildren.get(i)), child);
        }
    }

    @Test
    public void children_asksTheCacheForAPropertyAccessorForEachChild() {
        final List<Base> baseChildren = patient.children();
        cache.clearRequests();

        accessor.children();

        assertEquals(baseChildren.size(), cache.getRequests().size());
        for (int i = 0; i < baseChildren.size(); i++) {
            final AccessorRequest request = cache.getRequests().get(i);
            assertSame("request " + i + " must use the child model object",
                    baseChildren.get(i), request.getModelObject());
            assertEquals("request " + i + " must ask for an IPropertyAccessor",
                    IPropertyAccessor.class, request.getAccessorType());
        }
    }

    @Test
    public void children_doesNotWrapTheBaseItself() {
        final ImmutableList<IPropertyAccessor> children = accessor.children();

        for (final IPropertyAccessor child : children) {
            assertNotSame(accessor, child);
        }
    }

    @Test
    public void children_returnsEmptyListForBaseWithoutChildren() {
        final Patient emptyPatient = new Patient();
        Assume.assumeTrue("fixture expected to have no children", emptyPatient.children().isEmpty());

        final ImmutableList<IPropertyAccessor> children =
                new BaseAccessorR4B(cache, emptyPatient).children();

        assertNotNull(children);
        assertTrue(children.isEmpty());
        assertEquals(ImmutableList.of(), children);
        assertTrue("no child accessor must be requested", cache.getRequests().isEmpty());
    }

    @Test
    public void children_returnsImmutableList() {
        final ImmutableList<IPropertyAccessor> children = accessor.children();

        try {
            children.add(cache.accessorFor(patient));
            fail("Expected the children list to be immutable");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }

        try {
            children.clear();
            fail("Expected the children list to be immutable");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void children_returnsEqualContentOnRepeatedCalls() {
        final ImmutableList<IPropertyAccessor> first = accessor.children();
        final ImmutableList<IPropertyAccessor> second = accessor.children();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(first.size(), second.size());
    }

    @Test
    public void children_reflectsChangesOfTheWrappedBase() {
        final Patient base = new Patient();
        Assume.assumeTrue("fixture expected to have no children", base.children().isEmpty());
        final BaseAccessorR4B baseAccessor = new BaseAccessorR4B(cache, base);

        assertTrue(baseAccessor.children().isEmpty());

        base.addName().setFamily("Doe");

        assertEquals(base.children().size(), baseAccessor.children().size());
        assertFalse(baseAccessor.children().isEmpty());
    }

    @Test
    public void children_worksForPrimitiveTypes() {
        final StringType stringType = new StringType("hello");
        final BaseAccessorR4B stringAccessor = new BaseAccessorR4B(cache, stringType);

        assertEquals(stringType.children().size(), stringAccessor.children().size());
        assertTrue(stringAccessor.children().isEmpty());

        final IntegerType integerType = new IntegerType(42);
        final BaseAccessorR4B integerAccessor = new BaseAccessorR4B(cache, integerType);

        assertEquals(integerType.children().size(), integerAccessor.children().size());
        assertTrue(integerAccessor.children().isEmpty());
    }

    @Test
    public void children_worksForOtherResourceTypes() {
        final Observation observation = new Observation();
        observation.setId("observation-1");
        final BaseAccessorR4B observationAccessor = new BaseAccessorR4B(cache, observation);

        final ImmutableList<IPropertyAccessor> children = observationAccessor.children();

        assertEquals(observation.children().size(), children.size());
        assertFalse(children.isEmpty());
        assertSame(cache.accessorFor(observation.getChildByName("id")), children.get(0));
    }

    @Test
    public void children_withNullBase_throwsNullPointerException() {
        final BaseAccessorR4B nullBaseAccessor = new BaseAccessorR4B(cache, null);

        try {
            nullBaseAccessor.children();
            fail("Expected a NullPointerException for a null base");
        } catch (final NullPointerException expected) {
            // documented behaviour: children() is delegated to the (null) base
        }
    }

    // --------------------------------------------------------------------------------------------
    // Optional<IPropertyAccessor> getChildByName(String name)
    // --------------------------------------------------------------------------------------------

    @Test
    public void getChildByName_returnsAccessorForExistingChild() {
        final Base expectedChild = patient.getChildByName("id");
        Assume.assumeTrue("fixture must expose an 'id' child", expectedChild != null);

        final Optional<IPropertyAccessor> result = accessor.getChildByName("id");

        assertTrue("an existing child must be wrapped", result.isPresent());
        assertSame(cache.accessorFor(expectedChild), result.get());
    }

    @Test
    public void getChildByName_asksTheCacheForAPropertyAccessor() {
        final Base expectedChild = patient.getChildByName("id");
        Assume.assumeTrue("fixture must expose an 'id' child", expectedChild != null);
        cache.clearRequests();

        final Optional<IPropertyAccessor> result = accessor.getChildByName("id");

        assertEquals("exactly one cache request is expected", 1, cache.getRequests().size());
        final AccessorRequest request = cache.getRequests().get(0);
        assertSame(expectedChild, request.getModelObject());
        assertEquals(IPropertyAccessor.class, request.getAccessorType());
        assertTrue(result.isPresent());
    }

    @Test
    public void getChildByName_returnsEmptyOptionalForUnknownName() {
        final Optional<IPropertyAccessor> result = accessor.getChildByName("thisIsNotAProperty");

        assertNotNull(result);
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void getChildByName_doesNotTouchTheCacheForUnknownName() {
        cache.clearRequests();

        accessor.getChildByName("thisIsNotAProperty");

        assertTrue("the cache must not be queried for a missing child", cache.getRequests().isEmpty());
    }

    @Test
    public void getChildByName_returnsEmptyOptionalForEmptyName() {
        final Optional<IPropertyAccessor> result = accessor.getChildByName("");

        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    @Test
    public void getChildByName_returnsEmptyOptionalWhenChildIsNotSet() {
        final Patient base = new Patient();
        final BaseAccessorR4B baseAccessor = new BaseAccessorR4B(cache, base);
        final Base directChild = base.getChildByName("id");

        final Optional<IPropertyAccessor> result = baseAccessor.getChildByName("id");

        if (directChild == null) {
            assertFalse("an unset child must not be wrapped", result.isPresent());
        } else {
            assertTrue(result.isPresent());
            assertSame(cache.accessorFor(directChild), result.get());
        }
    }

    @Test
    public void getChildByName_isStableAcrossMultipleCalls() {
        final Base expectedChild = patient.getChildByName("id");
        Assume.assumeTrue("fixture must expose an 'id' child", expectedChild != null);

        final Optional<IPropertyAccessor> first = accessor.getChildByName("id");
        final Optional<IPropertyAccessor> second = accessor.getChildByName("id");

        assertEquals(first, second);
        assertSame("the cache hands out the same accessor instance", first.get(), second.get());
    }

    @Test
    public void getChildByName_withNullName_isHandledGracefully() {
        try {
            final Optional<IPropertyAccessor> result = accessor.getChildByName(null);
            assertNotNull("getChildByName(null) must return an Optional", result);
        } catch (final NullPointerException expected) {
            // Depending on the FHIR model implementation a null name may also result in a
            // NullPointerException - both behaviours are accepted here.
        }
    }

    @Test
    public void getChildByName_withNullBase_throwsNullPointerException() {
        final BaseAccessorR4B nullBaseAccessor = new BaseAccessorR4B(cache, null);

        try {
            nullBaseAccessor.getChildByName("id");
            fail("Expected a NullPointerException for a null base");
        } catch (final NullPointerException expected) {
            // documented behaviour: getChildByName() is delegated to the (null) base
        }
    }

    // --------------------------------------------------------------------------------------------
    // equals()/hashCode() (generated by @EqualsAndHashCode(callSuper = true))
    // --------------------------------------------------------------------------------------------

    @Test
    public void equals_isReflexiveAndHashCodeIsStable() {
        final BaseAccessorR4B sameInstance = accessor;

        assertEquals(accessor, sameInstance);
        assertThat(accessor, equalTo(accessor));
        assertEquals(accessor.hashCode(), sameInstance.hashCode());
    }

    @Test
    public void equals_isFalseForNullAndForeignObjects() {
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertNotEquals(accessor, "not an accessor");
        assertFalse(accessor.equals(null));
    }

    // --------------------------------------------------------------------------------------------
    // Test doubles
    // --------------------------------------------------------------------------------------------

    /**
     * Records every cache request and hands out a stable accessor per model object
     * (identity based, because FHIR model objects override {@code equals}/{@code hashCode}).
     */
    private static final class RecordingAccessorCache implements IAccessorCache {

        private final List<AccessorRequest> requests = new ArrayList<>();
        private final Map<Object, IAccessor> accessors = new IdentityHashMap<>();

        @Override
        public IAccessor getAccessor(final Object modelObject) {
            requests.add(new AccessorRequest(modelObject, null));
            return accessorFor(modelObject);
        }

        @Override
        public <T extends IAccessor> T getAccessor(final Object modelObject, final Class<T> accessorType) {
            requests.add(new AccessorRequest(modelObject, accessorType));
            return accessorType.cast(accessorFor(modelObject));
        }

        IAccessor accessorFor(final Object modelObject) {
            final IAccessor existing = accessors.get(modelObject);
            if (existing != null) {
                return existing;
            }
            final IAccessor created = new TestPropertyAccessor(modelObject);
            accessors.put(modelObject, created);
            return created;
        }

        List<AccessorRequest> getRequests() {
            return Collections.unmodifiableList(requests);
        }

        void clearRequests() {
            requests.clear();
        }
    }

    /** Records a single {@link IAccessorCache} call. */
    private static final class AccessorRequest {

        private final Object modelObject;
        private final Class<?> accessorType;

        AccessorRequest(final Object modelObject, final Class<?> accessorType) {
            this.modelObject = modelObject;
            this.accessorType = accessorType;
        }

        Object getModelObject() {
            return modelObject;
        }

        Class<?> getAccessorType() {
            return accessorType;
        }
    }

    /** Minimal {@link IPropertyAccessor} implementation used as cache value. */
    private static final class TestPropertyAccessor implements IPropertyAccessor {

        private final Object modelObject;

        TestPropertyAccessor(final Object modelObject) {
            this.modelObject = modelObject;
        }

        Object getModelObject() {
            return modelObject;
        }

        @Override
        public String getName() {
            return modelObject == null ? null : modelObject.getClass().getSimpleName();
        }

        @Override
        public String getTypeCode() {
            return "http://hl7.org/fhir/R4B/string";
        }

        @Override
        public String getDefinition() {
            return "test definition";
        }

        @Override
        public int getMinCardinality() {
            return 0;
        }

        @Override
        public int getMaxCardinality() {
            return 1;
        }

        @Override
        public ImmutableList<IBaseAccessor> getValues() {
            return ImmutableList.of();
        }

        @Override
        public boolean hasValues() {
            return false;
        }

        @Override
        public boolean isList() {
            return false;
        }
    }
}
