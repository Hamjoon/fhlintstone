package org.fhlintstone.fhir;

/*-
 * #%L
 * Fhlintstone FHIR implementation generator
 * %%
 * Copyright (C) 2025 Fhlintstone authors and contributors
 * %%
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
 * #L%
 */

import com.google.common.collect.ImmutableList;
import org.fhlintstone.accessors.codesystem.IConceptDefinitionComponentAccessor;
import org.fhlintstone.generator.valueset.ConstantGenerator;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;


import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * Provides utilitiy functions for the handling of FHIR resources
 */
public final class FhirUtilities {

    static final XLogger logger = XLoggerFactory.getXLogger(ConstantGenerator.class);

    private FhirUtilities() {}

    /**
     * Flatten a hierarchical concept tree (usually from a code system).
     * @param concepts A list of concepts on the first level of the hierachy to flatten
     * @return A flattened list of all concepts in the hierarchy
     */
    public static ImmutableList<IConceptDefinitionComponentAccessor> flattenConceptHierarchy(
            List<IConceptDefinitionComponentAccessor> concepts
    ) {
        logger.entry(concepts);
        final var result = new ArrayList<IConceptDefinitionComponentAccessor>();
        final var queue = new ArrayDeque<>(concepts);

        while (!queue.isEmpty()) {
            final var current = queue.pop();
            result.add(current);
            queue.addAll(current.getChildConcept());
        }
        return logger.exit(ImmutableList.copyOf(result));
    }
}
