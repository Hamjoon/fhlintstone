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
package de.fhlintstone.cli.config;

import de.fhlintstone.process.config.StructureClassInstantiation;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * This class describes the configuration used to generate an {@link Class} for a
 * FHIR <a href="https://hl7.org/fhir/structuredefinition.html">StructureDefinition</a>.
 */
@Data
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class StructureDefinitionClass {

    /**
     * The URI of the StructureDefinition
     */
    @XmlElement(name = "structureDefinition")
    private URI structureDefinition = null;

    /**
     * The target namespace
     */
    @XmlElement(name = "targetNamespace")
    private String targetNamespace = null;

    /**
     * The class name
     */
    @XmlElement(name = "className")
    private String className = null;

    /**
     * The instantiation mode
     */
    @XmlElement(name = "instantiation")
    private StructureClassInstantiation instantiation;

    /**
     * Whether to use the Structure Definition's version (e.g. in the ResourceDef url)
     */
    @XmlElement(name = "useVersion")
    @Accessors(fluent = true)
    private boolean useVersion;

    /**
     * The nested classes that will be generated within the main class.
     */
    @XmlElementWrapper(name = "nestedClasses")
    @XmlElement(name = "nestedClass")
    private List<NestedClass> nestedClasses = new ArrayList<>();
}
