# BVA Analysis for PLAYER

## Method 1: ```public int checkNumberOfCardsInHand(CardType cardType)```
### Step 1-3 Results
|        | Input                         | (If more to consider for input)   | Output                          |
| ------ | ----------------------------- | --------------------------------- | ------------------------------- |
| Step 1 | `CardType`, player’s hand     | CardType to be searched in hand   | Integer count of matching cards |
| Step 2 | Enum (`CardType`), List<Card> | Number of matches in hand: 0 to N | Integer ≥ 0                     |
| Step 3 | `0`, `1`, `2` (card matches)  | Also include CardType not in hand | `0`, `1`, `2` respectively      |

### Step 4:
##### All-combination or each-choice: YOUR-DECISION
| Test Case # | System Under Test                                        | Expected Output            | Implemented?     |
| ----------- | -------------------------------------------------------- | -------------------------- | ---------------- |
| 1           | Hand = \[CAT\_ONE, CAT\_ONE, CAT\_TWO], Check = CAT\_ONE | `2`                        | ✅ Yes            |
| 2           | Hand = \[CAT\_ONE, CAT\_ONE, CAT\_TWO], Check = CAT\_TWO | `1`                        | ✅ Yes            |



## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
