package de.fhlintstone.generator.valueset;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hamcrest.Matchers;
import org.junit.Test;

import de.fhlintstone.generator.valueset.EnumConstant;

public class EnumConstantTest {

    private static final String SYSTEM = "http://terminology.hl7.org/CodeSystem/administrative-gender";
    private static final String CODE = "active";
    private static final String CONSTANT_NAME = "ACTIVE";

    private static EnumConstant.EnumConstantBuilder aBuilder() {
        return EnumConstant.builder()
                .withConstantName(CONSTANT_NAME)
                .withCode(CODE)
                .withSystem(SYSTEM);
    }

    // ------------------------------------------------------------------
    // builder / getters
    // ------------------------------------------------------------------

    @Test
    public void testBuilderSetsAllFields() {
        final EnumConstant constant = aBuilder()
                .withDisplay(Optional.of("Active"))
                .build();

        assertEquals(CONSTANT_NAME, constant.getConstantName());
        assertEquals(CODE, constant.getCode());
        assertEquals(SYSTEM, constant.getSystem());
        assertEquals(Optional.of("Active"), constant.getDisplay());
    }

    @Test
    public void testDisplayDefaultsToEmptyOptional() {
        final EnumConstant constant = aBuilder().build();

        assertNotNull(constant.getDisplay());
        assertEquals(Optional.empty(), constant.getDisplay());
        assertFalse(constant.getDisplay().isPresent());
    }

    @Test
    public void testDisplayCanBeSetToEmptyOptional() {
        final EnumConstant constant = aBuilder()
                .withDisplay(Optional.empty())
                .build();

        assertEquals(Optional.empty(), constant.getDisplay());
        assertFalse(constant.getDisplay().isPresent());
    }

    @Test
    public void testUnsetFieldsAreNull() {
        final EnumConstant constant = EnumConstant.builder().build();

        assertNull(constant.getConstantName());
        assertNull(constant.getCode());
        assertNull(constant.getSystem());
        assertEquals(Optional.empty(), constant.getDisplay());
    }

    @Test
    public void testGettersReturnTheVerySameValues() {
        final Optional<String> display = Optional.of("Active");
        final EnumConstant constant = aBuilder().withDisplay(display).build();

        assertEquals(display, constant.getDisplay());
        assertEquals(CONSTANT_NAME, constant.getConstantName());
        assertEquals(CODE, constant.getCode());
        assertEquals(SYSTEM, constant.getSystem());
    }

    // ------------------------------------------------------------------
    // equals / hashCode / toString (Lombok generated)
    // ------------------------------------------------------------------

    @Test
    public void testEqualObjectsAreEqualAndShareHashCode() {
        final EnumConstant one = aBuilder().withDisplay(Optional.of("Active")).build();
        final EnumConstant two = aBuilder().withDisplay(Optional.of("Active")).build();

        assertEquals(one, two);
        assertEquals(two, one);
        assertEquals(one, one);
        assertEquals(one.hashCode(), two.hashCode());
    }

    @Test
    public void testNotEqualWithNullAndOtherTypes() {
        final EnumConstant constant = aBuilder().withDisplay(Optional.of("Active")).build();

        assertNotEquals(constant, null);
        assertNotEquals(constant, new Object());
        assertNotEquals(constant, CONSTANT_NAME);
    }

    @Test
    public void testNotEqualWhenConstantNameDiffers() {
        final EnumConstant one = aBuilder().withDisplay(Optional.of("Active")).build();
        final EnumConstant two = aBuilder().withConstantName("OTHER").withDisplay(Optional.of("Active")).build();

        assertNotEquals(one, two);
    }

    @Test
    public void testNotEqualWhenCodeDiffers() {
        final EnumConstant one = aBuilder().withDisplay(Optional.of("Active")).build();
        final EnumConstant two = aBuilder().withCode("inactive").withDisplay(Optional.of("Active")).build();

        assertNotEquals(one, two);
    }

    @Test
    public void testNotEqualWhenSystemDiffers() {
        final EnumConstant one = aBuilder().withDisplay(Optional.of("Active")).build();
        final EnumConstant two = aBuilder().withSystem("http://example.org/system").withDisplay(Optional.of("Active")).build();

        assertNotEquals(one, two);
    }

    @Test
    public void testNotEqualWhenDisplayDiffers() {
        final EnumConstant one = aBuilder().withDisplay(Optional.of("Active")).build();
        final EnumConstant two = aBuilder().withDisplay(Optional.of("Aktiv")).build();
        final EnumConstant three = aBuilder().build();

        assertNotEquals(one, two);
        assertNotEquals(one, three);
        assertNotEquals(three, one);
    }

    @Test
    public void testToStringContainsAllFields() {
        final EnumConstant constant = aBuilder().withDisplay(Optional.of("Active")).build();

        final String description = constant.toString();
        assertThat(description, Matchers.containsString("EnumConstant("));
        assertThat(description, Matchers.containsString("constantName=" + CONSTANT_NAME));
        assertThat(description, Matchers.containsString("code=" + CODE));
        assertThat(description, Matchers.containsString("system=" + SYSTEM));
        assertThat(description, Matchers.containsString("display=Optional[Active]"));
    }

    @Test
    public void testToStringWithDefaultDisplay() {
        final EnumConstant constant = aBuilder().build();

        final String description = constant.toString();
        assertThat(description, Matchers.containsString("display=Optional.empty"));
    }

