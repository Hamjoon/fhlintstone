package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r4b.model.Base;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link BaseAccessorR4B}.
 *
 * The tests use lightweight concrete implementations of {@link Base},
 * {@link IAccessorCache} and {@link IPropertyAccessor} that are defined
 * inside this test class. No external mocking frameworks are used for the
 * library interfaces, as required by the specification.
 */
public class BaseAccessorR4BTest {

    /** Simple concrete {@link Base} implementation used for testing. */
    private static class SimpleBase extends Base {
        private final String name;

        SimpleBase(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "SimpleBase{" + name + '}';
        }

        /** Children are empty for leaf nodes. */
        @Override
        public List<Base> children() {
            return ImmutableList.of();
        }

        @Override
        public Base getChildByName(String name) {
            return null;
        }

        public String getName() {
            return name;
        }
    }

    /**
     * Composite {@link Base} that aggregates a list of child {@link SimpleBase}
     * instances. It also implements {@link #getChildByName(String)} by searching
     * the supplied children list.
     */
    private static class CompositeBase extends Base {
        private final List<SimpleBase> children;

        CompositeBase(List<SimpleBase> children) {
            this.children = new ArrayList<>(children);
        }

        @Override
        public List<Base> children() {
            // Up‑cast to List<Base>
            return new ArrayList<Base>(children);
        }

        @Override
        public Base getChildByName(String name) {
            for (SimpleBase child : children) {
                if (child.getName().equals(name)) {
                    return child;
                }
            }
            return null;
        }

        @Override
        public String toString() {
            return "CompositeBase";
        }
    }

    /**
     * Very small stub implementation of {@link IPropertyAccessor}. It only
     * provides behaviour needed for the tests (e.g. {@link #getName()}).
     */
    private static class StubPropertyAccessor implements IPropertyAccessor {
        private final SimpleBase wrapped;

        StubPropertyAccessor(SimpleBase wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public String getName() {
            return wrapped.getName();
        }

        @Override
        public String getTypeCode() {
            return "typeCode";
        }

        @Override
        public String getDefinition() {
            return "definition";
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
     * Minimal {@link IAccessorCache} implementation that creates a
     * {@link StubPropertyAccessor} for any {@link SimpleBase} it receives.
     * For any other object it returns {@code null}.
     */
    private static class TestAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (modelObject instanceof SimpleBase && accessorType == IPropertyAccessor.class) {
                return (T) new StubPropertyAccessor((SimpleBase) modelObject);
            }
            // Not needed for the current test suite.
            return null;
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // Not used in this test class.
            return null;
        }
    }

    /** Helper to build a cache instance used by all tests. */
    private static IAccessorCache createCache() {
        return new TestAccessorCache();
    }

    @Test
    public void testToString_ReturnsBaseToString() {
        SimpleBase base = new SimpleBase("root");
        BaseAccessorR4B accessor = new BaseAccessorR4B(createCache(), base);

        assertEquals("toString() should delegate to the wrapped Base",
                base.toString(),
                accessor.toString());
    }

    @Test
    public void testChildren_ReturnsWrappedPropertyAccessors() {
        SimpleBase child1 = new SimpleBase("child1");
        SimpleBase child2 = new SimpleBase("child2");
        CompositeBase parent = new CompositeBase(List.of(child1, child2));

        BaseAccessorR4B accessor = new BaseAccessorR4B(createCache(), parent);

        ImmutableList<IPropertyAccessor> children = accessor.children();

        assertThat("children list size must match underlying Base children",
                children, hasSize(2));

        // Verify order is preserved
        assertThat(children.get(0).getName(), is("child1"));
        assertThat(children.get(1).getName(), is("child2"));

        // Ensure the list is immutable
        try {
            children.add(new StubPropertyAccessor(new SimpleBase("dummy")));
            fail("ImmutableList should throw UnsupportedOperationException on add");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetChildByName_Found() {
        SimpleBase child = new SimpleBase("target");
        CompositeBase parent = new CompositeBase(List.of(child));

        BaseAccessorR4B accessor = new BaseAccessorR4B(createCache(), parent);

        Optional<IPropertyAccessor> opt = accessor.getChildByName("target");
        assertTrue("Child should be found", opt.isPresent());
        IPropertyAccessor propAccessor = opt.get();
        assertEquals("Returned accessor must wrap the correct child",
                "target",
                propAccessor.getName());
    }

    @Test
    public void testGetChildByName_NotFound() {
        SimpleBase child = new SimpleBase("existing");
        CompositeBase parent = new CompositeBase(List.of(child));

        BaseAccessorR4B accessor = new BaseAccessorR4B(createCache(), parent);

        Optional<IPropertyAccessor> opt = accessor.getChildByName("nonexistent");
        assertFalse("Child should not be found", opt.isPresent());
    }
}
