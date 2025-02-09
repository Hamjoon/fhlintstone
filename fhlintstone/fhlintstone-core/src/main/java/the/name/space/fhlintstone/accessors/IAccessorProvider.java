package the.name.space.fhlintstone.accessors;

import org.hl7.fhir.instance.model.api.IBaseResource;

import the.name.space.fhlintstone.accessors.valueset.IValueSetAccessor;

/**
 * Factory to provide accessor implementations.
 */
public interface IAccessorProvider {

	/**
	 * Creates an {@link IValueSetAccessor} for a ValueSet resource.
	 *
	 * @param resource
	 * @return the {@link IValueSetAccessor}
	 */
	IValueSetAccessor provideValueSetAccessor(IBaseResource resource);

}
