//
// Demonstration of a Simple Extension attached to a string element.
//
Extension: AddressLineStreetExtension
Id: ext-address-line-street
Context: Address.line
Title: "Street Name"
Description: "Isolated street name within an address line"
* ^url = "http://fhlintstone.org/StructureDefinition/AddressLineStreetExtension"

* value[x] 1..1
* value[x] only string
