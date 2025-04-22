Logical: TestSubModel
Id: test-submodel
Parent: Element
Title: "A Sub-Structure of a Logical Model"
Description: "A Sub-Structure to be included in a Logical Model"
* ^url = "http://fhlintstone.org/test/pkg0008/test-submodel"
* FieldNine 0..* string "any number of strings"
* FieldTen 0..1 date "an optional date"

Logical: TestModel
Id: test-model
Parent: Element
Title: "A Logical Model"
Description: "A Logical Model For Testing With Some Fields"
* ^url = "http://fhlintstone.org/test/pkg0008/test-model"
* FieldOne 0..* string "any number of strings"
* FieldTwo 0..1 date "an optional date"
* FieldThree 1..* integer "one or multiple integers"
* FieldFour 1..1 boolean "exactly one boolean"
// TODO #43 re-enable this once local class generation is enabled
// * FieldFive 0..1 BackboneElement "an optional structure"
//   * FieldSix 0..1 date "with an an optional date"
//   * FieldSeven 0..* string "and any number of strings"
* FieldEight 0..* TestSubModel "with complex sub-structure"