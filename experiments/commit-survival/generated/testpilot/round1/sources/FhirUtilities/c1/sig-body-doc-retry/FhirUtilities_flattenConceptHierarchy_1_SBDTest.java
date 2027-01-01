// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.FhirUtilities;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class FhirUtilities_flattenConceptHierarchy_1_SBDTest {

    @Test
    public void testFlattenConceptHierarchy() {
        // Build a small hierarchy:
        //   parentOne
        //     |- childOne
        //     |    `- grandChild
        //     `- childTwo
        //   parentTwo (leaf)
        final IConceptDefinitionComponentAccessor grandChild =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor childOne =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor childTwo =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor parentOne =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor parentTwo =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        // getChildConcept() does not return a plain java.util.List but an immutable
        // list type, therefore the stubbed values have to be created accordingly.
        Mockito.doReturn(childConcepts(grandChild)).when(childOne).getChildConcept();
        Mockito.doReturn(childConcepts()).when(childTwo).getChildConcept();
        Mockito.doReturn(childConcepts(childOne, childTwo)).when(parentOne).getChildConcept();
        Mockito.doReturn(childConcepts()).when(parentTwo).getChildConcept();

        final List<IConceptDefinitionComponentAccessor> topLevel =
                new ArrayList<>(Arrays.asList(parentOne, parentTwo));

        final List<IConceptDefinitionComponentAccessor> flattened =
                FhirUtilities.flattenConceptHierarchy(topLevel);

        // All five concepts of the hierarchy are part of the result ...
        assertNotNull(flattened);
        assertThat(flattened.size(), Matchers.equalTo(5));
        assertThat(flattened, Matchers.contains(parentOne, parentTwo, childOne, childTwo, grandChild));

        // ... breadth first: a child is never placed before its own parent ...
        assertTrue(flattened.indexOf(childOne) > flattened.indexOf(parentOne));
        assertTrue(flattened.indexOf(grandChild) > flattened.indexOf(childOne));
        // ... and the second top level concept comes directly after the first one ...
        assertTrue(flattened.indexOf(parentTwo) == 1);
        assertTrue(flattened.indexOf(childOne) > flattened.indexOf(parentTwo));

        // ... every concept occurs exactly once ...
        assertEquals(5L, flattened.stream().distinct().count());

        // ... and the handed in list stays untouched ...
        assertThat(topLevel, Matchers.contains(parentOne, parentTwo));

        // A hierarchy without any concept results in an empty flattened list.
        final List<IConceptDefinitionComponentAccessor> emptyResult =
                FhirUtilities.flattenConceptHierarchy(new ArrayList<IConceptDefinitionComponentAccessor>());
        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());

        // A single concept without children is returned unchanged.
        final List<IConceptDefinitionComponentAccessor> singleResult =
                FhirUtilities.flattenConceptHierarchy(new ArrayList<>(Collections.singletonList(parentTwo)));
        assertThat(singleResult, Matchers.contains(parentTwo));

        Mockito.verify(childOne).getChildConcept();
        Mockito.verify(childTwo).getChildConcept();
        Mockito.verify(parentOne).getChildConcept();
        Mockito.verify(parentTwo).getChildConcept();
    }

    /**
     * Creates a list of child concepts that matches the exact return type declared by
     * {@link IConceptDefinitionComponentAccessor#getChildConcept()} (an immutable list
     * type rather than a plain {@code java.util.List}).
     */
    private static List<IConceptDefinitionComponentAccessor> childConcepts(
            IConceptDefinitionComponentAccessor... items) {

        final Class<?> listType =
                IConceptDefinitionComponentAccessor.class.getMethod("getChildConcept").getReturnType();
        final List<IConceptDefinitionComponentAccessor> plain = Arrays.asList(items);

        // A plain list is accepted as well (e.g. if the return type is just List).
        if (listType.isInstance(plain)) {
            return plain;
        }

        // Well known static factory methods.
        for (String factory : new String[] {"copyOf", "of", "from", "immutableCopyOf", "unmodifiableList"}) {
            try {
                final Method method = listType.getMethod(factory, Collection.class);
                return cast(method.invoke(null, plain));
            } catch (NoSuchMethodException e) {
                // not available, try the next candidate
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Unable to create " + listType.getName(), e);
            }
            try {
                final Method method =
                        listType.getMethod(factory, IConceptDefinitionComponentAccessor[].class);
                return cast(method.invoke(null, (Object) items));
            } catch (NoSuchMethodException e) {
                // not available, try the next candidate
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Unable to create " + listType.getName(), e);
            }
        }

        // Builders.
        for (String builderName : new String[] {"builder", "newBuilder"}) {
            try {
                final Object builder = listType.getMethod(builderName).invoke(null);
                builder.getClass().getMethod("addAll", Collection.class).invoke(builder, plain);
                return cast(builder.getClass().getMethod("build").invoke(builder));
            } catch (NoSuchMethodException e) {
                // not available, try the next candidate
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Unable to create " + listType.getName(), e);
            }
        }

        // Constructors.
        for (Class<?> argumentType : new Class<?>[] {Collection.class, List.class}) {
            try {
                final Constructor<?> constructor = listType.getConstructor(argumentType);
                return cast(constructor.newInstance(plain));
            } catch (NoSuchMethodException e) {
                // not available, try the next candidate
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Unable to create " + listType.getName(), e);
            }
        }

        throw new IllegalStateException("Unable to create an instance of " + listType.getName());
    }

    @SuppressWarnings("unchecked")
    private static <T> T cast(Object value) {
        return (T) value;
    }
}
// fixed test
