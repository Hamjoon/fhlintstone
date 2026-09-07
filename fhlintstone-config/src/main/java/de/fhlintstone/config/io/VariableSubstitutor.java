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

import com.google.common.collect.ImmutableSet;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Substitutes {@code ${key}} placeholders in configuration string values, in both directions:
 * forward (reading a stored value, replacing placeholders with their resolved values) and backward
 * (writing a new value, replacing known resolved values with the corresponding placeholder). See
 * ADR-04 for the design rationale.
 */
public final class VariableSubstitutor {

    private static final Pattern TOKEN_PATTERN = Pattern.compile("\\$\\$|\\$\\{([^}]*)}");

    private VariableSubstitutor() {}

    /**
     * Forward substitution: replaces every {@code ${key}} placeholder in {@code raw} with the
     * corresponding entry from {@code variables}, and every {@code $$} with a literal {@code $}. A
     * placeholder whose key is not in {@code variables} is left untouched (unresolved placeholders
     * are a pre-flight validation concern, not a substitution error). Replacement values are not
     * themselves scanned for further placeholders (no recursion).
     *
     * @param raw the value as literally stored in the configuration document
     * @param variables the effective variable map to substitute against
     * @return the value with all resolvable placeholders substituted
     */
    public static String substitute(String raw, Map<String, String> variables) {
        final var matcher = TOKEN_PATTERN.matcher(raw);
        final var result = new StringBuilder();
        int previousEnd = 0;
        while (matcher.find()) {
            result.append(raw, previousEnd, matcher.start());
            final var key = matcher.group(1);
            if (key == null) {
                result.append('$');
            } else {
                result.append(variables.getOrDefault(key, matcher.group()));
            }
            previousEnd = matcher.end();
        }
        result.append(raw, previousEnd, raw.length());
        return result.toString();
    }

    /**
     * Reverse substitution: given a value about to be stored (e.g. through a setter on {@code
     * config.edit}), replaces any substring that already uses {@code ${key}} placeholder syntax
     * (validating that each such {@code key} is known) and, for the remainder, replaces the longest
     * matching resolved value of any entry in {@code variables} with its {@code ${key}} placeholder.
     * Matches are found left to right; ties on start position are broken by preferring the longer
     * match.
     *
     * @param resolved the fully resolved value about to be stored
     * @param variables the effective variable map to substitute against
     * @return the value with known resolved substrings replaced by placeholders
     * @throws IllegalArgumentException if {@code resolved} already contains {@code ${key}} syntax
     *     for an unknown {@code key}
     */
    public static String reverseSubstitute(String resolved, Map<String, String> variables) {
        final var matcher = TOKEN_PATTERN.matcher(resolved);
        final var result = new StringBuilder();
        int previousEnd = 0;
        while (matcher.find()) {
            result.append(reverseSubstituteLiteral(resolved.substring(previousEnd, matcher.start()), variables));
            final var key = matcher.group(1);
            if (key != null && !variables.containsKey(key)) {
                throw new IllegalArgumentException("'%s' is not a known substitution variable.".formatted(key));
            }
            result.append(matcher.group());
            previousEnd = matcher.end();
        }
        result.append(reverseSubstituteLiteral(resolved.substring(previousEnd), variables));
        return result.toString();
    }

    private static String reverseSubstituteLiteral(String literal, Map<String, String> variables) {
        final var result = new StringBuilder();
        int pos = 0;
        while (pos < literal.length()) {
            String bestKey = null;
            int bestIndex = -1;
            int bestLength = -1;
            for (final var entry : variables.entrySet()) {
                final var value = entry.getValue();
                if (value.isEmpty()) {
                    continue;
                }
                final var index = literal.indexOf(value, pos);
                if (index == -1) {
                    continue;
                }
                if (bestIndex == -1 || index < bestIndex || (index == bestIndex && value.length() > bestLength)) {
                    bestKey = entry.getKey();
                    bestIndex = index;
                    bestLength = value.length();
                }
            }
            if (bestIndex == -1) {
                result.append(literal, pos, literal.length());
                break;
            }
            result.append(literal, pos, bestIndex);
            result.append("${").append(bestKey).append('}');
            pos = bestIndex + bestLength;
        }
        return result.toString();
    }

    /**
     * The keys of every {@code ${key}} placeholder in {@code raw} that is not present in {@code
     * variables}, i.e. the placeholders {@link #substitute(String, Map)} would leave untouched.
     *
     * @param raw the value as literally stored in the configuration document
     * @param variables the effective variable map to check against
     * @return the unresolved placeholder keys, in order of first occurrence
     */
    public static ImmutableSet<String> findUnresolvedKeys(String raw, Map<String, String> variables) {
        final var result = ImmutableSet.<String>builder();
        final var matcher = TOKEN_PATTERN.matcher(raw);
        while (matcher.find()) {
            final var key = matcher.group(1);
            if (key != null && !variables.containsKey(key)) {
                result.add(key);
            }
        }
        return result.build();
    }
}
