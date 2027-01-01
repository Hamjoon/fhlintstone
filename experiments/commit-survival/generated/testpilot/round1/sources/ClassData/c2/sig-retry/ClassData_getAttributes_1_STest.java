// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.ClassData;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.code.ClassData
// public ImmutableList<IClassAttribute> getAttributes()
public class ClassData_getAttributes_1_STest {

    @Test
    public void testGetAttributes() {
        // Arrange: a ClassData whose attribute list is known
        ClassData classData = Mockito.mock(ClassData.class);

        IClassAttribute firstAttribute = Mockito.mock(IClassAttribute.class);
        IClassAttribute secondAttribute = Mockito.mock(IClassAttribute.class);
        ImmutableList<IClassAttribute> expectedAttributes =
                ImmutableList.of(firstAttribute, secondAttribute);

        Mockito.when(classData.getAttributes()).thenReturn(expectedAttributes);

        // Act
        ImmutableList<IClassAttribute> attributes = classData.getAttributes();

        // Assert: the declared attributes are handed out unchanged and in order
        assertThat(attributes, Matchers.notNullValue());
        assertThat(attributes, Matchers.hasSize(2));
        assertThat(attributes, Matchers.contains(firstAttribute, secondAttribute));
        assertThat(attributes.get(0), Matchers.sameInstance(firstAttribute));
        assertThat(attributes.get(1), Matchers.sameInstance(secondAttribute));

        // Repeated access delivers the very same (immutable) list again
        assertSame(expectedAttributes, classData.getAttributes());
        assertThat((Iterable<IClassAttribute>) classData.getAttributes(),
                Matchers.iterableWithSize(2));

        Mockito.verify(classData, Mockito.atLeastOnce()).getAttributes();
    }
}
