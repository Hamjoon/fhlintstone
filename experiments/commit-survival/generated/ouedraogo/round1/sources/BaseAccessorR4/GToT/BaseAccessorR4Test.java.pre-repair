package de.fhlintstone.accessors.model;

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
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.Patient;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.CoreMatchers.sameInstance;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

/**
 * Comprehensive JUnit 4 test suite for {@link BaseAccessorR4}.
 *
 * <p>No library type is mocked: the class under test is built through its real constructor with
 * real HAPI R4 model objects, and the {@link IAccessorCache} collaborator is replaced by a small
 * deterministic, hand written test double so that the mapping performed by the accessor can be
 * verified by identity.</p>
 */
public class BaseAccessorR4Test {

    private static final String KNOWN_CHILD_NAME = "name";
    private static final String UNKNOWN_CHILD_NAME = "notAChildOfThisResource";

    private RecordingAccessorCache cache;
    private Patient patient;

    @Before
    public void setUp() {
        cache = new RecordingAccessorCache();
        patient = new Patient();
        patient.addName(new HumanName().setFamily("Doe").setGiven("John"));
    }

    // ------------------------------------------------------------------
    // Constructor / toString()
    // ------------------------------------------------------------------

    @Test
    public void constructorProducesAnIBaseAccessorBoundToTheGivenCache() {
        BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);

        assertThat(accessor, notNullValue());
        assertThat(accessor, instanceOf(BaseAccessorR4.class));
        assertThat(accessor, instanceOf(Accessor.class));
        assertThat(accessor, instanceOf(IBaseAccessor.class));

