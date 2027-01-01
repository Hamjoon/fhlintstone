// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

import org.hl7.fhir.r5.model.StructureDefinition;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public Optional<String> getName()
// @Override
//     public Optional<String> getName() {
//         if (this.structureDefinition.hasName()) {
//             return Optional.of(this.structureDefinition.getName());
//         } else {
//             return Optional.empty();
//         }
//     }
public class StructureDefinitionAccessorR5_getName_1_SBTest {

    @Test
    public void testGetName() throws Exception {
        // given a StructureDefinition that carries a name
        StructureDefinition namedStructureDefinition = new StructureDefinition();
        namedStructureDefinition.setName("MyTestStructureDefinition");

        StructureDefinitionAccessorR5 namedAccessor = newAccessor(namedStructureDefinition);

        // when asking for the name
        Optional<String> result = namedAccessor.getName();

        // then the name is wrapped into an Optional
        assertNotNull(result);
        assertTrue("The name should be present", result.isPresent());
        assertEquals("MyTestStructureDefinition", result.get());
        assertThat(result, Matchers.is(Matchers.equalTo(Optional.of("MyTestStructureDefinition"))));

        // and a StructureDefinition without a name yields an empty Optional
        StructureDefinition unnamedStructureDefinition = new StructureDefinition();
        StructureDefinitionAccessorR5 unnamedAccessor = newAccessor(unnamedStructureDefinition);

        Optional<String> emptyResult = unnamedAccessor.getName();

        assertNotNull(emptyResult);
        assertFalse("The name should not be present", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.is(Matchers.equalTo(Optional.empty())));
        assertThat(emptyResult, Matchers.is(Optional.empty()));
    }

    /**
     * Creates an accessor for the given StructureDefinition, supplying a mocked
     * {@link IAccessorCache} if the accessor expects one.
     */
    private static StructureDefinitionAccessorR5 newAccessor(StructureDefinition structureDefinition) throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        for (Constructor<?> constructor : StructureDefinitionAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();

            if (parameterTypes.length == 1 && parameterTypes[0] == StructureDefinition.class) {
                constructor.setAccessible(true);
                return (StructureDefinitionAccessorR5) constructor.newInstance(structureDefinition);
            }

            if (parameterTypes.length == 2
                    && ((parameterTypes[0] == StructureDefinition.class && parameterTypes[1] == IAccessorCache.class)
                        || (parameterTypes[0] == IAccessorCache.class && parameterTypes[1] == StructureDefinition.class))) {
                constructor.setAccessible(true);
                Object first = (parameterTypes[0] == StructureDefinition.class) ? structureDefinition : cache;
                Object second = (parameterTypes[0] == StructureDefinition.class) ? cache : structureDefinition;
                return (StructureDefinitionAccessorR5) constructor.newInstance(first, second);
            }
        }

        for (Method method : StructureDefinitionAccessorR5.class.getDeclaredMethods()) {
            if (Modifier.isStatic(method.getModifiers())
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0] == StructureDefinition.class
                    && StructureDefinitionAccessorR5.class.isAssignableFrom(method.getReturnType())) {
                method.setAccessible(true);
                return (StructureDefinitionAccessorR5) method.invoke(null, structureDefinition);
            }
        }

        throw new IllegalStateException("Unable to create an instance of StructureDefinitionAccessorR5");
    }
}
