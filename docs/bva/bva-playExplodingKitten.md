# BVA Analysis for Game

## Method 1: ```public boolean playExplodingKitten(int playerIndex)```
### Step 1-3 Results
|        | Input1: playerIndex            | (if more to consider for input)  | Output                                                                  |                                                                                                                      
|--------|--------------------------------|----------------------------------|-------------------------------------------------------------------------|
| Step 1 | An index for playerIndex       | whether player has defuse or not | True/False for exploding, turns is set to 0                             |
| Step 2 | Interval [0, numOfPlayers - 1] | boolean                          | Boolean or Exception, turns set to 0 if exploded                        |
| Step 3 | [0, 3]: -1, 0, 3, 4            | True, False                      | True/False or UnsupportedOperationException, turns set to 0 if exploded |

### Step 4:Test Case Design
|             | System under test         | Expected output               | Implemented?       |
|-------------|---------------------------|-------------------------------|--------------------|
| Test Case 1 | Input1: -1, has defuse: F | UnsupportedOperationException | :white_check_mark: |
| Test Case 2 | Input1: 0, has defuse: F  | T, number of turns: 0         | :white_check_mark: |
| Test Case 3 | Input1: 3, has defuse: T  | F                             | :white_check_mark: |
| Test Case 4 | Input1: 4, has defuse: F  | UnsupportedOperationException | :white_check_mark: |



## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
