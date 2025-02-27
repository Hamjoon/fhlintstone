package the.name.space.fhlintstone.accessors.extension;

import java.util.Objects;

import org.hl7.fhir.r5.model.Extension;

/**
 * Implementation of {@link IExtensionAccessor} for FHIR Release R45
 */
public final class ExtensionAccessorR5 implements IExtensionAccessor {

	private final Extension extension;

	/**
	 * Default constructor
	 *
	 * @param extension the {@link Extension} to wrap.
	 */
	public ExtensionAccessorR5(Extension extension) {
		super();
		this.extension = extension;
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.extension);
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
		final ExtensionAccessorR5 other = (ExtensionAccessorR5) obj;
		return Objects.equals(this.extension, other.extension);
	}

}