        // construction must not eagerly resolve anything through the cache
        assertEquals(0, cache.callCount());
    }

    @Test
    public void toStringDelegatesToTheWrappedBase() {
        BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);

        assertThat(accessor.toString(), equalTo(patient.toString()));
    }

    @Test
    public void toStringAlwaysReflectsTheCurrentStateOfTheWrappedBase() {
        BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);
        assertThat(accessor.toString(), equalTo(patient.toString()));

        patient.addName(new HumanName().setFamily("Smith"));

        assertThat(accessor.toString(), equalTo(patient.toString()));
    }

    @Test(expected = NullPointerException.class)
    public void toStringThrowsNullPointerExceptionWhenTheBaseIsNull() {
        new BaseAccessorR4(cache, null).toString();
    }

    // ------------------------------------------------------------------
    // children()
    // ------------------------------------------------------------------

    @Test
    public void childrenReturnsOnePropertyAccessorPerBaseChildInOriginalOrder() throws Exception {
        BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);
        List<Base> baseChildren = patient.children();

        ImmutableList<IPropertyAccessor> children = accessor.children();

        assertThat(children, notNullValue());
        assertEquals(baseChildren.size(), children.size());

        List<Object> resolvedModelObjects = cache.recordedModelObjects();
        assertEquals(baseChildren.size(), resolvedModelObjects.size());

        for (int i = 0; i < baseChildren.size(); i++) {
            // the cache was asked for exactly this child, in the original order
            assertThat(resolvedModelObjects.get(i), sameInstance(baseChildren.get(i)));
            // the returned accessor is the one produced for that very child
            assertThat(children.get(i), sameInstance(cache.accessorFor(resolvedModelObjects.get(i))));
            assertThat(((StubPropertyAccessor) children.get(i)).getModelObject(),
                    sameInstance(baseChildren.get(i)));
        }
    }

    @Test
    public void childrenAlwaysResolvesItsChildrenAsIPropertyAccessors() throws Exception {
        BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);

        int expectedLookups = patient.children().size();
        accessor.children();

        List<Class<?>> requestedTypes = cache.recordedAccessorTypes();
        assertEquals(expectedLookups, requestedTypes.size());
        for (Class<?> requestedType : requestedTypes) {
            assertEquals(IPropertyAccessor.class, requestedType);
        }
    }

    @Test
    public void childrenIsEmptyWhenTheBaseHasNoChildren() throws Exception {
        Patient withoutChildren = new Patient();
        BaseAccessorR4 accessor = new BaseAccessorR4(cache, withoutChildren);

        ImmutableList<IPropertyAccessor> children = accessor.children();

        assertThat(children, notNullValue());
        assertThat(children.isEmpty(), equalTo(withoutChildren.children().isEmpty()));
        assertEquals(withoutChildren.children().size(), cache.callCount());
    }

    @Test
    public void childrenReturnsAnImmutableList() throws Exception {
        BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);

        ImmutableList<IPropertyAccessor> children = accessor.children();

        try {
            children.add(new StubPropertyAccessor(new Object()));
            fail("children() is expected to return an immutable list");
        } catch (UnsupportedOperationException expected) {
            // documented Guava behaviour - nothing to do
        }
    }

    @Test
    public void childrenCanBeQueriedRepeatedlyWithStableResults() throws Exception {
        BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);

        ImmutableList<IPropertyAccessor> first = accessor.children();
        ImmutableList<IPropertyAccessor> second = accessor.children();

        assertThat(second, equalTo(first));
        assertEquals(first.size(), second.size());
    }

    @Test(expected = NullPointerException.class)
    public void childrenThrowsNullPointerExceptionWhenTheBaseIsNull() {
        new BaseAccessorR4(cache, null).children();
    }

    // ------------------------------------------------------------------
    // getChildByName(String)
    // ------------------------------------------------------------------

    @Test
    public void getChildByNameWrapsTheMatchingBaseChild() throws Exception {
        BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);
        Base expectedChild = patient.getChildByName(KNOWN_CHILD_NAME);

        Optional<IPropertyAccessor> result = accessor.getChildByName(KNOWN_CHILD_NAME);

        assertThat(result.isPresent(), equalTo(expectedChild != null));
        if (expectedChild == null) {
            return; // nothing left to verify for this model/version
        }

        assertEquals(1, cache.callCount());
        assertThat(cache.recordedModelObjects().get(0), sameInstance(expectedChild));
        assertEquals(IPropertyAccessor.class, cache.recordedAccessorTypes().get(0));
        assertThat(result.get(), sameInstance(cache.accessorFor(expectedChild)));
        assertThat(((StubPropertyAccessor) result.get()).getModelObject(), sameInstance(expectedChild));
    }

    @Test
    public void getChildByNameReturnsEmptyOptionalWhenThereIsNoSuchChild() throws Exception {
        BaseAccessorR4 accessor = new BaseAccessorR4(cache, patient);
        assertThat("fixture sanity check", patient.getChildByName(UNKNOWN_CHILD_NAME), nullValue());

        Optional<IPropertyAccessor> result = accessor.getChildByName(UNKNOWN_CHILD_NAME);

        assertThat(result, notNullValue());
        assertThat(result.isPresent(), equalTo(false));
        assertThat(result, equalTo(Optional.<IPropertyAccessor>empty()));

        // a miss must not leak into the cache
        assertEquals(0, cache.callCount());
    }

    @Test(expected = NullPointerException.class)
    public void getChildByNameThrowsNullPointerExceptionWhenTheBaseIsNull() {
        new BaseAccessorR4(cache, null).getChildByName(KNOWN_CHILD_NAME);
    }

    // ------------------------------------------------------------------
    // Cross cutting behaviour
    // ------------------------------------------------------------------

    @Test
    public void worksWithAnyBaseSubType() throws Exception {
        HumanName humanName = new HumanName().setFamily("Doe");
        BaseAccessorR4 accessor = new BaseAccessorR4(cache, humanName);

        assertThat(accessor.toString(), equalTo(humanName.toString()));
        assertEquals(humanName.children().size(), accessor.children().size());
    }

    // ------------------------------------------------------------------
    // Test doubles (hand written, no mocking framework)
    // ------------------------------------------------------------------

    /**
     * Records every lookup and hands out one stable accessor per model object, so that the
     * mapping done by {@link BaseAccessorR4} can be asserted by identity.
     */
    private static final class RecordingAccessorCache implements IAccessorCache {

        private final Map<Object, IAccessor> accessorsByModelObject = new IdentityHashMap<>();
        private final List<Object> modelObjects = new ArrayList<>();
        private final List<Class<?>> accessorTypes = new ArrayList<>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            modelObjects.add(modelObject);
            return register(modelObject);
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            modelObjects.add(modelObject);
            accessorTypes.add(accessorType);
            return accessorType.cast(register(modelObject));
        }

        private IAccessor register(Object modelObject) {
            IAccessor known = accessorsByModelObject.get(modelObject);
            if (known != null) {
                return known;
            }
            IAccessor created = new StubPropertyAccessor(modelObject);
            accessorsByModelObject.put(modelObject, created);
            return created;
        }

        private IAccessor accessorFor(Object modelObject) {
            return accessorsByModelObject.get(modelObject);
        }

        private List<Object> recordedModelObjects() {
            return Collections.unmodifiableList(modelObjects);
        }

        private List<Class<?>> recordedAccessorTypes() {
            return Collections.unmodifiableList(accessorTypes);
        }

        private int callCount() {
            return modelObjects.size();
        }
    }

    /** Minimal deterministic {@link IPropertyAccessor} bound to the model object it wraps. */
    private static final class StubPropertyAccessor implements IPropertyAccessor {

        private final Object modelObject;

        private StubPropertyAccessor(Object modelObject) {
            this.modelObject = modelObject;
        }

        private Object getModelObject() {
            return modelObject;
        }

        @Override
        public String getName() {
            return "stub";
        }

        @Override
        public String getTypeCode() {
            return "stub";
        }

        @Override
        public String getDefinition() {
            return "stub";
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
