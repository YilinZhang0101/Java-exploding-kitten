# BVA Analysis for PLAYER

## Method 1: ```public Card getCardAt(int index)```
### Step 1-3 Results
|        | Input                           | (If more to consider for input)        | Output                             |
| ------ | ------------------------------- | -------------------------------------- | ---------------------------------- |
| Step 1 | `index`, `handSize`             | index must be in \[0, hand.size() - 1] | Card at index or Exception         |
| Step 2 | `int`, `List<Card>`             | Index boundary values around list size | Card or `IllegalArgumentException` |
| Step 3 | `index = -1, 0, 1, hand.size()` | Typical boundary values                | Return card or throw exception     |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System Under Test                       | Expected Output                   | Implemented? |
| ----------- | --------------------------------------- | --------------------------------- | ------------ |
| 1           | `hand = [A, B], index = 0`              | Returns Card A                    | ✅ Yes        |
| 2           | `hand = [A, B], index = 1`              | Returns Card B                    | ✅ Yes        |
| 3           | `hand = [A], index = -1`                | Throws `IllegalArgumentException` | ✅ Yes        |


## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
