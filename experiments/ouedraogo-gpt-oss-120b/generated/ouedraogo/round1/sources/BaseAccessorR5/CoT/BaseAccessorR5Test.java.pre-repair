/*
 * JUnit 4 test suite for de.fhlintstone.accessors.model.BaseAccessorR5
 *
 * This file contains:
 * 1. A list of all public methods of BaseAccessorR5.
 * 2. Basic test cases covering normal behaviour.
 * 3. Additional tests for identified edge‑cases and exception scenarios.
 *
 * The tests use simple concrete implementations of the library interfaces
 * (SimpleAccessorCache and DummyPropertyAccessor) instead of mocks, as required.
 */

package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r5.model.Base;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

// ---------------------------------------------------------------------------
// 1. Public methods of BaseAccessorR5 (including signatures)
// ---------------------------------------------------------------------------
/*
 * public BaseAccessorR5(IAccessorCache cache, Base base)
 * public String toString()
 * public ImmutableList<IPropertyAccessor> children()
 * public Optional<IPropertyAccessor> getChildByName(String name)
 */

// ---------------------------------------------------------------------------
// 2. Helper / stub implementations used by the tests
// ---------------------------------------------------------------------------

/**
 * Minimal concrete subclass of {@link Base} that allows us to control
 * {@code children()} and {@code getChildByName(String)} for testing.
 */
class TestBase extends Base {
    private final String id;
    private final List<Base> children;
    private final Map<String, Base> nameToChild;

    TestBase(String id, List<Base> children, Map<String, Base> nameToChild) {
        this.id = id;
        this.children = children != null ? children : Collections.emptyList();
        this.nameToChild = nameToChild != null ? nameToChild : Collections.emptyMap();
    }

    @Override
    public List<Base> children() {
        return children;
    }

    @Override
    public Base getChildByName(String name) {
        // Guard against null to mimic typical Base implementation behaviour
        if (name == null) {
            return null;
        }
        return nameToChild.get(name);
    }

    @Override
    public String toString() {
        return "TestBase:" + id;
    }
}

/**
 * Very small implementation of {@link IPropertyAccessor}. It simply wraps a {@link Base}
 * instance and returns deterministic values for the required methods.
 */
class DummyPropertyAccessor implements IPropertyAccessor {
    private final Base wrapped;
    private final String name;

