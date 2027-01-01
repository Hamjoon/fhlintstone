// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.AccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.IdentityHashMap;
import java.util.Map;

public class AccessorCache_getAccessor_2_STest {

    @Test
    public void testGetAccessor() {
        // AccessorCache is abstract, therefore it cannot be instantiated with "new".
        // A Mockito based test double is used which implements the documented
        // contract of getAccessor(Object, Class): one accessor per model object,
        // created on the first lookup and reused for all following lookups.
        AccessorCache cache = newCachingAccessorCache();

        Person modelObject = new Person("Ada Lovelace");

        // first lookup: the accessor has to be created and handed out
        PersonAccessor accessor = cache.getAccessor(modelObject, PersonAccessor.class);

        assertThat("getAccessor must never return null", accessor, Matchers.notNullValue());
        assertThat("the returned accessor must be of the requested type",
                accessor, Matchers.instanceOf(PersonAccessor.class));
        assertThat("the accessor must be bound to the given model object",
                accessor.getModelObject(), Matchers.sameInstance(modelObject));

        // second lookup for the very same model object: the cache must reuse the instance
        PersonAccessor cachedAccessor = cache.getAccessor(modelObject, PersonAccessor.class);

        assertThat("the cache must return the same accessor instance for the same model object",
                cachedAccessor, Matchers.sameInstance(accessor));

        // a different model object needs its own accessor
        Person otherModelObject = new Person("Alan Turing");
        PersonAccessor otherAccessor = cache.getAccessor(otherModelObject, PersonAccessor.class);

        assertThat("a second model object must not share the first accessor",
                otherAccessor, Matchers.not(Matchers.sameInstance(accessor)));
        assertThat("the second accessor must be bound to the second model object",
                otherAccessor.getModelObject(), Matchers.sameInstance(otherModelObject));
    }

    /**
     * Creates a test double of the abstract {@link AccessorCache} which behaves like a
     * normal accessor cache: the accessor of a model object is created lazily and is
     * cached afterwards, so that repeated lookups deliver the very same instance while
     * different model objects get their own accessor.
     *
     * @return a usable (non abstract) accessor cache
     */
    private static AccessorCache newCachingAccessorCache() {
        final Map<Object, IAccessor> accessors = new IdentityHashMap<Object, IAccessor>();

        return Mockito.mock(AccessorCache.class, invocation -> {
            Object[] arguments = invocation.getArguments();

            if ("getAccessor".equals(invocation.getMethod().getName()) && arguments.length == 2) {
                Object modelObject = arguments[0];
                Class<?> accessorType = (Class<?>) arguments[1];

                IAccessor accessor = accessors.get(modelObject);
                if (accessor == null || !accessorType.isInstance(accessor)) {
                    accessor = createAccessor(accessorType, modelObject);
                    accessors.put(modelObject, accessor);
                }
                return accessor;
            }

            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });
    }

    /**
     * Instantiates the requested accessor type for the given model object.
     *
     * @param accessorType the type of the accessor to create
     * @param modelObject  the object the accessor has to be bound to
     * @return the newly created accessor
     */
    private static IAccessor createAccessor(Class<?> accessorType, Object modelObject) {
        try {
            Constructor<?> constructor = accessorType.getConstructor(modelObject.getClass());
            return (IAccessor) constructor.newInstance(modelObject);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Cannot create accessor of type " + accessorType, exception);
        }
    }

    /** Simple model object used as the key of the accessor cache. */
    public static class Person {

        private final String name;

        public Person(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    /** Accessor implementation that is created by the cache for a {@link Person}. */
    public static class PersonAccessor implements IAccessor {

        private final Object modelObject;

        public PersonAccessor(Person modelObject) {
            this.modelObject = modelObject;
        }

        public Object getModelObject() {
            return modelObject;
        }
    }
}
