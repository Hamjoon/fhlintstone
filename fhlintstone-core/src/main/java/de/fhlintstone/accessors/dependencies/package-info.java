/**
 * Core: Dependency Determination.
 *
 * FHIR elements frequently make use of other elements. When generating code or
 * other derived structures, one needs to be able to identify these
 * dependencies. This package provides a (version-dependent) visitor that is
 * able to extract the dependency information of selected resource types.
 *
 * Because this implementation needs to access the underlying HAPI classes
 * directly, it is part of the accessor package.
 */
package de.fhlintstone.accessors.dependencies;
