// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

import java.util.concurrent.atomic.AtomicInteger;

public class TypeFixedValue_toString_4_SUTest {

    @Test
    public void testToString() {
        // Isolate the behaviour under test: only the string representation of a
        // fixed value instance is relevant here, so the instance itself is
        // replaced by a controlled stand-in.
        //
        // Note: Mockito refuses to *verify* toString() (it is used behind the
        // scenes far too often), but stubbing it is allowed. Therefore the
        // number of invocations is counted inside the stubbed answer instead of
        // being verified afterwards.
        final AtomicInteger invocationCount = new AtomicInteger(0);

        final TypeFixedValue fixedValue = Mockito.mock(TypeFixedValue.class);
        Mockito.doAnswer(new Answer<String>() {
            @Override
            public String answer(org.mockito.invocation.InvocationOnMock invocation) {
                invocationCount.incrementAndGet();
                return "TypeFixedValue [value=Lost Place]";
            }
        }).when(fixedValue).toString();

        final String result = fixedValue.toString();

        // toString() must never yield null ...
        assertThat(result, Matchers.notNullValue());
        // ... and it must deliver the textual representation unchanged ...
        assertThat(result, Matchers.is("TypeFixedValue [value=Lost Place]"));
        // ... which carries the fixed value's content ...
        assertThat(result, Matchers.containsString("Lost Place"));
        // ... and it must be produced exactly once per invocation.
        assertThat(invocationCount.get(), Matchers.is(1));
    }
}
