/**
 * Mutable configuration model.
 *
 * These interfaces let tooling programmatically edit a configuration that was obtained from
 * {@code de.fhlintstone.config.io.IConfigurationRepository}. Each interface extends its read-only
 * counterpart from {@code de.fhlintstone.config.api}; implementations share a single object graph
 * between the two views (see ADR-03).
 */
package de.fhlintstone.config.edit;
