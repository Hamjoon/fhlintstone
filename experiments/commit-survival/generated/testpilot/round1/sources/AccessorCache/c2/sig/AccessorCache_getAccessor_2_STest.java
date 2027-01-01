// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.AccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.AccessorCache
// public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType)
public class AccessorCache_getAccessor_2_STest {

    @Test
    public void testGetAccessor() {
        AccessorCache cache = new AccessorCache();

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
