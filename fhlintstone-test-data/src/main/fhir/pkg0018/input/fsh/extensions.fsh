Extension: TestExtensionSimple
Id: test-extension-simple
Context: Patient
Title: "Simple Extension"
Description: "Simple Extension with multi-type element"
* ^url = "http://fhlintstone.org/test/pkg0018/test-extension-simple"
* value[x] 0..1
* value[x] only string or dateTime or boolean

Extension: TestExtensionComplex
Id: test-extension-complex
Context: Patient
Title: "Complex Extension"
Description: "Complex Extension with multi-type element"
* ^url = "http://fhlintstone.org/test/pkg0018/test-extension-complex"
* extension contains
    data 0..1 and
    validity 1..1

* extension[data]
  * ^definition = "The actual data."
  * ^short = "Data"
  * value[x] 1..1
  * value[x] only string or dateTime or boolean

* extension[validity]
  * ^definition = "The formal definition of the validity period."
  * ^short = "Validity"
  * value[x] only Period
