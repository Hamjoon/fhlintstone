//
// Demonstration of an Address profile with some extensions added to a sub-element.
//
Profile: CustomAddress
Id: prof-custom-address
Parent: Address
Title: "Custom Address"
Description: "Extended address structure"
* ^url = "http://fhlintstone.org/demo/StructureDefinition/CustomAddress"

* line
  * extension contains
      AddressLineStreetExtension named street 0..1 and
      AddressLineHouseNumberExtension named houseNumber 0..1
  * extension[street]
    * ^short = "Street Name"
    * ^definition = "Isolated street name within an address line"
  * extension[houseNumber]
    * ^short = "House Number"
    * ^definition = "Isolated house number within an address line"
