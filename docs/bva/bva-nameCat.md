# BVA Analysis for Game

## Method 1: ```public boolean playNameChange(int playerIndex, int nameChangedPlayerIndex, String newName)```
### Step 1-3 Results
|        | Input1: playerIndex            | Input2: nameChangedPlayerIndex             | Input3: newName                     | Output                                                                     |                                                                                                                      
|--------|--------------------------------|--------------------------------------------|-------------------------------------|----------------------------------------------------------------------------|
| Step 1 | An index for playerIndex       | An index for playerIndex                   | A string for new name               | Correctly changed the name/Exceptions                                      |
| Step 2 | Interval [0, numOfPlayers - 1] | Interval [0, numOfPlayers - 1], only alive | 'A-Z', 'a-z', '0-9', length [1, 10] | void/UnsupportedOperationException/Player not alive                        |
| Step 3 | [0, 3]: -1, 0, 3, 4            | [0, 3]: -1, 0, 3, 4, check if alive        | 'A-Z', 'a-z', '0-9', length [1, 10] | Player's name changed or UnsupportedOperationException or Player not alive |

### Step 4:
##### All-combination or each-choice: YOUR-DECISION
|              | System under test                            | Expected output                                                     | Implemented?       |
|--------------|----------------------------------------------|---------------------------------------------------------------------|--------------------|
| Test Case 1  | Input1: -1, Input2: 0, Input3: "aaa"         | UnsupportedOperationException                                       | :white_check_mark: |
| Test Case 2  | Input1: 3, Input2: -1, Input3: "aaa"         | UnsupportedOperationException                                       | :white_check_mark: |
| Test Case 3  | Input1: 1, Input2: 0, Input3: "ABCabc012"    | Player[0]'s name changed to "ABCabc012"                             | :white_check_mark: |
| Test Case 4  | Input1: 0, Input2: 3, Input3: "Player123"    | Player[3]'s name changed to "Player123"                             | :white_check_mark: |
| Test Case 5  | Input1: 3, Input2: 1, Input3: "NewName456"   | Player[1]'s name changed to "NewName456"                            | :white_check_mark: |
| Test Case 6  | Input1: 1, Input2: 1, Input3: "ABCabc012"    | Player[1]'s name changed to "ABCabc012"                             | :white_check_mark: |
| Test Case 7  | Input1: 0, Input2: 0, Input3: "Player123"    | Player[0]'s name changed to "Player123"                             | :white_check_mark: |
| Test Case 8  | Input1: 3, Input2: 3, Input3: "NewName456"   | Player[3]'s name changed to "NewName456"                            | :white_check_mark: |
| Test Case 9  | Input1: 3, Input2: 1, Input3: ""             | Player[0]'s name failed to change, Exceptions "can't be empty"      | :white_check_mark: |
| Test Case 10 | Input1: 3, Input2: 1, Input3: "ABCDabcd0123" | Player[1]'s name failed to change, Exceptions "too long"            | :white_check_mark: |
| Test Case 11 | Input1: 1, Input2: 0, Input3: "ABab01_2"     | Player[0]'s name failed to change, Exceptions "invalid char"        | :white_check_mark: |
| Test Case 12 | Input1: 1, Input2: 0, Input3: "ABab01/!"     | Player[1]'s name failed to change, Exceptions "invalid char"        | :white_check_mark: |
| Test Case 13 | Input1: 1, Input2: 1, Input3: "ABab01 986"   | Player[0]'s name failed to change, Exceptions "can't use space"     | :white_check_mark: |
| Test Case 14 | Input1: 3, Input2: 2, Input3: "ABCabc012"    | Player[2]'s name failed to change, Exceptions "player is not alive" | :white_check_mark: |
| Test Case 15 | Input1: 3, Input2: 4, Input3: "aaa"          | UnsupportedOperationException                                       | :white_check_mark: |
| Test Case 16 | Input1: 4, Input2: 0, Input3: "aaa"          | UnsupportedOperationException                                       | :white_check_mark: |



## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
