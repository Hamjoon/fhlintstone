//
// Demonstration of a Simple Extension attached to a string element.
//
Extension: AddressLineHouseNumberExtension
Id: ext-address-line-house-number
Context: Address.line
Title: "House Number"
Description: "Isolated house number within an address line"
* ^url = "http://fhlintstone.org/StructureDefinition/AddressLineHouseNumberExtension"

* value[x] 1..1
* value[x] only string
