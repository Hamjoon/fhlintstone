
package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.hamcrest.Matchers;
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.Bundle;
import org.hl7.fhir.r5.model.Patient;
import org.junit.Test;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;

/**
 * Tests for {@link BaseAccessorR5}.
 */
public class BaseAccessorR5Test {

    // ----------------------------------------------------------------------------------------
    // Hand written test doubles (no mocking of library types)
    // ----------------------------------------------------------------------------------------

    /**
     * Minimal {@link IPropertyAccessor} implementation that only remembers the wrapped model
     * object, so tests can verify which model object has been handed to the cache.
     */
    private static final class StubPropertyAccessor implements IPropertyAccessor {

        private final Object modelObject;

        StubPropertyAccessor(Object modelObject) {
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
            return null;
        }

        @Override
        public String getDefinition() {
            return null;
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

    /**
     * Simple {@link IAccessorCache} implementation that caches accessors per model object
     * (identity based), which allows to verify the cache interaction of {@link BaseAccessorR5}.
     */
    private static final class TestCache implements IAccessorCache {

        private final Map<Object, IAccessor> accessors = new IdentityHashMap<>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            IAccessor accessor = accessors.get(modelObject);
            if (accessor == null) {
                accessor = new StubPropertyAccessor(modelObject);
                accessors.put(modelObject, accessor);
            }
            return accessor;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return accessorType.cast(getAccessor(modelObject));
        }
    }

    // ----------------------------------------------------------------------------------------
    // Tests
    // ----------------------------------------------------------------------------------------

    @Test
    public void testImplementsExpectedTypes() {
        BaseAccessorR5 accessor = new BaseAccessorR5(new TestCache(), new Patient());

        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof Accessor);
        assertThat(accessor, Matchers.instanceOf(BaseAccessorR5.class));
    }

    @Test
    public void testToStringDelegatesToWrappedBase() {
        Patient patient = new Patient();
        patient.addName().addGiven("John");

        BaseAccessorR5 accessor = new BaseAccessorR5(new TestCache(), patient);

        assertEquals(patient.toString(), accessor.toString());
    }

    @Test
    public void testToStringOfEmptyBase() {
        Patient patient = new Patient();

        assertEquals(patient.toString(), new BaseAccessorR5(new TestCache(), patient).toString());
    }

    @Test
    public void testToStringForOtherBaseImplementation() {
        Bundle bundle = new Bundle();

        assertEquals(bundle.toString(), new BaseAccessorR5(new TestCache(), bundle).toString());
    }

    @Test
    public void testChildrenOfBaseWithoutChildren() {
        Patient patient = new Patient();

        ImmutableList<IPropertyAccessor> children = new BaseAccessorR5(new TestCache(), patient).children();

        assertThat(children, Matchers.notNullValue());
        assertTrue(children.isEmpty());
    }

    @Test
    public void testChildrenReturnsOneAccessorPerChild() {
        Patient patient = new Patient();
        patient.addName().addGiven("John");
        patient.addName().addGiven("Jane");

        BaseAccessorR5 accessor = new BaseAccessorR5(new TestCache(), patient);

        ImmutableList<IPropertyAccessor> children = accessor.children();
        List<Base> expectedChildren = patient.children();

        assertThat(children, Matchers.notNullValue());
        assertEquals(2, children.size());
        assertEquals(expectedChildren.size(), children.size());

        for (int i = 0; i < expectedChildren.size(); i++) {
            assertThat(children.get(i), Matchers.instanceOf(StubPropertyAccessor.class));
            assertSame(expectedChildren.get(i), ((StubPropertyAccessor) children.get(i)).getModelObject());
        }
    }

    @Test
    public void testChildrenAreServedFromTheCache() {
        Patient patient = new Patient();
        patient.addName().addGiven("John");

        BaseAccessorR5 accessor = new BaseAccessorR5(new TestCache(), patient);

        ImmutableList<IPropertyAccessor> first = accessor.children();
        ImmutableList<IPropertyAccessor> second = accessor.children();

        assertEquals(first, second);
        assertSame(first.get(0), second.get(0));
    }

    @Test
    public void testChildrenForOtherBaseImplementation() {
        Bundle bundle = new Bundle();

        ImmutableList<IPropertyAccessor> children = new BaseAccessorR5(new TestCache(), bundle).children();

        assertThat(children, Matchers.notNullValue());
        assertEquals(bundle.children().size(), children.size());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testChildrenReturnsImmutableList() {
        Patient patient = new Patient();
        patient.addName().addGiven("John");

        ImmutableList<IPropertyAccessor> children = new BaseAccessorR5(new TestCache(), patient).children();

        assertThat(children, Matchers.instanceOf(ImmutableList.class));
        children.add(null);
    }

    @Test
    public void testGetChildByNameReturnsEmptyIfBaseHasNoChildren() {
        Patient patient = new Patient();

        Optional<IPropertyAccessor> child = new BaseAccessorR5(new TestCache(), patient).getChildByName("name");

        assertNotNull(child);
        assertFalse(child.isPresent());
        assertEquals(Optional.empty(), child);
    }

    @Test
    public void testGetChildByNameReturnsEmptyForUnknownName() {
        Patient patient = new Patient();
        patient.addName().addGiven("John");

        Optional<IPropertyAccessor> child = new BaseAccessorR5(new TestCache(), patient).getChildByName("unknown");

        assertNotNull(child);
        assertFalse(child.isPresent());
        assertEquals(Optional.empty(), child);
    }

    @Test
    public void testGetChildByNameReturnsAccessorForExistingChild() {
        Patient patient = new Patient();
        patient.addName().addGiven("John");

        Base expectedChild = patient.getChildByName("name");
        assertNotNull(expectedChild);

        Optional<IPropertyAccessor> child = new BaseAccessorR5(new TestCache(), patient).getChildByName("name");

        assertTrue(child.isPresent());
        IPropertyAccessor propertyAccessor = child.get();
        assertThat(propertyAccessor, Matchers.instanceOf(StubPropertyAccessor.class));
        assertSame(expectedChild, ((StubPropertyAccessor) propertyAccessor).getModelObject());
    }

    @Test
    public void testGetChildByNameIsServedFromTheCache() {
        Patient patient = new Patient();
        patient.addName().addGiven("John");
        patient.addName().addGiven("Jane");

        BaseAccessorR5 accessor = new BaseAccessorR5(new TestCache(), patient);

        Optional<IPropertyAccessor> first = accessor.getChildByName("name");
        Optional<IPropertyAccessor> second = accessor.getChildByName("name");

        assertTrue(first.isPresent());
        assertTrue(second.isPresent());
        assertSame(first.get(), second.get());
        assertSame(patient.getName().get(0), ((StubPropertyAccessor) first.get()).getModelObject());
    }

    @Test
    public void testGetChildByNameForOtherBaseImplementation() {
        Bundle bundle = new Bundle();

        Optional<IPropertyAccessor> child = new BaseAccessorR5(new TestCache(), bundle).getChildByName("type");

        assertNotNull(child);
        assertFalse(child.isPresent());
    }

    @Test
    public void testEqualsIsReflexive() {
        BaseAccessorR5 accessor = new BaseAccessorR5(new TestCache(), new Patient());

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }
}

