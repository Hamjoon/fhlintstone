package the.name.space.fhlintstone.accessors;

import java.util.Objects;

import javax.inject.Inject;
import javax.inject.Named;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import ca.uhn.fhir.context.FhirVersionEnum;
import the.name.space.fhlintstone.accessors.codesystem.CodeSystemAccessorR4;
import the.name.space.fhlintstone.accessors.codesystem.CodeSystemAccessorR4B;
import the.name.space.fhlintstone.accessors.codesystem.CodeSystemAccessorR5;
import the.name.space.fhlintstone.accessors.codesystem.ICodeSystemAccessor;
import the.name.space.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4;
import the.name.space.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4B;
import the.name.space.fhlintstone.accessors.dependencies.DependencyResourceVisitorR5;
import the.name.space.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import the.name.space.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import the.name.space.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import the.name.space.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import the.name.space.fhlintstone.accessors.structuredefinition.StructureDefinitionAccessorR4;
import the.name.space.fhlintstone.accessors.structuredefinition.StructureDefinitionAccessorR4B;
import the.name.space.fhlintstone.accessors.structuredefinition.StructureDefinitionAccessorR5;
import the.name.space.fhlintstone.accessors.utilities.IProfileUtilities;
import the.name.space.fhlintstone.accessors.utilities.ProfileUtilitiesR4;
import the.name.space.fhlintstone.accessors.utilities.ProfileUtilitiesR4B;
import the.name.space.fhlintstone.accessors.valueset.IValueSetAccessor;
import the.name.space.fhlintstone.accessors.valueset.ValueSetAccessorR4;
import the.name.space.fhlintstone.accessors.valueset.ValueSetAccessorR4B;
import the.name.space.fhlintstone.accessors.valueset.ValueSetAccessorR5;
import the.name.space.fhlintstone.process.IContextProvider;

/**
 * Default implementation of {@link IAccessorProvider}.
 */
@Named
public final class AccessorProvider implements IAccessorProvider {

	final XLogger logger = XLoggerFactory.getXLogger(AccessorProvider.class);

	private final IContextProvider contextProvider;

	/**
	 * Constructor for dependency injection.
	 *
	 * @param contextProvider the {@link IContextProvider} to use
	 */
	@Inject
	public AccessorProvider(IContextProvider contextProvider) {
		super();
		this.contextProvider = contextProvider;
	}

	@Override
	public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) {
		this.logger.entry(resource);
		IStructureDefinitionAccessor result;
		final FhirVersionEnum fhirVersion = this.contextProvider.getFhirVersion().orElseThrow();
		switch (fhirVersion) {
			case R4:
				result = new StructureDefinitionAccessorR4(resource);
				break;
			case R4B:
				result = new StructureDefinitionAccessorR4B(resource);
				break;
			case R5:
				result = new StructureDefinitionAccessorR5(resource);
				break;
			default:
				// TODO introduce new exception to make it easier to locate version switch
				// statements
				throw this.logger
					.throwing(new IllegalArgumentException(
							String.format("FHIR version %s is not yet supported", fhirVersion)));
		}
		return this.logger.exit(result);
	}

	@Override
	public IValueSetAccessor provideValueSetAccessor(IBaseResource resource) {
		this.logger.entry(resource);
		IValueSetAccessor result;
		final FhirVersionEnum fhirVersion = this.contextProvider.getFhirVersion().orElseThrow();
		switch (fhirVersion) {
			case R4:
				result = new ValueSetAccessorR4(resource);
				break;
			case R4B:
				result = new ValueSetAccessorR4B(resource);
				break;
			case R5:
				result = new ValueSetAccessorR5(resource);
				break;
			default:
				// TODO introduce new exception to make it easier to locate version switch
				// statements
				throw this.logger
					.throwing(new IllegalArgumentException(
							String.format("FHIR version %s is not yet supported", fhirVersion)));
		}
		return this.logger.exit(result);
	}

	@Override
	public ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) {
		this.logger.entry(resource);
		ICodeSystemAccessor result;
		final FhirVersionEnum fhirVersion = this.contextProvider.getFhirVersion().orElseThrow();
		switch (fhirVersion) {
			case R4:
				result = new CodeSystemAccessorR4(resource);
				break;
			case R4B:
				result = new CodeSystemAccessorR4B(resource);
				break;
			case R5:
				result = new CodeSystemAccessorR5(resource);
				break;
			default:
				// TODO introduce new exception to make it easier to locate version switch
				// statements
				throw this.logger
					.throwing(new IllegalArgumentException(
							String.format("FHIR version %s is not yet supported", fhirVersion)));
		}
		return this.logger.exit(result);
	}

	@Override
	public IDependencyResourceVisitor provideDependencyResourceVisitor() {
		this.logger.entry();
		IDependencyResourceVisitor result;
		final FhirVersionEnum fhirVersion = this.contextProvider.getFhirVersion().orElseThrow();
		switch (fhirVersion) {
			case R4:
				result = new DependencyResourceVisitorR4();
				break;
			case R4B:
				result = new DependencyResourceVisitorR4B();
				break;
			case R5:
				result = new DependencyResourceVisitorR5();
				break;
			default:
				// TODO introduce new exception to make it easier to locate version switch
				// statements
				throw this.logger
					.throwing(new IllegalArgumentException(
							String.format("FHIR version %s is not yet supported", fhirVersion)));
		}
		return this.logger.exit(result);
	}

	@Override
	public IFrameworkTypeLocator provideFrameworkTypeLocator() {
		this.logger.entry();
		IFrameworkTypeLocator result;
		final FhirVersionEnum fhirVersion = this.contextProvider.getFhirVersion().orElseThrow();
		switch (fhirVersion) {
			case R4:
				result = new FrameworkTypeLocatorR4(this.contextProvider);
				break;
			// TODO provide type locator for release R4B
			// TODO provide type locator for release R5
			default:
				// TODO introduce new exception to make it easier to locate version switch
				// statements
				throw this.logger
					.throwing(new IllegalArgumentException(
							String.format("FHIR version %s is not yet supported", fhirVersion)));
		}
		return this.logger.exit(result);
	}

	@Override
	public IProfileUtilities provideProfileUtilities() {
		this.logger.entry();
		IProfileUtilities result;
		final FhirVersionEnum fhirVersion = this.contextProvider.getFhirVersion().orElseThrow();
		switch (fhirVersion) {
			case R4:
				result = new ProfileUtilitiesR4();
				break;
			case R4B:
				result = new ProfileUtilitiesR4B();
				break;
			default:
				// TODO introduce new exception to make it easier to locate version switch
				// statements
				throw this.logger
					.throwing(new IllegalArgumentException(
							String.format("FHIR version %s is not yet supported", fhirVersion)));
		}
		return this.logger.exit(result);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.contextProvider);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		final AccessorProvider other = (AccessorProvider) obj;
		return Objects.equals(this.contextProvider, other.contextProvider);
	}

}
