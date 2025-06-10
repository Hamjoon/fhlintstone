/**
 * Core: HAPI Accessors.
 *
 * Fhlintstone is designed to support multiple FHIR versions (releases). For
 * versions up to and including R5, HAPI uses parallel inheritance structures to
 * implement each FHIR version separately from every other version. The contents
 * of the accessor package are used to "shield" the Fhlintstone core application
 * from these redundant structures. The goal is that the only components that
 * access the HAPI structures directly should be the accessors contained in this
 * package.
 */
package de.fhlintstone.accessors;
