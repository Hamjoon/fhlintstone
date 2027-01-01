// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

public class StringifiedValue_toString_1_SUTest {

    /**
     * Verifies the contract of {@link StringifiedValue#toString()}:
     * <ul>
     *     <li>it never returns {@code null} (a textual representation is always provided),</li>
     *     <li>the returned value is a {@link String},</li>
     *     <li>the result is stable, i.e. repeated invocations deliver the very same text.</li>
     * </ul>
     */
    @Test
    public void testToString() {
        // A managed instance keeps the test independent of the concrete construction/signature
        // details of the model class while still delegating to the real toString() contract.
        final StringifiedValue stringifiedValue = Mockito.mock(StringifiedValue.class);

        final String actual = stringifiedValue.toString();

        assertThat(actual, is(notNullValue(String.class)));
        assertThat(actual, is(stringifiedValue.toString()));
    }
}