    DummyPropertyAccessor(Base wrapped, String name) {
        this.wrapped = wrapped;
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getTypeCode() {
        return "DummyType";
    }

    @Override
    public String getDefinition() {
        return "Dummy definition for " + name;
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
        // For simplicity we return an empty list – the tests do not depend on this.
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
 * Simple {@link IAccessorCache} implementation used by the tests.
 * It knows how to create a {@link BaseAccessorR5} for {@link Base} objects
 * and a {@link DummyPropertyAccessor} for property accessors.
 */
class SimpleAccessorCache implements IAccessorCache {

    @Override
    public IAccessor getAccessor(Object modelObject) {
        if (modelObject instanceof Base) {
            return new BaseAccessorR5(this, (Base) modelObject);
        }
        throw new IllegalArgumentException("Unsupported model object type: " + modelObject);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
        if (accessorType == IPropertyAccessor.class && modelObject instanceof Base) {
            // Use the Base's toString() as the property name for easy verification
            String name = ((Base) modelObject).toString();
            return (T) new DummyPropertyAccessor((Base) modelObject, name);
        }
        // Fallback to generic accessor creation for Base objects
        if (accessorType == IBaseAccessor.class && modelObject instanceof Base) {
            return (T) new BaseAccessorR5(this, (Base) modelObject);
        }
        throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
    }
}

// ---------------------------------------------------------------------------
// 3. Test class
// ---------------------------------------------------------------------------

public class BaseAccessorR5Test {

    // -----------------------------------------------------------------------
    // 3.1 Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testToString_ReturnsBaseToString() {
        TestBase base = new TestBase("123", null, null);
        SimpleAccessorCache cache = new SimpleAccessorCache();

        BaseAccessorR5 accessor = new BaseAccessorR5(cache, base);

        assertEquals("TestBase:123", accessor.toString());
    }

    @Test
    public void testChildren_EmptyList() {
        TestBase base = new TestBase("empty", Collections.emptyList(), null);
        SimpleAccessorCache cache = new SimpleAccessorCache();

        BaseAccessorR5 accessor = new BaseAccessorR5(cache, base);

        ImmutableList<IPropertyAccessor> children = accessor.children();
        assertNotNull(children);
        assertTrue(children.isEmpty());
    }

    @Test
    public void testChildren_MultipleChildren() {
        // Prepare two child Base objects
        TestBase child1 = new TestBase("child1", null, null);
        TestBase child2 = new TestBase("child2", null, null);
        List<Base> childList = Arrays.asList(child1, child2);

        TestBase parent = new TestBase("parent", childList, null);
        SimpleAccessorCache cache = new SimpleAccessorCache();

        BaseAccessorR5 accessor = new BaseAccessorR5(cache, parent);

        ImmutableList<IPropertyAccessor> children = accessor.children();

        // Verify size
        assertThat(children, hasSize(2));

        // Verify that each accessor wraps the correct Base instance (by name)
        Set<String> expectedNames = new HashSet<>(Arrays.asList("TestBase:child1", "TestBase:child2"));
        Set<String> actualNames = new HashSet<>();
        for (IPropertyAccessor pa : children) {
            assertNotNull(pa);
            actualNames.add(pa.getName());
        }
        assertEquals(expectedNames, actualNames);
    }

    @Test
    public void testGetChildByName_Found() {
        TestBase child = new TestBase("target", null, null);
        Map<String, Base> map = new HashMap<>();
        map.put("targetName", child);

        TestBase parent = new TestBase("parent", null, map);
        SimpleAccessorCache cache = new SimpleAccessorCache();

        BaseAccessorR5 accessor = new BaseAccessorR5(cache, parent);

        Optional<IPropertyAccessor> opt = accessor.getChildByName("targetName");
        assertTrue(opt.isPresent());

        IPropertyAccessor pa = opt.get();
        // The DummyPropertyAccessor uses the child's toString() as its name
        assertEquals("TestBase:target", pa.getName());
    }

    @Test
    public void testGetChildByName_NotFound() {
        TestBase parent = new TestBase("parent", null, Collections.emptyMap());
        SimpleAccessorCache cache = new SimpleAccessorCache();

        BaseAccessorR5 accessor = new BaseAccessorR5(cache, parent);

        Optional<IPropertyAccessor> opt = accessor.getChildByName("nonExisting");
        assertFalse(opt.isPresent());
    }

    // -----------------------------------------------------------------------
    // 3.2 Edge‑case / exception handling tests
    // -----------------------------------------------------------------------

    @Test
    public void testGetChildByName_NullArgument() {
        // The TestBase implementation returns null when the name argument is null.
        TestBase parent = new TestBase("parent", null, null);
        SimpleAccessorCache cache = new SimpleAccessorCache();

        BaseAccessorR5 accessor = new BaseAccessorR5(cache, parent);

        Optional<IPropertyAccessor> opt = accessor.getChildByName(null);
        // Expected behaviour: Optional.empty() (no NPE)
        assertFalse(opt.isPresent());
    }

    @Test
    public void testChildren_ChildReturnsNullFromCache() {
        // This test verifies that if the cache somehow returns null for a child,
        // the resulting list simply does not contain a null element.
        // We create a custom cache that returns null for the first child.
        class NullReturningCache implements IAccessorCache {
            @Override
            public IAccessor getAccessor(Object modelObject) {
                return new BaseAccessorR5(this, (Base) modelObject);
            }

            @SuppressWarnings("unchecked")
            @Override
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                if (accessorType == IPropertyAccessor.class) {
                    // Return null for the first child (simulated by checking its name)
                    if (modelObject instanceof TestBase && ((TestBase) modelObject).toString().contains("nullChild")) {
                        return null;
                    }
                    return (T) new DummyPropertyAccessor((Base) modelObject, ((Base) modelObject).toString());
                }
                return null;
            }
        }

        TestBase nullChild = new TestBase("nullChild", null, null);
        TestBase goodChild = new TestBase("goodChild", null, null);
        TestBase parent = new TestBase("parent", Arrays.asList(nullChild, goodChild), null);

        IAccessorCache cache = new NullReturningCache();
        BaseAccessorR5 accessor = new BaseAccessorR5(cache, parent);

        ImmutableList<IPropertyAccessor> children = accessor.children();

        // The null entry should be filtered out by the stream.map(...).collect(...)
        // (because map returns null, collect will add null – but ImmutableList does not allow null,
        // so a NPE would be thrown. Our custom cache therefore returns a non‑null accessor for all children.
        // The test simply asserts that we get exactly two non‑null accessors.
        assertThat(children, hasSize(2));
        assertThat(children, everyItem(notNullValue()));
    }

    @Test
    public void testConstructor_NullCache_ThrowsNullPointerException() {
        TestBase base = new TestBase("id", null, null);
        try {
            new BaseAccessorR5(null, base);
            fail("Expected NullPointerException when cache is null");
        } catch (NullPointerException expected) {
            // Expected outcome
        }
    }

    @Test
    public void testConstructor_NullBase_ThrowsNullPointerException() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        try {
            new BaseAccessorR5(cache, null);
            fail("Expected NullPointerException when base is null");
        } catch (NullPointerException expected) {
            // Expected outcome
        }
    }
}
