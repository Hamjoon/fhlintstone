package de.fhlintstone.demo;

import ca.uhn.fhir.model.api.annotation.Block;
import ca.uhn.fhir.model.api.annotation.Child;
import ca.uhn.fhir.model.api.annotation.Description;
import ca.uhn.fhir.model.api.annotation.Extension;
import ca.uhn.fhir.model.api.annotation.ResourceDef;
import ca.uhn.fhir.util.ElementUtil;
import jakarta.annotation.Generated;
import java.util.List;
import org.hl7.fhir.exceptions.FHIRException;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.Configuration;
import org.hl7.fhir.r4.model.Enumeration;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Property;
import org.hl7.fhir.r4.model.Reference;

/**
 * Representation of the HL7 FHIR StructureDefinition SpecializedPatient.
 * (http://fhlintstone.de/demo/StructureDefinition/SpecializedPatient)
 * Profile of the General Patient to demonstrate some more capabilities.
 */
@Generated(
		value = "fhlintstone",
		date = "2026-08-25T08:36:47.860935500Z"
)
@ResourceDef(
		profile = "http://fhlintstone.de/demo/StructureDefinition/SpecializedPatient"
)
public class SpecializedPatient extends GeneralPatient {
	/**
	 * Color choices
	 *
	 * The formal definition of the Color Extension.
	 */
	@Child(
			name = "color"
	)
	@Extension(
			url = "http://fhlintstone.de/StructureDefinition/ColorExtension"
	)
	@Description(
			value = "The formal definition of the Color Extension.",
			shortDefinition = "Color choices"
	)
	private ColorExtension color;

	/**
	 * Inherited constructor.
	 * @see GeneralPatient#GeneralPatient()
	 */
	public SpecializedPatient() {
		super();
	}

	/**
	 * Retrieves the value of the element Patient.extension:color.
	 * This method will automatically create an entry or raise an error according to the
	 * settings provided by Configuration.
	 * @return the value of the element Patient.extension:color
	 * @throws FHIRException if the element Patient.extension:color is not yet initialized and auto-creation is disabled.
	 */
	public ColorExtension getColor() throws FHIRException {
		if (this.color == null) {
			if (Configuration.errorOnAutoCreate()) {
				throw new FHIRException("Unable to auto-create element Patient.extension:color");
			} else if (Configuration.doAutoCreate()) {
				this.color = new ColorExtension();
			}
		}
		return this.color;
	}

	/**
	 * Determines whether the element Patient.extension:color is present and contains a value.
	 * @return <code>true</code> if the element Patient.extension:color is present and contains a value
	 */
	public boolean hasColor() {
		return this.color != null && !this.color.isEmpty();
	}

	/**
	 * Changes the value of the element Patient.extension:color.
	 * @param value the new value of the element Patient.extension:color
	 * @return the parent SpecializedPatient object to allow for method chaining
	 */
	public SpecializedPatient setColor(ColorExtension value) {
		this.color = value;
		return this;
	}

	/**
	 * @see Base#addChild(String)
	 */
	public Base addChild(String name) throws FHIRException {
		if (name.equals("color")) {
			throw new FHIRException("Cannot call addChild on singleton property Patient.extension:color");
		}
		return super.addChild(name);
	}

	/**
	 * @see GeneralPatient#copy()
	 */
	public SpecializedPatient copy() {
		var dst = new SpecializedPatient();
		copyValues(dst);
		return dst;
	}

	/**
	 * @param dst the destination object to which values should be copied
	 * @see GeneralPatient#copyValues(GeneralPatient)
	 */
	public void copyValues(SpecializedPatient dst) {
		super.copyValues(dst);
		dst.color = color == null ? null : color.copy();
	}

	@Override
	public boolean equalsDeep(Base other) {
		if (!super.equalsDeep(other)) {
			return false;
		}
		if (!(other instanceof SpecializedPatient castOther)) {
			return false;
		}
		if (!compareDeep(this.color, castOther.color, true)) {
			return false;
		}
		return true;
	}

	@Override
	public boolean equalsShallow(Base other) {
		if (!super.equalsShallow(other)) {
			return false;
		}
		if (!(other instanceof SpecializedPatient)) {
			return false;
		}
		return true;
	}

	@Override
	public boolean isEmpty() {
		return super.isEmpty() && ElementUtil.isEmpty(color);
	}

	@Override
	public Property getNamedProperty(int hash, String name, boolean checkValid) {
		switch(hash) {
			case 94842723:
				// color
				return new Property("color", "Extension", "The formal definition of the Color Extension.", 0, 1, this.color);
			default:
				return super.getNamedProperty(hash, name, checkValid);
		}
	}

	@Override
	public Base[] getProperty(int hash, String name, boolean checkValid) throws FHIRException {
		switch(hash) {
			case 94842723:
				// color
				return this.color == null ? new Base[0] : new Base[] { this.color } ;
			default:
				return super.getProperty(hash, name, checkValid);
		}
	}

	@Override
	public String[] getTypesForProperty(int hash, String name) throws FHIRException {
		switch(hash) {
			case 94842723:
				// color
				return new String[] { "Extension" };
			default:
				return super.getTypesForProperty(hash, name);
		}
	}

	@Override
	protected void listChildren(List<Property> children) {
		super.listChildren(children);
		children.add(new Property("color", "Extension", "The formal definition of the Color Extension.", 0, 1, this.color));
	}

	@Override
	public Base makeProperty(int hash, String name) throws FHIRException {
		switch(hash) {
			case 94842723:
				// color
				return getColor();
			default:
				return super.makeProperty(hash, name);
		}
	}

	@Override
	public void removeChild(String name, Base value) throws FHIRException {
		switch(name) {
			case "color":
				this.color = null;
				break;
			default:
				super.removeChild(name, value);
		}
	}

	/**
	 * @see Base#setProperty(int, String, Base)
	 */
	public Base setProperty(int hash, String name, Base value) throws FHIRException {
		switch(hash) {
			case 94842723:
				// color
				this.color = (ColorExtension)value;
				return value;
			default:
				return super.setProperty(name, value);
		}
	}

	/**
	 * @see Base#setProperty(int, String, Base)
	 */
	public Base setProperty(String name, Base value) throws FHIRException {
		switch(name) {
			case "color":
				this.color = (ColorExtension)value;
				return value;
			default:
				return super.setProperty(name, value);
		}
	}

	@Override
	public String fhirType() {
		return "SpecializedPatient";
	}

	/**
	 * Representation of the element Patient.link:duplicate.
	 */
	@Block
	public static class DuplicateLinkComponent extends Patient.PatientLinkComponent {
		/**
		 * Inherited constructor.
		 * @see PatientLinkComponent#PatientLinkComponent()
		 */
		public DuplicateLinkComponent() {
			super();
		}

		/**
		 * Inherited constructor.
		 * @see PatientLinkComponent#PatientLinkComponent(Reference, Enumeration)
		 * @param arg0 see constructor of superclass
		 * @param arg1 see constructor of superclass
		 */
		public DuplicateLinkComponent(Reference arg0, Enumeration arg1) {
			super(arg0, arg1);
		}

		/**
		 * @see Patient.PatientLinkComponent#copy()
		 */
		public DuplicateLinkComponent copy() {
			var dst = new DuplicateLinkComponent();
			copyValues(dst);
			return dst;
		}
	}
}
