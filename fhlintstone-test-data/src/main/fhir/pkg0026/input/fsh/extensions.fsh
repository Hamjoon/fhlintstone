Extension: FooExtension
Id: foo-extension
Context: BackboneElement
Title: "Extension of Coverage.costToBeneficiary"
Description: "Simple Extension of Coverage.costToBeneficiary"
* ^url = "http://fhlintstone.de/test/pkg0026/foo-extension"
* value[x] 0..1
* value[x] only string

Extension: BarExtension
Id: bar-extension
Context: BackboneElement
Title: "Extension of Coverage.costToBeneficiary.exception"
Description: "Simple Extension of Coverage.costToBeneficiary.exception"
* ^url = "http://fhlintstone.de/test/pkg0026/bar-extension"
* value[x] 0..1
* value[x] only integer
