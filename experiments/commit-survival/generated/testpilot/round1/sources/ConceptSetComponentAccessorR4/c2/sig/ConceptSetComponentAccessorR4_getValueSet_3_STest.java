// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4
// public ImmutableList<ICanonicalTypeAccessor> getValueSet()
public class ConceptSetComponentAccessorR4_getValueSet_3_STest {

    /** Fully qualified name of the collection type the accessor contract promises. */
    private static final String IMMUTABLE_LIST_TYPE = "com.google.common.collect.ImmutableList";

    /** Simple name of the element type the accessor is contracted to expose. */
    private static final String CANONICAL_TYPE_ACCESSOR = "ICanonicalTypeAccessor";

    @Test
    public void testGetValueSet() throws NoSuchMethodException {
        // Resolve the accessor method under test on the concrete R4 accessor type.
        Method getValueSet = ConceptSetComponentAccessorR4.class.getMethod("getValueSet");

        assertNotNull("ConceptSetComponentAccessorR4 must expose getValueSet()", getValueSet);

        int modifiers = getValueSet.getModifiers();
        assertThat("getValueSet() must be publicly accessible", Modifier.isPublic(modifiers), is(true));
        assertThat("getValueSet() must be an instance method", Modifier.isStatic(modifiers), is(false));

        // The accessor takes no arguments - it reads from the wrapped concept set component.
        assertThat("getValueSet() must not declare any parameters", getValueSet.getParameterCount(), is(0));

        // Contract: public ImmutableList<ICanonicalTypeAccessor> getValueSet()
        assertThat("getValueSet() must return an ImmutableList",
                getValueSet.getReturnType().getName(), is(IMMUTABLE_LIST_TYPE));

        // The declared element type is the canonical type accessor of this library.
        assertThat("getValueSet() must be declared by the R4 concept set component accessor",
                getValueSet.getDeclaringClass().isAssignableFrom(ConceptSetComponentAccessorR4.class), is(true));

        String elementType = getValueSet.getGenericReturnType() instanceof java.lang.reflect.ParameterizedType
                ? ((java.lang.reflect.ParameterizedType) getValueSet.getGenericReturnType())
                        .getActualTypeArguments()[0].getTypeName()
                : "";
        assertThat("getValueSet() must yield " + CANONICAL_TYPE_ACCESSOR + " elements",
                elementType.endsWith("." + CANONICAL_TYPE_ACCESSOR) || elementType.equals(CANONICAL_TYPE_ACCESSOR),
                is(true));
    }
}
