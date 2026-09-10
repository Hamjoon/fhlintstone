/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.config.io;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import com.google.common.collect.ImmutableMap;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class VariableSubstitutorTest {

    private static final ImmutableMap<String, String> VARIABLES =
            ImmutableMap.of("foo", "/home/bar", "baz", "/home/bar/baz");

    @Test
    void test_Substitute_WithKnownKey_ReplacesPlaceholder() {
        assertThat(VariableSubstitutor.substitute("${foo}/output", VARIABLES)).isEqualTo("/home/bar/output");
    }

    @Test
    void test_Substitute_WithUnknownKey_LeavesPlaceholderUntouched() {
        assertThat(VariableSubstitutor.substitute("${undefined.property}/out", VARIABLES))
                .isEqualTo("${undefined.property}/out");
    }

    @Test
    void test_Substitute_WithEscapedDollar_ProducesLiteralDollar() {
        assertThat(VariableSubstitutor.substitute("$${literal}/out", VARIABLES)).isEqualTo("${literal}/out");
    }

    @Test
    void test_Substitute_WithNoPlaceholders_ReturnsValueUnchanged() {
        assertThat(VariableSubstitutor.substitute("plain-value", VARIABLES)).isEqualTo("plain-value");
    }

    @Test
    void test_Substitute_DoesNotRecurseIntoReplacementValue() {
        final var variables = ImmutableMap.of("outer", "${inner}", "inner", "resolved");
        assertThat(VariableSubstitutor.substitute("${outer}", variables)).isEqualTo("${inner}");
    }

    @Test
    void test_Substitute_WithMultiplePlaceholders_ReplacesEachIndependently() {
        assertThat(VariableSubstitutor.substitute("${foo}/${baz}", VARIABLES)).isEqualTo("/home/bar//home/bar/baz");
    }

    @Test
    void test_ReverseSubstitute_WithSingleMatch_ReplacesWithPlaceholder() {
        assertThat(VariableSubstitutor.reverseSubstitute("/home/bar/output", VARIABLES))
                .isEqualTo("${foo}/output");
    }

    @Test
    void test_ReverseSubstitute_WithOverlappingMatches_PrefersLongestMatch() {
        assertThat(VariableSubstitutor.reverseSubstitute("/home/bar/baz/output", VARIABLES))
                .isEqualTo("${baz}/output");
    }

    @Test
    void test_ReverseSubstitute_WithNoMatch_ReturnsValueUnchanged() {
        assertThat(VariableSubstitutor.reverseSubstitute("/some/other/path", VARIABLES))
                .isEqualTo("/some/other/path");
    }

    @Test
    void test_ReverseSubstitute_WithExistingKnownPlaceholder_LeavesItUntouched() {
        assertThat(VariableSubstitutor.reverseSubstitute("${foo}/output", VARIABLES))
                .isEqualTo("${foo}/output");
    }

    @Test
    void test_ReverseSubstitute_WithExistingUnknownPlaceholder_Throws() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> VariableSubstitutor.reverseSubstitute("${bogus}/output", VARIABLES));
    }

    @Test
    void test_ReverseSubstitute_WithEmptyVariableValue_IsIgnored() {
        final var variables = ImmutableMap.of("empty", "", "foo", "/home/bar");
        assertThat(VariableSubstitutor.reverseSubstitute("/home/bar/output", variables))
                .isEqualTo("${foo}/output");
    }

    @Test
    void test_ReverseSubstitute_WithEscapedDollar_LeavesItUnchanged() {
        assertThat(VariableSubstitutor.reverseSubstitute("$${literal}/out", VARIABLES))
                .isEqualTo("$${literal}/out");
    }

    @Test
    void test_ReverseSubstitute_WhenLaterCheckedEntryMatchesEarlierPosition_PrefersEarlierPosition() {
        // "later" is checked first (map iteration order) and matches at the later position; "earlier"
        // is checked second but matches further left, so it must still win over the already-found
        // candidate.
        final var variables = ImmutableMap.of("later", "output", "earlier", "home");
        assertThat(VariableSubstitutor.reverseSubstitute("home/output", variables))
                .isEqualTo("${earlier}/${later}");
    }

    @Test
    void test_ReverseSubstitute_WhenLaterCheckedEntryMatchesLaterPosition_KeepsEarlierMatch() {
        // "second" is checked after "first" and matches strictly further right, so it must not
        // displace the earlier-positioned match already found for "first".
        final var variables = ImmutableMap.of("first", "home", "second", "output");
        assertThat(VariableSubstitutor.reverseSubstitute("home/output", variables))
                .isEqualTo("${first}/${second}");
    }

    @Test
    void test_ReverseSubstitute_WhenLaterCheckedEntryMatchesSamePositionButShorter_KeepsLongerMatch() {
        // "short" is checked after "long" and matches at the very same position, but with a shorter
        // value, so the longest-match-wins rule must keep "long" rather than switch to "short".
        final var variables = ImmutableMap.of("long", "/home/bar/baz", "short", "/home/bar");
        assertThat(VariableSubstitutor.reverseSubstitute("/home/bar/baz/output", variables))
                .isEqualTo("${long}/output");
    }

    @Test
    void test_FindUnresolvedKeys_WithAllKeysKnown_IsEmpty() {
        assertThat(VariableSubstitutor.findUnresolvedKeys("${foo}/${baz}", VARIABLES))
                .isEmpty();
    }

    @Test
    void test_FindUnresolvedKeys_WithUnknownKey_ReturnsIt() {
        assertThat(VariableSubstitutor.findUnresolvedKeys("${undefined.property}/out", VARIABLES))
                .containsExactly("undefined.property");
    }

    @Test
    void test_FindUnresolvedKeys_WithMixOfKnownAndUnknown_ReturnsOnlyUnknown() {
        assertThat(VariableSubstitutor.findUnresolvedKeys("${foo}/${bogus}", VARIABLES))
                .containsExactly("bogus");
    }

    @Test
    void test_FindUnresolvedKeys_WithNoPlaceholders_IsEmpty() {
        assertThat(VariableSubstitutor.findUnresolvedKeys("plain-value", VARIABLES))
                .isEmpty();
    }

    @Test
    void test_FindUnresolvedKeys_WithEscapedDollar_IsEmpty() {
        assertThat(VariableSubstitutor.findUnresolvedKeys("$${literal}/out", VARIABLES))
                .isEmpty();
    }
}
