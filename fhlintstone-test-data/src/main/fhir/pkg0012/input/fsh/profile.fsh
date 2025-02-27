Profile: TestAddress
Id: test-address
Parent: Address
Title: "Test Address"
Description: "Test Address with extensions to a string field"
* ^url = "http://the.name.space/fhlintstone/test/pkg0012/test-address"

* line.extension contains
    TestExtensionString  named stringExt  0..* and
    TestExtensionDate    named dateExt    0..1 and
    TestExtensionInteger named integerExt 1..* and
    TestExtensionBoolean named booleanExt 1..1