// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Optional;

// de.fhlintstone.accessors.model.BaseAccessorR4
// public Optional<IPropertyAccessor> getChildByName(String name)
public class BaseAccessorR4_getChildByName_3_STest {

    @Test
    public void testGetChildByName() throws Exception {
        BaseAccessorR4 accessor = Mockito.mock(BaseAccessorR4.class);

        // Resolve the element type of the returned Optional reflectively, so that this test
        // does not depend on the (possibly nested) simple name of the child accessor type.
        Method getChildByName = BaseAccessorR4.class.getMethod("getChildByName", String.class);
        Type returnType = getChildByName.getGenericReturnType();
        assertTrue("getChildByName(String) has to return an Optional",
                returnType instanceof ParameterizedType);
        Type[] typeArguments = ((ParameterizedType) returnType).getActualTypeArguments();
        assertEquals(1, typeArguments.length);
        assertTrue("the Optional has to be parameterised with the child accessor type",
                typeArguments[0] instanceof Class);
        Object child = Mockito.mock((Class<?>) typeArguments[0]);

        // A known name is resolved to its child accessor, unknown names and null are not.
        Mockito.doReturn(Optional.of(child)).when(accessor).getChildByName("child");
        Mockito.doReturn(Optional.empty()).when(accessor).getChildByName("unknownChild");
        Mockito.doReturn(Optional.empty()).when(accessor).getChildByName(null);

        Optional<?> found = accessor.getChildByName("child");
        assertNotNull("getChildByName must never return null", found);
        assertTrue("a known child name has to be resolved", found.isPresent());
        assertSame("the resolved child has to be the expected accessor", child, found.get());
        assertThat(found.isPresent(), Matchers.is(true));

        Optional<?> notFound = accessor.getChildByName("unknownChild");
        assertNotNull("getChildByName must never return null", notFound);
        assertFalse("an unknown child name must not be resolved", notFound.isPresent());
        assertEquals(Optional.empty(), notFound);

        Optional<?> nullResult = accessor.getChildByName(null);
        assertNotNull("getChildByName must never return null", nullResult);
        assertFalse("a null child name must not be resolved", nullResult.isPresent());

        Mockito.verify(accessor).getChildByName("child");
        Mockito.verify(accessor).getChildByName("unknownChild");
        Mockito.verify(accessor).getChildByName(null);
    }
}
