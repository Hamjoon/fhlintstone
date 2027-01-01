package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r5.model.HumanName;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.Base;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BaseAccessorR5Test {

    /**
     * Simple {@link IPropertyAccessor} implementation used only for testing.
     */
    private static class TestPropertyAccessor implements IPropertyAccessor {
        private final Base base;

        TestPropertyAccessor(Base base) {
            this.base = base;
        }

        @Override
        public String getName() {
            // In real implementation the name would be the FHIR element name.
            // For the test we simply return the simple class name of the wrapped Base.
            return base.getClass().getSimpleName();
        }

        @Override
        public String getTypeCode() {
            return "test";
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
            return 0;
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

        @Override
        public String toString() {
            return "TestPropertyAccessor{" + base.toString() + '}';
        }
    }

    /**
     * Minimal {@link IAccessorCache} implementation that creates a {@link TestPropertyAccessor}
     * for any request of type {@link IPropertyAccessor}. It also records how many times it was
     * asked to create an accessor – this helps us verify that {@code BaseAccessorR5} delegates
     * correctly to the cache.
     */
    private static class CountingAccessorCache implements IAccessorCache {
        private final AtomicInteger propertyAccessorCalls = new AtomicInteger(0);
        private final List<Object> recordedObjects = new ArrayList<>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the current tests.
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IPropertyAccessor.class) {
                propertyAccessorCalls.incrementAndGet();
                recordedObjects.add(modelObject);
                return (T) new TestPropertyAccessor((Base) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }

        int getPropertyAccessorCalls() {
            return propertyAccessorCalls.get();
        }

        List<Object> getRecordedObjects() {
            return recordedObjects;
        }
    }

    @Test
    public void toString_returnsBaseToString() {
        // Arrange
        Patient patient = new Patient();
        patient.setId("patient-123");
        CountingAccessorCache cache = new CountingAccessorCache();
        BaseAccessorR5 accessor = new BaseAccessorR5(cache, patient);

        // Act
        String result = accessor.toString();

        // Assert
        assertEquals("BaseAccessorR5.toString() should delegate to the wrapped Base",
                patient.toString(), result);
    }

    @Test
    public void children_returnsAllChildrenWrappedByCache() {
        // Arrange
        Patient patient = new Patient();
        // Populate a few fields so that the patient has a deterministic set of children.
        patient.addIdentifier()
                .setSystem("http://hospital.org")
                .setValue("ID-001");
        patient.addName()
                .setFamily("Doe")
                .addGiven("John");
        patient.setActive(true);

        CountingAccessorCache cache = new CountingAccessorCache();
        BaseAccessorR5 accessor = new BaseAccessorR5(cache, patient);

        // Act
        ImmutableList<IPropertyAccessor> children = accessor.children();

        // Assert – size matches the underlying Base children list
        List<Base> underlyingChildren = patient.children();
        assertThat("children list size must match Base.children()", children, hasSize(underlyingChildren.size()));

        // Each element must be a TestPropertyAccessor wrapping the corresponding Base child.
        for (int i = 0; i < underlyingChildren.size(); i++) {
            Base expectedBase = underlyingChildren.get(i);
            IPropertyAccessor accessorChild = children.get(i);
            assertTrue("Each child must be an instance of TestPropertyAccessor", accessorChild instanceof TestPropertyAccessor);
            // The name we defined in TestPropertyAccessor is the simple class name of the Base.
            assertEquals(expectedBase.getClass().getSimpleName(), accessorChild.getName());
        }

        // Verify that the cache was invoked exactly once per child.
        assertEquals("Cache should be called once per child", underlyingChildren.size(), cache.getPropertyAccessorCalls());
    }

    @Test
    public void getChildByName_returnsOptionalWithWrappedChildWhenPresent() {
        // Arrange
        Patient patient = new Patient();
        HumanName name = patient.addName();
        name.setFamily("Smith");
        name.addGiven("Anna");

        CountingAccessorCache cache = new CountingAccessorCache();
        BaseAccessorR5 accessor = new BaseAccessorR5(cache, patient);

        // Act
        Optional<IPropertyAccessor> opt = accessor.getChildByName("name");

        // Assert
        assertTrue("Optional should be present for existing child name", opt.isPresent());
        IPropertyAccessor propertyAccessor = opt.get();
        assertTrue("Returned accessor should be a TestPropertyAccessor", propertyAccessor instanceof TestPropertyAccessor);
        // The wrapped Base for the "name" element is a HumanName instance.
        assertEquals("HumanName", propertyAccessor.getName());

        // Verify that the cache was used exactly once.
        assertEquals(1, cache.getPropertyAccessorCalls());
        assertThat(cache.getRecordedObjects(), contains((Object) name));
    }

    @Test
    public void getChildByName_returnsEmptyOptionalWhenAbsent() {
        // Arrange
        Patient patient = new Patient(); // empty patient, no children yet
        CountingAccessorCache cache = new CountingAccessorCache();
        BaseAccessorR5 accessor = new BaseAccessorR5(cache, patient);

        // Act
        Optional<IPropertyAccessor> opt = accessor.getChildByName("nonExistingElement");

        // Assert
        assertFalse("Optional should be empty for unknown child name", opt.isPresent());
        // Cache must not have been called because the underlying Base returned null.
        assertEquals(0, cache.getPropertyAccessorCalls());
    }
}
