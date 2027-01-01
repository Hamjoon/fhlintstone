package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import java.util.*;
import org.hl7.fhir.r5.model.Base;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BaseAccessorR5Test {

    /* ----------------------------------------------------------------------
     * Helper / fake implementations used only for the tests
     * ---------------------------------------------------------------------- */

    /** A minimal concrete subclass of {@link Base} that lets us control the
     *  children list and the result of {@code getChildByName}. */
    private static class TestBase extends Base {
        private final List<Base> children;
        private final Map<String, Base> namedChildren;
        private final String description;

        TestBase(List<Base> children, Map<String, Base> namedChildren, String description) {
            this.children = children != null ? children : Collections.emptyList();
            this.namedChildren = namedChildren != null ? namedChildren : Collections.emptyMap();
            this.description = description;
        }

        @Override
        public List<Base> children() {
            return children;
        }

        @Override
        public Base getChildByName(String name) {
            return namedChildren.get(name);
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /** Minimal implementation of {@link IPropertyAccessor}. All methods return
     *  deterministic dummy values – only {@code getName()} is used in the tests. */
    private static class FakePropertyAccessor implements IPropertyAccessor {
        private final String name;

        FakePropertyAccessor(String name) {
            this.name = name;
        }

        @Override public String getName() { return name; }

        @Override public String getTypeCode() { return "type"; }

        @Override public String getDefinition() { return "definition"; }

        @Override public int getMinCardinality() { return 0; }

        @Override public int getMaxCardinality() { return 1; }

        @Override public ImmutableList<IBaseAccessor> getValues() { return ImmutableList.of(); }

        @Override public boolean hasValues() { return false; }

        @Override public boolean isList() { return false; }
    }

    /** Very small fake cache that returns a pre‑registered accessor for a given model object. */
    private static class FakeAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        void register(Object modelObject, IAccessor accessor) {
            map.put(modelObject, accessor);
        }

        @Override public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @Override @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = map.get(modelObject);
            if (accessor == null) {
                return null;
            }
            return accessorType.cast(accessor);
        }
    }

    /* ----------------------------------------------------------------------
     *  Actual test cases – one per public method plus edge cases
     * ---------------------------------------------------------------------- */

    @Test
    public void toString_delegatesToBase() {
        TestBase base = new TestBase(null, null, "BaseStringRepresentation");
        FakeAccessorCache cache = new FakeAccessorCache();

        BaseAccessorR5 accessor = new BaseAccessorR5(cache, base);
        assertEquals("BaseStringRepresentation", accessor.toString());
    }

    @Test
    public void children_returnsMappedAccessors_inOrderAndImmutable() {
        // arrange – two child Base objects
        Base child1 = new TestBase(null, null, "child1");
        Base child2 = new TestBase(null, null, "child2");
        List<Base> childList = Arrays.asList(child1, child2);
        TestBase parent = new TestBase(childList, null, "parent");

        // fake cache returns a distinct accessor for each child
        FakeAccessorCache cache = new FakeAccessorCache();
        FakePropertyAccessor accessor1 = new FakePropertyAccessor("first");
        FakePropertyAccessor accessor2 = new FakePropertyAccessor("second");
        cache.register(child1, accessor1);
        cache.register(child2, accessor2);

        BaseAccessorR5 accessor = new BaseAccessorR5(cache, parent);

        // act
        ImmutableList<IPropertyAccessor> result = accessor.children();

        // assert – correct size and order
        assertThat(result, hasSize(2));
        assertSame(accessor1, result.get(0));
        assertSame(accessor2, result.get(1));

        // assert – list is immutable
        try {
            result.add(new FakePropertyAccessor("shouldFail"));
            fail("Expected UnsupportedOperationException when modifying ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void children_returnsEmptyImmutableListWhenNoChildren() {
        TestBase parent = new TestBase(Collections.emptyList(), null, "emptyParent");
        FakeAccessorCache cache = new FakeAccessorCache();

        BaseAccessorR5 accessor = new BaseAccessorR5(cache, parent);
        ImmutableList<IPropertyAccessor> result = accessor.children();

        assertTrue(result.isEmpty());
        // immutability check
        try {
            result.clear();
            fail("Expected UnsupportedOperationException on empty ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void getChildByName_returnsWrappedAccessorWhenPresent() {
        // child that will be looked up by name
        Base namedChild = new TestBase(null, null, "namedChild");
        Map<String, Base> map = new HashMap<>();
        map.put("myChild", namedChild);
        TestBase parent = new TestBase(null, map, "parent");

        FakeAccessorCache cache = new FakeAccessorCache();
        FakePropertyAccessor childAccessor = new FakePropertyAccessor("myChild");
        cache.register(namedChild, childAccessor);

        BaseAccessorR5 accessor = new BaseAccessorR5(cache, parent);

        Optional<IPropertyAccessor> opt = accessor.getChildByName("myChild");
        assertTrue("Optional should be present", opt.isPresent());
        assertSame(childAccessor, opt.get());
    }

    @Test
    public void getChildByName_returnsEmptyWhenChildNotFound() {
        TestBase parent = new TestBase(null, Collections.emptyMap(), "parent");
        FakeAccessorCache cache = new FakeAccessorCache();

        BaseAccessorR5 accessor = new BaseAccessorR5(cache, parent);
        Optional<IPropertyAccessor> opt = accessor.getChildByName("nonexistent");
        assertFalse("Optional should be empty for unknown name", opt.isPresent());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPE_whenBaseIsNull() {
        FakeAccessorCache cache = new FakeAccessorCache();
        new BaseAccessorR5(cache, null);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPE_whenCacheIsNull() {
        TestBase base = new TestBase(null, null, "base");
        new BaseAccessorR5(null, base);
    }
}
