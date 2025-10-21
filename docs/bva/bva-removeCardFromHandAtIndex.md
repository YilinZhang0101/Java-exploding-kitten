# BVA Analysis for PLAYER

## Method 1: ```public CardType removeCardFromHandAtIndex(int index)```
### Step 1-3 Results
|        | Input                         | (If more to consider for input)        | Output                                     |
| ------ | ----------------------------- | -------------------------------------- | ------------------------------------------ |
| Step 1 | `index`, `handSize`           | `index` must be in \[0, hand.size()-1] | Returns CardType or throws Exception       |
| Step 2 | `int`, `List<Card>`           | Typical edge values of index           | CardType at index or exception             |
| Step 3 | `index = -1, 0, handSize (1)` | Critical boundaries                    | Valid remove or `IllegalArgumentException` |

### Step 4:
##### All-combination or each-choice: each choice

| Test Case # | System Under Test                       | Expected Output                   | Implemented? |
| ----------- | --------------------------------------- | --------------------------------- | ------------ |
| 1           | `hand = [SKIP], index = 0`              | Returns `SKIP`, removes it        | ✅ Yes        |
| 2           | `hand = [], index = 0`                  | Throws `IllegalArgumentException` | ✅ Yes        |


## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
