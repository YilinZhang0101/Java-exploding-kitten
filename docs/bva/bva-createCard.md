# BVA Analysis for Instantiator

## Method 1: public Card createCard(CardType cardType)
### Step 1-3 Results
|        | Input                                             | (if more to consider for input)                   | Output                                    |
| ------ | ------------------------------------------------- | ------------------------------------------------- | ----------------------------------------- |
| Step 1 | A `CardType` enum                                 | Input domain is all defined `CardType` values     | A `Card` instance with corresponding type |
| Step 2 | `Enumerated Set`                                  | BVA type: `enumerated set` (not numeric)          | Object output (`Card`)                    |
| Step 3 | Select each enum value (valid) + 1 invalid (null) | Use values like `SKIP`, `SHUFFLE`, `ATTACK`, etc. | Either valid `Card` or exception          |

### Step 4:
##### All-combination or each-choice: each-choice

|              | System under test                      | Expected output                                | Implemented? |
| ------------ | -------------------------------------- | ---------------------------------------------- | ------------ |
| Test Case 1  | createCard(CardType.SKIP)              | Card with type SKIP                            | ✅            |
| Test Case 2  | createCard(CardType.SHUFFLE)           | Card with type SHUFFLE                         | ✅            |


## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
