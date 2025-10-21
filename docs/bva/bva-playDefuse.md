# BVA Analysis for Game

## Method 1: ```public void playDefuse(int playerIndex, int ExplodingKittenInsertIndex, Card explodingKittenCard)```
### Step 1-3 Results
|        | Input1: playerIndex            | Input2: ExplodingKittenInsertIndex | Output                                                                         |                                                                                                                      
|--------|--------------------------------|------------------------------------|--------------------------------------------------------------------------------|
| Step 1 | An index for playerIndex       | An index for inserting Kitten      | defuse card removed from hand, Kitten card inserted to deck, turns is set to 0 |
| Step 2 | Interval [0, numOfPlayers - 1] | Interval [0, numOfCards]           | value of hand, deck and turns or Exception                                     |
| Step 3 | [0, 3]: -1, 0, 3, 4            | [0, 6]: -1, 0, 5, 6                | value of hand, deck and turns or UnsupportedOperationException                 |

### Step 4:
##### All-combination or each-choice: YOUR-DECISION
|             | System under test     | Expected output                                                                | Implemented?       |
|-------------|-----------------------|--------------------------------------------------------------------------------|--------------------|
| Test Case 1 | Input1: -1, Input2: 0 | UnsupportedOperationException                                                  | :white_check_mark: |
| Test Case 2 | Input1: 3, Input2: -1 | UnsupportedOperationException                                                  | :white_check_mark: |
| Test Case 3 | Input1: 0, Input2: 0  | defuse card removed from hand, Kitten card inserted to deck, turns is set to 0 | :white_check_mark: |
| Test Case 4 | Input1: 3, Input2: 5  | defuse card removed from hand, Kitten card inserted to deck, turns is set to 0 | :white_check_mark: |
| Test Case 5 | Input1: 3, Input2: 6  | UnsupportedOperationException                                                  | :white_check_mark: |
| Test Case 6 | Input1: 4, Input2: 0  | UnsupportedOperationException                                                  | :white_check_mark: |



## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