    // ------------------------------------------------------------------
    // equalsOnSystemAndCode
    // ------------------------------------------------------------------

    @Test
    public void testEqualsOnSystemAndCodeForIdenticalConstants() {
        final EnumConstant one = aBuilder().withDisplay(Optional.of("Active")).build();
        final EnumConstant two = aBuilder().withDisplay(Optional.of("Active")).build();

        assertTrue(one.equalsOnSystemAndCode(two));
        assertTrue(two.equalsOnSystemAndCode(one));
        assertTrue(one.equalsOnSystemAndCode(one));
    }

    @Test
    public void testEqualsOnSystemAndCodeWithoutDisplay() {
        final EnumConstant one = aBuilder().build();
        final EnumConstant two = aBuilder().build();

        assertTrue(one.equalsOnSystemAndCode(two));
    }

    @Test
    public void testEqualsOnSystemAndCodeIgnoresDifferentDisplay() {
        final EnumConstant one = aBuilder().withDisplay(Optional.of("Active")).build();
        final EnumConstant two = aBuilder().withDisplay(Optional.of("Aktiv")).build();

        assertTrue(one.equalsOnSystemAndCode(two));
        assertTrue(two.equalsOnSystemAndCode(one));
    }

    @Test
    public void testEqualsOnSystemAndCodeIgnoresMissingDisplay() {
        final EnumConstant withoutDisplay = aBuilder().build();
        final EnumConstant withDisplay = aBuilder().withDisplay(Optional.of("Active")).build();

        assertTrue(withoutDisplay.equalsOnSystemAndCode(withDisplay));
        assertTrue(withDisplay.equalsOnSystemAndCode(withoutDisplay));
    }

    @Test
    public void testEqualsOnSystemAndCodeIgnoresDifferentConstantName() {
        final EnumConstant one = aBuilder().withConstantName(CONSTANT_NAME).build();
        final EnumConstant two = aBuilder().withConstantName("SOME_OTHER_NAME").build();

        assertTrue(one.equalsOnSystemAndCode(two));
        assertTrue(two.equalsOnSystemAndCode(one));
    }

    @Test
    public void testNotEqualsOnSystemAndCodeWhenCodeDiffers() {
        final EnumConstant one = aBuilder().build();
        final EnumConstant two = aBuilder().withCode("inactive").build();

        assertFalse(one.equalsOnSystemAndCode(two));
        assertFalse(two.equalsOnSystemAndCode(one));
    }

    @Test
    public void testNotEqualsOnSystemAndCodeWhenCodeDiffersOnlyInCase() {
        final EnumConstant one = aBuilder().withCode(CODE).build();
        final EnumConstant two = aBuilder().withCode(CODE.toUpperCase()).build();

        assertFalse(one.equalsOnSystemAndCode(two));
        assertFalse(two.equalsOnSystemAndCode(one));
    }

    @Test
    public void testNotEqualsOnSystemAndCodeWhenSystemDiffers() {
        final EnumConstant one = aBuilder().build();
        final EnumConstant two = aBuilder().withSystem("http://example.org/other").build();

        assertFalse(one.equalsOnSystemAndCode(two));
        assertFalse(two.equalsOnSystemAndCode(one));
    }

    @Test
    public void testNotEqualsOnSystemAndCodeWhenSystemAndCodeDiffer() {
        final EnumConstant one = aBuilder().build();
        final EnumConstant two = aBuilder()
                .withSystem("http://example.org/other")
                .withCode("inactive")
                .withConstantName("INACTIVE")
                .build();

        assertFalse(one.equalsOnSystemAndCode(two));
        assertFalse(two.equalsOnSystemAndCode(one));
    }

    @Test
    public void testNotEqualsOnSystemAndCodeWhenOtherSystemIsNull() {
        final EnumConstant one = aBuilder().build();
        final EnumConstant two = EnumConstant.builder()
                .withConstantName(CONSTANT_NAME)
                .withCode(CODE)
                .build();

        assertFalse(one.equalsOnSystemAndCode(two));
    }

    @Test
    public void testNotEqualsOnSystemAndCodeWhenOtherCodeIsNull() {
        final EnumConstant one = aBuilder().build();
        final EnumConstant two = EnumConstant.builder()
                .withConstantName(CONSTANT_NAME)
                .withSystem(SYSTEM)
                .build();

        assertFalse(one.equalsOnSystemAndCode(two));
    }

    @Test(expected = NullPointerException.class)
    public void testEqualsOnSystemAndCodeWithNullArgumentThrows() {
        aBuilder().build().equalsOnSystemAndCode(null);
    }

    @Test(expected = NullPointerException.class)
    public void testEqualsOnSystemAndCodeWithNullSystemThrows() {
        final EnumConstant withoutSystem = EnumConstant.builder()
                .withConstantName(CONSTANT_NAME)
                .withCode(CODE)
                .build();

        withoutSystem.equalsOnSystemAndCode(aBuilder().build());
    }

    @Test(expected = NullPointerException.class)
    public void testEqualsOnSystemAndCodeWithNullCodeThrows() {
        final EnumConstant withoutCode = EnumConstant.builder()
                .withConstantName(CONSTANT_NAME)
                .withSystem(SYSTEM)
                .build();

        withoutCode.equalsOnSystemAndCode(aBuilder().build());
    }
}
